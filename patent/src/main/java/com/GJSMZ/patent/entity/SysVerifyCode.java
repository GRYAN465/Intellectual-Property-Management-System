package com.GJSMZ.patent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_verify_code") // 需提前在数据库创建该表
public class SysVerifyCode {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String target; // 目标：手机号或邮箱
    private String code; // 验证码
    private Integer type; // 类型：1-注册，2-找回密码
    private LocalDateTime expireTime; // 过期时间
    private LocalDateTime createTime;
}