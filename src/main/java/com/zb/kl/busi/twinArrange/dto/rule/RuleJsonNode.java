package com.zb.kl.busi.twinArrange.dto.rule;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "规则配置信息")
@Data
public class RuleJsonNode {

    @Schema(description = "", example = "")
    private String parentNodeId;

    @Schema(description = "", example = "")
    private String nodeId;

    @Schema(description = "", example = "uniteCondition")
    private String nodeType;

    @Schema(description = "并且/或者", example = "并且")
    private String uniteConditionLabel;

    @Schema(description = "连接符左侧表达式", example = "")
    private List<ValueTypes> valueTypes1;

    @Schema(description = "连接符右侧表达式", example = "")
    private List<ValueTypes> valueTypes2;

    @Schema(description = "", example = "")
    private String compareOperatorLabel;

    @Schema(description = "", example = "")
    private List<RuleJsonNode> children;

}