package com.GJSMZ.patent.mapper;

import com.GJSMZ.patent.entity.IpApprovalProcess;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface IpApprovalProcessMapper extends BaseMapper<IpApprovalProcess> {
    /**
     * 根据申请单ID查询审批流程记录（MyBatis-Plus 方式）
     * @param applicationId 申请单ID
     * @return 该申请单的所有审批记录（按审批时间升序）
     */
    default List<IpApprovalProcess> selectByApplicationId(Long applicationId) {
        // 构建查询条件
        LambdaQueryWrapper<IpApprovalProcess> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(IpApprovalProcess::getApplicationId, applicationId)
                // 按审批时间升序排列（保证流程顺序）
                .orderByAsc(IpApprovalProcess::getApprovalTime);

        return this.selectList(queryWrapper);
    }

    /**
     * 查询指定申请单中最新一条角色为1的审批记录
     * 使用注解方式
     */
    @Select("""
        SELECT * 
        FROM `ip_approval_process` 
        WHERE `application_id` = #{applicationId} 
          AND `approver_role_code` = #{roleId} 
        ORDER BY `approval_time` DESC 
        LIMIT 1
    """)
    IpApprovalProcess findLatestApproverRoleOne(Long applicationId, Integer roleId);
    /**
     * 查询指定申请单中最新的审批记录
     * 使用注解方式
     */
    @Select("""
        SELECT * 
        FROM `ip_approval_process` 
        WHERE `application_id` = #{applicationId} 
        ORDER BY `approval_time` DESC 
        LIMIT 1
    """)
    IpApprovalProcess findLatestApprover(Long applicationId);

}
