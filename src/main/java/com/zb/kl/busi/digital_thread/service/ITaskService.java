package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digital_thread.entity.TaskEntity;

import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/1/11 15:46
 * @description: 任务 service
 */
public interface ITaskService extends IService<TaskEntity> {

    /**
     * 批量保存会更新任务
     * @param projectCode
     * @param userId
     * @param tasks
     */
    void saveOrUpdateTaskBatch(Long projectCode, Long userId, List<TaskEntity> tasks);

}
