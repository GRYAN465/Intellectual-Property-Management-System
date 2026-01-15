package com.GJSMZ.patent.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * 修改个人信息请求参数
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = false)
public class UserInfoDTO {
    private String realName;  // 真实姓名（前端只读，后端可留作兼容）
    private String phone;     // 手机号码
    private String email;     // 办公邮箱
    private String position;  // 职位
    private Integer gender;   // 性别：1-男 2-女 0-未知
}