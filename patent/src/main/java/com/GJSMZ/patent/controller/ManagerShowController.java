package com.GJSMZ.patent.controller;
import com.GJSMZ.patent.dto.*;
import com.GJSMZ.patent.service. ManagerShowService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author wzt
 */
@RestController
@RequestMapping("/api/ManagerShow") // 接口路径修改为ManagerShow
public class ManagerShowController {

    @Resource
    private ManagerShowService managerShowService;

    // 1. 获取核心统计数据
    @GetMapping("/coreStats")
    public CoreStatsDTO getCoreStats() {
        return managerShowService.getCoreStats();
    }

//    // 2. 获取待审批产权列表
//    @GetMapping("/pendingPatents")
//    public List<PendingPatentDTO> getPendingPatents() {
//        return managerShowService.getPendingPatents();
//    }

    // 2. 获取年份列表
    @GetMapping("/yearList")
    public List<YearOptionDTO> getYearList() {
        return managerShowService.getYearList();
    }

    // 3. 按年份获取年报数据
    @GetMapping("/annualReport")
    public AnnualReportDTO getAnnualReport(
            @RequestParam String year,
            @RequestParam String ipType // 新增接收产权类型参数
    ) {
        // 业务逻辑：根据year和ipType查询对应数据
        AnnualReportDTO data = managerShowService.getAnnualReport(year, ipType);
        return data;
    }
}