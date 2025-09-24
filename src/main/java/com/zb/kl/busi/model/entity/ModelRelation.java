package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.kldtmetadata.types.LinkType;
import com.zb.kl.kldtmetadata.types.RelationshipType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 关系（孪生体）对象
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:25:53
 */
@Data
@TableName("model_relation")
@Schema(title = "关系（孪生体）对象", description = "关系（孪生体）对象")
public class ModelRelation extends ModelBaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 当前模型（孪生体、数字模型等）名称
    */
    
    @Schema(description = "当前模型（孪生体、数字模型等）名称")
    @TableField("model_name")
    private String modelName;

    /**
     * 当前模型（孪生体、数字模型等）唯一编码code
    */
    
    @Schema(description = "当前模型（孪生体、数字模型等）唯一编码code")
    @TableField("model_code")
    private String modelCode;

    /**
     * 关联孪生体的id，外键关联id（model_information表的id）
    */
    
    @Schema(description = "关联孪生体的id，外键关联id（model_information表的id）")
    @TableField("relation_id")
    private String relationId;

    /**
     * 关联孪生体code
    */
    
    @Schema(description = "关联孪生体code")
    @TableField("relation_code")
    private String relationCode;

    /**
     * 关联孪生体名称
    */
    
    @Schema(description = "关联孪生体名称")
    @TableField("relation_name")
    private String relationName;

    /**
     * 关关系类型（UNKNOWN：未知，GENERALIZATION：继承，DEPENDENCY：依赖，REALIZATION：实现，ASSOCIATION：关联，AGGREGATION：聚合，COMPOSITION：组合）
    */
    
    @Schema(description = "关系类型（UNKNOWN：未知，GENERALIZATION：继承，DEPENDENCY：依赖，REALIZATION：实现，ASSOCIATION：关联，AGGREGATION：聚合，COMPOSITION：组合）")
    @TableField("relation_type")
    private RelationshipType relationType;

    /**
     * 连接类型（O2O：一对一，O2M：一对多，M2O：多对一，M2M：多对多）
    */
    
    @Schema(description = "连接类型（O2O：一对一，O2M：一对多，M2O：多对一，M2M：多对多）")
    @TableField("link_type")
    private LinkType linkType;

    /**
     * 可见性
    */
    
    @Schema(description = "可见性")
    @TableField("visible")
    private Boolean visible;

    /**
     * 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     */

    @Schema(description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）")
    @TableField("source_type")
    private String sourceType;

    /**
     * 来源模型id（关联model_information表id），可能会有内置模型id
     */

    @Schema(description = "来源模型code（关联model_information表code），可能会有内置模型code")
    @TableField("source_code")
    private String sourceCode;

    /**
     * 扩展信息(JSON)
     */

    @Schema(description = "扩展信息(JSON)")
    @TableField("extra_infos")
    private String extraInfos;


}