package com.zb.kl.busi.abilityCenter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;

@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Schema(title = "孪生体状态的对象",description = "孪生体状态的对象")
public class AbilityCenterDigitalTwinVo implements Serializable {

    @Schema(description = "孪生体的id")
    private String id;

    @Schema(description = "孪生体的父菜单的id")
    private String parentId;


    @Schema(description = "菜单名称")
    private String name;

    @Schema(description = "发布状态: 1:已发布 2:已保存 3:未编排")
    private String twinState;
}
