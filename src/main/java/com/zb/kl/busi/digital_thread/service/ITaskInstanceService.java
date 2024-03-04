package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digital_thread.entity.TaskInstanceEntity;
import com.zb.kl.kldtcommons.enums.ExecutionStateEnum;
import com.zb.kl.common.PageInfo;

/**
 * @author: guo hao
 * @date: 2024/1/24 17:23
 * @description: 任务实例 service
 */
public interface ITaskInstanceService extends IService<TaskInstanceEntity> {

    /**
     * 分页查询任务实例
     * @param calculateCenterId
     * @param currentPage
     * @param pageSize
     * @param digitalThreadInstanceId
     * @param digitalThreadInstanceName
     * @param taskCode
     * @param taskName
     * @param executorName
     * @param host
     * @param state
     * @param startTime
     * @param endTime
     * @return
     */
    Object listTaskInstancePage(Long calculateCenterId, Integer currentPage, Integer pageSize, Long digitalThreadInstanceId,
                                                      String digitalThreadInstanceName, Long taskCode,String taskName, String executorName,
                                                      String host, ExecutionStateEnum state, String startTime, String endTime);

}
