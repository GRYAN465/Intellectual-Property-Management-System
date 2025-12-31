package com.GJSMZ.patent.dto;

import lombok.Data;

/**
 * 状态码返回类
 * @param <T> 泛型类型，用于封装任意类型的数据
 */
@Data
public class Resp<T> {
    /**
     * 状态码
     */
    private Integer code;

    /**
     * 提示信息
     */
    private String msg;

    /**
     *
     * 业务数据
     */
    private T data;

    /**
     * 成功状态响应工厂方法
     * @param data 返回的业务数据
     * @return 成功响应对象
     * @param <T> 泛型类型
     */
    public static <T> Resp<T> success(T data) {
        Resp<T> result = new Resp<>();
        result.setCode(200);
        result.setMsg("成功");
        result.setData(data);
        return result;
    }

    /**
     * 失败状态响应工厂方法
     * @param status HTTP状态对象（包含状态码和消息）
     * @return 失败响应对象
     * @param <T> 泛型类型
     */
    public static <T> Resp<T> error(HttpStatus status) {
        Resp<T> result = new Resp<>();
        result.setCode(status.getCode());
        result.setMsg(status.getMsg());
        return result;
    }

    // 新增自定义错误消息的方法
    public static <T> Resp<T> error(HttpStatus status, String customMsg) {
        Resp<T> result = new Resp<>();
        result.setCode(status.getCode());
        result.setMsg(customMsg);
        return result;
    }
}