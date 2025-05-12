package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.busi.digital_thread.service.IDataStatisticsService;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadStatisticsVo;
import com.zb.kl.busi.digital_thread.vo.InstanceStatisticsVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.util.DateTimeUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
 * @date: 2024/1/25 14:41
 * @description: 数据统计 controller
 */
@Slf4j
@Tag(name = "数据统计（计算概览）")
@RestController
@RequestMapping("/dataStatistics")
@RequiredArgsConstructor
public class DataStatisticsController extends BaseController {

    private final IDataStatisticsService dataStatisticsService;

    @Operation(
            summary = "数字线程统计",
            description = "数字线程统计",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = false)
            }
    )
    @PostMapping("/getDigitalThreadStatistics")
    public APIResponse<DigitalThreadStatisticsVo> getDigitalThreadStatistics(@RequestParam(value = "projectCode", required = false) Long projectCode) {
        log.info("enter DataStatisticsController.getDigitalThreadStatistics()");

        return APIResponse.success(this.dataStatisticsService.getDigitalThreadStatistics(projectCode));
    }

    @Operation(
            summary = "数字线程实例统计",
            description = "数字线程实例统计",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = false),
                    @Parameter(name = "startDate", description = "开始时间（yyyy-MM-dd HH:mm:ss）", required = false),
                    @Parameter(name = "endDate", description = "结束时间（yyyy-MM-dd HH:mm:ss）", required = false)
            }
    )
    @PostMapping("/getDigitalThreadInstanceStatistics")
    public APIResponse<InstanceStatisticsVo> getDigitalThreadInstanceStatistics(@RequestParam(value = "projectCode", required = false) Long projectCode,
                                                                                @RequestParam(value = "startDate", required = false) String startTime,
                                                                                @RequestParam(value = "endDate", required = false) String endTime) {
        log.info("enter DataStatisticsController.getDigitalThreadInstanceStatistics()");

        if (!this.checkTimeFrameParams(startTime, endTime)) {
            startTime = DateTimeUtil.generateTimestamp(LocalDateTime.of(LocalDate.now(), LocalTime.MIN), DateTimeUtil.FORMATTER_0);
            endTime = DateTimeUtil.generateTimestamp(LocalDateTime.of(LocalDate.now(), LocalTime.MAX), DateTimeUtil.FORMATTER_0);
        }

        return APIResponse.success(this.dataStatisticsService.getDigitalThreadInstanceStatistics(projectCode, startTime, endTime));
    }

    @Operation(
            summary = "任务实例统计",
            description = "任务实例统计",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = false),
                    @Parameter(name = "startDate", description = "开始时间（yyyy-MM-dd HH:mm:ss）", required = false),
                    @Parameter(name = "endDate", description = "结束时间（yyyy-MM-dd HH:mm:ss）", required = false)
            }
    )
    @PostMapping("/getTaskInstanceStatistics")
    public APIResponse<InstanceStatisticsVo> getTaskInstanceStatistics(@RequestParam(value = "projectCode", required = false) Long projectCode,
                                                                                @RequestParam(value = "startDate", required = false) String startTime,
                                                                                @RequestParam(value = "endDate", required = false) String endTime) {
        log.info("enter DataStatisticsController.getTaskInstanceStatistics()");

        if (!this.checkTimeFrameParams(startTime, endTime)) {
            startTime = DateTimeUtil.generateTimestamp(LocalDateTime.of(LocalDate.now(), LocalTime.MIN), DateTimeUtil.FORMATTER_0);
            endTime = DateTimeUtil.generateTimestamp(LocalDateTime.of(LocalDate.now(), LocalTime.MAX), DateTimeUtil.FORMATTER_0);
        }

        return APIResponse.success(this.dataStatisticsService.getTaskInstanceStatistics(projectCode, startTime, endTime));
    }
}
