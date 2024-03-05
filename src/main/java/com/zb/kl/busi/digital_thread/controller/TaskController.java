package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.busi.digital_thread.entity.TaskEntity;
import com.zb.kl.busi.digital_thread.service.ITaskService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * @author: guo hao
 * @date: 2024/1/16 14:32
 * @description: 任务 controller
 */
@Slf4j
@Api(tags = "任务编排")
@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
public class TaskController {

    private final ITaskService taskService;

    @ApiOperation(value = "任务编排")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageNo", value = "当前页", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageSize", value = "页面大小", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "searchTaskName", value = "任务名称", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "taskType", value = "任务类型", paramType = "query", dataType = "String")
    })
    @PostMapping("/listTaskPage")
    public APIResponse<PageInfo<TaskEntity>> listTaskPage(@RequestParam("projectCode") Long projectCode,
                                                          @RequestParam("pageNo") Long currentPage,
                                                          @RequestParam("pageSize") Long pageSize,
                                                          @RequestParam(value = "searchTaskName", required = false) String taskName,
                                                          @RequestParam(value = "taskType", required = false) String taskType) {
        log.info("enter TaskController.listTaskPage()");

        return APIResponse.success(this.taskService.listTaskPage(projectCode, currentPage, pageSize, taskName, taskType));
    }

    @ApiOperation(value = "任务详情")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "任务 code", paramType = "query", dataType = "Long")
    })
    @PostMapping("/getTask")
    public APIResponse<Object> getTask(@RequestParam("projectCode") Long projectCode,
                                       @RequestParam("code") Long code) {
        log.info("enter TaskController.getTask()");

        return APIResponse.success(this.taskService.getTask(projectCode, code));
    }

    @ApiOperation(value = "新增任务")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "processDefinitionCode", value = "数字线程 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "upstreamCodes", value = "上游任务 codes", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "taskDefinitionJsonObj", value = "任务定义 json", paramType = "query", dataType = "String")
    })
    @PostMapping("/addTask")
    public APIResponse<Object> addTask(@RequestParam("projectCode") Long projectCode,
                                       @RequestParam("processDefinitionCode") Long digitalThreadCode,
                                       @RequestParam("upstreamCodes") String upstreamTaskCodes,
                                       @RequestParam("taskDefinitionJsonObj") String taskDefinitionJson) {
        log.info("enter TaskController.addTask()");

        this.taskService.addTask(projectCode, digitalThreadCode, upstreamTaskCodes, taskDefinitionJson);

        return APIResponse.success();
    }

    @ApiOperation(value = "删除任务")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "任务 code", paramType = "query", dataType = "Long")
    })
    @PostMapping("/deleteTask")
    public APIResponse<Object> deleteTask(@RequestParam("projectCode") Long projectCode,
                                          @RequestParam("code") Long code) {
        log.info("enter TaskController.deleteTask()");

        this.taskService.deleteTask(projectCode, code);

        return APIResponse.success();
    }

    @ApiOperation(value = "更新任务")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "任务 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "taskDefinitionJsonObj", value = "任务定义 json", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "upstreamCodes", value = "上游任务 codes（逗号分隔）", paramType = "query", dataType = "String")
    })
    @PostMapping("/updateTask")
    public APIResponse<Object> updateTask(@RequestParam("projectCode") Long projectCode,
                                          @RequestParam("code") Long code,
                                          @RequestParam("taskDefinitionJsonObj") String taskDefinitionJson,
                                          @RequestParam(value = "upstreamCodes", required = false) String upstreamTaskCodes) {
        log.info("enter TaskController.updateTask()");

        this.taskService.updateTask(projectCode, code, taskDefinitionJson, upstreamTaskCodes);

        return APIResponse.success();
    }

    @ApiOperation(value = "自动生成 code")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "genNum", value = "code 数量", paramType = "query", dataType = "Integer")
    })
    @PostMapping("/generateCodes")
    public APIResponse<Object> generateCodes(@RequestParam("genNum") Integer number) {
        log.info("enter TaskController.generateCodes()");

        return APIResponse.success(taskService.generateCodes(number));
    }

}
