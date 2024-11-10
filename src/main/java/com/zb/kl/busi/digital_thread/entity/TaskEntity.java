package com.zb.kl.busi.digital_thread.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zb.kl.kldtcommons.enums.*;
import com.zb.kl.util.StringDeserializer;
import com.zb.kl.util.StringSerializer;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.util.List;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/1/11 11:28
 * @description: 任务 entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("task_definition")
public class TaskEntity extends DefinitionEntity {

    @Serial
    private static final long serialVersionUID = -1074547581279216607L;

    /**
     * 任务类型
     */
    private String taskType;

    /**
     * 孪生体 id
     */
    private String twinBodyId;

    /**
     * 孪生体实体code
     */
    private String entityCode;

    /**
     * 数字系统id
     */
    private String digitalSystemId;

    /**
     * 数据源节点类型:MYSQL、KAFKA等,task_type为DIGITALSYSTEM 时使用
     */
    private String nodeType;

    /**
     * 孪生体服务名称
     */
    private String twinBodyServiceName;

    /**
     * 任务执行类型 0: 批量; 1: 流
     */
    private TaskExecuteTypeEnum taskExecuteType;

    /**
     * 任务优先级 0: 最高级; 1: 高级; 2: 中级; 3: 低级; 4: 最低级
     */
    private PriorityEnum taskPriority;

    /**
     * 缓存执行 0: 否; 1: 是
     */
    private FlagEnum isCache;

    /**
     * work 分组
     */
    private String workerGroup;

    /**
     * 环境 code
     */
    private Long environmentCode;

    /**
     * 任务组 id
     */
    private Integer taskGroupId;

    /**
     * 组内优先级
     */
    private Integer taskGroupPriority;

    /**
     * 失败重试次数
     */
    private Integer failRetryTimes;

    /**
     * 失败重试间隔
     */
    private Integer failRetryInterval;

    /**
     * 延时执行时间 单位：分钟
     */
    private Integer delayTime;

    /**
     * 超时时间 单位：分钟
     */
    private Integer timeout;

    /**
     * 超时告警 0: 关闭; 1: 打开
     */
    private TimeoutFlagEnum timeoutFlag;

    /**
     * 超时策略 0: 超时告警; 1: 超时失败
     */
    @JsonDeserialize(using = StringDeserializer.TimeoutNotifyStrategyEnumDeserializer.class)
    private TimeoutNotifyStrategyEnum timeoutNotifyStrategy;

    /**
     * 资源 ids 逗号分隔
     */
    private String resourceIds;

    /**
     * cpu 分配百分比
     */
    private Integer cpuQuota;

    /**
     * 最大内存
     */
    private Integer memoryMax;

    /**
     * 任务参数
     */
    @JsonSerialize(using = StringSerializer.StringJsonToObjectSerializer.class)
    @JsonDeserialize(using = StringDeserializer.ObjectToStringDeserializer.class)
    private String taskParams;

    /**
     * 数字线程 code
     */
    @TableField(exist = false)
    private Long processDefinitionCode;

    /**
     * 数字线程名称
     */
    @TableField(exist = false)
    private String processDefinitionName;

    /**
     * 数字线程版本
     */
    @TableField(exist = false)
    private Integer processDefinitionVersion;

    /**
     * 数字线程上下线状态
     */
    @TableField(exist = false)
    private LineStateEnum processReleaseState;

    /**
     * 上游任务节点
     */
    @TableField(exist = false)
    private Map<Long, String> upstreamTaskMap;

    /**
     * 数字线程任务关系列表
     */
    @TableField(exist = false)
    private List<DigitalThreadTaskRelationEntity> processTaskRelationList;

}
