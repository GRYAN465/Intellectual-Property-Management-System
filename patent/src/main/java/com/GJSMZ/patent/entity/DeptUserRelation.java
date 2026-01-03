package com.GJSMZ.patent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 部门-用户关联实体
 * 对应表：dept_user_relation
 */
@Data
@TableName("dept_user_relation")
public class DeptUserRelation {
    @TableId(type = IdType.AUTO)
    private Long relationId;  // 关联主键ID
    private Long deptId;      // 部门ID
    private Long userId;      // 用户ID
    private LocalDateTime createTime; // 关联时间
}