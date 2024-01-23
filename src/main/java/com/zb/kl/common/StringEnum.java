package com.zb.kl.common;

/**
 * @author: guo hao
 * @date: 2024/1/16 11:01
 * @description: string enum
 */
public enum StringEnum {

    SIGN_0(",", "逗号"),
    SIGN_1("{}", "空对象"),
    SIGN_2(" ", "空格"),
    SIGN_3("_", "下划线"),
    SIGN_4("", "空串"),

    COPY("copy", "复制"),
    IMPORT("import", "导入"),
    ;

    private final String code;

    private final String name;

    StringEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
