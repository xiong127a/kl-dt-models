package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digital_thread.entity.TaskEntity;
import com.zb.kl.busi.digital_thread.entity.TaskLogEntity;
import com.zb.kl.common.PageInfo;

import java.util.List;
import java.util.Set;

/**
 * @author: guo hao
 * @date: 2024/1/11 15:46
 * @description: 任务 service
 */
public interface ITaskService extends IService<TaskEntity> {

    /**
     * 分页查询任务
     * @param projectCode
     * @param currentPage
     * @param pageSize
     * @param taskName
     * @param taskType
     * @return
     */
    PageInfo<TaskEntity> listTaskPage(Long projectCode, Long currentPage, Long pageSize, String taskName, String taskType);

    /**
     * 根据任务 code 获取详情
     * @param projectCode
     * @param code
     * @return
     */
    TaskEntity getTask(Long projectCode, Long code);

    /**
     * 新增任务
     * @param projectCode
     * @param digitalThreadCode
     * @param upstreamTaskCodes
     * @param taskDefinitionJson
     */
    void addTask(Long projectCode, Long digitalThreadCode, String upstreamTaskCodes, String taskDefinitionJson);

    /**
     * 删除任务
     * @param projectCode
     * @param code
     */
    void deleteTask(Long projectCode, Long code);

    /**
     * 更新任务
     * @param projectCode
     * @param code
     * @param taskDefinitionJson
     * @param upstreamTaskCodes
     */
    void updateTask(Long projectCode, Long code, String taskDefinitionJson, String upstreamTaskCodes);

    /**
     * 批量保存或更新任务
     * @param userId
     * @param username
     * @param projectCode
     * @param tasks
     */
    void saveOrUpdateTaskBatch(Long userId, String username, Long projectCode, List<TaskEntity> tasks);

    /**
     * 根据任务 codes 批量删除任务
     * @param codes
     */
    void deleteTaskByCodes(Set<Long> codes);

    /**
     * 批量保存
     * @param tasks
     * @param taskLogs
     */
    void saveBatch(List<TaskEntity> tasks, List<TaskLogEntity> taskLogs);

    /**
     * 自动生成 code
     * @param number 数量
     * @return
     */
    List<Long> generateCodes(Integer number);

}
