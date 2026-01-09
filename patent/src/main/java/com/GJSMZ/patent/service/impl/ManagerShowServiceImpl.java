package com.GJSMZ.patent.service.impl;
import com.GJSMZ.patent.dto.AnnualReportDTO;
import com.GJSMZ.patent.dto.CoreStatsDTO;
import com.GJSMZ.patent.dto.Resp;
import com.GJSMZ.patent.dto.YearOptionDTO;
import com.GJSMZ.patent.entity.*;
import com.GJSMZ.patent.mapper.*;
import com.GJSMZ.patent.service.ManagerShowService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @author wzt
 */
@Service
public class ManagerShowServiceImpl implements ManagerShowService {
    // 数据访问层（后续实现）
    @Resource
    private SysDeptMapper sysDeptMapper;
    @Resource
    private IpPatentMapper ipPatentMapper;
    @Resource
    private IpCopyrightMapper ipCopyrightMapper;
    @Resource
    private IpTrademarkMapper ipTrademarkMapper;
    @Resource
    private SysUserMapper sysUserMapper;
    @Resource
    private IpRenewRecordMapper ipRenewRecordMapper;
    @Resource
    private IpApplicationSubmitMapper ipApplicationSubmitMapper;


    @Override
    public Resp<CoreStatsDTO> getCoreStats() {
        CoreStatsDTO dto = new CoreStatsDTO();
        int totalIpCount;
        // 1. 计算TotalIpCount：三张知识产权表数据总和
        long patentCount = ipPatentMapper.selectCount(null);
        long trademarkCount = ipTrademarkMapper.selectCount(null);
        long copyrightCount = ipCopyrightMapper.selectCount(null);
        totalIpCount=(int) (patentCount + trademarkCount + copyrightCount);
        dto.setTotalIpCount(totalIpCount);

        // 2. 计算ActiveUserCount：系统用户总数
        int activeUserCount;
        long active = sysUserMapper.selectCount(null);
        activeUserCount=(int) active;
        dto.setActiveUserCount( activeUserCount);

        // 3. 计算TotalMaintainCost：续费总金额 + 申请费/登记费总和
        BigDecimal totalMaintainCost = calculateTotalMaintainCost();
        dto.setTotalMaintainCost(totalMaintainCost);
        // 4. 计算产权状态数据
        CoreStatsDTO.IpStatusRatioDTO ratio = calculateIpStatusRatio();
        dto.setIpStatusRatio(ratio);
        // 5. 获取并设置待审核专利列表
        List<CoreStatsDTO.PendingPatentDTO> pendingPatentsList = getPendingPatentsList();
        dto.setPendingPatentsList(pendingPatentsList);

        return Resp.success(dto);
    }

    @Override
    public Resp<List<YearOptionDTO>> getYearList() {
        // 1. 查询所有申请时间的年份（去重）
        QueryWrapper<IpApplicationSubmit> queryWrapper = new QueryWrapper<>();
        // 提取 apply_time 字段的年份部分（兼容MySQL的YEAR()函数）
        queryWrapper.select("DISTINCT YEAR(apply_time) as year");
        // 过滤掉申请时间为null的记录
        queryWrapper.isNotNull("apply_time");
        // 按年份倒序排列
        queryWrapper.orderByDesc("year");

        // 执行查询，获取年份列表
        List<Object> yearObjList = ipApplicationSubmitMapper.selectObjs(queryWrapper);

        // 2. 转换为YearOptionDTO列表
        List<YearOptionDTO> yearList = new ArrayList<>();
        for (Object yearObj : yearObjList) {
            if (yearObj instanceof Integer year) {
                String yearStr = String.valueOf(year);
                yearList.add(new YearOptionDTO(yearStr, yearStr + "年"));
            }
        }

        return Resp.success(yearList);
    }

    @Override
    public Resp<AnnualReportDTO> getAnnualReport(String year, String ipType) {
        AnnualReportDTO dto = new AnnualReportDTO();

        // 1. 年度核心统计
        // 1.1 年新申请产权数（ip_application_submit表中apply_time为当前年份的总数）
        int newApplyCount = countByYear(ipApplicationSubmitMapper, "apply_time", year);
        dto.setNewApplyCount(newApplyCount);

        // 1.2 年续订订单数（ip_renew_record表中renew_time为当前年份的总数）
        int renewOrderCount = countByYear(ipRenewRecordMapper, "renew_time", year);
        dto.setRenewOrderCount(renewOrderCount);

        // 1.3 年维护成本（ip_renew_record表中该年份renew_amount总和）
        BigDecimal annualMaintainCost = sumByYear(ipRenewRecordMapper, "renew_time","renew_amount",year);
        dto.setAnnualMaintainCost(annualMaintainCost);

        // 1.4 年注册成本（三张知识产权表该年份费用总和）
        BigDecimal annualRegisterCost = calculateAnnualRegisterCost(year);
        dto.setAnnualRegisterCost(annualRegisterCost);

        // 2. 预留后续工具函数计算的字段
        dto.setThreeYearTrend(calculateThreeYearTrend(year, ipType));
        dto.setMonthlyTrend(calculateMonthlyTrend(year, ipType));
        dto.setTeamData(calculateTeamData(year));
        dto.setIpRatioData(calculateIpRatioData(year));

        return Resp.success(dto);
    }

    /**
     * 按年份统计记录数
     * @param mapper 数据访问层对象
     * @param timeField 时间字段名
     * @param year 目标年份
     * @return 统计数量
     */
    private <T> int countByYear(BaseMapper<T> mapper, String timeField, String year) {
        QueryWrapper<T> wrapper = new QueryWrapper<>();
        wrapper.apply(timeField + " LIKE CONCAT({0}, '%')", year);
        return Math.toIntExact(mapper.selectCount(wrapper));
    }
    /**
     * 按年份统计金额总和
     *
     * @param mapper      数据访问层对象
     * @param year        目标年份
     * @return 金额总和
     */
    private <T> BigDecimal sumByYear(BaseMapper<T> mapper, String timeField, String amountField, String year) {
        QueryWrapper<T> wrapper = new QueryWrapper<>();
        wrapper.apply(timeField + " LIKE CONCAT({0}, '%')", year)  // 用时间字段过滤年份
                .select("SUM(" + amountField + ") as total");       // 用金额字段求和
        // 1. 先获取查询结果，避免链式调用空指针
        List<Object> resultList = mapper.selectObjs(wrapper);
        // 2. 处理集合为 null 或空的情况
        if (resultList == null || resultList.isEmpty()) {
            return BigDecimal.ZERO;
        }
        // 3. 处理集合中元素为 null 的情况（SUM() 无数据时返回 null）
        Object sumObj = resultList.get(0);  // 直接取第一个元素（SUM() 结果只有一条）
        return sumObj == null ? BigDecimal.ZERO :
                (sumObj instanceof BigDecimal ? (BigDecimal) sumObj : BigDecimal.ZERO);
    }
    /**
     * 计算年度注册成本总和
     * （专利/商标的申请费 + 著作权的登记费，关联申请时间为目标年份）
     */
    private BigDecimal calculateAnnualRegisterCost(String year) {
        // 1. 获取目标年份的申请记录ID列表
        QueryWrapper<IpApplicationSubmit> submitWrapper = new QueryWrapper<>();
        submitWrapper.apply("apply_time LIKE CONCAT({0}, '%')", year)
                .select("application_id");
        List<Object> appIdList = ipApplicationSubmitMapper.selectObjs(submitWrapper);

        if (appIdList.isEmpty()) {
            return BigDecimal.ZERO;
        }

        // 2. 统计专利申请费
        BigDecimal patentFee = sumByAppIds(ipPatentMapper, IpPatent.class,
                "application_fee", appIdList);

        // 3. 统计商标申请费
        BigDecimal trademarkFee = sumByAppIds(ipTrademarkMapper, IpTrademark.class,
                "application_fee", appIdList);

        // 4. 统计著作权登记费
        BigDecimal copyrightFee = sumByAppIds(ipCopyrightMapper, IpCopyright.class,
                "registration_fee", appIdList);

        return patentFee.add(trademarkFee).add(copyrightFee);
    }
    /**
     * 根据申请ID列表统计金额总和
     *
     * @param mapper      数据访问层对象
     * @param entityClass 实体类
     * @param amountField 金额字段名
     * @param appIdList   申请ID列表
     * @return 金额总和
     */
    private <T> BigDecimal sumByAppIds(BaseMapper<T> mapper, Class<T> entityClass,
                                       String amountField, List<Object> appIdList) {
        if (appIdList == null || appIdList.isEmpty()) {
            return BigDecimal.ZERO;
        }
        QueryWrapper<T> wrapper = new QueryWrapper<>();
        wrapper.in("application_id", appIdList)
                .select("SUM(" + amountField + ") as total");
        // 1. 先获取查询结果，避免直接链式调用导致的空指针
        List<Object> resultList = mapper.selectObjs(wrapper);
        // 2. 处理集合为null或空的情况
        if (resultList == null || resultList.isEmpty()) {
            return BigDecimal.ZERO;
        }
        // 3. 处理集合中元素为null的情况（SUM()无数据时返回null）
        Object sumObj = resultList.get(0);
        if (sumObj == null) {
            return BigDecimal.ZERO;
        }
        // 4. 安全转换为BigDecimal
        return sumObj instanceof BigDecimal ? (BigDecimal) sumObj : BigDecimal.ZERO;
    }

    /**
     * 三年趋势数据
     * @param year 年份
     * @param ipType 类型
     * @return 三年趋势数据
     */
    private AnnualReportDTO.ThreeYearTrendDTO calculateThreeYearTrend(String year, String ipType) {
        AnnualReportDTO.ThreeYearTrendDTO trendDTO = new AnnualReportDTO.ThreeYearTrendDTO();
        List<String> years = new ArrayList<>();
        List<Integer> newApplyList = new ArrayList<>();
        List<Integer> maintainCostList = new ArrayList<>();

        // 转换ipType为数字类型（1:专利，2:商标，3:著作权）
        String ipTypeCode;
        switch (ipType) {
            case "专利":
                ipTypeCode = "1";
                break;
            case "商标":
                ipTypeCode = "2";
                break;
            case "著作权":
                ipTypeCode = "3";
                break;
            default:
                // 非法类型时返回空数据
                trendDTO.setYears(years);
                trendDTO.setNewApply(newApplyList);
                trendDTO.setMaintainCost(maintainCostList);
                return trendDTO;
        }

        // 计算三年年份（当前年及前两年）
        int currentYear;
        try {
            currentYear = Integer.parseInt(year);
        } catch (NumberFormatException e) {
            // 年份格式错误时返回空数据
            trendDTO.setYears(years);
            trendDTO.setNewApply(newApplyList);
            trendDTO.setMaintainCost(maintainCostList);
            return trendDTO;
        }
        for (int i = 0; i < 3; i++) {
            years.add(String.valueOf(currentYear - i));
        }
        trendDTO.setYears(years);

        // 计算每年的新申请数和维护成本
        for (String targetYear : years) {
            // 计算新申请数
            int newApplyCount = calculateNewApplyCount(targetYear, ipTypeCode);
            newApplyList.add(newApplyCount);

            // 计算维护成本
            BigDecimal maintainCost = calculateMaintainCost(targetYear, ipTypeCode);
            maintainCostList.add(maintainCost.intValue());
        }

        trendDTO.setNewApply(newApplyList);
        trendDTO.setMaintainCost(maintainCostList);
        return trendDTO;
    }
    /**
     * 计算指定年份和IP类型的新申请数（current_step=4）
     */
    private int calculateNewApplyCount(String year, String ipTypeCode) {
        QueryWrapper<IpApplicationSubmit> wrapper = new QueryWrapper<>();
        wrapper.eq("current_step", 4)
                .eq("ip_type", ipTypeCode)
                .apply("apply_time LIKE CONCAT({0}, '%')", year);
        return Math.toIntExact(ipApplicationSubmitMapper.selectCount(wrapper));
    }
    /**
     * 计算指定年份和IP类型的维护成本
     */
    private BigDecimal calculateMaintainCost(String year, String ipTypeCode) {
        // 1. 计算申请登记费用（关联申请时间）
        BigDecimal registerFee = calculateRegisterFee(year, ipTypeCode);

        // 2. 计算续费金额（仅专利和商标需要）
        BigDecimal renewFee = BigDecimal.ZERO;
        if ("1".equals(ipTypeCode) || "2".equals(ipTypeCode)) {
            renewFee = calculateRenewFee(year, ipTypeCode);
        }

        return registerFee.add(renewFee);
    }
    /**
     * 计算指定年份和IP类型的登记费用
     */
    private BigDecimal calculateRegisterFee(String year, String ipTypeCode) {
        // 获取该年份的申请记录ID列表
        QueryWrapper<IpApplicationSubmit> submitWrapper = new QueryWrapper<>();
        submitWrapper.eq("ip_type", ipTypeCode)
                .apply("apply_time LIKE CONCAT({0}, '%')", year)
                .select("application_id");
        List<Object> appIdList = ipApplicationSubmitMapper.selectObjs(submitWrapper);

        if (appIdList.isEmpty()) {
            return BigDecimal.ZERO;
        }
        // 根据IP类型查询对应表的费用
        switch (ipTypeCode) {
            // 专利
            case "1":
                return sumByAppIds(ipPatentMapper, IpPatent.class, "application_fee", appIdList);
                // 商标
            case "2":
                return sumByAppIds(ipTrademarkMapper, IpTrademark.class, "application_fee", appIdList);
                // 著作权
            case "3":
                return sumByAppIds(ipCopyrightMapper, IpCopyright.class, "registration_fee", appIdList);
            default:
                return BigDecimal.ZERO;
        }
    }
    /**
     * 计算指定年份和IP类型的续费金额
     */
    private BigDecimal calculateRenewFee(String year, String ipTypeCode) {
        // 1. 构建子查询：先查询符合条件的 application_id（ip_type 匹配且 renew_time 在目标年份）
        // 注意：实际表字段名请根据数据库结构确认（如下示例中字段名仅为参考）
        QueryWrapper<IpApplicationSubmit> submitWrapper = new QueryWrapper<>();
        submitWrapper.eq("ip_type", ipTypeCode)
                .select("application_id");

        // 2. 主查询：关联续费记录表，筛选 renew_time 年份并匹配子查询的 application_id
        QueryWrapper<IpRenewRecord> wrapper = new QueryWrapper<>();
        wrapper.inSql("ip_id", "SELECT application_id FROM ip_application_submit " + submitWrapper.getCustomSqlSegment())
                .apply("renew_time LIKE CONCAT({0}, '%')", year)
                .select("SUM(renew_amount) as total");

        List<Object> resultList = ipRenewRecordMapper.selectObjs(wrapper);
        if (resultList == null || resultList.isEmpty()) {
            return BigDecimal.ZERO;
        }

        Object sumObj = resultList.get(0);
        return sumObj == null ? BigDecimal.ZERO :
                (sumObj instanceof BigDecimal ? (BigDecimal) sumObj : BigDecimal.ZERO);
    }


    /**
     * 月度趋势数据（1-12月）
     * @param year 年份
     * @param ipType 类型（专利/商标/著作权）
     * @return 月度趋势数据
     */
    private AnnualReportDTO.MonthlyTrendDTO calculateMonthlyTrend(String year, String ipType) {
        AnnualReportDTO.MonthlyTrendDTO trendDTO = new AnnualReportDTO.MonthlyTrendDTO();
        List<String> months = new ArrayList<>();
        List<Integer> monthApply = new ArrayList<>();
        List<Integer> monthCost = new ArrayList<>();

        // 1. 初始化月份列表（1-12月）
        for (int i = 1; i <= 12; i++) {
            months.add(String.valueOf(i));
        }
        trendDTO.setMonths(months);

        // 2. 转换ipType为数字编码（1:专利，2:商标，3:著作权）
        String ipTypeCode;
        switch (ipType) {
            case "专利":
                ipTypeCode = "1";
                break;
            case "商标":
                ipTypeCode = "2";
                break;
            case "著作权":
                ipTypeCode = "3";
                break;
            default:
                // 非法类型返回空数据
                trendDTO.setMonthApply(monthApply);
                trendDTO.setMonthCost(monthCost);
                return trendDTO;
        }

        // 3. 计算每月数据
        for (int month = 1; month <= 12; month++) {
            String monthStr = String.format("%02d", month); // 格式化为两位数字（01-12）
            String datePattern = year + "-" + monthStr;     // 格式：yyyy-MM

            // 3.1 统计当月申请数
            int applyCount = calculateMonthlyApplyCount(datePattern, ipTypeCode);
            monthApply.add(applyCount);

            // 3.2 统计当月月维护成本
            BigDecimal cost = calculateMonthlyCost(datePattern, year, month, ipTypeCode);
            monthCost.add(cost.intValue());
        }

        trendDTO.setMonthApply(monthApply);
        trendDTO.setMonthCost(monthCost);
        return trendDTO;
    }
    /**
     * 统计指定年月的申请数（current_step=4）
     * @param datePattern 日期格式（yyyy-MM）
     * @param ipTypeCode 类型编码
     * @return 申请数
     */
    private int calculateMonthlyApplyCount(String datePattern, String ipTypeCode) {
        QueryWrapper<IpApplicationSubmit> wrapper = new QueryWrapper<>();
        wrapper.eq("ip_type", ipTypeCode)
                //.eq("current_step", 4)
                .apply("DATE_FORMAT(apply_time, '%Y-%m') = {0}", datePattern);
        return Math.toIntExact(ipApplicationSubmitMapper.selectCount(wrapper));
    }
    /**
     * 计算指定年月的维护成本
     * @param datePattern 日期格式（yyyy-MM）
     * @param year 年份
     * @param month 月份
     * @param ipTypeCode 类型编码
     * @return 维护成本总和
     */
    private BigDecimal calculateMonthlyCost(String datePattern, String year, int month, String ipTypeCode) {
        // 1. 计算当月申请登记费用
        BigDecimal registerFee = calculateMonthlyRegisterRegisterFee(datePattern, ipTypeCode);

        // 2. 计算当月续费金额（仅专利和商标需要）
        BigDecimal renewFee = BigDecimal.ZERO;
        if ("1".equals(ipTypeCode) || "2".equals(ipTypeCode)) {
            renewFee = calculateMonthlyRenewFee(datePattern, ipTypeCode);
        }

        return registerFee.add(renewFee);
    }
    /**
     * 统计指定年月的申请登记费用
     * @param datePattern 日期格式（yyyy-MM）
     * @param ipTypeCode 类型编码
     * @return 登记费用总和
     */
    private BigDecimal calculateMonthlyRegisterRegisterFee(String datePattern, String ipTypeCode) {
        // 获取该年月的申请记录ID列表
        QueryWrapper<IpApplicationSubmit> submitWrapper = new QueryWrapper<>();
        submitWrapper.eq("ip_type", ipTypeCode)
                //.eq("current_step", 4)
                .apply("DATE_FORMAT(apply_time, '%Y-%m') = {0}", datePattern)
                .select("application_id");
        List<Object> appIdList = ipApplicationSubmitMapper.selectObjs(submitWrapper);

        if (appIdList.isEmpty()) {
            return BigDecimal.ZERO;
        }

        // 根据IP类型查询对应表的费用
        switch (ipTypeCode) {
            case "1":
                // 专利
                return sumByAppIds(ipPatentMapper, IpPatent.class, "application_fee", appIdList);
            case "2":
                // 商标
                return sumByAppIds(ipTrademarkMapper, IpTrademark.class, "application_fee", appIdList);
            case "3":
                // 著作权
                return sumByAppIds(ipCopyrightMapper, IpCopyright.class, "registration_fee", appIdList);
            default:
                return BigDecimal.ZERO;
        }
    }
    /**
     * 统计指定年月的续费金额
     * @param datePattern 日期格式（yyyy-MM）
     * @param ipTypeCode 类型编码
     * @return 续费金额总和
     */
    private BigDecimal calculateMonthlyRenewFee(String datePattern, String ipTypeCode) {
        // 构建查询条件：匹配ip类型 + 按年月筛选续费时间
        QueryWrapper<IpRenewRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("ip_type", ipTypeCode) // 直接匹配ip_type字段
                .apply("DATE_FORMAT(renew_time, '%Y-%m') = {0}", datePattern) // 按年月筛选
                .select("ISNULL(SUM(renew_amount), 0) as total"); // 用ISNULL确保无数据时返回0，避免null

        // 执行查询：selectObjs返回第一列数据列表（这里只有求和结果）
        List<Object> resultList = ipRenewRecordMapper.selectObjs(wrapper);

        // 处理结果：即使列表为空，也返回0（实际因为ISNULL，sumObj不会为null）
        Object sumObj = (resultList != null && !resultList.isEmpty()) ? resultList.get(0) : BigDecimal.ZERO;

        // 类型转换并返回：确保结果是BigDecimal
        return sumObj instanceof BigDecimal ? (BigDecimal) sumObj : BigDecimal.ZERO;
//        // 1. 构建子查询：获取对应类型的申请ID
//        QueryWrapper<IpApplicationSubmit> submitWrapper = new QueryWrapper<>();
//        submitWrapper.eq("ip_type", ipTypeCode)
//                .select("application_id");
//
//        // 2. 主查询：关联续费记录并按年月筛选
//        QueryWrapper<IpRenewRecord> wrapper = new QueryWrapper<>();
//        wrapper.inSql("ip_id", "SELECT application_id FROM ip_application_submit " + submitWrapper.getCustomSqlSegment())
//                .apply("DATE_FORMAT(renew_time, '%Y-%m') = {0}", datePattern)
//                .select("SUM(renew_amount) as total");
//
//        List<Object> resultList = ipRenewRecordMapper.selectObjs(wrapper);
//        if (resultList == null || resultList.isEmpty()) {
//            return BigDecimal.ZERO;
//        }
//
//        Object sumObj = resultList.get(0);
//        return sumObj == null ? BigDecimal.ZERO :
//                (sumObj instanceof BigDecimal ? (BigDecimal) sumObj : BigDecimal.ZERO);
    }


    /**
     * 团队数据
     * @param year 年
     * @return 团队数据
     */
    private List<AnnualReportDTO.TeamDataDTO> calculateTeamData(String year) {
        List<AnnualReportDTO.TeamDataDTO> teamDataList = new ArrayList<>();
        List<SysDept> deptList = sysDeptMapper.selectList(null);
        if (deptList.isEmpty()) {
            return teamDataList;
        }

        // 2. 遍历每个部门计算数据
        for (SysDept dept : deptList) {
            AnnualReportDTO.TeamDataDTO teamDTO = new AnnualReportDTO.TeamDataDTO();
            teamDTO.setTeamName(dept.getDeptName());
            Long deptId = dept.getDeptId();

            // 3. 计算申请数（current_step=4且申请部门匹配且年份匹配）
            int applyCount = calculateApplyCount(deptId, year);
            teamDTO.setApplyCount(applyCount);

            // 4. 计算续展数（续展部门匹配且年份匹配）
            int renewCount = calculateRenewCount(deptId, year);
            teamDTO.setRenewCount(renewCount);

            // 5. 计算总成本（续展金额总和 + 申请/登记费总和）
            BigDecimal renewCost = calculateRenewCost(deptId, year);
            BigDecimal applyCost = calculateApplyCost(deptId, year);
            teamDTO.setCost(renewCost.add(applyCost));

            teamDataList.add(teamDTO);
        }

        return teamDataList;
    }
    /**
     * 计算部门年度申请数（current_step=4）
     */
    private int calculateApplyCount(Long deptId, String year) {
        QueryWrapper<IpApplicationSubmit> wrapper = new QueryWrapper<>();
        wrapper.eq("apply_dept_id", deptId)
                .eq("current_step", 4)
                .apply("apply_time LIKE CONCAT({0}, '%')", year);
        return Math.toIntExact(ipApplicationSubmitMapper.selectCount(wrapper));
    }
    /**
     * 计算部门年度续费数
     */
    private int calculateRenewCount(Long deptId, String year) {
        QueryWrapper<IpRenewRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("renew_dept_id", deptId)
                .apply("renew_time LIKE CONCAT({0}, '%')", year);
        return Math.toIntExact(ipRenewRecordMapper.selectCount(wrapper));
    }
    /**
     * 计算部门年度续展成本总和
     */
    private BigDecimal calculateRenewCost(Long deptId, String year) {
        return sumByYearAndDept(
                ipRenewRecordMapper,
                "renew_time",
                "renew_amount",
                "renew_dept_id",
                deptId,
                year
        );
    }
    /**
     * 计算部门年度申请/登记费总和
     */
    private BigDecimal calculateApplyCost(Long deptId, String year) {
        // 1. 获取该部门该年度符合条件的申请记录ID
        QueryWrapper<IpApplicationSubmit> submitWrapper = new QueryWrapper<>();
        submitWrapper.eq("apply_dept_id", deptId)
                .eq("current_step", 4)
                .apply("apply_time LIKE CONCAT({0}, '%')", year)
                .select("application_id", "ip_type");
        List<IpApplicationSubmit> submitList = ipApplicationSubmitMapper.selectList(submitWrapper);

        if (submitList.isEmpty()) {
            return BigDecimal.ZERO;
        }

        // 2. 按IP类型分类申请ID
        List<Object> patentAppIds = new ArrayList<>();
        List<Object> trademarkAppIds = new ArrayList<>();
        List<Object> copyrightAppIds = new ArrayList<>();

        for (IpApplicationSubmit submit : submitList) {
            Integer ipType = submit.getIpType();
            if (ipType == null) {
                continue;
            }
            switch (ipType) {
                case 1: // 专利
                    patentAppIds.add(submit.getApplicationId());
                    break;
                case 2: // 商标
                    trademarkAppIds.add(submit.getApplicationId());
                    break;
                case 3: // 著作权
                    copyrightAppIds.add(submit.getApplicationId());
                    break;
                default:
                    break;
            }
        }

        // 3. 分别计算各类型费用总和
        BigDecimal patentFee = sumByAppIds(ipPatentMapper, IpPatent.class, "application_fee", patentAppIds);
        BigDecimal trademarkFee = sumByAppIds(ipTrademarkMapper, IpTrademark.class, "application_fee", trademarkAppIds);
        BigDecimal copyrightFee = sumByAppIds(ipCopyrightMapper, IpCopyright.class, "registration_fee", copyrightAppIds);

        return patentFee.add(trademarkFee).add(copyrightFee);
    }
    /**
     * 按年份和部门统计金额总和（通用方法）
     */
    private <T> BigDecimal sumByYearAndDept(BaseMapper<T> mapper, String timeField,
                                            String amountField, String deptField,
                                            Long deptId, String year) {
        QueryWrapper<T> wrapper = new QueryWrapper<>();
        wrapper.eq(deptField, deptId)
                .apply(timeField + " LIKE CONCAT({0}, '%')", year)
                .select("SUM(" + amountField + ") as total");

        List<Object> resultList = mapper.selectObjs(wrapper);
        if (resultList == null || resultList.isEmpty()) {
            return BigDecimal.ZERO;
        }

        Object sumObj = resultList.get(0);
        return sumObj == null ? BigDecimal.ZERO :
                (sumObj instanceof BigDecimal ? (BigDecimal) sumObj : BigDecimal.ZERO);
    }



    private List<AnnualReportDTO.IpRatioDataDTO> calculateIpRatioData(String year) {
        List<AnnualReportDTO.IpRatioDataDTO> ratioDataList = new ArrayList<>(3);

        // 定义知识产权类型配置：类型名称、类型编码、对应颜色
        List<Object[]> ipTypeConfigs = new ArrayList<>();
        ipTypeConfigs.add(new Object[]{"专利", 1, "#003366"});
        ipTypeConfigs.add(new Object[]{"商标", 2, "#0066CC"});
        ipTypeConfigs.add(new Object[]{"著作权", 3, "#66B2FF"});

        for (Object[] config : ipTypeConfigs) {
            String ipType = (String) config[0];
            Integer typeCode = (Integer) config[1];
            String color = (String) config[2];

            AnnualReportDTO.IpRatioDataDTO dataDTO = new AnnualReportDTO.IpRatioDataDTO();
            dataDTO.setIpType(ipType);
            dataDTO.setColor(color);

            // 1. 统计符合条件的数量（apply_time为该年，ip_type匹配，current_step=4）
            QueryWrapper<IpApplicationSubmit> countWrapper = new QueryWrapper<>();
            countWrapper.eq("ip_type", typeCode)
                    .eq("current_step", 4)
                    .apply("apply_time LIKE CONCAT({0}, '%')", year);
            int count = Math.toIntExact(ipApplicationSubmitMapper.selectCount(countWrapper));
            dataDTO.setCount(count);

            // 2. 计算费用总和（申请/登记费 + 续费金额）
            BigDecimal totalFee = BigDecimal.ZERO;
            if (count > 0) {
                // 2.1 获取符合条件的申请ID列表
                QueryWrapper<IpApplicationSubmit> idWrapper = new QueryWrapper<>();
                idWrapper.eq("ip_type", typeCode)
                        .eq("current_step", 4)
                        .apply("apply_time LIKE CONCAT({0}, '%')", year)
                        .select("application_id");
                List<Object> appIdList = ipApplicationSubmitMapper.selectObjs(idWrapper);

                // 2.2 计算申请/登记费
                BigDecimal applyFee = BigDecimal.ZERO;
                if (!appIdList.isEmpty()) {
                    switch (typeCode) {
                        case 1: // 专利
                            applyFee = sumByAppIds(ipPatentMapper, IpPatent.class, "application_fee", appIdList);
                            break;
                        case 2: // 商标
                            applyFee = sumByAppIds(ipTrademarkMapper, IpTrademark.class, "application_fee", appIdList);
                            break;
                        case 3: // 著作权
                            applyFee = sumByAppIds(ipCopyrightMapper, IpCopyright.class, "registration_fee", appIdList);
                            break;
                    }
                }

                // 2.3 计算续费金额（仅专利和商标）
                BigDecimal renewFee = BigDecimal.ZERO;
                if (typeCode == 1 || typeCode == 2) {
                    renewFee = calculateRenewFee(year, String.valueOf(typeCode));
                }

                totalFee = applyFee.add(renewFee);
            }
            dataDTO.setFee(totalFee);

            ratioDataList.add(dataDTO);
        }

        return ratioDataList;
    }


    /**
     * 获取待审核专利列表（current_step=2）
     * 从ip_application_submit表筛选数据并关联查询相关信息
     */
    private List<CoreStatsDTO.PendingPatentDTO> getPendingPatentsList() {
        List<CoreStatsDTO.PendingPatentDTO> pendingList = new ArrayList<>();

        // 1. 筛选ip_application_submit表中current_step=3的记录
        QueryWrapper<IpApplicationSubmit> submitWrapper = new QueryWrapper<>();
        submitWrapper.eq("current_step", 3);
        List<IpApplicationSubmit> submitList = ipApplicationSubmitMapper.selectList(submitWrapper);

        for (IpApplicationSubmit submit : submitList) {
            // 2. 封装PendingPatentDTO
            CoreStatsDTO.PendingPatentDTO pendingDTO = new CoreStatsDTO.PendingPatentDTO();

            // 产权ID（application_id）
            pendingDTO.setId(submit.getApplicationId().intValue());

            // 专利名称（直接取自ip_application_submit的ip_name）
            pendingDTO.setPatentName(submit.getIpName());

            // 3. 申请人姓名（关联sys_user表）
            Long applicantId = submit.getApplicantId();
            String applicantName = "未知员工";
            if (applicantId != null) {
                SysUser user = sysUserMapper.selectById(applicantId);
                if (user != null) {
                    applicantName = user.getRealName();
                }
            }
            pendingDTO.setApplicant(applicantName);

            // 4. 申请时间（格式化为yyyy-MM-dd）
            LocalDateTime applyTime = submit.getApplyTime();
            String applyTimeStr = applyTime != null
                    ? applyTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                    : "";
            pendingDTO.setApplyTime(applyTimeStr);

            // 状态固定为“待审核”
            pendingDTO.setStatus("待审核");

            pendingList.add(pendingDTO);
        }

        return pendingList;
    }

    /**
     * 计算产权状态数据（正常、未过期待缴费、过期）
     * @return 封装好的IpStatusRatioDTO对象
     */
    private CoreStatsDTO.IpStatusRatioDTO calculateIpStatusRatio() {
        CoreStatsDTO.IpStatusRatioDTO ratio = new CoreStatsDTO.IpStatusRatioDTO();

        // 1. 统计正常状态（状态1）
        long validPatent = countByState(ipPatentMapper, "agency_state", 1);
        long validTrademark = countByState(ipTrademarkMapper, "agency_state", 1);
        long validCopyright = countByState(ipCopyrightMapper, "copyright_state", 1);
        ratio.setValid((int) (validPatent + validTrademark + validCopyright));

        // 2. 统计未过期待缴费（状态2）
        long waiterPatent = countByState(ipPatentMapper, "agency_state", 2);
        long waiterTrademark = countByState(ipTrademarkMapper, "agency_state", 2);
        long waiterCopyright = countByState(ipCopyrightMapper, "copyright_state", 2);
        ratio.setWaiter((int) (waiterPatent + waiterTrademark + waiterCopyright));

        // 3. 统计过期状态（状态3）
        long expiredPatent = countByState(ipPatentMapper, "agency_state", 3);
        long expiredTrademark = countByState(ipTrademarkMapper, "agency_state", 3);
        long expiredCopyright = countByState(ipCopyrightMapper, "copyright_state", 3);
        ratio.setExpired((int) (expiredPatent + expiredTrademark + expiredCopyright));

        return ratio;
    }
    /**
     * 通用统计方法：根据字段和状态值统计数量
     * @param mapper 对应的Mapper
     * @param stateField 状态字段名（如agency_state、copyright_state）
     * @param stateValue 状态值
     * @return 统计数量
     */
    private <T> long countByState(BaseMapper<T> mapper, String stateField, int stateValue) {
        QueryWrapper<T> wrapper = new QueryWrapper<>();
        wrapper.eq(stateField, stateValue);
        return mapper.selectCount(wrapper);
    }

    /**
     * 计算总维护成本（续费总金额 + 各类型知识产权申请费/登记费总和）
     * @return 总维护成本 BigDecimal
     */
    private BigDecimal calculateTotalMaintainCost() {
        // 1. 计算续费记录表总金额
        BigDecimal renewTotal = sumField(ipRenewRecordMapper, IpRenewRecord.class, "renew_amount");

        // 2. 计算专利表申请费总和
        BigDecimal patentTotal = sumField(ipPatentMapper, IpPatent.class, "application_fee");

        // 3. 计算商标表申请费总和
        BigDecimal trademarkTotal = sumField(ipTrademarkMapper, IpTrademark.class, "application_fee");

        // 4. 计算著作权表登记费总和
        BigDecimal copyrightTotal = sumField(ipCopyrightMapper, IpCopyright.class, "registration_fee");

        // 5. 累加总维护成本
        return renewTotal.add(patentTotal).add(trademarkTotal).add(copyrightTotal);
    }
    /**
     * 通用求和方法：计算指定表中指定字段的总和
     * @param mapper 对应的Mapper
     * @param entityClass 实体类class
     * @param fieldName 要求和的字段名
     * @return 字段总和（默认返回BigDecimal.ZERO）
     */
    private <T> BigDecimal sumField(BaseMapper<T> mapper, Class<T> entityClass, String fieldName) {
        // 1. 构建求和查询条件
        QueryWrapper<T> wrapper = new QueryWrapper<>();
        wrapper.select("SUM(" + fieldName + ") as total");
        // 2. 执行查询并获取结果列表（关键：先判断列表是否为null/空）
        List<Object> resultList = mapper.selectObjs(wrapper);
        // 3. 无数据时直接返回 BigDecimal.ZERO（对应数字0）
        if (resultList == null || resultList.isEmpty()) {
            return BigDecimal.ZERO;
        }
        // 4. 取第一个结果（SUM函数只会返回一条结果）
        Object sumObj = resultList.get(0);
        // 5. 结果为null 或 非BigDecimal类型，都返回0
        if (sumObj == null) {
            return BigDecimal.ZERO;
        }
        // 6. 安全转换为BigDecimal，非BigDecimal类型也返回0
        return sumObj instanceof BigDecimal ? (BigDecimal) sumObj : BigDecimal.ZERO;
    }
}
