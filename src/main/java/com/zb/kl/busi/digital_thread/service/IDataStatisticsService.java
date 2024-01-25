package com.zb.kl.busi.digital_thread.service;

import com.zb.kl.busi.digital_thread.vo.InstanceStatisticsVo;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadStatisticsVo;

/**
 * @author: guo hao
 * @date: 2024/1/25 11:44
 * @description: 数据统计 service
 */
public interface IDataStatisticsService {

    /**
     * 获取数字线程统计
     * @param projectCode
     * @return
     */
    DigitalThreadStatisticsVo getDigitalThreadStatistics(Long projectCode);

    /**
     * 获取数字线程实例统计
     * @param projectCode
     * @param startTime
     * @param endTime
     * @return
     */
    InstanceStatisticsVo getDigitalThreadInstanceStatistics(Long projectCode, String startTime, String endTime);

    /**
     * 获取任务实例统计
     * @param projectCode
     * @param startTime
     * @param endTime
     * @return
     */
    InstanceStatisticsVo getTaskInstanceStatistics(Long projectCode, String startTime, String endTime);

}
