package com.campusjob.common;

/**
 * 业务异常，统一由 GlobalExceptionHandler 转为 code=500 的响应
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}