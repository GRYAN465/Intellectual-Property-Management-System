package com.GJSMZ.patent.service.impl;

import com.GJSMZ.patent.dto.GeRenShDTO;
import com.GJSMZ.patent.dto.GeRenXuDTO;
import com.GJSMZ.patent.dto.UserStatsDTO;
import com.GJSMZ.patent.dto.Resp;
import com.GJSMZ.patent.service.UserShowService;
import org.springframework.stereotype.Service;

/**
 * @author wzt
 */
@Service
public class UserShowServiceImpl implements UserShowService {
    @Override
    public Resp<UserStatsDTO> getPersonalStats(Integer userId) {
        UserStatsDTO dto=new UserStatsDTO();
        dto.setPersonalApplyCount(8888);
        dto.setPersonalRenewAmount(888);
        dto.setTeamApplyCount(666);
        return Resp.success(dto);
    }

    @Override
    public Resp<GeRenShDTO> getGeRenSh(Integer userId) {
        return null;
    }

    @Override
    public Resp<GeRenXuDTO> getGeRenXu(Integer userId) {
        return null;
    }
}
