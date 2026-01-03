package com.GJSMZ.patent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.GJSMZ.patent.entity.IpApplicationSubmit;
import com.GJSMZ.patent.mapper.IpApplicationSubmitMapper;
import com.GJSMZ.patent.service.IpApplicationSubmitService;
import org.springframework.stereotype.Service;

/**
 * 知识产权申请业务实现类
 */
@Service
public class IpApplicationSubmitServiceImpl extends ServiceImpl<IpApplicationSubmitMapper, IpApplicationSubmit> implements IpApplicationSubmitService {

    @Override
    public Page<IpApplicationSubmit> getIpList(Long deptId, Integer ipType, Integer page, Integer size) {
        // 1. 构建分页对象
        Page<IpApplicationSubmit> pageObj = new Page<>(page, size);

        // 2. 构建查询条件
        LambdaQueryWrapper<IpApplicationSubmit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IpApplicationSubmit::getApplyDeptId, deptId);
        // 筛选类型（0=全部）
        if (ipType != null && ipType > 0) {
            wrapper.eq(IpApplicationSubmit::getIpType, ipType);
        }
        // 按申请时间倒序
        wrapper.orderByDesc(IpApplicationSubmit::getApplyTime);

        // 3. 分页查询
        return this.page(pageObj, wrapper);
    }
}