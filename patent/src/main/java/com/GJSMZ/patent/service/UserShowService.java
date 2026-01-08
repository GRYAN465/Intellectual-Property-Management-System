package com.GJSMZ.patent.service;

import com.GJSMZ.patent.dto.*;

import java.util.List;


/**
 * @author wzt
 */
public interface UserShowService {
    // 获取核心统计数据
    Resp<UserStatsDTO> getPersonalStats(Integer userId);

    // 获取申请信息
    Resp<GeRenShDTO> getGeRenSh(Integer userId);

    // 获取续费信息
    Resp<GeRenXuDTO> getGeRenXu(Integer userId);

    Resp<List<CoreStatsDTO.PendingPatentDTO>>getPendingPatents(Integer userId);

    Resp<Boolean>handleCancelApplication(Integer applicationId);
}
