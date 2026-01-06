package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.dto.ApprovalActionDTO;
import com.GJSMZ.patent.dto.CopyrightApplicationDTO;
import com.GJSMZ.patent.util.Result;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 审批流程控制器
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/approval")
public class ApprovalProcessController {
    @PostMapping("/submit")
    public Result<Long> createPatent(@Valid @RequestBody ApprovalActionDTO approvalActionDTO) {



        return null;
    }
}
