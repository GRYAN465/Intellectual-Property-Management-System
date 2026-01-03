package com.GJSMZ.patent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 部门/团队实体
 * 对应表：sys_dept
 */
@Data
@TableName("sys_dept")
public class SysDept {
    @TableId(type = IdType.AUTO)
    private Long deptId;      // 部门主键ID
    private String deptName;  // 部门/团队名称
    private Long leaderId;    // 部门负责人ID
    private Integer status;   // 状态：0-禁用 1-正常
    private LocalDateTime createTime; // 创建时间
    private Integer deptNum;  // 部门人数
}