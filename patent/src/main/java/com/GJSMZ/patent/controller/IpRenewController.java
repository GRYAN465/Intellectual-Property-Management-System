package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.dto.IpRenewDTO;
import com.GJSMZ.patent.dto.PageResultDTO;
import com.GJSMZ.patent.dto.RenewAmountImportResultDTO;
import com.GJSMZ.patent.entity.IpRenewItem;
import com.GJSMZ.patent.entity.IpRenewRecord;
import com.GJSMZ.patent.service.RenewAmountImportService;
import com.GJSMZ.patent.service.SysUserService;
import com.GJSMZ.patent.service.impl.IpRenewServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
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

    @Autowired
    private RenewAmountImportService renewAmountImportService;

    @Autowired
    private SysUserService sysUserService;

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
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            Map<String, Object> res = new HashMap<>();
            res.put("code", 401);
            res.put("msg", "请先登录");
            return res;
        }
        PageResultDTO<IpRenewItem> result = ipRenewService.getPendingRenewIp(userId, pageNum, pageSize, ipName, ipId);
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("msg", "查询成功");
        res.put("data", result);
        // debug：确认后端实际解析到的 userId
        res.put("debugUserId", userId);
        return res;
    }

    /**
     * 2. 执行续费操作
     */
    @PostMapping("/doRenew")
    public Map<String, Object> doRenew(HttpServletRequest request, @Valid @RequestBody IpRenewDTO ipRenewDTO) {
        Long userId = (Long) request.getAttribute("userId");
        Boolean success = ipRenewService.doRenew(userId, ipRenewDTO);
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
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            Map<String, Object> res = new HashMap<>();
            res.put("code", 401);
            res.put("msg", "请先登录");
            return res;
        }
        PageResultDTO<IpRenewRecord> result = ipRenewService.getRenewRecordPage(userId, pageNum, pageSize, ipName, ipId, renewTime);
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("msg", "查询成功");
        res.put("data", result);
        // debug：确认后端实际解析到的 userId
        res.put("debugUserId", userId);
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
        Long userId = (Long) request.getAttribute("userId");
        ipRenewService.exportRenewRecord(userId, response, ipName, ipId, renewTime);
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

    /**
     * 6. 管理员上传 Excel（格式同导出），导入“金额”列并回写到专利/商标表 annual_fee_amount。
     */
    @PostMapping("/import-amount")
    public Map<String, Object> importRenewAmountExcel(HttpServletRequest request, @RequestParam("file") MultipartFile file) {
        Long userId = (Long) request.getAttribute("userId");
        var user = sysUserService.getById(userId);
        boolean isAdmin = user != null && user.getRoleCode() != null && user.getRoleCode() == 1;
        if (!isAdmin) {
            Map<String, Object> res = new HashMap<>();
            res.put("code", 403);
            res.put("msg", "仅管理员可上传导入");
            return res;
        }

        RenewAmountImportResultDTO result = renewAmountImportService.importRenewAmounts(file);
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("msg", "导入完成");
        res.put("data", result);
        return res;
    }
}
