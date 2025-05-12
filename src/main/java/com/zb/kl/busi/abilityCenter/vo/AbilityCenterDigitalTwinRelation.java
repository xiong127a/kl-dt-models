package com.zb.kl.busi.abilityCenter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;

@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Schema(title = "孪生体对象", description = "孪生体对象")
public class AbilityCenterDigitalTwinRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "孪生体关系主键id")
    private String id;

    @Schema(description = "关系名称")
    private String name;

    @Schema(description = "所属孪生体,本身的树节点id")
    private String twinId;

    @Schema(description = "所属孪生体,本身的树节点的名称")
    private String twinName;

    @Schema(description = "相关孪生体的id")
    private String twinRelationId;

    @Schema(description = "相关孪生体的名称")
    private String twinRelationName;


}