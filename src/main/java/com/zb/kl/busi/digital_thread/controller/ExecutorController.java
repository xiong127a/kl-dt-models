package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.kldtcommons.enums.*;
import com.zb.kl.busi.digital_thread.service.IExecutorService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.exception.GlobalException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: guo hao
 * @date: 2024/1/25 17:04
 * @description: 执行器 controller
 */
@Slf4j
@Api(tags = "执行器")
@RestController
@RequestMapping("/executor")
@RequiredArgsConstructor
public class ExecutorController {

    private final IExecutorService executorService;

    @ApiOperation(value = "发布/撤销数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "releaseState", value = "发布/撤销状态", paramType = "query", dataType = "String")
    })
    @PostMapping("/releaseDigitalThread")
    public APIResponse<Object> releaseDigitalThread(@RequestParam("projectCode") Long projectCode,
                                                    @RequestParam("code") Long code,
                                                    @RequestParam("releaseState") LineStateEnum releaseState) {
        log.info("enter DigitalThreadController.releaseDigitalThread()");

        switch (releaseState) {
            case ON_LINE:
                //发布
                this.executorService.releaseDigitalThread(projectCode, code);
                break;
            case OFF_LINE:
                //撤销
                this.executorService.revokeDigitalThread(projectCode, code);
                break;
            default:
                throw new GlobalException(ResponseEnum.DATA_INVALID, releaseState);
        }

        return APIResponse.success();
    }

    @ApiOperation(value = "上线数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "processDefinitionCode", value = "数字线程 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "failureStrategy", value = "失败策略", paramType = "query", dataType = "FailureStrategyEnum"),
            @ApiImplicitParam(name = "scheduleTime", value = "定时任务时间", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "testFlag", value = "测试标识 0: 否; 1: 是", paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "warningType", value = "通知策略", paramType = "query", dataType = "NoticeStrategyEnum"),
            @ApiImplicitParam(name = "startNodeList", value = "开始节点集合", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "expectedParallelismNumber", value = "自定义并行度", paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "startParams", value = "启动参数", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "timeout", value = "超时时间", paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "version", value = "数字线程版本", paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "execType", value = "运行类型", paramType = "query", dataType = "RunningTypeEnum"),
            @ApiImplicitParam(name = "taskDependType", value = "依赖模式", paramType = "query", dataType = "DependentTypeEnum"),
            @ApiImplicitParam(name = "processInstancePriority", value = "实例优先级", paramType = "query", dataType = "PriorityEnum"),
            @ApiImplicitParam(name = "workerGroup", value = "worker 分组", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "warningGroupId", value = "warning group id", paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "tenantCode", value = "租户 code", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "environmentCode", value = "环境 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "dryRun", value = "空跑标识 0: 否; 1: 是", paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "executionOrder", value = "执行顺序", paramType = "query", dataType = "ExecutionOrder"),
            @ApiImplicitParam(name = "runMode", value = "运行模式", paramType = "query", dataType = "RunModeEnum"),
            @ApiImplicitParam(name = "complementDependentMode", value = "补数依赖的类型", paramType = "query", dataType = "ComplementDependentMode"),
            @ApiImplicitParam(name = "allLevelDependent", value = "ALL_LEVEL_DEPENDENT", paramType = "query", dataType = "boolean")
    })
    @PostMapping("/onlineDigitalThread")
    public APIResponse<Object> onlineDigitalThread(@RequestParam("projectCode") Long projectCode,
                                                   @RequestParam("processDefinitionCode") Long digitalThreadCode,
                                                   @RequestParam(value = "failureStrategy", required = false) FailureStrategyEnum failureStrategy,
                                                   @RequestParam(value = "scheduleTime", required = false) String scheduleTime,
                                                   @RequestParam(value = "testFlag", defaultValue = "0", required = false) Integer testFlag,
                                                   @RequestParam(value = "warningType", required = false) NoticeStrategyEnum noticeStrategy,
                                                   @RequestParam(value = "startNodeList", required = false) String startNodeList,
                                                   @RequestParam(value = "expectedParallelismNumber", required = false) Integer expectedParallelismNumber,
                                                   @RequestParam(value = "startParams", required = false) String startParams,
                                                   @RequestParam(value = "timeout", required = false) Integer timeout,
                                                   @RequestParam(value = "version", required = false) Integer digitalThreadVersion,
                                                   @RequestParam(value = "execType", required = false) RunningTypeEnum runningType,
                                                   @RequestParam(value = "taskDependType", required = false) DependentTypeEnum dependentType,
                                                   @RequestParam(value = "processInstancePriority", required = false) PriorityEnum instancePriority,
                                                   @RequestParam(value = "workerGroup", required = false, defaultValue = "default") String workerGroup,
                                                   @RequestParam(value = "warningGroupId", required = false) Integer warningGroupId,
                                                   @RequestParam(value = "tenantCode", required = false, defaultValue = "default") String tenantCode,
                                                   @RequestParam(value = "environmentCode", required = false, defaultValue = "-1") Long environmentCode,
                                                   @RequestParam(value = "dryRun", required = false, defaultValue = "0") Integer dryRun,
                                                   @RequestParam(value = "executionOrder", required = false) ExecutionOrder executionOrder,
                                                   @RequestParam(value = "runMode", required = false) RunModeEnum runModeEnum,
                                                   @RequestParam(value = "complementDependentMode", required = false) ComplementDependentMode complementDependentMode,
                                                   @RequestParam(value = "allLevelDependent", required = false, defaultValue = "false") boolean allLevelDependent) {
        log.info("enter DigitalThreadController.onlineDigitalThread()");

        if (ObjectUtils.isEmpty(complementDependentMode)) {
            complementDependentMode = ComplementDependentMode.OFF_MODE;
        }

        this.executorService.onlineDigitalThread(projectCode, digitalThreadCode, digitalThreadVersion, failureStrategy,
                scheduleTime, testFlag, noticeStrategy, startNodeList, expectedParallelismNumber, startParams, timeout,
                runningType, dependentType, instancePriority, workerGroup, warningGroupId, tenantCode, environmentCode,
                dryRun, executionOrder, runModeEnum, complementDependentMode, allLevelDependent);

        return APIResponse.success();
    }

    @ApiOperation(value = "下线数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "code", paramType = "query", dataType = "Long")
    })
    @PostMapping("/offlineDigitalThread")
    public APIResponse<Object> offlineDigitalThread(@RequestParam("projectCode") Long projectCode,
                                                    @RequestParam("code") Long code) {
        log.info("enter DigitalThreadController.offlineDigitalThread()");

        this.executorService.offlineDigitalThread(projectCode, code);

        return APIResponse.success();
    }

}
