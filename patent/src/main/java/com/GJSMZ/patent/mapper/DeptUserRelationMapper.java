package com.GJSMZ.patent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.GJSMZ.patent.entity.DeptUserRelation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 部门-用户关联数据访问接口
 */
@Mapper
public interface DeptUserRelationMapper extends BaseMapper<DeptUserRelation> {
}