package com.zb.kl.common;

import org.apache.ibatis.type.Alias;

/**
 * @author: guo hao
 * @date: 2024/1/22 9:56
 * @description: integer enum
 */
@Alias("integerEnum2")
public enum IntegerEnum {

    SIGN_0(0, "0"),
    SIGN_1(1, "1"),

    VERSION_TYPE_0(0, "DIGITAL_THREAD"),
    VERSION_TYPE_1(1, "TASK")
    ;

    private final Integer code;

    private final String name;

    IntegerEnum(Integer code, String name) {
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
