package com.GJSMZ.patent.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author wzt
 */
@Data
@AllArgsConstructor
public class YearOptionDTO {
    // 年份值（如"2024"）
    private String value;
    // 显示文本（如"2024年"）
    private String label;
}