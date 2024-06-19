package com.zb.kl.busi.abilityCenter.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel(value = "孪生体库统计对象",description = "孪生体库统计对象")
public class AbilityCenterDigitalTwinDbVo implements Serializable {

    @ApiModelProperty(value = "孪生体数量")
    private Long digitalTwinCount;

    @ApiModelProperty(value = "在线运行数量")
    private Integer onLineRunCount;

    @ApiModelProperty(value = "实体数量")
    private Long entityCount;

    @ApiModelProperty(value = "在线服务")
    private Integer onLineServiceCount;

    @ApiModelProperty(value = "孪生体关系图的列表")
    private List<List<AbilityCenterDigitalTwinRelation>> relationGraph;

    @ApiModelProperty(value = "孪生体的状态列表对象")
    private Map<String,List<AbilityCenterDigitalTwinVo>> stateListMap;
}
