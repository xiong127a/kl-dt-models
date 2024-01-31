package com.zb.kl.busi.digital_thread.service;

import com.zb.kl.kldtcommons.enums.*;

/**
 * @author: guo hao
 * @date: 2024/1/25 17:00
 * @description: 执行器 service
 */
public interface IExecutorService {

    /**
     * 发布数字线程
     * @param projectCode
     * @param digitalThreadCode
     */
    void releaseDigitalThread(Long projectCode, Long digitalThreadCode);

    /**
     * 撤销数字线程
     * @param projectCode
     * @param digitalThreadCode
     */
    void revokeDigitalThread(Long projectCode, Long digitalThreadCode);

    /**
     * 上线数字线程
     * @param projectCode
     * @param digitalThreadCode
     * @param failureStrategy
     * @param noticeStrategy
     * @param runningType
     * @param dependentType
     * @param instancePriority
     * @param workerGroup
     * @param tenantCode
     * @param environmentCode
     * @param testFlag
     * @param dryRun
     */
    void onlineDigitalThread(Long projectCode, Long digitalThreadCode, Integer digitalThreadVersion, FailureStrategyEnum failureStrategy,
                             String scheduleTime, Integer testFlag, NoticeStrategyEnum noticeStrategy, String startNodeList,
                             Integer expectedParallelismNumber, String startParams, Integer timeout,  RunningTypeEnum runningType,
                             DependentTypeEnum dependentType, PriorityEnum instancePriority, String workerGroup, Integer warningGroupId,
                             String tenantCode, Long environmentCode, Integer dryRun, ExecutionOrder executionOrder, RunModeEnum runModeEnum,
                             ComplementDependentMode complementDependentMode, boolean allLevelDependent);

    /**
     * 下线数字线程
     * @param projectCode
     * @param digitalThreadCode
     */
    void offlineDigitalThread(Long projectCode, Long digitalThreadCode);

}
