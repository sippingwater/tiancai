package com.trae.crm.exception;

import lombok.Getter;

/**
 * 可预期的业务异常。
 */
@Getter
public class BusinessException extends RuntimeException {

    private final String code;

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }
}
