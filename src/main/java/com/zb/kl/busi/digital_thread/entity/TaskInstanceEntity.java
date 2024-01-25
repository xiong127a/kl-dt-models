package com.zb.kl.busi.digital_thread.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.zb.kl.busi.digital_thread.enums.TaskExecuteTypeEnum;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Date;

/**
 * @author: guo hao
 * @date: 2024/1/24 17:00
 * @description: 任务实例 entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("task_instance")
public class TaskInstanceEntity extends InstanceEntity {

    private static final long serialVersionUID = -7650094166888998824L;

    /**
     * 数字线程实例 id
     */
    @JsonProperty("processInstanceId")
    private Long digitalThreadInstanceId;

    /**
     * 数字线程实例名称
     */
    @JsonProperty("processInstanceName")
    private String digitalThreadInstanceName;

    /**
     * 任务 code
     */
    private Long taskCode;

    /**
     * 任务版本
     */
    @JsonProperty("taskDefinitionVersion")
    private Integer taskVersion;

    /**
     * 任务类型
     */
    private String taskType;

    /**
     * 任务执行类型 0: 批量; 1: 流
     */
    private TaskExecuteTypeEnum taskExecuteType;

    /**
     * 提交时间
     */
    private Date submitTime;

    /**
     * 实例在 host 上的执行路径
     */
    private String executePath;

    /**
     * 日志路径
     */
    private String logPath;

    /**
     * 重试次数
     */
    private Integer retryTimes;

    /**
     * 外部应用链接
     */
    private String appLink;

}
