package com.zb.kl.busi.digital_thread.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Date;

/**
 * @author: guo hao
 * @date: 2024/1/12 9:25
 * @description: 任务日志 entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("task_definition_log")
public class TaskLogEntity extends TaskEntity {

    private static final long serialVersionUID = -5498474055277451881L;

    /**
     * 操作者用户 id
     */
    private Long operator;

    /**
     * 操作者用户名
     */
    private String modifyBy;

    /**
     * 操作时间
     */
    private Date operateTime;

    public TaskLogEntity(TaskEntity entity) {
        this.setProjectCode(entity.getProjectCode());
        this.setUserId(entity.getUserId());
        this.setUsername(entity.getUsername());
        this.setCode(entity.getCode());
        this.setName(entity.getName());
        this.setVersion(entity.getVersion());
        this.setFlag(entity.getFlag());
        this.setDescription(entity.getDescription());
        this.setTaskType(entity.getTaskType());
        this.setTwinBodyId(entity.getTwinBodyId());
        this.setTwinBodyServiceName(entity.getTwinBodyServiceName());
        this.setTaskExecuteType(entity.getTaskExecuteType());
        this.setTaskPriority(entity.getTaskPriority());
        this.setIsCache(entity.getIsCache());
        this.setWorkerGroup(entity.getWorkerGroup());
        this.setEnvironmentCode(entity.getEnvironmentCode());
        this.setTaskGroupId(entity.getTaskGroupId());
        this.setTaskGroupPriority(entity.getTaskGroupPriority());
        this.setFailRetryTimes(entity.getFailRetryTimes());
        this.setFailRetryInterval(entity.getFailRetryInterval());
        this.setDelayTime(entity.getDelayTime());
        this.setTimeout(entity.getTimeout());
        this.setTimeoutFlag(entity.getTimeoutFlag());
        this.setTimeoutNotifyStrategy(entity.getTimeoutNotifyStrategy());
        this.setResourceIds(entity.getResourceIds());
        this.setCpuQuota(entity.getCpuQuota());
        this.setMemoryMax(entity.getMemoryMax());
        this.setTaskParams(entity.getTaskParams());
    }
}
