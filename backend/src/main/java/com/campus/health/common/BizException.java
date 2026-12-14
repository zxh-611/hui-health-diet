package com.campus.health.common;

import lombok.Getter;

/**
 * 业务异常，由全局异常处理器统一转换为 Result
 */
@Getter
public class BizException extends RuntimeException {
    private final int code;

    public BizException(String message) {
        super(message);
        this.code = 400;
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }
}
