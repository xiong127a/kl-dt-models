package com.zb.kl.busi.digital_thread.service;

import com.zb.kl.busi.digital_thread.dto.DigitalThreadStartDTO;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.enums.*;
import com.zb.kl.kldtcommons.enums.*;
import com.zb.kl.kldtcommons.enums.ComplementDependentMode;
import com.zb.kl.kldtcommons.enums.ExecutionOrder;
import com.zb.kl.kldtcommons.utils.response.Response;

/**
 * @author: guo hao
 * @date: 2024/1/25 17:00
 * @description: 执行器 service
 */
public interface IExecutorService {

    /**
     * 发布数字线程：该接口已不用
     * @param projectCode
     * @param digitalThreadCode
     */
    @Deprecated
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
    APIResponse onlineDigitalThread(Long projectCode, Long digitalThreadCode, Integer digitalThreadVersion, FailureStrategyEnum failureStrategy,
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

    /**
     * 执行数字线程
     * @param projectCode
     * @param processDefinitionCode
     * @param scheduleTime
     * @param execType
     * @param failureStrategy
     * @param startNodeList
     * @param taskDependType
     * @param warningType
     * @param warningGroupId
     * @param runMode
     * @param processInstancePriority
     * @param workerGroup
     * @param tenantCode
     * @param environmentCode
     * @param timeout
     * @param expectedParallelismNumber
     * @param dryRun
     * @param testFlag
     * @param complementDependentMode
     * @param version
     * @param allLevelDependent
     * @param executionOrder
     */
    APIResponse startProcessInstance(long projectCode, long processDefinitionCode, String scheduleTime, CommandType execType, FailureStrategy failureStrategy, String startNodeList, TaskDependType taskDependType, WarningType warningType, Integer warningGroupId, RunMode runMode, Priority processInstancePriority, String workerGroup, String tenantCode, Long environmentCode, Integer timeout, String startParams, Integer expectedParallelismNumber, int dryRun, int testFlag, ComplementDependentMode complementDependentMode, Integer version, boolean allLevelDependent, ExecutionOrder executionOrder);


    /**
     * 使用twinCode初始化孪生体服务
     * @param twinCode
     * @return
     */
    Response<Object> initTwinServiceByTwinCode(String twinCode);
    Response<Object> initTwinServiceByTwinCodeV2(String twinCode);

    /**
     * 使用twinCode销毁孪生体服务
     * @param twinCode
     * @return
     */
    Response<Object> destroyTwinServiceByTwinCode(String twinCode);

    /**
     * 通过数字线程code执行数字线程
     * @param request
     * @return
     */
    APIResponse<Object> startDigitalThreadByCode(DigitalThreadStartDTO request);

}
