package com.zb.kl.busi.abilityCenter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Schema(title = "孪生体库统计对象",description = "孪生体库统计对象")
public class AbilityCenterDigitalTwinDbVo implements Serializable {

    @Schema(description = "孪生体数量")
    private Long digitalTwinCount;

    @Schema(description = "在线运行数量")
    private Integer onLineRunCount;

    @Schema(description = "实体数量")
    private Long entityCount;

    @Schema(description = "在线服务")
    private Integer onLineServiceCount;

    @Schema(description = "孪生体关系图的列表")
    private List<List<AbilityCenterDigitalTwinRelation>> relationGraph;

    @Schema(description = "孪生体的状态列表对象")
    private Map<String,List<AbilityCenterDigitalTwinVo>> stateListMap;
}
