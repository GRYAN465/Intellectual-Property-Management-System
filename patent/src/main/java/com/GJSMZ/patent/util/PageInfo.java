package com.GJSMZ.patent.util;

import lombok.Data;
import java.util.List;

/**
 * 分页结果封装
 * 适配MyBatis-Plus分页查询
 */
@Data
public class PageInfo<T> {
    private List<T> records; // 当前页数据列表
    private Long total;      // 总记录数
    private Integer size;    // 每页条数
    private Integer current; // 当前页码
}