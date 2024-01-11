package com.zb.kl.busi.digital_thread.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/11 16:05
 * @description: condition type enum
 */
public enum ConditionTypeEnum {

    NONE(0, "无"),
    JUDGE(1, "..."),
    DELAY(2, "延时"),
    ;

    @EnumValue
    private final Integer code;

    private final String name;

    ConditionTypeEnum(Integer code, String name) {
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
