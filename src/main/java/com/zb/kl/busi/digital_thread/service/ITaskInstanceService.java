package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digital_thread.entity.TaskInstanceEntity;
import com.zb.kl.busi.digital_thread.enums.ExecutionStateEnum;
import com.zb.kl.common.PageInfo;

/**
 * @author: guo hao
 * @date: 2024/1/24 17:23
 * @description: 任务实例 service
 */
public interface ITaskInstanceService extends IService<TaskInstanceEntity> {

    /**
     * 分页查询任务实例
     * @param projectCode
     * @param currentPage
     * @param pageSize
     * @param digitalThreadInstanceId
     * @param digitalThreadInstanceName
     * @param taskCode
     * @param name
     * @param executorName
     * @param host
     * @param state
     * @param startTime
     * @param endTime
     * @return
     */
    PageInfo<TaskInstanceEntity> listTaskInstancePage(Long projectCode, Long currentPage, Long pageSize, Long digitalThreadInstanceId,
                                                      String digitalThreadInstanceName, Long taskCode,String name, String executorName,
                                                      String host, ExecutionStateEnum state, String startTime, String endTime);

}
