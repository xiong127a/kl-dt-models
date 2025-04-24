package com.zb.kl.busi.model.vo;

import com.zb.kl.kldtcommons.entity.dto.Alias;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 能力中心-实体管理-添加实体
 */
@Data
@ApiModel(value = "能力中心-实体管理-添加实体增入参", description = "能力中心-实体管理-添加实体入参")
public class EntityAndRelationAddVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("能力code")
    private String abilityCode;

    @ApiModelProperty("实体名称")
    private String entityName;

    @ApiModelProperty("实体编码")
    private String entityCode;

    @ApiModelProperty("别名")
    private List<Alias> alias;

    @ApiModelProperty("实体类型 1-组织实体;2-元素实体;3-管理中心实体")
    private Integer entityType;

    @ApiModelProperty("所属孪生体id")
    private String twinId;

    @ApiModelProperty("所属孪生体code")
    private String twinCode;

    @ApiModelProperty("所属孪生体名称")
    private String twinName;

    @ApiModelProperty("上级组织id")
    private String organizationId;

    @ApiModelProperty(value = "组织孪生体id", example = "a2c8d521d473471ba2aece630b8e9845")
    private String modelId;

    @ApiModelProperty(value = "组织孪生体code", example = "DT_organization")
    private String modelCode;

    @ApiModelProperty(value = "组织孪生体名称", example = "组织")
    private String modelName;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty(value = "实体id,更新时传", example = "d0be627e-3b61-4d34-b729-d343426fa053")
    private String entityId;

    @ApiModelProperty(value = "关系code,更新时传", example = "REF_BH_TEST")
    private String relationCode;

    @ApiModelProperty(value = "关系名称,更新时传", example = "包含")
    private String relationName;

    @ApiModelProperty(value = "LLM配置信息", example = "LLM配置信息")
    private String settingInfo;
    @ApiModelProperty(value = "用户id", example = "用户id")
    private String userId;
    @ApiModelProperty(value = "用户名称", example = "用户名称")
    private String userName;

    @ApiModelProperty(value = "客户端类型 1：Magic客户端  2：智平台", example = "1")
    private Integer clientType;

    @ApiModelProperty(value = "vllm数据源", example = "vllm数据源")
    private String vllmDatasource;
    @ApiModelProperty(value = "系统提示词", example = "系统提示词")
    private String systemPrompt;
    @ApiModelProperty(value = "下一步提示词", example = "下一步提示词")
    private String nextStepPrompt;
    @ApiModelProperty(value = "工具", example = "工具")
    private String toolCodeArray;
}