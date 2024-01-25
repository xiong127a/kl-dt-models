package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.busi.digital_thread.enums.*;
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
                this.executorService.releaseDigitalThread(projectCode, code);
                break;
            case OFF_LINE:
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
            @ApiImplicitParam(name = "warningType", value = "通知策略", paramType = "query", dataType = "NoticeStrategyEnum"),
            @ApiImplicitParam(name = "execType", value = "运行类型", paramType = "query", dataType = "RunningTypeEnum"),
            @ApiImplicitParam(name = "taskDependType", value = "依赖模式", paramType = "query", dataType = "DependentTypeEnum"),
            @ApiImplicitParam(name = "processInstancePriority", value = "实例优先级", paramType = "query", dataType = "PriorityEnum"),
            @ApiImplicitParam(name = "workerGroup", value = "worker 分组", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "tenantCode", value = "租户 code", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "environmentCode", value = "环境 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "testFlag", value = "测试标识 0: 否; 1: 是", paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "dryRun", value = "空跑标识 0: 否; 1: 是", paramType = "query", dataType = "Integer")
    })
    @PostMapping("/onlineDigitalThread")
    public APIResponse<Object> onlineDigitalThread(@RequestParam("projectCode") Long projectCode,
                                                   @RequestParam("processDefinitionCode") Long digitalThreadCode,
                                                   @RequestParam("failureStrategy") FailureStrategyEnum failureStrategy,
                                                   @RequestParam("warningType") NoticeStrategyEnum noticeStrategy,
                                                   @RequestParam(value = "execType", required = false) RunningTypeEnum runningType,
                                                   @RequestParam(value = "taskDependType", required = false) DependentTypeEnum dependentType,
                                                   @RequestParam(value = "processInstancePriority") PriorityEnum instancePriority,
                                                   @RequestParam(value = "workerGroup", required = false) String workerGroup,
                                                   @RequestParam(value = "tenantCode", required = false) String tenantCode,
                                                   @RequestParam(value = "environmentCode", required = false) Long environmentCode,
                                                   @RequestParam("testFlag") Integer testFlag,
                                                   @RequestParam("dryRun") Integer dryRun) {
        log.info("enter DigitalThreadController.onlineDigitalThread()");

        this.executorService.onlineDigitalThread(projectCode, digitalThreadCode, failureStrategy, noticeStrategy, runningType,
                dependentType, instancePriority, workerGroup, tenantCode, environmentCode, testFlag, dryRun);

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
