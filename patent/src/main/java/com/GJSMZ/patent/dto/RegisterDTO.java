package com.GJSMZ.patent.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Data
@JsonIgnoreProperties(ignoreUnknown = false)
public class RegisterDTO {
    @NotBlank(message = "手机号/邮箱不能为空")
    private String account;
    @NotBlank(message = "验证码不能为空")
    private String code;
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 16, message = "密码长度为6-16位")
    private String password;
    @NotBlank(message = "确认密码不能为空")
    private String confirmPwd;
}