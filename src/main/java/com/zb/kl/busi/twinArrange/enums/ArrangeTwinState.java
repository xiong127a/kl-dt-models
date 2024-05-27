package com.zb.kl.busi.twinArrange.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * 编排孪生体状态
 */
public enum ArrangeTwinState {
    INIT(0, "-"),
    SAVE(1, "已保存"),
    PUBLISH(2, "已发布")
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    ArrangeTwinState(Integer code, String name) {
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
