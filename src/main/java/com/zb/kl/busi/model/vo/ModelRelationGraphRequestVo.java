package com.zb.kl.busi.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 孪生体关系新增入参
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:25:53
 */
@Data
@ApiModel(value = "孪生体关系图入参", description = "孪生体关系图入参")
public class ModelRelationGraphRequestVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 模型（孪生体、数字模型等）关系主键id
    */
    @ApiModelProperty("模型（孪生体、数字模型等）关系主键id")
    private String modelId;

    /**
     * 关系名称
    */
    @ApiModelProperty("关系名称")
    private String relationName;

}