package com.GJSMZ.patent.service.impl;

import com.GJSMZ.patent.dto.RenewAmountImportResultDTO;
import com.GJSMZ.patent.mapper.IpPatentMapper;
import com.GJSMZ.patent.mapper.IpTrademarkMapper;
import com.GJSMZ.patent.service.RenewAmountImportService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class RenewAmountImportServiceImpl implements RenewAmountImportService {

    private final IpPatentMapper ipPatentMapper;
    private final IpTrademarkMapper ipTrademarkMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RenewAmountImportResultDTO importRenewAmounts(MultipartFile file) {
        RenewAmountImportResultDTO result = new RenewAmountImportResultDTO();

        if (file == null || file.isEmpty()) {
            result.getErrors().add("文件为空");
            result.setFailedRows(1);
            return result;
        }

        try (InputStream in = file.getInputStream(); Workbook workbook = WorkbookFactory.create(in)) {
            Sheet sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
            if (sheet == null) {
                result.getErrors().add("Excel 缺少 sheet");
                result.setFailedRows(1);
                return result;
            }

            int lastRowNum = sheet.getLastRowNum();
            // 约定：第0行是表头
            for (int r = 1; r <= lastRowNum; r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                // 导出表头调整后：0续费ID 1知识产权ID 2类型 3名称 4年限 5续费日期 6续费后到期 7备注 8金额
                Cell ipIdCell = row.getCell(1);
                Cell ipTypeCell = row.getCell(2);
                Cell amountCell = row.getCell(8);

                Long ipId = toLong(ipIdCell);
                Integer ipType = toIntegerIpType(ipTypeCell);
                BigDecimal amount = toBigDecimal(amountCell);

                // 允许空行：ipId 为空则跳过；amount 为空则记为错误（本功能的目的就是导入金额）
                if (ipId == null) {
                    continue;
                }

                result.setTotalRows(result.getTotalRows() + 1);

                if (amount == null) {
                    result.setFailedRows(result.getFailedRows() + 1);
                    result.getErrors().add("第" + (r + 1) + "行：金额为空");
                    continue;
                }

                // 回写：优先更新专利；若专利不存在则更新商标；都不存在则失败
                int updated;
                if (ipType == 1) {
                    updated = ipPatentMapper.updateAnnualFeeAmountByApplicationId(ipId, amount);
                } else if (ipType == 2) {
                    updated = ipTrademarkMapper.updateAnnualFeeAmountByApplicationId(ipId, amount);
                } else {
                    updated = 0;
                }

                if (updated > 0) {
                    result.setSuccessRows(result.getSuccessRows() + 1);
                } else {
                    result.setFailedRows(result.getFailedRows() + 1);
                    result.getErrors().add("第" + (r + 1) + "行：未找到对应专利/商标 application_id=" + ipId);
                }
            }
        } catch (Exception e) {
            result.getErrors().add("解析/导入失败：" + e.getMessage());
        }

        return result;
    }

    private static Long toLong(Cell cell) {
        if (cell == null) return null;
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                return (long) cell.getNumericCellValue();
            }
            if (cell.getCellType() == CellType.STRING) {
                String s = cell.getStringCellValue();
                if (s == null) return null;
                s = s.trim();
                if (s.isEmpty()) return null;
                return Long.parseLong(s);
            }
            if (cell.getCellType() == CellType.FORMULA) {
                // 尝试按数字取
                try {
                    return (long) cell.getNumericCellValue();
                } catch (Exception ignore) {
                    String s = cell.getStringCellValue();
                    if (s == null) return null;
                    s = s.trim();
                    if (s.isEmpty()) return null;
                    return Long.parseLong(s);
                }
            }
            return null;
        } catch (Exception ignore) {
            return null;
        }
    }

    private static BigDecimal toBigDecimal(Cell cell) {
        if (cell == null) return null;
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                return BigDecimal.valueOf(cell.getNumericCellValue());
            }
            if (cell.getCellType() == CellType.STRING) {
                String s = cell.getStringCellValue();
                if (s == null) return null;
                s = s.trim();
                if (s.isEmpty()) return null;
                return new BigDecimal(s);
            }
            if (cell.getCellType() == CellType.FORMULA) {
                try {
                    return BigDecimal.valueOf(cell.getNumericCellValue());
                } catch (Exception ignore) {
                    String s = cell.getStringCellValue();
                    if (s == null) return null;
                    s = s.trim();
                    if (s.isEmpty()) return null;
                    return new BigDecimal(s);
                }
            }
            return null;
        } catch (Exception ignore) {
            return null;
        }
    }

    // 追加一个解析类型的小方法：
    private static Integer toIntegerIpType(Cell cell) {
        if (cell == null) return null;
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                int v = (int) cell.getNumericCellValue();
                return (v == 1 || v == 2) ? v : null;
            }
            String s;
            if (cell.getCellType() == CellType.STRING) {
                s = cell.getStringCellValue();
            } else if (cell.getCellType() == CellType.FORMULA) {
                try {
                    int v = (int) cell.getNumericCellValue();
                    return (v == 1 || v == 2) ? v : null;
                } catch (Exception ignore) {
                    s = cell.getStringCellValue();
                }
            } else {
                return null;
            }

            if (s == null) return null;
            s = s.trim();
            if (s.isEmpty()) return null;
            if ("专利".equals(s)) return 1;
            if ("商标".equals(s)) return 2;
            try {
                int v = Integer.parseInt(s);
                return (v == 1 || v == 2) ? v : null;
            } catch (Exception ignore) {
                return null;
            }
        } catch (Exception ignore) {
            return null;
        }
    }
}
