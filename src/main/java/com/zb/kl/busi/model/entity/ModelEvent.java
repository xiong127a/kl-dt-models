package com.zb.kl.busi.model.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zb.kl.kldtmetadata.types.EventType;
import com.zb.kl.kldtmetadata.types.MemberType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 模型（孪生体）事件对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:05:43
 */
@Data
@TableName("model_event")
@ApiModel(value = "模型（孪生体）事件对象", description = "模型（孪生体）事件对象")
public class ModelEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键唯一id
    */
    
    @ApiModelProperty("主键唯一id")
    @TableId("id")
    private String id;

    /**
     * 事件名称
    */
    
    @ApiModelProperty("事件名称")
    @TableField("name")
    private String name;

    /**
     * 事件唯一code
    */
    
    @ApiModelProperty("事件唯一code")
    @TableField("code")
    private String code;

    /**
     * 描述
    */
    
    @ApiModelProperty("描述")
    @TableField("description")
    private String description;

    /**
     * 模型id（关联model_information的id）
    */
    
    @ApiModelProperty("模型id（关联model_information的id）")
    @TableField("model_id")
    private String modelId;

    /**
     * 事件分类（ALERT、EVENT）
    */
    
    @ApiModelProperty("事件分类（ALERT、EVENT）")
    @TableField("category")
    private String category;

    /**
     * 事件定义类型（BUILTIN、USERDEF）
    */
    
    @ApiModelProperty("事件定义类型（BUILTIN、USERDEF）")
    @TableField("event_type")
    private EventType eventType;

    /**
     * 内置事件类型（PROPERTY、RELATION、SERVICE、DIGITALTWIN、ENTITY）
     */

    @ApiModelProperty("内置事件类型（PROPERTY、RELATION、SERVICE、DIGITALTWIN、ENTITY）")
    @TableField("member_type")
    private MemberType memberType;

    /**
     * 内置事件类型（PROPERTY、RELATION、SERVICE、DIGITALTWIN、ENTITY）
    */
    
    @ApiModelProperty("内置事件类型（PROPERTY、RELATION、SERVICE、DIGITALTWIN、ENTITY）")
    @TableField("builtin_type")
    private String builtinType;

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

    /**
     * 是否删除（0:否，1:是）
    */
    
    @ApiModelProperty("是否删除（0:否，1:是）")
    @TableField("deleted")
    private Boolean deleted;

    /**
     * 创建者id
    */
    
    @ApiModelProperty("创建者id")
    @TableField("creator_id")
    private String creatorId;

    /**
     * 更新者id
    */
    
    @ApiModelProperty("更新者id")
    @TableField("updater_id")
    private String updaterId;

    /**
     * 创建时间
    */
    
    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
    */
    
    @ApiModelProperty("更新时间")
    @TableField("update_time")
    private LocalDateTime updateTime;


}