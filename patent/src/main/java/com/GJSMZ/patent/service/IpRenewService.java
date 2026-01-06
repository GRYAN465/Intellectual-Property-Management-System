package com.GJSMZ.patent.service;

import com.GJSMZ.patent.dto.IpRenewDTO;
import com.GJSMZ.patent.dto.PageResultDTO;
import com.GJSMZ.patent.entity.IpRenewItem;
import com.GJSMZ.patent.entity.IpRenewRecord;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public interface IpRenewService {
    // 1. 续费页面相关：分页查询待续费知识产权（按 userId 权限过滤）
    PageResultDTO<IpRenewItem> getPendingRenewIp(Long userId, Integer pageNum, Integer pageSize, String ipName, String ipId);

    // 2. 续费操作：新增记录+更新到期日（renewUserId/renewDeptId 由后端根据 userId 注入）
    Boolean doRenew(Long userId, IpRenewDTO ipRenewDTO);

    // 3. 续费记录页面相关：分页查询续费记录（按 userId 权限过滤）
    PageResultDTO<IpRenewRecord> getRenewRecordPage(Long userId, Integer pageNum, Integer pageSize, String ipName, String ipId, String renewTime);

    // 4. 续费记录导出Excel（按 userId 权限过滤）
    void exportRenewRecord(Long userId, HttpServletResponse response, String ipName, String ipId, String renewTime) throws IOException;

    // 5. 根据知识产权ID查询详情（弹窗回显）
    IpRenewItem getIpById(Long ipId);
}