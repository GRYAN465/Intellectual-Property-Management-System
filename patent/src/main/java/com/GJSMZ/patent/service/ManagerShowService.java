package com.GJSMZ.patent.service;
import com.GJSMZ.patent.dto.AnnualReportDTO;
import com.GJSMZ.patent.dto.CoreStatsDTO;
import com.GJSMZ.patent.dto.Resp;
import com.GJSMZ.patent.dto.YearOptionDTO;

import java.util.List;

/**
 * @author wzt
 */
public interface ManagerShowService {

    // 获取核心统计数据
    Resp<CoreStatsDTO> getCoreStats();


    // 获取年份列表
    Resp<List<YearOptionDTO>> getYearList();

    // 按年份获取年报数据
    Resp<AnnualReportDTO> getAnnualReport(String year,String ipType);
}