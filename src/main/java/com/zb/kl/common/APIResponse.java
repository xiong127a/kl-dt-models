package com.zb.kl.common;

import com.zb.kl.busi.digital_thread.enums.ResponseEnum;
import lombok.Data;

/**
 * @author: guo hao
 * @date: 2024/1/10 17:08
 * @description: api response
 */
@Data
public class APIResponse<T> {

    private Integer code;

    private Boolean success;

    private Boolean failed;

    private String msg;

    private T data;

    public APIResponse(Integer code, Boolean success, Boolean failed, String msg, T data) {
        this.code = code;
        this.success = success;
        this.failed = failed;
        this.msg = msg;
        this.data = data;
    }

    public static <T> APIResponse<T> success() {
        return success(null);
    }

    public static <T> APIResponse<T> success(T data) {
        return success(ResponseEnum.SUCCESS.getCode(), ResponseEnum.SUCCESS.getName(), data);
    }

    public static <T> APIResponse<T> success(Integer code, String msg) {
        return success(code, Boolean.TRUE, Boolean.FALSE, msg, null);
    }

    public static <T> APIResponse<T> success(Integer code, String msg, T data) {
        return success(code, Boolean.TRUE, Boolean.FALSE, msg, data);
    }

    public static <T> APIResponse<T> success(Integer code, Boolean success, Boolean failed, String msg, T data) {
        return new APIResponse<>(code, success, failed, msg, data);
    }

    public static <T> APIResponse<T> failure() {
        return failure(ResponseEnum.FAILED.getCode(), ResponseEnum.FAILED.getName());
    }

    public static <T> APIResponse<T> failure(Integer code, String msg) {
        return failure(code, Boolean.FALSE, Boolean.TRUE, msg, null);
    }

    public static <T> APIResponse<T> failure(Integer code, String msg, T data) {
        return failure(code, Boolean.FALSE, Boolean.TRUE, msg, data);
    }

    public static <T> APIResponse<T> failure(Integer code, Boolean success, Boolean failed, String msg, T data) {
        return new APIResponse<>(code, success, failed, msg, data);
    }
}
