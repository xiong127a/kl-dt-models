package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.zb.kl.kldtmetadata.types.ModelType;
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
@TableName(value = "model_subscription", autoResultMap = true)
@ApiModel(value = "模型（孪生体模型）订阅对象", description = "模型（孪生体模型）订阅对象")
public class ModelSubscription extends ModelBaseEntity {

    private static final long serialVersionUID = 1L;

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
     * 事件类型（关联model_event表event_type）
     */

    @ApiModelProperty("事件类型（关联model_event表event_type）")
    @TableField("event_type")
    private String eventType;

    /**
     * 事件来源（关联model_event表source_type）
     */

    @ApiModelProperty("事件来源（关联model_event表source_type）")
    @TableField("event_source_type")
    private String eventSourceType;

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
     * 事件源类型（DigitalTwin：孪生体，DigitalSystem：数字系统）
     */

    @ApiModelProperty("事件源类型（DigitalTwin：孪生体，DigitalSystem：数字系统）")
    @TableField("trigger_type")
    private ModelType triggerType;

    /**
     * 事件源数字系统类型（KAFKA、MYSQL、NOAH等）
     */

    @ApiModelProperty("事件源数字系统类型（KAFKA、MYSQL、NOAH等）")
    @TableField("trigger_ds_type")
    private String triggerDsType;

    /**
     * 事件源实体集类型（ALL、STATIC、RULE）
    */
    
    @ApiModelProperty("事件源实体集类型（ALL、STATIC、RULE、SELF、RELATION）")
    @TableField("trigger_entity_set_type")
    private String triggerEntitySetType;

    /**
     * 事件源实体集（trigger_entity_set_type=STATIC时使用）
    */
    
    @ApiModelProperty("事件源实体集（trigger_entity_set_type=STATIC时使用）")
    @TableField(value = "trigger_entity_set", typeHandler = JacksonTypeHandler.class)
    private List<String> triggerEntitySet;

    /**
     * 事件源实体名称集（trigger_entity_set_type=STATIC时使用）
     */

    @ApiModelProperty("事件源实体名称集（trigger_entity_set_type=STATIC时使用）")
    @TableField(value = "trigger_entity_name_set", typeHandler = JacksonTypeHandler.class)
    private List<String> triggerEntityNameSet;

    /**
     * 实体集筛选规则code（trigger_entity_set_type=RULE时使用）
    */
    
    @ApiModelProperty("实体集筛选规则code（trigger_entity_set_type=RULE时使用）")
    @TableField("trigger_entity_rule_code")
    private String triggerEntityRuleCode;

    /**
     * 实体集关系code（trigger_entity_set_type=RELATION时使用）
     */

    @ApiModelProperty("实体集关系code（trigger_entity_set_type=RELATION时使用）")
    @TableField("trigger_entity_relation_code")
    private String triggerEntityRelationCode;

    /**
     * 根据事件类型定义，属性、服务、关系等的编码（面code：面属性code）
    */
    
    @ApiModelProperty("根据事件类型定义，属性、服务、关系等的编码（面code#面属性code）")
    @TableField("trigger_member_code")
    private String triggerMemberCode;

    /**
     * 根据事件类型定义，属性、服务、关系等的名称（面名称：面属性名称）
     */

    @ApiModelProperty("根据事件类型定义，属性、服务、关系等的名称（面名称：面属性名称）")
    @TableField("trigger_member_name")
    private String triggerMemberName;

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
    @TableField(value = "subscriber_entity_set", typeHandler = JacksonTypeHandler.class)
    private List<String> subscriberEntitySet;

    /**
     * 事件源实体名称集（subscriber_entity_set_type=STATIC时使用）
     */

    @ApiModelProperty("事件源实体名称集（subscriber_entity_set_type=STATIC时使用）")
    @TableField(value = "subscriber_entity_name_set", typeHandler = JacksonTypeHandler.class)
    private List<String> subscriberEntityNameSet;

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

}