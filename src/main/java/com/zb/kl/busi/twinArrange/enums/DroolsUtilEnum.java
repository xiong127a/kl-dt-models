package com.zb.kl.busi.twinArrange.enums;

/**
 * 将符号转换为DroolsUtil中方法
 */
public enum DroolsUtilEnum {

    //小于
    LT("<", "DroolsUtil.dateCompareLess("),
    //大于
    GT(">", "DroolsUtil.dateCompareGreater("),
    //小于或等于
    LE("<=", "DroolsUtil.dateCompareLE("),
    //大于或等于
    GE(">=", "DroolsUtil.dateCompareGE(");

    private String type;

    private String desc;

    DroolsUtilEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    /**
     * 根据type获取值
     * < -> DroolsUtil.dateCompareLess(
     * @param type
     * @return
     */
    public static String getByType(String type){
        for (DroolsUtilEnum value : DroolsUtilEnum.values()) {
            if(value.getType().equals(type)){
                return value.getDesc();
            }
        }
        throw new RuntimeException("DroolsUtilEnum类型未找到:"+type);
    }

    public String getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }


}
