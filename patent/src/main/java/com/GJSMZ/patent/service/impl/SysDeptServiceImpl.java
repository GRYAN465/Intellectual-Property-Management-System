package com.GJSMZ.patent.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.GJSMZ.patent.entity.SysDept;
import com.GJSMZ.patent.mapper.SysDeptMapper;
import com.GJSMZ.patent.service.SysDeptService;
import org.springframework.stereotype.Service;

/**
 * 部门业务实现类
 */
@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {
}