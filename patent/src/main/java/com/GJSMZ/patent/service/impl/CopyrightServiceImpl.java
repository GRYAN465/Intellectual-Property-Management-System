package com.GJSMZ.patent.service.impl;

import com.GJSMZ.patent.dto.CopyrightApplicationDTO;
import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.entity.IpCopyright;
import com.GJSMZ.patent.entity.IpDocument;
import com.GJSMZ.patent.mapper.IpApplicationSubmitMapper;
import com.GJSMZ.patent.mapper.IpCopyrightMapper;
import com.GJSMZ.patent.mapper.IpDocumentMapper;
import com.GJSMZ.patent.service.CopyrightService;
import com.GJSMZ.patent.util.SimpleSnowflake;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CopyrightServiceImpl implements CopyrightService {
    private final IpApplicationSubmitMapper ipApplicationSubmitMapper;
    private final IpCopyrightMapper ipCopyrightMapper;
    private final IpDocumentMapper ipDocumentMapper;
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitApplication(CopyrightApplicationDTO dto) {
        log.info("提交著作权申请，数据：{}", dto);

        // 1. 保存申请记录
        IpApplicationSubmit application = getIpApplicationSubmit(dto);

        // 使用MyBatis Plus插入
        int insertResult = ipApplicationSubmitMapper.insert(application);
        if (insertResult <= 0) {
            throw new RuntimeException("保存申请记录失败");
        }

        Long applicationId = application.getApplicationId();
        log.info("著作权申请记录保存成功，申请ID：{}", applicationId);

        // 2. 保存著作权详细信息
        IpCopyright copyright = new IpCopyright();
        copyright.setApplicationId(applicationId);
        copyright.setIpName(dto.getIpName());
        copyright.setWorkType(dto.getWorkType());

        // 著作权人信息
        copyright.setFirstAuthor(dto.getFirstAuthor());
        copyright.setAuthors(dto.getAuthors());
        copyright.setAuthorCount(dto.getAuthorCount() != null ? dto.getAuthorCount() : 1);
        copyright.setCopyrightOwner(dto.getCopyrightOwner());
        copyright.setOwnerType(dto.getOwnerType());

        // 登记信息
        copyright.setCopyrightState(dto.getCopyrightState() != null ? dto.getCopyrightState() : 0);
        copyright.setProtectionPeriod(dto.getProtectionPeriod() != null ? dto.getProtectionPeriod() : 50);

        // 代理信息
        copyright.setAgencyName(dto.getAgencyName());
        copyright.setAgentName(dto.getAgentName());
        copyright.setRegistrationFee(dto.getRegistrationFee());

        // 日期信息
        copyright.setPublishDate(dto.getPublishDate());
        copyright.setExpireDate(dto.getExpireDate());

        // 其他信息
        copyright.setRemark(dto.getRemark());
        copyright.setPreviewStatus(dto.getPreviewStatus() != null ? dto.getPreviewStatus() : 3);

        int insertCopyright = ipCopyrightMapper.insert(copyright);
        if (insertCopyright <= 0) {
            throw new RuntimeException("保存著作权信息失败");
        }

        log.info("著作权申请提交成功，申请ID：{}", applicationId);
        IpDocument ipDocument = new IpDocument();
        ipDocument.setIpId(applicationId);
        ipDocument.setDocName(dto.getDocName());
        ipDocument.setDocSize(dto.getDocSize());
        ipDocument.setIpState(dto.getCopyrightState());
        ipDocument.setDocType(dto.getDocType());
        ipDocument.setUploadUserId(dto.getApplicantId());
        ipDocument.setPreviewStatus(dto.getPreviewStatus());
//        String fullPath = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + dto.getDocName();
//
//        // 校验物理文件是否存在，防止上传失败但数据库存入数据
//        File physicalFile = new File(fullPath);
//        if (!physicalFile.exists()) {
//            throw new RuntimeException("关联文件上传失败，物理文件不存在：" + dto.getDocName());
//        }
//
//        ipDocument.setDocUrl(fullPath);
        ipDocument.setDocUrl(System.getProperty("user.dir") + File.separator + "uploads");
        int instrumentation = ipDocumentMapper.insert(ipDocument);
        if (instrumentation <= 0) {
            throw new RuntimeException("保存专利文件失败");
        }

        log.info("专利文件提交成功，申请ID：{}", applicationId);
        return applicationId;
    }

    private static @NonNull IpApplicationSubmit getIpApplicationSubmit(CopyrightApplicationDTO dto) {
        SimpleSnowflake simple = new SimpleSnowflake(1);
        IpApplicationSubmit application = new IpApplicationSubmit();

        // 设置申请记录基本信息
        application.setIpType(3); // 著作权类型，1-专利，2-著作权
        application.setIpName(dto.getIpName()); // 作品名称
        application.setApplicationId(simple.nextId());
        application.setApplicantId(dto.getApplicantId());
        application.setApplyDeptId(dto.getApplyDeptId());
        application.setCurrentStep(2); // 组长审批
        return application;
    }
//
//    @Override
//    public CopyrightApplicationDTO getApplicationById(Long applicationId) {
//        log.info("根据申请ID查询著作权申请详情，申请ID：{}", applicationId);
//
//        // 1. 查询申请记录
//        IpApplicationSubmit application = ipApplicationSubmitMapper.selectById(applicationId);
//        if (application == null) {
//            throw new RuntimeException("未找到对应的申请记录");
//        }
//
//        // 2. 查询著作权详细信息
//        IpCopyright copyright = ipCopyrightMapper.selectByApplicationId(applicationId);
//        if (copyright == null) {
//            throw new RuntimeException("未找到对应的著作权信息");
//        }
//
//        // 3. 组装DTO返回
//        CopyrightApplicationDTO dto = new CopyrightApplicationDTO();
//        dto.setIpName(copyright.getIpName());
//        dto.setWorkType(copyright.getWorkType());
//        dto.setApplicantId(application.getApplicantId());
//        dto.setApplyDeptId(application.getApplyDeptId());
//        dto.setFirstAuthor(copyright.getFirstAuthor());
//        dto.setAuthors(copyright.getAuthors());
//        dto.setAuthorCount(copyright.getAuthorCount());
//        dto.setCopyrightOwner(copyright.getCopyrightOwner());
//        dto.setOwnerType(copyright.getOwnerType());
//        dto.setCopyrightState(copyright.getCopyrightState());
//        dto.setProtectionPeriod(copyright.getProtectionPeriod());
//        dto.setAgencyName(copyright.getAgencyName());
//        dto.setAgentName(copyright.getAgentName());
//        dto.setRegistrationFee(copyright.getRegistrationFee());
//        dto.setPublishDate(copyright.getPublishDate());
//        dto.setExpireDate(copyright.getExpireDate());
//        dto.setRemark(copyright.getRemark());
//        dto.setPreviewStatus(copyright.getPreviewStatus());
//
//        return dto;
//    }
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public void updateApplication(Long applicationId, CopyrightApplicationDTO dto) {
//        log.info("更新著作权申请，申请ID：{}，数据：{}", applicationId, dto);
//
//        // 1. 检查申请记录是否存在
//        IpApplicationSubmit application = ipApplicationSubmitMapper.selectById(applicationId);
//        if (application == null) {
//            throw new RuntimeException("未找到对应的申请记录");
//        }
//
//        // 2. 更新申请记录基本信息
//        application.setIpName(dto.getIpName());
//        application.setUpdateTime(LocalDateTime.now());
//
//        int updateAppResult = ipApplicationSubmitMapper.updateById(application);
//        if (updateAppResult <= 0) {
//            throw new RuntimeException("更新申请记录失败");
//        }
//
//        // 3. 更新著作权详细信息
//        IpCopyright copyright = ipCopyrightMapper.selectByApplicationId(applicationId);
//        if (copyright == null) {
//            throw new RuntimeException("未找到对应的著作权信息");
//        }
//
//        copyright.setIpName(dto.getIpName());
//        copyright.setWorkType(dto.getWorkType());
//        copyright.setFirstAuthor(dto.getFirstAuthor());
//        copyright.setAuthors(dto.getAuthors());
//        copyright.setAuthorCount(dto.getAuthorCount() != null ? dto.getAuthorCount() : 1);
//        copyright.setCopyrightOwner(dto.getCopyrightOwner());
//        copyright.setOwnerType(dto.getOwnerType());
//        copyright.setCopyrightState(dto.getCopyrightState() != null ? dto.getCopyrightState() : 0);
//        copyright.setProtectionPeriod(dto.getProtectionPeriod() != null ? dto.getProtectionPeriod() : 50);
//        copyright.setAgencyName(dto.getAgencyName());
//        copyright.setAgentName(dto.getAgentName());
//        copyright.setRegistrationFee(dto.getRegistrationFee());
//        copyright.setPublishDate(dto.getPublishDate());
//        copyright.setExpireDate(dto.getExpireDate());
//        copyright.setRemark(dto.getRemark());
//        copyright.setPreviewStatus(dto.getPreviewStatus() != null ? dto.getPreviewStatus() : 3);
//        copyright.setUpdateTime(LocalDateTime.now());
//
//        int updateCopyrightResult = ipCopyrightMapper.updateById(copyright);
//        if (updateCopyrightResult <= 0) {
//            throw new RuntimeException("更新著作权信息失败");
//        }
//
//        log.info("著作权申请更新成功，申请ID：{}", applicationId);
//    }
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public void deleteApplication(Long applicationId) {
//        log.info("删除著作权申请，申请ID：{}", applicationId);
//
//        // 1. 查询并删除著作权详细信息
//        IpCopyright copyright = ipCopyrightMapper.selectByApplicationId(applicationId);
//        if (copyright != null) {
//            int deleteCopyrightResult = ipCopyrightMapper.deleteById(copyright);
//            if (deleteCopyrightResult <= 0) {
//                throw new RuntimeException("删除著作权信息失败");
//            }
//        }
//
//        // 2. 删除申请记录
//        int deleteAppResult = ipApplicationSubmitMapper.deleteById(applicationId);
//        if (deleteAppResult <= 0) {
//            throw new RuntimeException("删除申请记录失败");
//        }
//
//        log.info("著作权申请删除成功，申请ID：{}", applicationId);
//    }
}