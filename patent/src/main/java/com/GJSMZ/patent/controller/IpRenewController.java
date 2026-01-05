package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.dto.IpRenewDTO;
import com.GJSMZ.patent.dto.PageResultDTO;
import com.GJSMZ.patent.entity.IpRenewItem;
import com.GJSMZ.patent.entity.IpRenewRecord;
import com.GJSMZ.patent.service.impl.IpRenewServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ip/renew")
public class IpRenewController {

    @Autowired
    private IpRenewServiceImpl ipRenewService;

    /**
     * 1. 分页查询待续费知识产权（专利/商标）
     * 请求参数：pageNum、pageSize、ipName（模糊）、ipId（精确）
     */
    @GetMapping("/pending")
    public Map<String, Object> getPendingRenewIp(
            HttpServletRequest request,
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(required = false) String ipName,
            @RequestParam(required = false) String ipId
    ) {
        // 兼容旧接口签名（实现类内部会再转调到带 userId 的新逻辑）
        PageResultDTO<IpRenewItem> result = ipRenewService.getPendingRenewIp(pageNum, pageSize, ipName, ipId);
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("msg", "查询成功");
        res.put("data", result);
        return res;
    }

    /**
     * 2. 执行续费操作
     */
    @PostMapping("/doRenew")
    public Map<String, Object> doRenew(HttpServletRequest request, @Valid @RequestBody IpRenewDTO ipRenewDTO) {
        // 兼容旧接口签名（实现类内部会再转调到带 userId 的新逻辑）
        Boolean success = ipRenewService.doRenew(ipRenewDTO);
        Map<String, Object> res = new HashMap<>();
        if (success) {
            res.put("code", 200);
            res.put("msg", "续费成功");
        } else {
            res.put("code", 500);
            res.put("msg", "续费失败");
        }
        return res;
    }

    /**
     * 3. 分页查询续费记录
     * 请求参数：pageNum、pageSize、ipName、ipId、renewTime（YYYY-MM-DD）
     */
    @GetMapping("/record")
    public Map<String, Object> getRenewRecordPage(
            HttpServletRequest request,
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(required = false) String ipName,
            @RequestParam(required = false) String ipId,
            @RequestParam(required = false) String renewTime
    ) {
        // 兼容旧接口签名（实现类内部会再转调到带 userId 的新逻辑）
        PageResultDTO<IpRenewRecord> result = ipRenewService.getRenewRecordPage(pageNum, pageSize, ipName, ipId, renewTime);
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("msg", "查询成功");
        res.put("data", result);
        return res;
    }

    /**
     * 4. 导出续费记录Excel
     */
    @GetMapping("/export")
    public void exportRenewRecord(
            HttpServletRequest request,
            HttpServletResponse response,
            @RequestParam(required = false) String ipName,
            @RequestParam(required = false) String ipId,
            @RequestParam(required = false) String renewTime
    ) throws IOException {
        // 兼容旧接口签名（实现类内部会再转调到带 userId 的新逻辑）
        ipRenewService.exportRenewRecord(response, ipName, ipId, renewTime);
    }

    /**
     * 5. 根据知识产权ID查询详情（弹窗回显）
     */
    @GetMapping("/ipInfo/{ipId}")
    public Map<String, Object> getIpById(@PathVariable Long ipId) {
        IpRenewItem ipInfo = ipRenewService.getIpById(ipId);
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("msg", "查询成功");
        res.put("data", ipInfo);
        return res;
    }
}
