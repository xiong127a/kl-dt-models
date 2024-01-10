package com.zb.kl.busi.digital_thread.enums;

/**
 * @author: guo hao
 * @date: 2024/1/10 17:19
 * @description: api response enum
 */
public enum ResponseEnum {

    SUCCESS(0, "请求成功！"),
    FAILED(1, "请求失败！"),
    ;

    private final Integer code;

    private final String name;

    ResponseEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
