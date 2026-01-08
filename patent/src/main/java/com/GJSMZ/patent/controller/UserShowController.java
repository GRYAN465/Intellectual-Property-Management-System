package com.GJSMZ.patent.controller;

import com.GJSMZ.patent.dto.*;
import com.GJSMZ.patent.service.UserShowService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 个人中心-仪表盘接口
 * @author 涛涛
 */
@RestController
@RequestMapping("/api/UserShow")
public class UserShowController {
    @Resource
    private UserShowService userShowService;
    /**
     * 1. 获取顶部核心统计数据
     */
    @GetMapping("/userStats")
    public Resp<UserStatsDTO> getPersonalStats(@RequestParam Integer userId) {
        return  userShowService.getPersonalStats(userId);
    }

    /**
     * 2. 获取个人申请产权列表及消息统计
     */
    @GetMapping("/userApplyList")
    public Resp<GeRenShDTO> getPersonalApplyList(@RequestParam Integer userId) {
        return  userShowService.getGeRenSh(userId);
    }

    /**
     * 3. 获取待续费产权列表及消息统计
     */
    @GetMapping("/userRenewList")
    public Resp<GeRenXuDTO> getPendingRenewList(@RequestParam Integer userId) {
        return  userShowService.getGeRenXu(userId);
    }

    @GetMapping("/pendingPatents")
    public Resp<List<CoreStatsDTO.PendingPatentDTO>> getPendingPatents(@RequestParam Integer userId){
        return userShowService.getPendingPatents(userId);
    }

    @PostMapping("/cancelApplication")
    public Resp<Boolean>handleCancelApplication(@RequestParam Integer applicationId){
        return userShowService.handleCancelApplication(applicationId);
    }
}

