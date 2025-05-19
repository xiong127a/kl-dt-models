package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.busi.digital_thread.entity.TaskEntity;
import com.zb.kl.busi.digital_thread.service.ITaskService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * @author: guo hao
 * @date: 2024/1/16 14:32
 * @description: 任务 controller
 */
@Slf4j
@Tag(name = "任务编排")
@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
public class TaskController {

    private final ITaskService taskService;

    @Operation(
            summary = "任务编排",
            description = "任务编排",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = true),
                    @Parameter(name = "pageNo", description = "当前页", required = true),
                    @Parameter(name = "pageSize", description = "页面大小", required = true),
                    @Parameter(name = "searchTaskName", description = "任务名称", required = false),
                    @Parameter(name = "taskType", description = "任务类型", required = false)
            }
    )
    @PostMapping("/listTaskPage")
    public APIResponse<PageInfo<TaskEntity>> listTaskPage(@RequestParam("projectCode") Long projectCode,
                                                          @RequestParam("pageNo") Long currentPage,
                                                          @RequestParam("pageSize") Long pageSize,
                                                          @RequestParam(value = "searchTaskName", required = false) String taskName,
                                                          @RequestParam(value = "taskType", required = false) String taskType) {
        log.info("enter TaskController.listTaskPage()");

        return APIResponse.success(this.taskService.listTaskPage(projectCode, currentPage, pageSize, taskName, taskType));
    }

    @Operation(
            summary = "任务详情",
            description = "任务详情",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = true),
                    @Parameter(name = "code", description = "任务 code", required = true)
            }
    )
    @PostMapping("/getTask")
    public APIResponse<Object> getTask(@RequestParam("projectCode") Long projectCode,
                                       @RequestParam("code") Long code) {
        log.info("enter TaskController.getTask()");

        return APIResponse.success(this.taskService.getTask(projectCode, code));
    }

    @Operation(
            summary = "新增任务",
            description = "新增任务",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = true),
                    @Parameter(name = "processDefinitionCode", description = "数字线程 code", required = true),
                    @Parameter(name = "upstreamCodes", description = "上游任务 codes", required = true),
                    @Parameter(name = "taskDefinitionJsonObj", description = "任务定义 json", required = true)
            }
    )
    @PostMapping("/addTask")
    public APIResponse<Object> addTask(@RequestParam("projectCode") Long projectCode,
                                       @RequestParam("processDefinitionCode") Long digitalThreadCode,
                                       @RequestParam("upstreamCodes") String upstreamTaskCodes,
                                       @RequestParam("taskDefinitionJsonObj") String taskDefinitionJson) {
        log.info("enter TaskController.addTask()");

        this.taskService.addTask(projectCode, digitalThreadCode, upstreamTaskCodes, taskDefinitionJson);

        return APIResponse.success();
    }

    @Operation(
            summary = "删除任务",
            description = "删除任务",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = true),
                    @Parameter(name = "code", description = "任务 code", required = true)
            }
    )
    @PostMapping("/deleteTask")
    public APIResponse<Object> deleteTask(@RequestParam("projectCode") Long projectCode,
                                          @RequestParam("code") Long code) {
        log.info("enter TaskController.deleteTask()");

        this.taskService.deleteTask(projectCode, code);

        return APIResponse.success();
    }

    @Operation(
            summary = "更新任务",
            description = "更新任务",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = true),
                    @Parameter(name = "code", description = "任务 code", required = true),
                    @Parameter(name = "taskDefinitionJsonObj", description = "任务定义 json", required = true),
                    @Parameter(name = "upstreamCodes", description = "上游任务 codes（逗号分隔）", required = false)
            }
    )
    @PostMapping("/updateTask")
    public APIResponse<Object> updateTask(@RequestParam("projectCode") Long projectCode,
                                          @RequestParam("code") Long code,
                                          @RequestParam("taskDefinitionJsonObj") String taskDefinitionJson,
                                          @RequestParam(value = "upstreamCodes", required = false) String upstreamTaskCodes) {
        log.info("enter TaskController.updateTask()");

        this.taskService.updateTask(projectCode, code, taskDefinitionJson, upstreamTaskCodes);

        return APIResponse.success();
    }

    @Operation(
            summary = "自动生成 code",
            description = "自动生成 code",
            parameters = {
                    @Parameter(name = "genNum", description = "code 数量", required = true)
            }
    )
    @PostMapping("/generateCodes")
    public APIResponse<Object> generateCodes(@RequestParam("genNum") Integer number) {
        log.info("enter TaskController.generateCodes()");

        return APIResponse.success(taskService.generateCodes(number));
    }

}
