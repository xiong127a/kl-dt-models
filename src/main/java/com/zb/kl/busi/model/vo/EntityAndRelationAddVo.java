package com.zb.kl.busi.model.vo;

import com.zb.kl.kldtcommons.entity.dto.Alias;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 能力中心-实体管理-添加实体
 */
@Data
@Schema(title = "能力中心-实体管理-添加实体增入参", description = "能力中心-实体管理-添加实体入参")
public class EntityAndRelationAddVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "能力code")
    private String abilityCode;

    @Schema(description = "实体名称")
    private String entityName;

    @Schema(description = "实体编码")
    private String entityCode;

    @Schema(description = "别名")
    private List<Alias> alias;

    @Schema(description = "实体类型 1-组织实体;2-元素实体;3-管理中心实体")
    private Integer entityType;

    @Schema(description = "所属孪生体id")
    private String twinId;

    @Schema(description = "所属孪生体code")
    private String twinCode;

    @Schema(description = "所属孪生体名称")
    private String twinName;

    @Schema(description = "上级组织id")
    private String organizationId;

    @Schema(description = "组织孪生体id", example = "a2c8d521d473471ba2aece630b8e9845")
    private String modelId;

    @Schema(description = "组织孪生体code", example = "DT_organization")
    private String modelCode;

    @Schema(description = "组织孪生体名称", example = "组织")
    private String modelName;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "实体id,更新时传", example = "d0be627e-3b61-4d34-b729-d343426fa053")
    private String entityId;

    @Schema(description = "关系code,更新时传", example = "REF_BH_TEST")
    private String relationCode;

    @Schema(description = "关系名称,更新时传", example = "包含")
    private String relationName;

    @Schema(description = "LLM配置信息", example = "LLM配置信息")
    private String settingInfo;
    @Schema(description = "用户id", example = "用户id")
    private String userId;
    @Schema(description = "用户名称", example = "用户名称")
    private String userName;

    @Schema(description = "客户端类型 1：Magic客户端  2：智平台", example = "1")
    private Integer clientType;

    @Schema(description = "智能体类型 1：MagicAgent  2：Software", example = "1")
    private Integer agentType;

    @Schema(description = "vllm数据源", example = "vllm数据源")
    private String vllmDatasource;
    @Schema(description = "系统提示词", example = "系统提示词")
    private String systemPrompt;
    @Schema(description = "下一步提示词", example = "下一步提示词")
    private String nextStepPrompt;
    @Schema(description = "工具", example = "工具")
    private String toolCodeArray;
}