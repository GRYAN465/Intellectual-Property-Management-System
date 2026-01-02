package com.GJSMZ.patent.service.impl;
import com.GJSMZ.patent.dto.AnnualReportDTO;
import com.GJSMZ.patent.dto.CoreStatsDTO;
import com.GJSMZ.patent.dto.Resp;
import com.GJSMZ.patent.dto.YearOptionDTO;
import com.GJSMZ.patent.service.ManagerShowService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wzt
 */
@Service
public class ManagerShowServiceImpl implements ManagerShowService {
    // 数据访问层（后续实现）


    @Override
    public Resp<CoreStatsDTO> getCoreStats() {
        // 后续补充：从数据库查询真实数据
        // 示例：return managerShowMapper.selectCoreStats();

        // 临时模拟数据（实际开发中删除）
        CoreStatsDTO dto = new CoreStatsDTO();
        CoreStatsDTO.IpStatusRatioDTO ratio=new CoreStatsDTO.IpStatusRatioDTO();
        ratio.setValid(1929);
        ratio.setExpired(642);
        dto.setIpStatusRatio(ratio);
        dto.setTotalIpCount(6666);
        dto.setActiveUserCount(136);
        dto.setTotalMaintainCost(98765);
        List<CoreStatsDTO.PendingPatentDTO> p = new ArrayList<>();
        p.add(new CoreStatsDTO.PendingPatentDTO(1,"1","1","1"));
        dto.setPendingPatentsList(p);

        return Resp.success(dto);
    }


    @Override
    public Resp<List<YearOptionDTO>> getYearList() {
//        return List.of(
//                new YearOptionDTO("2024", "2024年"),
//                new YearOptionDTO("2023", "2023年"),
//                new YearOptionDTO("2022", "2022年")
//        );
        return null;
    }

    @Override
    public Resp<AnnualReportDTO> getAnnualReport(String year,String ipType) {
        // 后续补充：根据年份从数据库查询真实数据
        // 示例：return managerShowMapper.selectAnnualReport(year);

        // 临时模拟数据（实际开发中删除）
        // 填充年度核心数据、三年趋势、月度趋势等（参考前端初始数据结构）
        // ... 具体赋值逻辑省略 ...
        return null;
    }


}