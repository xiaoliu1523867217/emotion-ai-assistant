package org.example.aispringboot.common;

import lombok.Data;

/**
 * 统一返回结果
 */
@Data
public class Result<T> {
    private String code;
    private String msg;
    private T data;

    public static <T> Result<T> ok() {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMsg(ResultCode.SUCCESS.getMsg());
        return result;
    }

    public static <T> Result<T> ok(T data) {
        Result<T> result = ok();
        result.setData(data);
        return result;
    }

    public static <T> Result<T> error() {
        return error(ResultCode.ERROR.getCode(), ResultCode.ERROR.getMsg(), null);
    }

    public static <T> Result<T> error(String code, String msg) {
        return error(code, msg, null);
    }

    public static <T> Result<T> error(String code, String msg, T data) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        result.setData(data);
        return result;
    }

    public static <T> Result<T> error(ResultCode resultCode) {
        return error(resultCode.getCode(), resultCode.getMsg(), null);
    }

    /**
     * 用枚举里的 code，但换一条更具体的提示语（比如参数校验的具体报错）
     */
    public static <T> Result<T> error(ResultCode resultCode, String msg) {
        return error(resultCode.getCode(), msg, null);
    }

    public static <T> Result<T> error(ResultCode resultCode, String msg, T data) {
        return error(resultCode.getCode(), msg, data);
    }
}
