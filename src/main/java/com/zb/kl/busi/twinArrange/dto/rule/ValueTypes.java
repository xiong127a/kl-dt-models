package com.zb.kl.busi.twinArrange.dto.rule;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "规则配置中的valueTypes1")
@Data
public class ValueTypes {

    @Schema(description = "", example = "true")
    private boolean origin;

    @Schema(description = "variate-变量;input-输入值;dict-字典、function-函数", example = "variate")
    private String valueType;

    @Schema(description = "字段名称", example = "航空公司三字码")
    private String valueTypeName;

    @Schema(description = "【对象_字段】编码", example = "flightplan_AirlineICAO")
    private String nodeCode;

    @Schema(description = "字典值,valueType为dict时取", example = "DroolsUtil.utcDate()")
    private String nodeValue;

    @Schema(description = "字段描述", example = "三字码")
    private String fieldNameDesc;

    @Schema(description = "孪生体编码", example = "ck_0409_aa")
    private String twinCode;

    @Schema(description = "孪生体名称", example = "ck_0409_aa")
    private String twinName;

    @Schema(description = "属性面编码", example = "flightPath")
    private String propertyCode;

    @Schema(description = "属性面名称", example = "flightPath")
    private String propertyName;

    @Schema(description = "属性编码", example = "height")
    private String aspectPropCode;

    @Schema(description = "属性名称", example = "height")
    private String aspectPropName;

    @Schema(description = "字段类型:String、Double、Date", example = "String")
    private String fieldType;

    @Schema(description = "value", example = "value")
    private String valueTypeMode;

    @Schema(description = "", example = "false")
    private Boolean inputStatus;

    @Schema(description = "", example = "")
    private String operatorLabel;

    @Schema(description = "", example = "")
    private List<ValueTypes> children;

}