package com.GJSMZ.patent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_user") // 对应数据库表名
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long userId; // 用户ID（自增）
    private String userName; // 用户名（登录账号）
    private String realName; // 真实姓名
    private String password; // 加密后的密码
    private String phone; // 手机号
    private String email; // 邮箱
    private Integer status; // 状态：1-正常，0-禁用
    private Integer roleCode; // 权限：1-管理员，0-普通用户,2-领导
    private LocalDateTime createTime; // 创建时间
    private LocalDateTime updateTime; // 更新时间
    private Integer gender;       // 性别（1-男/2-女/0-未知）
    private String position;      // 职位
}