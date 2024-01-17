package com.zb.kl.common;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author: guo hao
 * @date: 2024/1/10 17:08
 * @description: api response
 */
@Data
@ApiModel(value = "API 响应体",description = "API 响应体")
public class APIResponse<T> {

    @ApiModelProperty(value = "响应码 0: 成功; 1: 失败")
    private Integer code;

    private Boolean success;

    private Boolean failed;

    @ApiModelProperty(value = "响应信息")
    private String msg;

    @ApiModelProperty(value = "响应数据")
    private T data;

    public APIResponse() {}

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
        return success(ResponseEnum.SUCCESS.getCode(), ResponseEnum.SUCCESS.getZhMsg(), data);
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
        return failure(ResponseEnum.FAILED.getCode(), ResponseEnum.FAILED.getZhMsg());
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
