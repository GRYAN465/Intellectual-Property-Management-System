package com.GJSMZ.patent.service;

import com.GJSMZ.patent.dto.IpRenewDTO;
import com.GJSMZ.patent.dto.PageResultDTO;
import com.GJSMZ.patent.entity.IpRenewItem;
import com.GJSMZ.patent.entity.IpRenewRecord;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public interface IpRenewService {
    // 1. 续费页面相关：分页查询待续费知识产权
    PageResultDTO<IpRenewItem> getPendingRenewIp(Integer pageNum, Integer pageSize, String ipName, String ipId);

    // 2. 续费操作：新增记录+更新到期日
    Boolean doRenew(IpRenewDTO ipRenewDTO);

    // 3. 续费记录页面相关：分页查询续费记录
    PageResultDTO<IpRenewRecord> getRenewRecordPage(Integer pageNum, Integer pageSize, String ipName, String ipId, String renewTime);

    // 4. 续费记录导出Excel
    void exportRenewRecord(HttpServletResponse response, String ipName, String ipId, String renewTime) throws IOException;

    // 5. 根据IP编号查询详情（弹窗回显）
    IpRenewItem getIpById(Long ipId);
}