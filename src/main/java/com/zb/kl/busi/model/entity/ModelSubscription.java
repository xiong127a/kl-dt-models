package com.zb.kl.busi.model.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 模型（孪生体模型）订阅对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-18 11:15:13
 */
@Data
@TableName("model_subscription")
@ApiModel(value = "模型（孪生体模型）订阅对象", description = "模型（孪生体模型）订阅对象")
public class ModelSubscription implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键唯一id
    */
    
    @ApiModelProperty("主键唯一id")
    @TableId("id")
    private String id;

    /**
     * 订阅名称
    */
    
    @ApiModelProperty("订阅名称")
    @TableField("name")
    private String name;

    /**
     * 订阅编码code
    */
    
    @ApiModelProperty("订阅编码code")
    @TableField("code")
    private String code;

    /**
     * 订阅描述
    */
    
    @ApiModelProperty("订阅描述")
    @TableField("description")
    private String description;

    @TableField("model_id")
    private String modelId;

    /**
     * 事件编码code（关联twinning_event表code）
    */
    
    @ApiModelProperty("事件编码code（关联twinning_event表code）")
    @TableField("event_code")
    private String eventCode;

    /**
     * 事件编码名称（关联model_event表name）
     */

    @ApiModelProperty("事件编码名称（关联model_event表name）")
    @TableField("event_name")
    private String eventName;

    /**
     * 是否启用（0:否，1:是）
    */
    
    @ApiModelProperty("是否启用（0:否，1:是）")
    @TableField("enable")
    private Boolean enable;

    /**
     * 是否异步执行（0:否，1:是）
    */
    
    @ApiModelProperty("是否异步执行（0:否，1:是）")
    @TableField("async")
    private Boolean async;

    /**
     * 事件源孪生体/数据源编码
    */
    
    @ApiModelProperty("事件源孪生体/数据源编码")
    @TableField("trigger_code")
    private String triggerCode;

    /**
     * 事件源实体集类型（ALL、STATIC、RULE）
    */
    
    @ApiModelProperty("事件源实体集类型（ALL、STATIC、RULE）")
    @TableField("trigger_entity_set_type")
    private String triggerEntitySetType;

    /**
     * 事件源实体集（trigger_entity_set_type=STATIC时使用）
    */
    
    @ApiModelProperty("事件源实体集（trigger_entity_set_type=STATIC时使用）")
    @TableField("trigger_entity_set")
    private String triggerEntitySet;

    /**
     * 实体集筛选规则code（trigger_entity_set_type=RULE时使用）
    */
    
    @ApiModelProperty("实体集筛选规则code（trigger_entity_set_type=RULE时使用）")
    @TableField("trigger_entity_rule_code")
    private String triggerEntityRuleCode;

    /**
     * 根据事件类型定义，属性、服务、关系等的编码
    */
    
    @ApiModelProperty("根据事件类型定义，属性、服务、关系等的编码")
    @TableField("trigger_member_code")
    private String triggerMemberCode;

    /**
     * 订阅者实体集类型（ALL、STATIC、RULE）
    */
    
    @ApiModelProperty("订阅者实体集类型（ALL、STATIC、RULE）")
    @TableField("subscriber_entity_set_type")
    private String subscriberEntitySetType;

    /**
     * 事件源实体集（subscriber_entity_set_type=STATIC时使用）
    */
    
    @ApiModelProperty("事件源实体集（subscriber_entity_set_type=STATIC时使用）")
    @TableField("subscriber_entity_set")
    private String subscriberEntitySet;

    /**
     * 实体集筛选规则code（subscriber_entity_set_type=RULE时使用）
    */
    
    @ApiModelProperty("实体集筛选规则code（subscriber_entity_set_type=RULE时使用）")
    @TableField("subscriber_entity_rule_code")
    private String subscriberEntityRuleCode;

    /**
     * 回调处理器类型（JS、DIGITAL_THREAD、RULE）
    */
    
    @ApiModelProperty("回调处理器类型（JS、DIGITAL_THREAD、RULE）")
    @TableField("callback_process_type")
    private String callbackProcessType;

    /**
     * 回调处理器编码，JS类型时为源码
    */
    
    @ApiModelProperty("回调处理器编码，JS类型时为源码")
    @TableField("callback_process_code")
    private String callbackProcessCode;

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
    private boolean deleted;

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