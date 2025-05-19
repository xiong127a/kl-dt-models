package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.kldtcommons.enums.ExecutionStateEnum;
import com.zb.kl.busi.digital_thread.service.ITaskInstanceService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.util.DateTimeUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "任务实例")
@RestController
@RequestMapping("/taskInstance")
@RequiredArgsConstructor
public class TaskInstanceController extends BaseController {

    private final ITaskInstanceService taskInstanceService;

    @Operation(
            summary = "分页查询任务实例",
            description = "分页查询任务实例",
            parameters = {
                    @Parameter(name = "calculateCenterId", description = "孪生计算中心 id", required = true),
                    @Parameter(name = "pageNo", description = "当前页（默认 1）", required = true),
                    @Parameter(name = "pageSize", description = "页面大小（默认 10）", required = true),
                    @Parameter(name = "processInstanceId", description = "数字线程实例 id", required = false),
                    @Parameter(name = "processInstanceName", description = "数字线程实例名称", required = false),
                    @Parameter(name = "taskCode", description = "任务 code", required = false),
                    @Parameter(name = "searchVal", description = "任务名称", required = false),
                    @Parameter(name = "executorName", description = "执行用户", required = false),
                    @Parameter(name = "host", description = "主机", required = false),
                    @Parameter(name = "state", description = "状态", required = false),
                    @Parameter(name = "startDate", description = "开始时间", required = false),
                    @Parameter(name = "endDate", description = "结束时间", required = false)
            }
    )
    @PostMapping("/listTaskInstancePage")
    public APIResponse<Object> listTaskInstancePage(@RequestParam("calculateCenterId") Long calculateCenterId,
                                                      @RequestParam("pageNo") Integer currentPage,
                                                      @RequestParam("pageSize") Integer pageSize,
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

        return APIResponse.success(this.taskInstanceService.listTaskInstancePage(calculateCenterId, currentPage, pageSize, digitalThreadInstanceId,
                digitalThreadInstanceName, taskCode, name, executorName, host, state, startTime, endTime));
    }

}
