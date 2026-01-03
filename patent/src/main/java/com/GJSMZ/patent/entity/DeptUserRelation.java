package com.GJSMZ.patent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("dept_user_relation")
public class DeptUserRelation {
    /**
     * 关联ID（主键，自增）
     */
    @TableId(type = IdType.AUTO)
    private Long relationId;

    /**
     * 部门ID
     */
    private Long deptId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 创建时间（默认当前时间）
     */
    private LocalDateTime createTime;
}

