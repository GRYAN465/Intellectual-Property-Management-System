package com.GJSMZ.patent.dto;

import java.util.List;

public class PageResultDTO<T> {
    private Long total;        // 总记录数
    private List<T> records;   // 当前页数据列表
    private Integer pageNum;   // 当前页码
    private Integer pageSize;  // 每页条数

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    /**
     * 兼容：有些 count 查询/驱动可能返回 Integer/BigDecimal 等 Number。
     * 让服务层可以直接 result.setTotal(total) 而不被具体 Number 类型卡住。
     */
    public void setTotal(Number total) {
        this.total = (total == null) ? 0L : total.longValue();
    }

    public List<T> getRecords() {
        return records;
    }

    public void setRecords(List<T> records) {
        this.records = records;
    }

    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
}