package com.GJSMZ.patent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.GJSMZ.patent.entity.DeptUserRelation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 部门-用户关联数据访问接口
 */
@Mapper
public interface DeptUserRelationMapper extends BaseMapper<DeptUserRelation> {
    // 自定义查询：根据用户ID查部门ID列表
    @Select("SELECT dept_id FROM dept_user_relation WHERE user_id = #{userId}")
    List<Long> selectDeptIdsByUserId(@Param("userId") Long userId); // 非静态方法
}