package com.newsradar.exception;

/**
 * 业务异常：code 同时作为 HTTP 状态码（400/401/403/404/409 等）。
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
