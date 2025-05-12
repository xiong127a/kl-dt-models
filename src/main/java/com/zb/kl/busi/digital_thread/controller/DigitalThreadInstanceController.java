package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.kldtcommons.enums.ExecutionStateEnum;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadInstanceService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.util.DateTimeUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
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
 * @date: 2024/1/24 15:29
 * @description: 数字线程实例
 */
@Slf4j
@Tag(name = "数字线程实例")
@RestController
@RequestMapping("/digitalThreadInstance")
@RequiredArgsConstructor
public class DigitalThreadInstanceController extends BaseController {

    private final IDigitalThreadInstanceService digitalThreadInstanceService;

    @Operation(
            summary = "分页查询数字线程实例",
            description = "分页查询数字线程实例",
            parameters = {
                    @Parameter(name = "calculateCenterId", description = "孪生计算中心 id", required = true),
                    @Parameter(name = "pageNo", description = "当前页（默认 1）", required = true),
                    @Parameter(name = "pageSize", description = "页面大小（默认 10）", required = true),
                    @Parameter(name = "processDefineCode", description = "数字线程 code", required = false),
                    @Parameter(name = "searchVal", description = "实例名称", required = false),
                    @Parameter(name = "executorName", description = "执行用户", required = false),
                    @Parameter(name = "host", description = "主机", required = false),
                    @Parameter(name = "stateType", description = "状态", required = false, schema = @Schema(implementation = ExecutionStateEnum.class)),
                    @Parameter(name = "startDate", description = "开始时间（yyyy-MM-dd HH:mm:ss）", required = false),
                    @Parameter(name = "endDate", description = "结束时间（yyyy-MM-dd HH:mm:ss）", required = false)
            }
    )
    @PostMapping("/listDigitalThreadInstancePage")
    public APIResponse<Object> listDigitalThreadInstancePage(@RequestParam("calculateCenterId") Long calculateCenterId,
                                                                @RequestParam("pageNo") Integer currentPage,
                                                                @RequestParam("pageSize") Integer pageSize,
                                                                @RequestParam(value = "processDefineCode", required = false) Long digitalThreadCode,
                                                                @RequestParam(value = "searchVal", required = false) String name,
                                                                @RequestParam(value = "executorName", required = false) String executorName,
                                                                @RequestParam(value = "host", required = false) String host,
                                                                @RequestParam(value = "stateType", required = false) ExecutionStateEnum state,
                                                                @RequestParam(value = "startDate", required = false) String startTime,
                                                                @RequestParam(value = "endDate", required = false) String endTime) {
        log.info("enter DigitalThreadInstanceController.listDigitalThreadInstancePage()");

        if (!this.checkTimeFrameParams(startTime, endTime)) {
            startTime = DateTimeUtil.generateTimestamp(LocalDateTime.of(LocalDate.now(), LocalTime.MIN), DateTimeUtil.FORMATTER_0);
            endTime = DateTimeUtil.generateTimestamp(LocalDateTime.of(LocalDate.now(), LocalTime.MAX), DateTimeUtil.FORMATTER_0);
        }

        return APIResponse.success(this.digitalThreadInstanceService.listDigitalThreadInstancePage(calculateCenterId, currentPage,
                pageSize, digitalThreadCode, name, executorName, host, state, startTime, endTime));
    }

    @Operation(
            summary = "删除数字线程实例",
            description = "删除数字线程实例",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = true),
                    @Parameter(name = "id", description = "数字线程实例 id", required = true)
            }
    )
    @PostMapping("/deleteDigitalThreadInstance")
    public APIResponse<Object> deleteDigitalThreadInstance(@RequestParam("projectCode") Long projectCode,
                                                           @RequestParam("id") Long id) {
        log.info("enter DigitalThreadInstanceController.deleteDigitalThreadInstance()");

        this.digitalThreadInstanceService.deleteDigitalThreadInstance(projectCode, id);

        return APIResponse.success();
    }

    @Operation(
            summary = "批量删除数字线程实例",
            description = "批量删除数字线程实例",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = false),
                    @Parameter(name = "processInstanceIds", description = "数字线程实例 ids（逗号隔开）", required = false)
            }
    )
    @PostMapping("/batchDeleteDigitalThreadInstance")
    public APIResponse<Object> batchDeleteDigitalThreadInstance(@RequestParam("projectCode") Long projectCode,
                                                                @RequestParam("processInstanceIds") String ids) {
        log.info("enter DigitalThreadInstanceController.batchDeleteDigitalThreadInstance()");

        this.digitalThreadInstanceService.batchDeleteDigitalThreadInstance(projectCode, ids);

        return APIResponse.success();
    }
}
