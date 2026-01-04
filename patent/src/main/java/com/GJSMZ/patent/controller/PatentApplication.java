package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.dto.PatentApplicationDTO;
import com.GJSMZ.patent.service.PatentService;
import com.GJSMZ.patent.util.Result;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
/**
 * 专利控制器
 * 提供专利的CRUD操作和业务接口
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/patents")
public class PatentApplication {

    @Autowired
    private PatentService patentService;

    /**
     * 创建专利
     */
    @PostMapping("/application")
    public Result<Long> createPatent(@Valid @RequestBody PatentApplicationDTO patentDTO) {
        try {
            log.info("创建专利: {}", patentDTO.getIpName());
            Long patentId = patentService.submitApplication(patentDTO);
            return Result.success(patentId);
        } catch (Exception e) {
            // 其他未预期的异常
            log.error("专利申请系统异常: ", e);
            return Result.error( "系统繁忙，请稍后重试");
        }
    }

}
