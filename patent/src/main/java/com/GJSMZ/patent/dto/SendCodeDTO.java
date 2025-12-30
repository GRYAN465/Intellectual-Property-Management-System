package com.GJSMZ.patent.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class SendCodeDTO {
    @NotBlank(message = "目标（手机号/邮箱）不能为空")
    private String target;
    @NotNull(message = "类型不能为空")
    private Integer type; // 1-注册，2-找回密码
}