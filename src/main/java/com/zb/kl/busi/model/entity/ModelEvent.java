package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.kldtmetadata.types.EventCategory;
import com.zb.kl.kldtmetadata.types.EventType;
import com.zb.kl.kldtmetadata.types.OriginType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * <p>
 * 模型（孪生体）事件对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:05:43
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("model_event")
@ApiModel(value = "模型（孪生体）事件对象", description = "模型（孪生体）事件对象")
public class ModelEvent extends ModelBaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 事件分类（ALERT、EVENT）
    */
    
    @ApiModelProperty("事件分类（ALERT、EVENT）")
    @TableField("category")
    private EventCategory category = EventCategory.EVENT;

    /**
     * 事件定义类型（BUILTIN、USERDEF）
    */
    
    @ApiModelProperty("事件定义类型（BUILTIN、USERDEF）")
    @TableField("origin_type")
    private OriginType originType = OriginType.Unknown;

    /**
     * 内置事件类型（PROPERTY、RELATION、SERVICE、DIGITALTWIN、ENTITY）
     */

    @ApiModelProperty("内置事件类型（PROPERTY、RELATION、SERVICE、DIGITALTWIN、ENTITY）")
    @TableField("event_type")
    private EventType eventType = EventType.UNKNOWN;

    /**
     * 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     */

    @ApiModelProperty("来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）")
    @TableField("source_type")
    private String sourceType;

    /**
     * 来源模型id（关联model_information表id），可能会有内置模型id
     */

    @ApiModelProperty("来源模型code（关联model_information表code），可能会有内置模型code")
    @TableField("source_code")
    private String sourceCode;


}