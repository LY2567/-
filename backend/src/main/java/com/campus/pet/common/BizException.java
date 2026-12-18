package com.campus.pet.common;

/**
 * 业务异常：code 与 HTTP 状态码保持一致，便于前端拦截器判断。
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        this(400, message);
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
