package com.zb.kl.busi.digital_thread.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 任务定义表
 * @TableName task_definition
 */
@TableName(value ="task_definition")
@Data
public class TaskDefinition implements Serializable {
    /**
     * 主键 自增
     */
    @TableId
    private Long id;

    /**
     * 项目 code
     */
    private Long projectCode;

    /**
     * 创建者用户 id
     */
    private Long userId;

    /**
     * 创建者用户名
     */
    private String username;

    /**
     * code
     */
    private Long code;

    /**
     * 名称
     */
    private String name;

    /**
     * 当前版本
     */
    private Integer version;

    /**
     * 运行标志 0: 正常; 1: 禁止运行
     */
    private Integer flag;

    /**
     * 任务类型,孪生体-TWIN_BODY、实体-ENTITY、数字系统-DIGITALSYSTEM
     */
    private String taskType;

    /**
     * 孪生体 id（当 task_type 为 TWIN_BODY 时有效）
     */
    private String twinBodyId;

    /**
     * 实体code（当 task_type 为 ENTITY 时有效）
     */
    private String entityCode;

    /**
     * 数字系统id（当 task_type 为 DIGITALSYSTEM 时有效）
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
    private Integer taskExecuteType;

    /**
     * 任务优先级 0: 最高级; 1: 高级; 2: 中级; 3: 低级; 4: 最低级
     */
    private Integer taskPriority;

    /**
     * 缓存执行 0: 否; 1: 是
     */
    private Integer isCache;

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
    private Integer timeoutFlag;

    /**
     * 超时策略 0: 超时告警; 1: 超时失败
     */
    private Integer timeoutNotifyStrategy;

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
    private String taskParams;

    /**
     * 描述
     */
    private String description;

    /**
     * 逻辑删除 0: 未删除; 1: 已删除
     */
    private Integer deleteFlag;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        TaskDefinition other = (TaskDefinition) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getProjectCode() == null ? other.getProjectCode() == null : this.getProjectCode().equals(other.getProjectCode()))
            && (this.getUserId() == null ? other.getUserId() == null : this.getUserId().equals(other.getUserId()))
            && (this.getUsername() == null ? other.getUsername() == null : this.getUsername().equals(other.getUsername()))
            && (this.getCode() == null ? other.getCode() == null : this.getCode().equals(other.getCode()))
            && (this.getName() == null ? other.getName() == null : this.getName().equals(other.getName()))
            && (this.getVersion() == null ? other.getVersion() == null : this.getVersion().equals(other.getVersion()))
            && (this.getFlag() == null ? other.getFlag() == null : this.getFlag().equals(other.getFlag()))
            && (this.getTaskType() == null ? other.getTaskType() == null : this.getTaskType().equals(other.getTaskType()))
            && (this.getTwinBodyId() == null ? other.getTwinBodyId() == null : this.getTwinBodyId().equals(other.getTwinBodyId()))
            && (this.getTwinBodyServiceName() == null ? other.getTwinBodyServiceName() == null : this.getTwinBodyServiceName().equals(other.getTwinBodyServiceName()))
            && (this.getTaskExecuteType() == null ? other.getTaskExecuteType() == null : this.getTaskExecuteType().equals(other.getTaskExecuteType()))
            && (this.getTaskPriority() == null ? other.getTaskPriority() == null : this.getTaskPriority().equals(other.getTaskPriority()))
            && (this.getIsCache() == null ? other.getIsCache() == null : this.getIsCache().equals(other.getIsCache()))
            && (this.getWorkerGroup() == null ? other.getWorkerGroup() == null : this.getWorkerGroup().equals(other.getWorkerGroup()))
            && (this.getEnvironmentCode() == null ? other.getEnvironmentCode() == null : this.getEnvironmentCode().equals(other.getEnvironmentCode()))
            && (this.getTaskGroupId() == null ? other.getTaskGroupId() == null : this.getTaskGroupId().equals(other.getTaskGroupId()))
            && (this.getTaskGroupPriority() == null ? other.getTaskGroupPriority() == null : this.getTaskGroupPriority().equals(other.getTaskGroupPriority()))
            && (this.getFailRetryTimes() == null ? other.getFailRetryTimes() == null : this.getFailRetryTimes().equals(other.getFailRetryTimes()))
            && (this.getFailRetryInterval() == null ? other.getFailRetryInterval() == null : this.getFailRetryInterval().equals(other.getFailRetryInterval()))
            && (this.getDelayTime() == null ? other.getDelayTime() == null : this.getDelayTime().equals(other.getDelayTime()))
            && (this.getTimeout() == null ? other.getTimeout() == null : this.getTimeout().equals(other.getTimeout()))
            && (this.getTimeoutFlag() == null ? other.getTimeoutFlag() == null : this.getTimeoutFlag().equals(other.getTimeoutFlag()))
            && (this.getTimeoutNotifyStrategy() == null ? other.getTimeoutNotifyStrategy() == null : this.getTimeoutNotifyStrategy().equals(other.getTimeoutNotifyStrategy()))
            && (this.getResourceIds() == null ? other.getResourceIds() == null : this.getResourceIds().equals(other.getResourceIds()))
            && (this.getCpuQuota() == null ? other.getCpuQuota() == null : this.getCpuQuota().equals(other.getCpuQuota()))
            && (this.getMemoryMax() == null ? other.getMemoryMax() == null : this.getMemoryMax().equals(other.getMemoryMax()))
            && (this.getTaskParams() == null ? other.getTaskParams() == null : this.getTaskParams().equals(other.getTaskParams()))
            && (this.getDescription() == null ? other.getDescription() == null : this.getDescription().equals(other.getDescription()))
            && (this.getDeleteFlag() == null ? other.getDeleteFlag() == null : this.getDeleteFlag().equals(other.getDeleteFlag()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getProjectCode() == null) ? 0 : getProjectCode().hashCode());
        result = prime * result + ((getUserId() == null) ? 0 : getUserId().hashCode());
        result = prime * result + ((getUsername() == null) ? 0 : getUsername().hashCode());
        result = prime * result + ((getCode() == null) ? 0 : getCode().hashCode());
        result = prime * result + ((getName() == null) ? 0 : getName().hashCode());
        result = prime * result + ((getVersion() == null) ? 0 : getVersion().hashCode());
        result = prime * result + ((getFlag() == null) ? 0 : getFlag().hashCode());
        result = prime * result + ((getTaskType() == null) ? 0 : getTaskType().hashCode());
        result = prime * result + ((getTwinBodyId() == null) ? 0 : getTwinBodyId().hashCode());
        result = prime * result + ((getTwinBodyServiceName() == null) ? 0 : getTwinBodyServiceName().hashCode());
        result = prime * result + ((getTaskExecuteType() == null) ? 0 : getTaskExecuteType().hashCode());
        result = prime * result + ((getTaskPriority() == null) ? 0 : getTaskPriority().hashCode());
        result = prime * result + ((getIsCache() == null) ? 0 : getIsCache().hashCode());
        result = prime * result + ((getWorkerGroup() == null) ? 0 : getWorkerGroup().hashCode());
        result = prime * result + ((getEnvironmentCode() == null) ? 0 : getEnvironmentCode().hashCode());
        result = prime * result + ((getTaskGroupId() == null) ? 0 : getTaskGroupId().hashCode());
        result = prime * result + ((getTaskGroupPriority() == null) ? 0 : getTaskGroupPriority().hashCode());
        result = prime * result + ((getFailRetryTimes() == null) ? 0 : getFailRetryTimes().hashCode());
        result = prime * result + ((getFailRetryInterval() == null) ? 0 : getFailRetryInterval().hashCode());
        result = prime * result + ((getDelayTime() == null) ? 0 : getDelayTime().hashCode());
        result = prime * result + ((getTimeout() == null) ? 0 : getTimeout().hashCode());
        result = prime * result + ((getTimeoutFlag() == null) ? 0 : getTimeoutFlag().hashCode());
        result = prime * result + ((getTimeoutNotifyStrategy() == null) ? 0 : getTimeoutNotifyStrategy().hashCode());
        result = prime * result + ((getResourceIds() == null) ? 0 : getResourceIds().hashCode());
        result = prime * result + ((getCpuQuota() == null) ? 0 : getCpuQuota().hashCode());
        result = prime * result + ((getMemoryMax() == null) ? 0 : getMemoryMax().hashCode());
        result = prime * result + ((getTaskParams() == null) ? 0 : getTaskParams().hashCode());
        result = prime * result + ((getDescription() == null) ? 0 : getDescription().hashCode());
        result = prime * result + ((getDeleteFlag() == null) ? 0 : getDeleteFlag().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", projectCode=").append(projectCode);
        sb.append(", userId=").append(userId);
        sb.append(", username=").append(username);
        sb.append(", code=").append(code);
        sb.append(", name=").append(name);
        sb.append(", version=").append(version);
        sb.append(", flag=").append(flag);
        sb.append(", taskType=").append(taskType);
        sb.append(", twinBodyId=").append(twinBodyId);
        sb.append(", twinBodyServiceName=").append(twinBodyServiceName);
        sb.append(", taskExecuteType=").append(taskExecuteType);
        sb.append(", taskPriority=").append(taskPriority);
        sb.append(", isCache=").append(isCache);
        sb.append(", workerGroup=").append(workerGroup);
        sb.append(", environmentCode=").append(environmentCode);
        sb.append(", taskGroupId=").append(taskGroupId);
        sb.append(", taskGroupPriority=").append(taskGroupPriority);
        sb.append(", failRetryTimes=").append(failRetryTimes);
        sb.append(", failRetryInterval=").append(failRetryInterval);
        sb.append(", delayTime=").append(delayTime);
        sb.append(", timeout=").append(timeout);
        sb.append(", timeoutFlag=").append(timeoutFlag);
        sb.append(", timeoutNotifyStrategy=").append(timeoutNotifyStrategy);
        sb.append(", resourceIds=").append(resourceIds);
        sb.append(", cpuQuota=").append(cpuQuota);
        sb.append(", memoryMax=").append(memoryMax);
        sb.append(", taskParams=").append(taskParams);
        sb.append(", description=").append(description);
        sb.append(", deleteFlag=").append(deleteFlag);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", serialVersionUID=").append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }
}