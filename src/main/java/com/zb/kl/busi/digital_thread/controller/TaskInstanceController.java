package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.busi.digital_thread.entity.TaskInstanceEntity;
import com.zb.kl.busi.digital_thread.enums.ExecutionStateEnum;
import com.zb.kl.busi.digital_thread.service.ITaskInstanceService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.util.DateTimeUtil;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * @author: guo hao
 * @date: 2024/1/24 17:45
 * @description: 任务实例 controller
 */
@Slf4j
@Api(tags = "任务实例")
@RestController
@RequestMapping("/taskInstance")
@RequiredArgsConstructor
public class TaskInstanceController extends BaseController {

    private final ITaskInstanceService taskInstanceService;

    @ApiOperation(value = "分页查询任务实例")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageNo", value = "当前页（默认 1）", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageSize", value = "页面大小（默认 10）", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "processInstanceId", value = "数字线程实例 id", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "processInstanceName", value = "数字线程实例名称", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "taskCode", value = "任务 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "searchVal", value = "任务名称", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "executorName", value = "执行用户", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "host", value = "主机", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "stateType", value = "状态", paramType = "query", dataType = "ExecutionStateEnum"),
            @ApiImplicitParam(name = "startDate", value = "开始时间", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "endDate", value = "结束时间", paramType = "query", dataType = "String")
    })
    @PostMapping("/listTaskInstancePage")
    public APIResponse<PageInfo<TaskInstanceEntity>> listTaskInstancePage(@RequestParam("projectCode") Long projectCode,
                                                                          @RequestParam("pageNo") Long currentPage,
                                                                          @RequestParam("pageSize") Long pageSize,
                                                                          @RequestParam(value = "processInstanceId", required = false) Long digitalThreadInstanceId,
                                                                          @RequestParam(value = "processInstanceName", required = false) String digitalThreadInstanceName,
                                                                          @RequestParam(value = "taskCode", required = false) Long taskCode,
                                                                          @RequestParam(value = "searchVal", required = false) String name,
                                                                          @RequestParam(value = "executorName", required = false) String executorName,
                                                                          @RequestParam(value = "host", required = false) String host,
                                                                          @RequestParam(value = "state", required = false) ExecutionStateEnum state,
                                                                          @RequestParam(value = "startDate", required = false) String startTime,
                                                                          @RequestParam(value = "endDate", required = false) String endTime) {
        log.info("enter TaskInstanceController.listTaskInstancePage()");

        if (!this.checkTimeFrameParams(startTime, endTime)) {
            startTime = DateTimeUtil.generateTimestamp(LocalDateTime.of(LocalDate.now(), LocalTime.MIN), DateTimeUtil.FORMATTER_0);
            endTime = DateTimeUtil.generateTimestamp(LocalDateTime.of(LocalDate.now(), LocalTime.MAX), DateTimeUtil.FORMATTER_0);
        }

        return APIResponse.success(this.taskInstanceService.listTaskInstancePage(projectCode, currentPage, pageSize, digitalThreadInstanceId,
                digitalThreadInstanceName, taskCode, name, executorName, host, state, startTime, endTime));
    }

}
