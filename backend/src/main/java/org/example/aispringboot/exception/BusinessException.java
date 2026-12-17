package org.example.aispringboot.exception;

import lombok.Getter;

/**
 * 业务异常
 * <p>
 * 业务代码里主动抛出，由 GlobalExceptionHandler 统一转成 Result 返回。
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 业务状态码，默认取 ResultCode 里的 code */
    private final String code;
    private final String message;
    private final Object data;

    public BusinessException(String code, String message, Object data) {
        super(message);
        this.code = code;
        this.message = message;
        this.data = data;
    }
}
