package com.zb.kl.busi.twinArrange.dto.rule;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("规则配置中的valueTypes1")
@Data
public class ValueTypes {

    @ApiModelProperty(value = "", example = "true")
    private boolean origin;

    @ApiModelProperty(value = "variate-变量;input-输入值;dict-字典、function-函数", example = "variate")
    private String valueType;

    @ApiModelProperty(value = "字段名称", example = "航空公司三字码")
    private String valueTypeName;

    @ApiModelProperty(value = "【对象_字段】编码", example = "flightplan_AirlineICAO")
    private String nodeCode;

    @ApiModelProperty(value = "字典值,valueType为dict时取", example = "DroolsUtil.utcDate()")
    private String nodeValue;

    @ApiModelProperty(value = "字段描述", example = "三字码")
    private String fieldNameDesc;

    @ApiModelProperty(value = "孪生体编码", example = "ck_0409_aa")
    private String twinCode;

    @ApiModelProperty(value = "孪生体名称", example = "ck_0409_aa")
    private String twinName;

    @ApiModelProperty(value = "属性面编码", example = "flightPath")
    private String propertyCode;

    @ApiModelProperty(value = "属性面名称", example = "flightPath")
    private String propertyName;

    @ApiModelProperty(value = "属性编码", example = "height")
    private String aspectPropCode;

    @ApiModelProperty(value = "属性名称", example = "height")
    private String aspectPropName;

    @ApiModelProperty(value = "字段类型:String、Double、Date", example = "String")
    private String fieldType;

    @ApiModelProperty(value = "value", example = "value")
    private String valueTypeMode;

    @ApiModelProperty(value = "", example = "false")
    private Boolean inputStatus;

    @ApiModelProperty(value = "", example = "")
    private String operatorLabel;

    @ApiModelProperty(value = "", example = "")
    private List<ValueTypes> children;

}