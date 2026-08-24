package com.lowcode.common.exception;

/**
 * 业务异常：业务规则校验失败时抛出，由全局异常处理器统一转成 ResultVo。
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        super(message);
        this.code = 500;
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}