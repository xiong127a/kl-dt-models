package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadInstanceEntity;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.enums.ExecutionStateEnum;
import com.zb.kl.common.PageInfo;

/**
 * @author: guo hao
 * @date: 2024/1/24 15:02
 * @description: 数字线程实例 service impl
 */
public interface IDigitalThreadInstanceService extends IService<DigitalThreadInstanceEntity> {

    /**
     * 分页查询数字线程实例
     * @param calculateCenterId
     * @param currentPage
     * @param pageSize
     * @param digitalThreadCode
     * @param digitalThreadInstanceName
     * @param executorName
     * @param host
     * @param state
     * @param startTime
     * @param endTime
     * @return
     */
    Object listDigitalThreadInstancePage(Long calculateCenterId, Integer currentPage, Integer pageSize,
                                                      Long digitalThreadCode, String digitalThreadInstanceName,
                                                      String executorName, String host, ExecutionStateEnum state,
                                                      String startTime, String endTime);

    /**
     * 删除数字线程实例
     * @param projectCode
     * @param id
     */
    void deleteDigitalThreadInstance(Long projectCode, Long id);

    /**
     * 批量删除数字线程实例
     * @param projectCode
     * @param ids
     */
    void batchDeleteDigitalThreadInstance(Long projectCode, String ids);

}
