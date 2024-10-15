package com.zb.kl.busi.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.busi.model.entity.ModelRelationProperty;
import com.zb.kl.kldtmetadata.types.LinkType;
import com.zb.kl.kldtmetadata.types.RelationshipType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 孪生体关系新增入参
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:25:53
 */
@Data
@ApiModel(value = "孪生体关系新增入参", description = "孪生体关系新增入参")
public class ModelRelationInsertVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 模型（孪生体、数字模型等）关系主键id
    */
    @ApiModelProperty("模型（孪生体、数字模型等）关系主键id")
    private String id;

    /**
     * 关系名称
    */
    @ApiModelProperty("关系名称")
    private String name;

    /**
     * 关系唯一编码code
    */
    @ApiModelProperty("关系唯一编码code")
    private String code;

    /**
     * 备注
    */
    @ApiModelProperty("备注")
    private String description;

    /**
     * 当前模型（孪生体、数字模型等）id，关联表id（model_information表的id）
    */
    @ApiModelProperty("当前模型（孪生体、数字模型等）id，关联表id（model_information表的id）")
    private String modelId;

    /**
     * 当前模型（孪生体、数字模型等）名称
    */
    @ApiModelProperty("当前模型（孪生体、数字模型等）名称")
    private String modelName;

    /**
     * 当前模型（孪生体、数字模型等）唯一编码code
    */
    @ApiModelProperty("当前模型（孪生体、数字模型等）唯一编码code")
    private String modelCode;

    /**
     * 关联孪生体的id，外键关联id（model_information表的id）
    */
    @ApiModelProperty("关联孪生体的id，外键关联id（model_information表的id）")
    private String relationId;

    /**
     * 关联孪生体code
    */
    @ApiModelProperty("关联孪生体code")
    private String relationCode;

    /**
     * 关联孪生体名称
    */
    @ApiModelProperty("关联孪生体名称")
    private String relationName;

    /**
     * 关关系类型（UNKNOWN：未知，GENERALIZATION：继承，DEPENDENCY：依赖，REALIZATION：实现，ASSOCIATION：关联，AGGREGATION：聚合，COMPOSITION：组合）
     */
    @ApiModelProperty("关系类型（UNKNOWN：未知，GENERALIZATION：继承，DEPENDENCY：依赖，REALIZATION：实现，ASSOCIATION：关联，AGGREGATION：聚合，COMPOSITION：组合）")
    @TableField("relation_type")
    private RelationshipType relationType;

    /**
     * 连接类型（O2O：一对一，O2M：一对多，M2O：多对一，M2M：多对多）
     */
    @ApiModelProperty("连接类型（O2O：一对一，O2M：一对多，M2O：多对一，M2M：多对多）")
    @TableField("link_type")
    private LinkType linkType;

    /**
     * 可见性
    */
    @ApiModelProperty("可见性")
    private String visible;

    /**
     * 是否删除（0:否、1:是）
    */
    @ApiModelProperty("是否删除（0:否、1:是）")
    private Boolean deleted;

    /**
     * 创建者的id
    */
    @ApiModelProperty("创建者的id")
    private String creatorId;

    /**
     * 更新者的id
    */
    @ApiModelProperty("更新者的id")
    private String updaterId;

    /**
     * 创建时间
    */
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
    @ApiModelProperty("修改时间")
    private LocalDateTime updateTime;

    /**
     * 修改时间
     */
    @ApiModelProperty("修改时间")
    private List<ModelRelationProperty> modelRelationPropertyList;

}