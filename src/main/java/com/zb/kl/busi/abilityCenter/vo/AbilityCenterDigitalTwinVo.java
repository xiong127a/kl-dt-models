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
@ApiModel(value = "孪生体状态的对象",description = "孪生体状态的对象")
public class AbilityCenterDigitalTwinVo implements Serializable {

    @ApiModelProperty("孪生体的id")
    private String id;

    @ApiModelProperty("孪生体的父菜单的id")
    private String parentId;


    @ApiModelProperty("菜单名称")
    private String name;

    @ApiModelProperty("发布状态: 1:已发布 2:已保存 3:未编排")
    private String twinState;
}
