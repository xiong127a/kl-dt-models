package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.busi.digital_thread.entity.DigitalThreadInstanceEntity;
import com.zb.kl.busi.digital_thread.enums.ExecutionStateEnum;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadInstanceService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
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
 * @date: 2024/1/24 15:29
 * @description: 数字线程实例
 */
@Slf4j
@Api(tags = "数字线程实例")
@RestController
@RequestMapping("/digitalThreadInstance")
@RequiredArgsConstructor
public class DigitalThreadInstanceController {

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
            @ApiImplicitParam(name = "startDate", value = "开始时间", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "endDate", value = "结束时间", paramType = "query", dataType = "String")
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

        return APIResponse.success(this.digitalThreadInstanceService.listDigitalThreadInstancePage(projectCode, currentPage,
                pageSize, digitalThreadCode, name, executorName, host, state, startTime, endTime));
    }
}
