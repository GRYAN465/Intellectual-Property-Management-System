package com.GJSMZ.patent.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

/**
 * 状态码定义
 */
@Getter
public enum HttpStatus {
    SUCCESS(200, "OK"),
    ERROR(500,"未知异常，请联系管理员"),
    BAD_REQUEST(400,"账号或密码错误"),
    FORBIDDEN(403,"禁止访问，请联系管理员"),
    ACCOUNT_EXPIRED(403,"账号或密码过期"),
    ACCOUNT_LOCKED(403,"账号已锁定"),
    ACCOUNT_DISABLED(403,"账号已停用"),
    USER_ROLE_ERROR(114,"用户权限不足"),
    SAVE_ERROR(514,"记录已存在"),
    QUERY_ERROR(333,"参数错误"),
    UPDATE_ERROR(114514,"记录不存在"),
    NOT_FOUND(404,"未找到文件");


    private final Integer code;
    private final String msg;
    HttpStatus(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
