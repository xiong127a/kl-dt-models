package com.zb.kl.busi.digital_thread.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.zb.kl.kldtcommons.enums.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * @author: guo hao
 * @date: 2024/1/18 16:35
 * @description: 数字线程实例 entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("digital_thread_instance")
public class DigitalThreadInstanceEntity extends InstanceEntity {

    private static final long serialVersionUID = 4523459870481737780L;

    /**
     * 数字线程 code
     */
    @JsonProperty("processDefinitionCode")
    private Long digitalThreadCode;

    /**
     * 数字线程版本
     */
    @JsonProperty("processDefinitionVersion")
    private Integer digitalThreadVersion;

    /**
     * 运行类型
     */
    @JsonProperty("execType")
    private RunningTypeEnum runningType;

    /**
     * 历史状态 json
     */
    private String stateHistory;

    /**
     * 容错标识
     */
    private FlagEnum recovery;

    /**
     * 运行次数
     */
    private Integer runTimes;

    /**
     * 失败策略
     */
    private FailureStrategyEnum failureStrategy;

    /**
     * 通知策略
     */
    @JsonProperty("warningType")
    private NoticeStrategyEnum noticeStrategy;

    /**
     * 告警组 id
     */
    private Integer warningGroupId;

    /**
     * 实例优先级
     */
    @JsonProperty("processInstancePriority")
    private PriorityEnum instancePriority;

    /**
     * 依赖模式
     */
    @JsonProperty("taskDependType")
    private DependentTypeEnum dependentType;

    /**
     * 租户 code
     */
    private String tenantCode;

}
