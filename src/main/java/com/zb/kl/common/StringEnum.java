package com.zb.kl.common;

import org.apache.ibatis.type.Alias;

/**
 * @author: guo hao
 * @date: 2024/1/16 11:01
 * @description: string enum
 */
@Alias("stringEnum2")
public enum StringEnum {

    SIGN_0(",", "逗号"),
    SIGN_1("{}", "空对象"),
    SIGN_2(" ", "空格"),
    SIGN_3("_", "下划线"),
    SIGN_4("", "空串"),
    SIGN_5(":", "冒号"),
    SIGN_6("//", "//"),

    COPY("copy", "复制"),
    IMPORT("import", "导入"),

    /**
     * 数字线程关系
     */
    DEPENDENCE("dependence", "依赖"),
    DEPENDENCE_TASK_LIST("dependTaskList", "依赖任务列表"),
    DEPENDENCE_ITEM_LIST("dependItemList", "任务项列表"),
    DEFINITION_CODE("definitionCode", "依赖数字线程 code"),
    DIGITAL_THREAD_LIST("workFlowList", "数字线程列表"),
    DIGITAL_THREAD_RELATION_LIST("workFlowRelationList", "数字线程关系列表"),

    /**
     * 任务类型
     */
    TYPE_TYPE_DEPENDENT("DEPENDENT", "依赖"),

    DIGITAL_SYSTEM_PARAM("digitalSystemParam", "数字系统参数"),
    ABILITY_CENTER_IDS_PARAM("ids", "孪生能力中心 ids 参数")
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
