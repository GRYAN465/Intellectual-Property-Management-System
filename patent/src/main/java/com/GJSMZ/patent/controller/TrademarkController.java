package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.dto.TrademarkApplicationDTO;
import com.GJSMZ.patent.service.TrademarkService;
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
 * 商标控制器
 * 提供商标的CRUD操作和业务接口
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/trademark")
public class TrademarkController {

    @Autowired
    private TrademarkService trademarkService;

    /**
     * 创建著作权
     */
    @PostMapping("/application")
    public Result<Long> createPatent(@Valid @RequestBody TrademarkApplicationDTO trademarkApplicationDTO ) {
        try {
            log.info("创建商标: {}", trademarkApplicationDTO.getIpName());
            Long patentId = trademarkService.submitApplication(trademarkApplicationDTO);
            return Result.success(patentId);
        } catch (Exception e) {
            // 其他未预期的异常
            log.error("商标申请系统异常: ", e);
            return Result.error( "系统繁忙，请稍后重试");
        }
    }

}