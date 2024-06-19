package com.zb.kl.busi.abilityCenter.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;

@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel(value = "孪生体对象", description = "孪生体对象")
public class AbilityCenterDigitalTwinRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("孪生体关系主键id")
    private String id;

    @ApiModelProperty("关系名称")
    private String name;

    @ApiModelProperty("所属孪生体,本身的树节点id")
    private String twinId;

    @ApiModelProperty("所属孪生体,本身的树节点的名称")
    private String twinName;

    @ApiModelProperty("相关孪生体的id")
    private String twinRelationId;

    @ApiModelProperty("相关孪生体的名称")
    private String twinRelationName;


}