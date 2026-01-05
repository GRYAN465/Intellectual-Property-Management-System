package com.GJSMZ.patent.service.impl;

import com.GJSMZ.patent.dto.IpRenewDTO;
import com.GJSMZ.patent.dto.PageResultDTO;
import com.GJSMZ.patent.entity.IpRenewItem;
import com.GJSMZ.patent.entity.IpRenewRecord;
import com.GJSMZ.patent.mapper.IpInfoMapper;
import com.GJSMZ.patent.mapper.IpRenewRecordMapper;
import com.GJSMZ.patent.service.IpRenewService;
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

    // 1. 分页查询待续费知识产权
    @Override
    public PageResultDTO<IpRenewItem> getPendingRenewIp(Integer pageNum, Integer pageSize, String ipName, String ipIdStr) {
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
                // 非法 ID：按不传处理（也可改成抛异常）
            }
        }

        // 查询当前页数据
        List<IpRenewItem> ipList = ipInfoMapper.selectPendingRenewIp(start, pageSize, ipName, ipId);
        // 查询总数
        Long total = ipInfoMapper.selectPendingRenewIpCount(ipName, ipId);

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
    public Boolean doRenew(IpRenewDTO ipRenewDTO) {
        if (ipRenewDTO == null) {
            throw new IllegalArgumentException("续费参数不能为空");
        }
        if (ipRenewDTO.getIpId() == null) {
            throw new IllegalArgumentException("知识产权ID不能为空");
        }

        // 1) 查询 IP 信息（新库口径）
        IpRenewItem ipInfo = ipInfoMapper.selectIpById(ipRenewDTO.getIpId());
        if (ipInfo == null) {
            throw new RuntimeException("知识产权不存在：" + ipRenewDTO.getIpId());
        }

        // 2) 新增续费记录
        IpRenewRecord renewRecord = new IpRenewRecord();
        renewRecord.setIpId(ipRenewDTO.getIpId());
        renewRecord.setIpName(ipInfo.getIpName());
        renewRecord.setRenewAmount(ipRenewDTO.getRenewAmount());
        renewRecord.setRenewUserId(ipRenewDTO.getRenewUserId());
        renewRecord.setRenewDeptId(ipRenewDTO.getRenewDeptId());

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
    public PageResultDTO<IpRenewRecord> getRenewRecordPage(Integer pageNum, Integer pageSize, String ipName, String ipIdStr, String renewTime) {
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

        List<IpRenewRecord> recordList = ipRenewRecordMapper.selectRenewRecordPage(start, pageSize, ipName, ipId, renewTime);
        Long total = ipRenewRecordMapper.selectRenewRecordCount(ipName, ipId, renewTime);

        PageResultDTO<IpRenewRecord> result = new PageResultDTO<>();
        result.setTotal(total);
        result.setRecords(recordList);
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }

    // 4. 导出续费记录为Excel（使用POI，需在pom.xml添加依赖）
    @Override
    public void exportRenewRecord(HttpServletResponse response, String ipName, String ipIdStr, String renewTime) throws IOException {
        Long ipId = null;
        if (ipIdStr != null && !ipIdStr.isBlank()) {
            try {
                ipId = Long.parseLong(ipIdStr.trim());
            } catch (NumberFormatException ignore) {
            }
        }

        List<IpRenewRecord> recordList = ipRenewRecordMapper.selectRenewRecordExport(ipName, ipId, renewTime);

        // try-with-resources：避免 workbook / outputStream 泄漏
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("知识产权续费记录");

            DataFormat dataFormat = workbook.createDataFormat();
            CellStyle textStyle = workbook.createCellStyle();
            textStyle.setDataFormat(dataFormat.getFormat("@"));

            String[] headers = {"续费ID", "知识产权ID", "知识产权名称", "续费年限（年）", "续费日期", "续费后到期时间", "续费备注", "金额"};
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
                dataRow.createCell(2).setCellValue(record.getIpName() == null ? "" : record.getIpName());
                dataRow.createCell(3).setCellValue(calcRenewYears(record));

                Cell c4 = dataRow.createCell(4);
                c4.setCellValue(formatLocalDate(record.getRenewTime()));
                c4.setCellStyle(textStyle);

                Cell c5 = dataRow.createCell(5);
                c5.setCellValue(formatLocalDate(record.getValidUntil()));
                c5.setCellStyle(textStyle);

                // 实体字段叫 renewStatus，但注释写的是“续费备注”，这里按备注导出
                dataRow.createCell(6).setCellValue(record.getRenewStatus() == null ? "" : record.getRenewStatus());

                BigDecimal amount = record.getRenewAmount();
                dataRow.createCell(7).setCellValue(amount == null ? "" : amount.toPlainString());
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
     * 计算续费年限（年）：LocalDate 差值换算成年（四舍五入为整数）。
     */
    private static String calcRenewYears(IpRenewRecord record) {
        if (record == null || record.getRenewTime() == null || record.getValidUntil() == null) {
            return "";
        }
        long days = java.time.temporal.ChronoUnit.DAYS.between(record.getRenewTime(), record.getValidUntil());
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
}
