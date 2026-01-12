package com.GJSMZ.patent.service.impl;

import com.GJSMZ.patent.dto.PatentApplicationDTO;
import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.entity.IpDocument;
import com.GJSMZ.patent.entity.IpPatent;
import com.GJSMZ.patent.mapper.IpApplicationSubmitMapper;
import com.GJSMZ.patent.mapper.IpDocumentMapper;
import com.GJSMZ.patent.mapper.IpPatentMapper;
import com.GJSMZ.patent.service.PatentService;
import com.GJSMZ.patent.util.SimpleSnowflake;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.UUID;


@Slf4j
@Service
@RequiredArgsConstructor
public class PatentServiceImpl implements PatentService {
    private final IpApplicationSubmitMapper ipApplicationSubmitMapper;
    private final IpPatentMapper ipPatentMapper;
    private final IpDocumentMapper ipDocumentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitApplication(PatentApplicationDTO dto) {
        log.info("提交专利申请，数据：{}", dto);

        // 1. 保存申请记录
        // 雪花算法生成id
        SimpleSnowflake simple = new SimpleSnowflake(1);
        IpApplicationSubmit application = new IpApplicationSubmit();
        application.setIpType(1);
        application.setIpName(dto.getIpName());
        application.setApplicationId(simple.nextId());
        application.setApplicantId(dto.getApplicantId());
        application.setApplyDeptId(dto.getApplyDeptId());
        application.setCurrentStep(2);

        // 使用MyBatis Plus插入
        int insertResult = ipApplicationSubmitMapper.insert(application);
        if (insertResult <= 0) {
            throw new RuntimeException("保存申请记录失败");
        }

        Long applicationId = application.getApplicationId();
        log.info("申请记录保存成功，申请ID：{}", applicationId);

        // 2. 保存专利信息
        IpPatent patent = new IpPatent();
        patent.setApplicationId(applicationId);
        patent.setIpName(dto.getIpName());
        patent.setApplicationNumber(dto.getApplicationNumber());
        patent.setPublicationNumber(dto.getPublicationNumber());
        patent.setPublicationDate(dto.getPublicationDate());
        patent.setClassificationCode(dto.getClassificationCode());
        patent.setCertificateNumber(dto.getCertificateNumber());
        patent.setCountryRegion(dto.getCountryRegion());
        patent.setLegalStatus(dto.getLegalStatus());
        patent.setAnnualFeeAmount(dto.getAnnualFeeAmount());
        patent.setAgencyState(dto.getAgencyState() != null ? dto.getAgencyState() : 1);
        patent.setPreviewStatus(dto.getPreviewStatus() != null ? dto.getPreviewStatus() : 1);
        patent.setApplicationFee(dto.getApplicationFee());
        patent.setExpireDate(dto.getExpireDate());
        patent.setPatentType(dto.getPatentType() != null ? dto.getPatentType() : 0);
        patent.setRemark(dto.getRemark());

        int insertPatent = ipPatentMapper.insert(patent);
        if (insertPatent <= 0) {
            throw new RuntimeException("保存专利信息失败");
        }

        log.info("专利申请提交成功，申请ID：{}", applicationId);

        IpDocument ipDocument = new IpDocument();

        ipDocument.setIpId(applicationId);

        ipDocument.setDocName(dto.getDocName());
        ipDocument.setDocSize(dto.getDocSize());
        ipDocument.setIpState(dto.getAgencyState());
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

}
