package com.GJSMZ.patent.dto;

import lombok.Data;

/**
 * 修改密码请求参数
 */
@Data
public class ChangePwdDTO {
    private String oldPwd;    // 原密码
    private String newPwd;    // 新密码
    private String confirmPwd;// 确认新密码
}