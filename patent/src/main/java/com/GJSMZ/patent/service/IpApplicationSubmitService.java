package com.GJSMZ.patent.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.dto.IpDetailVO;

/**
 * 知识产权申请业务接口
 */
public interface IpApplicationSubmitService extends IService<IpApplicationSubmit> {
    // 分页查询知识产权列表
    Page<IpApplicationSubmit> getIpList(Long deptId, Integer ipType, Integer page, Integer size);

    // 获取知识产权详情
    IpDetailVO getIpDetail(Long applicationId);
}