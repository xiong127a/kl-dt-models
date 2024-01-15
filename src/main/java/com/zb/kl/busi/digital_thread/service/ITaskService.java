package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digital_thread.entity.TaskEntity;

import java.util.List;
import java.util.Set;

/**
 * @author: guo hao
 * @date: 2024/1/11 15:46
 * @description: 任务 service
 */
public interface ITaskService extends IService<TaskEntity> {

    /**
     * 批量保存或更新任务
     * @param userId
     * @param projectCode
     * @param tasks
     */
    void saveOrUpdateTaskBatch(Long userId, Long projectCode, List<TaskEntity> tasks);

    /**
     * 删除任务
     * @param projectCode
     * @param code
     */
    void deleteTask(Long projectCode, Long code);

    /**
     * 根据任务 codes 批量删除任务
     * @param codes
     */
    void deleteTaskByCodes(Set<Long> codes);

}
