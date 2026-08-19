package com.trae.crm.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 前后端统一响应对象。
 *
 * @param <T> 响应数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    /** 业务状态码。 */
    private String code;

    /** 用户可读提示信息。 */
    private String msg;

    /** 业务响应数据。 */
    private T data;

    /**
     * 构造成功响应。
     */
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>("200", msg, data);
    }

    /**
     * 构造失败响应。
     */
    public static <T> Result<T> failure(String code, String msg) {
        return new Result<>(code, msg, null);
    }

    /**
     * 构造未登录响应，供登录拦截器统一输出。
     */
    public static <T> Result<T> unauthorized(String msg) {
        return new Result<>("401", msg, null);
    }
}
