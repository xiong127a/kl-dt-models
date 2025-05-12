package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.busi.digital_thread.dto.DigitalThreadStartDTO;
import com.zb.kl.busi.digital_thread.service.IExecutorService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.common.enums.*;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.enums.ComplementDependentMode;
import com.zb.kl.kldtcommons.enums.ExecutionOrder;
import com.zb.kl.kldtcommons.enums.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

/**
 * @author: guo hao
 * @date: 2024/1/25 17:04
 * @description: 执行器 controller
 */
@Slf4j
@Tag(name = "执行器")
@RestController
@RequestMapping("/executor")
@RequiredArgsConstructor
public class ExecutorController {

    private final IExecutorService executorService;

    @Deprecated
    @Operation(
            summary = "发布/撤销数字线程",
            description = "发布/撤销数字线程",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = false),
                    @Parameter(name = "code", description = "code", required = false),
                    @Parameter(name = "releaseState", description = "发布/撤销状态", required = false)
            }
    )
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

    @Operation(
            summary = "上线数字线程",
            description = "上线数字线程",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = true),
                    @Parameter(name = "processDefinitionCode", description = "数字线程 code", required = true),
                    @Parameter(name = "failureStrategy", description = "失败策略", required = false, schema = @Schema(implementation = FailureStrategyEnum.class)),
                    @Parameter(name = "scheduleTime", description = "定时任务时间", required = false),
                    @Parameter(name = "testFlag", description = "测试标识 0: 否; 1: 是", required = false),
                    @Parameter(name = "warningType", description = "通知策略", required = false, schema = @Schema(implementation = NoticeStrategyEnum.class)),
                    @Parameter(name = "startNodeList", description = "开始节点集合", required = false),
                    @Parameter(name = "expectedParallelismNumber", description = "自定义并行度", required = false),
                    @Parameter(name = "startParams", description = "启动参数", required = false),
                    @Parameter(name = "timeout", description = "超时时间", required = false),
                    @Parameter(name = "version", description = "数字线程版本", required = false),
                    @Parameter(name = "execType", description = "运行类型", required = false, schema = @Schema(implementation = RunningTypeEnum.class)),
                    @Parameter(name = "taskDependType", description = "依赖模式", required = false, schema = @Schema(implementation = DependentTypeEnum.class)),
                    @Parameter(name = "processInstancePriority", description = "实例优先级", required = false, schema = @Schema(implementation = PriorityEnum.class)),
                    @Parameter(name = "workerGroup", description = "worker 分组", required = false),
                    @Parameter(name = "warningGroupId", description = "warning group id", required = false),
                    @Parameter(name = "tenantCode", description = "租户 code", required = false),
                    @Parameter(name = "environmentCode", description = "环境 code", required = false),
                    @Parameter(name = "dryRun", description = "空跑标识 0: 否; 1: 是", required = false),
                    @Parameter(name = "executionOrder", description = "执行顺序", required = false, schema = @Schema(implementation = ExecutionOrder.class)),
                    @Parameter(name = "runMode", description = "运行模式", required = false, schema = @Schema(implementation = RunModeEnum.class)),
                    @Parameter(name = "complementDependentMode", description = "补数依赖的类型", required = false, schema = @Schema(implementation = ComplementDependentMode.class)),
                    @Parameter(name = "allLevelDependent", description = "ALL_LEVEL_DEPENDENT", required = false)
            }
    )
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

        return this.executorService.onlineDigitalThread(projectCode, digitalThreadCode, digitalThreadVersion, failureStrategy,
                scheduleTime, testFlag, noticeStrategy, startNodeList, expectedParallelismNumber, startParams, timeout,
                runningType, dependentType, instancePriority, workerGroup, warningGroupId, tenantCode, environmentCode,
                dryRun, executionOrder, runModeEnum, complementDependentMode, allLevelDependent);

    }

    /**
     * 执行数字线程
     * execute process instance
     *
     * @param projectCode project code
     * @param processDefinitionCode process definition code
     * @param scheduleTime schedule time when CommandType is COMPLEMENT_DATA  there are two ways to transfer parameters 1.date range, for example:{"complementStartDate":"2022-01-01 12:12:12","complementEndDate":"2022-01-6 12:12:12"} 2.manual input,  for example:{"complementScheduleDateList":"2022-01-01 00:00:00,2022-01-02 12:12:12,2022-01-03 12:12:12"}
     * @param failureStrategy failure strategy
     * @param startNodeList start nodes list
     * @param taskDependType task depend type
     * @param execType execute type
     * @param warningType warning type
     * @param warningGroupId warning group id
     * @param runMode run mode
     * @param processInstancePriority process instance priority
     * @param workerGroup worker group
     * @param timeout timeout
     * @param expectedParallelismNumber the expected parallelism number when execute complement in parallel mode
     * @param testFlag testFlag
     * @param executionOrder complement data in some kind of order
     * @return start process result code
     */
    @Operation(summary = "执行数字线程", description = "执行数字线程")
    @Parameters({
            @Parameter(name = "processDefinitionCode", description = "PROCESS_DEFINITION_CODE", required = true, schema = @Schema(implementation = Long.class), example = "100"),
            @Parameter(name = "scheduleTime", description = "SCHEDULE_TIME", required = true, schema = @Schema(implementation = String.class), example = "2022-04-06 00:00:00,2022-04-06 00:00:00"),
            @Parameter(name = "failureStrategy", description = "FAILURE_STRATEGY", required = true, schema = @Schema(implementation = FailureStrategy.class)),
            @Parameter(name = "startNodeList", description = "START_NODE_LIST", schema = @Schema(implementation = String.class)),
            @Parameter(name = "taskDependType", description = "TASK_DEPEND_TYPE", schema = @Schema(implementation = TaskDependType.class)),
            @Parameter(name = "execType", description = "COMMAND_TYPE", schema = @Schema(implementation = CommandType.class)),
            @Parameter(name = "warningType", description = "WARNING_TYPE", required = true, schema = @Schema(implementation = WarningType.class)),
            @Parameter(name = "warningGroupId", description = "WARNING_GROUP_ID", schema = @Schema(implementation = int.class, example = "100")),
            @Parameter(name = "runMode", description = "RUN_MODE", schema = @Schema(implementation = RunMode.class)),
            @Parameter(name = "processInstancePriority", description = "PROCESS_INSTANCE_PRIORITY", required = true, schema = @Schema(implementation = Priority.class)),
            @Parameter(name = "workerGroup", description = "WORKER_GROUP", schema = @Schema(implementation = String.class, example = "default")),
            @Parameter(name = "tenantCode", description = "TENANT_CODE", schema = @Schema(implementation = String.class, example = "default")),
            @Parameter(name = "environmentCode", description = "ENVIRONMENT_CODE", schema = @Schema(implementation = Long.class, example = "-1")),
            @Parameter(name = "timeout", description = "TIMEOUT", schema = @Schema(implementation = int.class, example = "100")),
            @Parameter(name = "expectedParallelismNumber", description = "EXPECTED_PARALLELISM_NUMBER", schema = @Schema(implementation = int.class, example = "8")),
            @Parameter(name = "dryRun", description = "DRY_RUN", schema = @Schema(implementation = int.class, example = "0")),
            @Parameter(name = "testFlag", description = "TEST_FLAG", schema = @Schema(implementation = int.class, example = "0")),
            @Parameter(name = "complementDependentMode", description = "COMPLEMENT_DEPENDENT_MODE", schema = @Schema(implementation = ComplementDependentMode.class)),
            @Parameter(name = "allLevelDependent", description = "ALL_LEVEL_DEPENDENT", schema = @Schema(implementation = boolean.class, example = "false")),
            @Parameter(name = "executionOrder", description = "EXECUTION_ORDER", schema = @Schema(implementation = ExecutionOrder.class))
    })
    @PostMapping(value = "startProcessInstance")
    public APIResponse<Object> startProcessInstance(
                                       @Parameter(name = "projectCode", required = true) long projectCode,
                                       @RequestParam(value = "processDefinitionCode") long processDefinitionCode,
                                       @RequestParam(value = "scheduleTime") String scheduleTime,
                                       @RequestParam(value = "failureStrategy") FailureStrategy failureStrategy,
                                       @RequestParam(value = "startNodeList", required = false) String startNodeList,
                                       @RequestParam(value = "taskDependType", required = false) TaskDependType taskDependType,
                                       @RequestParam(value = "execType", required = false) CommandType execType,
                                       @RequestParam(value = "warningType") WarningType warningType,
                                       @RequestParam(value = "warningGroupId", required = false) Integer warningGroupId,
                                       @RequestParam(value = "runMode", required = false) RunMode runMode,
                                       @RequestParam(value = "processInstancePriority", required = false) Priority processInstancePriority,
                                       @RequestParam(value = "workerGroup", required = false, defaultValue = "default") String workerGroup,
                                       @RequestParam(value = "tenantCode", required = false, defaultValue = "default") String tenantCode,
                                       @RequestParam(value = "environmentCode", required = false, defaultValue = "-1") Long environmentCode,
                                       @RequestParam(value = "timeout", required = false) Integer timeout,
                                       @RequestParam(value = "startParams", required = false) String startParams,
                                       @RequestParam(value = "expectedParallelismNumber", required = false) Integer expectedParallelismNumber,
                                       @RequestParam(value = "dryRun", defaultValue = "0", required = false) int dryRun,
                                       @RequestParam(value = "testFlag", defaultValue = "0") int testFlag,
                                       @RequestParam(value = "complementDependentMode", required = false) ComplementDependentMode complementDependentMode,
                                       @RequestParam(value = "version", required = false) Integer version,
                                       @RequestParam(value = "allLevelDependent", required = false, defaultValue = "false") boolean allLevelDependent,
                                       @RequestParam(value = "executionOrder", required = false) ExecutionOrder executionOrder) {

        log.info("enter DigitalThreadController.offlineDigitalThread()");
        /**
         * 执行时不往DS传版本号,不传版本号时DS会查最新版本号运行
         * 因为DS中一直只会存一份版本号,智平台撤销发布数字线程后会删除DS工作流，再发布时版本号又从1开始
         * 只要不在DS中编辑工作流版本号会一直是1
         */
        version = null;
        return this.executorService.startProcessInstance(projectCode, processDefinitionCode,
                scheduleTime, execType, failureStrategy,
                startNodeList, taskDependType, warningType, warningGroupId, runMode, processInstancePriority,
                workerGroup, tenantCode, environmentCode, timeout, startParams, expectedParallelismNumber, dryRun,
                testFlag, complementDependentMode, version, allLevelDependent, executionOrder);

    }

    @Operation(summary = "通过数字线程code执行数字线程", description = "通过数字线程code执行数字线程")
    @PostMapping(value = "startDigitalThreadByCode")
    public APIResponse<Object> startDigitalThreadByCode(@RequestBody DigitalThreadStartDTO request){
        return this.executorService.startDigitalThreadByCode(request);
    }

    @Operation(
            summary = "下线数字线程",
            description = "下线数字线程",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = true),
                    @Parameter(name = "code", description = "code", required = true)
            }
    )
    @PostMapping("/offlineDigitalThread")
    public APIResponse<Object> offlineDigitalThread(@RequestParam("projectCode") Long projectCode,
                                                    @RequestParam("code") Long code) {
        log.info("enter DigitalThreadController.offlineDigitalThread()");

        this.executorService.offlineDigitalThread(projectCode, code);

        return APIResponse.success();
    }

}
