package com.GJSMZ.patent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class SysDept {
    /**
     * 部门唯一ID
     */
    @TableId(type = IdType.AUTO) // 主键自增，根据实际主键策略调整
    private Long deptId;

    /**
     * 部门/团队名称
     */
    @TableField("dept_name")
    private String deptName;

    /**
     * 部门负责人ID
     */
    @TableField("leader_id")
    private Long leaderId;

    /**
     * 部门状态（tinyint 对应 Java 的 Integer）
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 部门人数
     */
    @TableField("dept_num")
    private Integer deptNum;
}
