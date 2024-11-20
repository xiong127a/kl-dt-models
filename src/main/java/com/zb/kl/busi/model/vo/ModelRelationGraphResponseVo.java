package com.zb.kl.busi.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "孪生体关系图出参", description = "孪生体关系图出参")
public class ModelRelationGraphResponseVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("关系唯一编码code")
    private String relaCode;

    @ApiModelProperty("关系名称")
    private String relaName;

    @ApiModelProperty("当前模型（孪生体、数字模型等）关系主键id")
    private String modelId;

    @ApiModelProperty("当前模型（孪生体、数字模型等）名称")
    private String modelName;

    @ApiModelProperty("当前模型（孪生体、数字模型等）图片")
    private String modelImgUrl;

    @ApiModelProperty("关联孪生体的id，外键关联id（model_information表的id）")
    private String relationModelId;

    @ApiModelProperty("关联孪生体名称")
    private String relationModelName;

    @ApiModelProperty("关联模型（孪生体、数字模型等）图片")
    private String relationModelImgUrl;

    @ApiModelProperty("来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）")
    private String sourceType;

}