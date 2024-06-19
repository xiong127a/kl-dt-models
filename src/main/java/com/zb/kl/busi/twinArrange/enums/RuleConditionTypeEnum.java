package com.zb.kl.busi.twinArrange.enums;

/**
 * @author zhangqiang
 */
public enum RuleConditionTypeEnum {

    /**
     * 等于
     */
    EQUALS("0", " == "),
    /**
     * 大于
     */
    GT("1", " > "),
    /**
     * 小于
     */
    LT("2", " < "),
    /**
     * 大于等于
     */
    GE("3", " >= "),
    /**
     * 小于等于
     */
    LE("4", " <= "),
    /**
     * 包含
     */
    CONTAINS("5", " contains "),
    /**
     * 不包含
     */
    NOT_CONTAINS("6", " not contains "),
    /**
     * 在一组值中
     */
    IN("7", " in "),
    /**
     * 不在一组值中
     */
    NOT_IN("8", " not in "),
    /**
     * 不在一组值中
     */
    AND("且", " && "),
    /**
     * 不在一组值中
     */
    OR("或", " || "),
    /**
     * 前置包含
     */
    PREFIX_CONTAINS("9", " prefixContains "),
    ;

    private String type;

    private String desc;

    RuleConditionTypeEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static String getByType(String type){
        for (RuleConditionTypeEnum value : RuleConditionTypeEnum.values()) {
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
