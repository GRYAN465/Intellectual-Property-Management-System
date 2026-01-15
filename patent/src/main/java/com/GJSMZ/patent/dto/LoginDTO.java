package com.GJSMZ.patent.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
@JsonIgnoreProperties(ignoreUnknown = false) // 禁止成批分配问题（Mass Assignment）：拒绝未知字段
public class LoginDTO {
    @NotBlank(message = "账号不能为空")
    // 关键：仅允许手机号（11位数字）或邮箱格式，拒绝含特殊字符（如 $、'、"）的输入
    @Pattern(
            regexp = "^(1[3-9]\\d{9}|[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+)$",
            message = "账号必须是手机号（11位数字）或邮箱格式"
    )
    private String account;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度需在6-20位之间")
    private String password;

    private Boolean remember;
}