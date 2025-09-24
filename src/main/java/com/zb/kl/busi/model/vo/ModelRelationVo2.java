package com.zb.kl.busi.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author: guo hao
 * @date: 2025/9/24 14:58
 * @description: 模型关系 vo2
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelRelationVo2 implements Serializable {

    @Serial
    private static final long serialVersionUID = 1246984428548109635L;

    @Schema(description = "关系 id")
    private String id;

    @Schema(description = "关系编码")
    private String code;

    @Schema(description = "关系名称")
    private String name;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "起始本体 id")
    private String modelId;

    @Schema(description = "起始本体编码")
    private String modelCode;

    @Schema(description = "起始本体名称")
    private String modelName;

    @Schema(description = "终止本体 id")
    private String relationId;

    @Schema(description = "终止本体编码")
    private String relationCode;

    @Schema(description = "终止本体名称")
    private String relationName;

    @Schema(description = "额外信息")
    private String extraInfos;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "修改时间")
    private LocalDateTime updateTime;
}
