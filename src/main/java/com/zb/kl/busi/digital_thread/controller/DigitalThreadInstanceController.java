package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.busi.digital_thread.entity.DigitalThreadInstanceEntity;
import com.zb.kl.busi.digital_thread.enums.ExecutionStateEnum;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadInstanceService;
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
 * @date: 2024/1/24 15:29
 * @description: 数字线程实例
 */
@Slf4j
@Api(tags = "数字线程实例")
@RestController
@RequestMapping("/digitalThreadInstance")
@RequiredArgsConstructor
public class DigitalThreadInstanceController extends BaseController {

    private final IDigitalThreadInstanceService digitalThreadInstanceService;

    @ApiOperation(value = "分页查询数字线程实例")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageNo", value = "当前页（默认 1）", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageSize", value = "页面大小（默认 10）", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "processDefineCode", value = "数字线程 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "searchVal", value = "实例名称", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "executorName", value = "执行用户", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "host", value = "主机", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "stateType", value = "状态", paramType = "query", dataType = "ExecutionStateEnum"),
            @ApiImplicitParam(name = "startDate", value = "开始时间（yyyy-MM-dd HH:mm:ss）", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "endDate", value = "结束时间（yyyy-MM-dd HH:mm:ss）", paramType = "query", dataType = "String")
    })
    @PostMapping("/listDigitalThreadInstancePage")
    public APIResponse<PageInfo<DigitalThreadInstanceEntity>> listDigitalThreadInstancePage(@RequestParam("projectCode") Long projectCode,
                                                                                            @RequestParam("pageNo") Long currentPage,
                                                                                            @RequestParam("pageSize") Long pageSize,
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

        return APIResponse.success(this.digitalThreadInstanceService.listDigitalThreadInstancePage(projectCode, currentPage,
                pageSize, digitalThreadCode, name, executorName, host, state, startTime, endTime));
    }

    @ApiOperation(value = "删除数字线程实例")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "id", value = "数字线程实例 id", paramType = "query", dataType = "Long")
    })
    @PostMapping("/deleteDigitalThreadInstance")
    public APIResponse<Object> deleteDigitalThreadInstance(@RequestParam("projectCode") Long projectCode,
                                                           @RequestParam("id") Long id) {
        log.info("enter DigitalThreadInstanceController.deleteDigitalThreadInstance()");

        this.digitalThreadInstanceService.deleteDigitalThreadInstance(projectCode, id);

        return APIResponse.success();
    }

    @ApiOperation(value = "批量删除数字线程实例")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "processInstanceIds", value = "数字线程实例 ids（逗号隔开）", paramType = "query", dataType = "String")
    })
    @PostMapping("/batchDeleteDigitalThreadInstance")
    public APIResponse<Object> batchDeleteDigitalThreadInstance(@RequestParam("projectCode") Long projectCode,
                                                                @RequestParam("processInstanceIds") String ids) {
        log.info("enter DigitalThreadInstanceController.batchDeleteDigitalThreadInstance()");

        this.digitalThreadInstanceService.batchDeleteDigitalThreadInstance(projectCode, ids);

        return APIResponse.success();
    }
}
