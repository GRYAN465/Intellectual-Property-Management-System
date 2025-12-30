package com.GJSMZ.patent.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class LoginDTO {
    @NotBlank(message = "账号不能为空")
    private String account; // 手机号或邮箱
    @NotBlank(message = "密码不能为空")
    private String password;
    private Boolean remember; // 是否记住密码
}