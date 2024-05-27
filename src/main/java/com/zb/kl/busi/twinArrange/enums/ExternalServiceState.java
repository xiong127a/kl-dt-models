package com.zb.kl.busi.twinArrange.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * 孪生体对外服务状态
 */
public enum ExternalServiceState {

    OUTSIDE (1,"对外暴露"),

    UNOUTSIDE (2,"不对外暴露");

    @EnumValue
    private final Integer code;

    private final String name;

    ExternalServiceState(Integer code, String name) {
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
