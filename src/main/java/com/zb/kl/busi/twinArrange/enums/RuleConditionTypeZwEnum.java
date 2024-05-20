package com.zb.kl.busi.twinArrange.enums;

/**
 * 规则连接符(中文):用于转换前端传来的json
 */
public enum RuleConditionTypeZwEnum {

    /**
     * 等于
     */
    EQUALS("等于", " == "),
    /**
     * 等于
     */
    NOTEQUALS("不等于", " != "),
    /**
     * 大于
     */
    GT("大于", " > "),
    /**
     * 小于
     */
    LT("小于", " < "),
    /**
     * 大于或等于
     */
    GE("大于或等于", " >= "),
    /**
     * 小于或等于
     */
    LE("小于或等于", " <= "),
    /**
     * 包含
     */
    CONTAINS("包含", " contains "),
    /**
     * 不包含
     */
    NOT_CONTAINS("不包含", " not contains "),
    /**
     * 在一组值中
     */
    AND("并且", " && "),
    /**
     * 不在一组值中
     */
    OR("或者", " || "),
    /**
     * 前置包含
     */
    PREFIX_CONTAINS("前置包含", " prefixContains "),
    /**
     * 运算符
     */
    ADD("+", " + "),
    SUB("-", " - "),
    MULTI("*", " * "),
    DEVIDE("/", " / "),
    GREATER(">", " > "),
    GREATEREQUAL(">=", " >= "),
    LESS("<", " < "),
    LESSEQUAL("<=", " <= "),
    ;

    private String type;

    private String desc;

    RuleConditionTypeZwEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static String getByType(String type){
        for (RuleConditionTypeZwEnum value : RuleConditionTypeZwEnum.values()) {
            if(value.getType().equals(type)){
                return value.getDesc();
            }
        }
        throw new RuntimeException("逻辑关系暂未支持:"+type);
    }

    public String getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }


}
