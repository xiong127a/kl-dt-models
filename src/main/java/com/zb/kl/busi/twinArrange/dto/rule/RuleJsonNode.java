package com.zb.kl.busi.twinArrange.dto.rule;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("规则配置信息")
@Data
public class RuleJsonNode {

    @ApiModelProperty(value = "", example = "")
    private String parentNodeId;

    @ApiModelProperty(value = "", example = "")
    private String nodeId;

    @ApiModelProperty(value = "", example = "uniteCondition")
    private String nodeType;

    @ApiModelProperty(value = "并且/或者", example = "并且")
    private String uniteConditionLabel;

    @ApiModelProperty(value = "连接符左侧表达式", example = "")
    private List<ValueTypes> valueTypes1;

    @ApiModelProperty(value = "连接符右侧表达式", example = "")
    private List<ValueTypes> valueTypes2;

    @ApiModelProperty(value = "", example = "")
    private String compareOperatorLabel;

    @ApiModelProperty(value = "", example = "")
    private List<RuleJsonNode> children;

}