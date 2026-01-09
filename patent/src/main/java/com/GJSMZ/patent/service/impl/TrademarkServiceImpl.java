package com.GJSMZ.patent.service.impl;

import com.GJSMZ.patent.dto.TrademarkApplicationDTO;
import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.entity.IpDocument;
import com.GJSMZ.patent.entity.IpTrademark;
import com.GJSMZ.patent.mapper.IpApplicationSubmitMapper;
import com.GJSMZ.patent.mapper.IpDocumentMapper;
import com.GJSMZ.patent.mapper.IpTrademarkMapper;
import com.GJSMZ.patent.service.TrademarkService;
import com.GJSMZ.patent.util.SimpleSnowflake;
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
public class TrademarkServiceImpl implements TrademarkService {
    private final IpApplicationSubmitMapper ipApplicationSubmitMapper;
    private final IpTrademarkMapper ipTrademarkMapper;
    private final IpDocumentMapper ipDocumentMapper;
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitApplication(TrademarkApplicationDTO dto) {
        log.info("提交商标申请，数据：{}", dto);

        // 1. 保存申请记录
        IpApplicationSubmit application = getIpApplicationSubmit(dto);

        // 使用MyBatis Plus插入
        int insertResult = ipApplicationSubmitMapper.insert(application);
        if (insertResult <= 0) {
            throw new RuntimeException("保存申请记录失败");
        }

        Long applicationId = application.getApplicationId();
        log.info("商标申请记录保存成功，申请ID：{}", applicationId);

        // 2. 保存商标详细信息
        IpTrademark trademark = new IpTrademark();
        trademark.setApplicationId(applicationId);
        trademark.setIpName(dto.getIpName());
        trademark.setTrademarkNo(dto.getTrademarkNo());
        trademark.setRightSubject(dto.getRightSubject());
        trademark.setAgencyName(dto.getAgencyName());
        trademark.setAgentName(dto.getAgentName());
        trademark.setApplicationFee(dto.getApplicationFee());
        trademark.setApprovalRegDate(dto.getApprovalRegDate());
        trademark.setExpireDate(dto.getExpireDate());
        trademark.setLegalValidityPeriod(dto.getLegalValidityPeriod() != null ? dto.getLegalValidityPeriod() : 10);
        trademark.setAgencyState(dto.getAgencyState() != null ? dto.getAgencyState() : 1);
        trademark.setPreviewStatus(dto.getPreviewStatus() != null ? dto.getPreviewStatus() : 1);
        trademark.setAnnualFeeAmount(dto.getAnnualFeeAmount());
        trademark.setRemark(dto.getRemark());

        int insertTrademark = ipTrademarkMapper.insert(trademark);
        if (insertTrademark <= 0) {
            throw new RuntimeException("保存商标信息失败");
        }

        log.info("商标申请提交成功，申请ID：{}", applicationId);

        IpDocument ipDocument = new IpDocument();

        ipDocument.setIpId(applicationId);
        ipDocument.setDocName(dto.getDocName());
        ipDocument.setDocSize(dto.getDocSize());
        ipDocument.setIpState(dto.getAgencyState());
        ipDocument.setDocType(dto.getDocType());
        ipDocument.setUploadUserId(dto.getApplicantId());
        ipDocument.setPreviewStatus(dto.getPreviewStatus());
        String fullPath = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + dto.getDocName();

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

    private IpApplicationSubmit getIpApplicationSubmit(TrademarkApplicationDTO dto) {
        SimpleSnowflake simple = new SimpleSnowflake(1);
        IpApplicationSubmit application = new IpApplicationSubmit();

        // 设置申请记录基本信息
        application.setIpType(2);
        application.setIpName(dto.getIpName()); // 商标名称
        application.setApplicationId(simple.nextId());
        application.setApplicantId(dto.getApplicantId());
        application.setApplyDeptId(dto.getApplyDeptId());
        application.setCurrentStep(2); // 当前步骤：组长审批

        return application;
    }
//
//    @Override
//    public TrademarkApplicationDTO getApplicationById(Long applicationId) {
//        log.info("根据申请ID查询商标申请详情，申请ID：{}", applicationId);
//
//        // 1. 查询申请记录
//        IpApplicationSubmit application = ipApplicationSubmitMapper.selectById(applicationId);
//        if (application == null) {
//            throw new RuntimeException("未找到对应的申请记录");
//        }
//
//        // 2. 查询商标详细信息
//        IpTrademark trademark = ipTrademarkMapper.selectByApplicationId(applicationId);
//        if (trademark == null) {
//            throw new RuntimeException("未找到对应的商标信息");
//        }
//
//        // 3. 组装DTO返回
//        TrademarkApplicationDTO dto = new TrademarkApplicationDTO();
//        dto.setIpName(trademark.getIpName());
//        dto.setApplicantId(application.getApplicantId());
//        dto.setApplyDeptId(application.getApplyDeptId());
//        dto.setTrademarkNo(trademark.getTrademarkNo());
//        dto.setRightSubject(trademark.getRightSubject());
//        dto.setAgencyName(trademark.getAgencyName());
//        dto.setAgentName(trademark.getAgentName());
//        dto.setApplicationFee(trademark.getApplicationFee());
//        dto.setApprovalRegDate(trademark.getApprovalRegDate());
//        dto.setExpireDate(trademark.getExpireDate());
//        dto.setLegalValidityPeriod(trademark.getLegalValidityPeriod());
//        dto.setAgencyState(trademark.getAgencyState());
//        dto.setPreviewStatus(trademark.getPreviewStatus());
//        dto.setAnnualFeeAmount(trademark.getAnnualFeeAmount());
//        dto.setRemark(trademark.getRemark());
//
//        return dto;
//    }
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public void updateApplication(Long applicationId, TrademarkApplicationDTO dto) {
//        log.info("更新商标申请，申请ID：{}，数据：{}", applicationId, dto);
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
//        // 3. 更新商标详细信息
//        IpTrademark trademark = ipTrademarkMapper.selectByApplicationId(applicationId);
//        if (trademark == null) {
//            throw new RuntimeException("未找到对应的商标信息");
//        }
//
//        trademark.setIpName(dto.getIpName());
//        trademark.setTrademarkNo(dto.getTrademarkNo());
//        trademark.setRightSubject(dto.getRightSubject());
//        trademark.setAgencyName(dto.getAgencyName());
//        trademark.setAgentName(dto.getAgentName());
//        trademark.setApplicationFee(dto.getApplicationFee());
//        trademark.setApprovalRegDate(dto.getApprovalRegDate());
//        trademark.setExpireDate(dto.getExpireDate());
//        trademark.setLegalValidityPeriod(dto.getLegalValidityPeriod() != null ? dto.getLegalValidityPeriod() : 10);
//        trademark.setAgencyState(dto.getAgencyState() != null ? dto.getAgencyState() : 1);
//        trademark.setPreviewStatus(dto.getPreviewStatus() != null ? dto.getPreviewStatus() : 1);
//        trademark.setAnnualFeeAmount(dto.getAnnualFeeAmount());
//        trademark.setRemark(dto.getRemark());
//        trademark.setUpdateTime(LocalDateTime.now());
//
//        int updateTrademarkResult = ipTrademarkMapper.updateById(trademark);
//        if (updateTrademarkResult <= 0) {
//            throw new RuntimeException("更新商标信息失败");
//        }
//
//        log.info("商标申请更新成功，申请ID：{}", applicationId);
//    }
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public void deleteApplication(Long applicationId) {
//        log.info("删除商标申请，申请ID：{}", applicationId);
//
//        // 1. 查询并删除商标详细信息
//        IpTrademark trademark = ipTrademarkMapper.selectByApplicationId(applicationId);
//        if (trademark != null) {
//            int deleteTrademarkResult = ipTrademarkMapper.deleteById(trademark);
//            if (deleteTrademarkResult <= 0) {
//                throw new RuntimeException("删除商标信息失败");
//            }
//        }
//
//        // 2. 删除申请记录
//        int deleteAppResult = ipApplicationSubmitMapper.deleteById(applicationId);
//        if (deleteAppResult <= 0) {
//            throw new RuntimeException("删除申请记录失败");
//        }
//
//        log.info("商标申请删除成功，申请ID：{}", applicationId);
//    }
}