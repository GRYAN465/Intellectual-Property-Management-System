package com.GJSMZ.patent.service.impl;

import com.GJSMZ.patent.dto.IpRenewDTO;
import com.GJSMZ.patent.dto.PageResultDTO;
import com.GJSMZ.patent.entity.IpRenewItem;
import com.GJSMZ.patent.entity.IpRenewRecord;
import com.GJSMZ.patent.entity.SysDept;
import com.GJSMZ.patent.mapper.IpInfoMapper;
import com.GJSMZ.patent.mapper.IpRenewRecordMapper;
import com.GJSMZ.patent.mapper.SysDeptMapper;
import com.GJSMZ.patent.service.IpRenewService;
import com.GJSMZ.patent.service.SysUserService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.math.BigDecimal;

@Service
public class IpRenewServiceImpl implements IpRenewService {

    @Autowired
    private IpInfoMapper ipInfoMapper;

    @Autowired
    private IpRenewRecordMapper ipRenewRecordMapper;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysDeptMapper sysDeptMapper;

    private boolean isAdmin(Long userId) {
        if (userId == null) return false;
        var u = sysUserService.getById(userId);
        return u != null && u.getRoleCode() != null && u.getRoleCode() == 1;
    }

    /**
     * 是否为部门负责人：sys_dept.leader_id == userId
     */
    private Long getLeaderDeptId(Long userId) {
        if (userId == null) return null;
        // 这里按“一个人最多负责一个部门”的简单规则；如负责多个部门可扩展为 list
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysDept> qw = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        qw.eq(SysDept::getLeaderId, userId)
          .last("LIMIT 1");
        SysDept dept = sysDeptMapper.selectOne(qw);
        return dept == null ? null : dept.getDeptId();
    }

    // 1. 分页查询待续费知识产权
    @Override
    public PageResultDTO<IpRenewItem> getPendingRenewIp(Long userId, Integer pageNum, Integer pageSize, String ipName, String ipIdStr) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        // 计算分页起始位置（pageNum从1开始）
        int start = (pageNum - 1) * pageSize;

        Long ipId = null;
        if (ipIdStr != null && !ipIdStr.isBlank()) {
            try {
                ipId = Long.parseLong(ipIdStr.trim());
            } catch (NumberFormatException ignore) {
            }
        }

        boolean admin = isAdmin(userId);
        Long leaderDeptId = getLeaderDeptId(userId);
        boolean leader = leaderDeptId != null;
        Long deptId = leader ? leaderDeptId : sysUserService.getPrimaryDeptId(userId);

        // 查询当前页数据
        List<IpRenewItem> ipList = ipInfoMapper.selectPendingRenewIp(start, pageSize, ipName, ipId, userId, deptId, admin, leader);
        // 查询总数
        Long total = ipInfoMapper.selectPendingRenewIpCount(ipName, ipId, userId, deptId, admin, leader);

        // 封装分页结果
        PageResultDTO<IpRenewItem> result = new PageResultDTO<>();
        result.setTotal(total);
        result.setRecords(ipList);
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }

    // 2. 续费操作（事务保证：新增记录+更新状态原子性）
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean doRenew(Long userId, IpRenewDTO ipRenewDTO) {
        if (ipRenewDTO == null) {
            throw new IllegalArgumentException("续费参数不能为空");
        }
        if (ipRenewDTO.getIpId() == null) {
            throw new IllegalArgumentException("知识产权ID不能为空");
        }
        if (userId == null) {
            throw new IllegalArgumentException("未登录");
        }

        // 1) 查询 IP 信息
        IpRenewItem ipInfo = ipInfoMapper.selectIpById(ipRenewDTO.getIpId());
        if (ipInfo == null) {
            throw new RuntimeException("知识产权不存在：" + ipRenewDTO.getIpId());
        }

        // 2) 权限校验：管理员放行；部门负责人校验部门；普通用户校验申请人
        boolean admin = isAdmin(userId);
        Long leaderDeptId = getLeaderDeptId(userId);
        boolean leader = leaderDeptId != null;
        if (!admin) {
            if (leader) {
                if (ipInfo.getApplyDeptId() == null || !ipInfo.getApplyDeptId().equals(leaderDeptId)) {
                    throw new RuntimeException("无权限对非本部门知识产权续费");
                }
            } else {
                if (ipInfo.getApplicantId() == null || !ipInfo.getApplicantId().equals(userId)) {
                    throw new RuntimeException("无权限对非本人申请的知识产权续费");
                }
            }
        }

        Long deptId = leader ? leaderDeptId : sysUserService.getPrimaryDeptId(userId);
        // 兜底：若用户未加入任何部门，则允许前端/DTO 传入 renewDeptId（例如管理员代操作或特殊场景）
        if (deptId == null) {
            deptId = ipRenewDTO.getRenewDeptId();
        }
        if (deptId == null) {
            throw new RuntimeException("续费失败：当前用户未绑定部门，请先在 dept_user_relation 中为用户加入部门");
        }

        // 3) 新增续费记录（renewUserId/renewDeptId 强制取登录人/其部门）
        IpRenewRecord renewRecord = new IpRenewRecord();
        renewRecord.setIpId(ipRenewDTO.getIpId());
        renewRecord.setIpName(ipInfo.getIpName());
        renewRecord.setRenewAmount(ipRenewDTO.getRenewAmount());
        renewRecord.setRenewUserId(userId);
        renewRecord.setRenewDeptId(deptId);
        renewRecord.setIpType(ipInfo.getIpType()); // 新增类型字段

        // IpRenewRecord 实体里日期字段是 LocalDate，这里统一按上海时区取“当天日期”
        ZoneId zoneId = ZoneId.of("Asia/Shanghai");
        renewRecord.setRenewTime(LocalDate.now(zoneId));
        renewRecord.setRenewUntil(toLocalDate(ipRenewDTO.getRenewUntil(), zoneId));
        renewRecord.setValidUntil(toLocalDate(ipRenewDTO.getValidUntil(), zoneId));
        renewRecord.setRenewProofUrl(ipRenewDTO.getRenewProofUrl());
        renewRecord.setRenewStatus(ipRenewDTO.getRenewStatus());
        ipRenewRecordMapper.insertRenewRecord(renewRecord);

        // 3) 更新对应业务表的到期日
        int updateCount = ipInfoMapper.updateExpireDateAfterRenew(
                ipRenewDTO.getIpId(),
                ipInfo.getSourceType(),
                ipRenewDTO.getValidUntil()
        );
        return updateCount > 0;
    }

    // 3. 分页查询续费记录
    @Override
    public PageResultDTO<IpRenewRecord> getRenewRecordPage(Long userId, Integer pageNum, Integer pageSize, String ipName, String ipIdStr, String renewTime) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        int start = (pageNum - 1) * pageSize;

        Long ipId = null;
        if (ipIdStr != null && !ipIdStr.isBlank()) {
            try {
                ipId = Long.parseLong(ipIdStr.trim());
            } catch (NumberFormatException ignore) {
            }
        }

        boolean admin = isAdmin(userId);
        Long leaderDeptId = getLeaderDeptId(userId);
        boolean leader = leaderDeptId != null;
        Long deptId = leader ? leaderDeptId : sysUserService.getPrimaryDeptId(userId);

        List<IpRenewRecord> recordList = ipRenewRecordMapper.selectRenewRecordPage(start, pageSize, ipName, ipId, renewTime, userId, deptId, admin, leader);
        Long total = ipRenewRecordMapper.selectRenewRecordCount(ipName, ipId, renewTime, userId, deptId, admin, leader);

        PageResultDTO<IpRenewRecord> result = new PageResultDTO<>();
        result.setTotal(total);
        result.setRecords(recordList);
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }

    // 4. 导出续费记录为Excel（使用POI，需在pom.xml添加依赖）
    @Override
    public void exportRenewRecord(Long userId, HttpServletResponse response, String ipName, String ipIdStr, String renewTime) throws IOException {
        Long ipId = null;
        if (ipIdStr != null && !ipIdStr.isBlank()) {
            try {
                ipId = Long.parseLong(ipIdStr.trim());
            } catch (NumberFormatException ignore) {
            }
        }

        boolean admin = isAdmin(userId);
        Long leaderDeptId = getLeaderDeptId(userId);
        boolean leader = leaderDeptId != null;
        Long deptId = leader ? leaderDeptId : sysUserService.getPrimaryDeptId(userId);

        List<IpRenewRecord> recordList = ipRenewRecordMapper.selectRenewRecordExport(ipName, ipId, renewTime, userId, deptId, admin, leader);

        // try-with-resources：避免 workbook / outputStream 泄漏
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("知识产权续费记录");

            DataFormat dataFormat = workbook.createDataFormat();
            CellStyle textStyle = workbook.createCellStyle();
            textStyle.setDataFormat(dataFormat.getFormat("@"));

            String[] headers = {"续费ID", "知识产权ID", "类型", "知识产权名称", "续费年限（年）", "续费日期", "续费后到期时间", "续费备注", "金额"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            ZoneId zoneId = ZoneId.of("Asia/Shanghai");

            for (int i = 0; i < recordList.size(); i++) {
                IpRenewRecord record = recordList.get(i);
                Row dataRow = sheet.createRow(i + 1);

                dataRow.createCell(0).setCellValue(record.getRenewId() == null ? 0 : record.getRenewId());
                dataRow.createCell(1).setCellValue(record.getIpId() == null ? "" : String.valueOf(record.getIpId()));

                // 类型
                String typeLabel = "";
                if (record.getIpType() != null) {
                    typeLabel = record.getIpType() == 1 ? "专利" : (record.getIpType() == 2 ? "商标" : "");
                }
                dataRow.createCell(2).setCellValue(typeLabel);

                // 名称
                dataRow.createCell(3).setCellValue(record.getIpName() == null ? "" : record.getIpName());

                // 年限
                dataRow.createCell(4).setCellValue(calcRenewYears(record));

                Cell c5 = dataRow.createCell(5);
                c5.setCellValue(formatLocalDate(record.getRenewTime()));
                c5.setCellStyle(textStyle);

                Cell c6 = dataRow.createCell(6);
                c6.setCellValue(formatLocalDate(record.getValidUntil()));
                c6.setCellStyle(textStyle);

                // 备注
                dataRow.createCell(7).setCellValue(record.getRenewStatus() == null ? "" : record.getRenewStatus());

                // 金额
                BigDecimal amount = record.getRenewAmount();
                dataRow.createCell(8).setCellValue(amount == null ? "" : amount.toPlainString());
            }

            for (int col = 0; col < headers.length; col++) {
                sheet.autoSizeColumn(col);
            }
            int minDateColWidth = 16 * 256;
            for (int col : new int[]{4, 5}) {
                if (sheet.getColumnWidth(col) < minDateColWidth) {
                    sheet.setColumnWidth(col, minDateColWidth);
                }
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            String ts = java.time.LocalDateTime.now(zoneId)
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = "知识产权续费记录_" + ts + ".xlsx";

            String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"" + encoded + "\"; filename*=UTF-8''" + encoded);

            try (OutputStream outputStream = response.getOutputStream()) {
                workbook.write(outputStream);
                outputStream.flush();
            }
        }
    }


    /**
     * DTO(Date) -> LocalDate（按指定时区取日期部分）
     */
    private static LocalDate toLocalDate(java.util.Date date, ZoneId zoneId) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(zoneId).toLocalDate();
    }

    private static String formatLocalDate(LocalDate date) {
        if (date == null) {
            return "";
        }
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    /**
     * 计算续费年限（年）：按“用户选择的续费年限”口径。
     * 优先使用 原到期日(renewUntil) -> 新到期日(validUntil)。
     * 兼容旧数据：若 renewUntil 为空，则回退为 renewTime -> validUntil。
     */
    private static String calcRenewYears(IpRenewRecord record) {
        if (record == null || record.getValidUntil() == null) {
            return "";
        }
        LocalDate base = record.getRenewUntil() != null ? record.getRenewUntil() : record.getRenewTime();
        if (base == null) {
            return "";
        }

        LocalDate validUntil = record.getValidUntil();
        // 优先“整年差”：同月同日则直接取年份差（更符合业务“续费N年”）
        int yearDiff = validUntil.getYear() - base.getYear();
        if (yearDiff >= 0 && validUntil.getMonthValue() == base.getMonthValue() && validUntil.getDayOfMonth() == base.getDayOfMonth()) {
            return String.valueOf(yearDiff);
        }

        long days = java.time.temporal.ChronoUnit.DAYS.between(base, validUntil);
        double years = days / 365.25d;
        long rounded = Math.round(years);
        return String.valueOf(Math.max(rounded, 0));
    }

    // 5. 根据IP编号查询详情（弹窗回显）
    @Override
    public IpRenewItem getIpById(Long ipId) {
        if (ipId == null) {
            return null;
        }
        return ipInfoMapper.selectIpById(ipId);
    }

    /**
     * 兼容旧接口签名：历史版本未传 userId。
     * 现在从 JWT 登录态走 controller 注入 userId，因此这里仅兜底保留，避免旧调用点编译失败。
     */
    public PageResultDTO<IpRenewItem> getPendingRenewIp(Integer pageNum, Integer pageSize, String ipName, String ipIdStr) {
        return getPendingRenewIp(null, pageNum, pageSize, ipName, ipIdStr);
    }

    /**
     * 兼容旧接口签名：历史版本未传 userId。
     */
    public Boolean doRenew(IpRenewDTO ipRenewDTO) {
        return doRenew(null, ipRenewDTO);
    }

    /**
     * 兼容旧接口签名：历史版本未传 userId。
     */
    public PageResultDTO<IpRenewRecord> getRenewRecordPage(Integer pageNum, Integer pageSize, String ipName, String ipIdStr, String renewTime) {
        return getRenewRecordPage(null, pageNum, pageSize, ipName, ipIdStr, renewTime);
    }

    /**
     * 兼容旧接口签名：历史版本未传 userId。
     */
    public void exportRenewRecord(HttpServletResponse response, String ipName, String ipIdStr, String renewTime) throws IOException {
        exportRenewRecord(null, response, ipName, ipIdStr, renewTime);
    }
}
