package com.zb.kl.busi.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(title = "孪生体关系图出参", description = "孪生体关系图出参")
public class ModelRelationGraphResponseVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "id")
    private String id;

    @Schema(description = "关系唯一编码code")
    private String relaCode;

    @Schema(description = "关系名称")
    private String relaName;

    @Schema(description = "当前模型（孪生体、数字模型等）关系主键id")
    private String modelId;

    @Schema(description = "当前模型（孪生体、数字模型等）名称")
    private String modelName;

    @Schema(description = "当前模型（孪生体、数字模型等）图片")
    private String modelImgUrl;

    @Schema(description = "关联孪生体的id，外键关联id（model_information表的id）")
    private String relationModelId;

    @Schema(description = "关联孪生体名称")
    private String relationModelName;

    @Schema(description = "关联模型（孪生体、数字模型等）图片")
    private String relationModelImgUrl;

    @Schema(description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）")
    private String sourceType;

}