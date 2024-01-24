package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.busi.digital_thread.service.IVersionService;
import com.zb.kl.busi.digital_thread.vo.VersionVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.IntegerEnum;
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
 * @date: 2024/1/22 16:36
 * @description: 版本 controller
 */
@Slf4j
@Api(tags = "版本（数字线程、任务）")
@RestController
@RequestMapping("/version")
@RequiredArgsConstructor
public class VersionController {

    private final IVersionService versionService;

    @ApiOperation(value = "分页查询数字线程版本")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "数字线程 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageNo", value = "当前页", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageSize", value = "页面大小", paramType = "query", dataType = "Long")
    })
    @PostMapping("/listDigitalThreadVersionPage")
    public APIResponse<PageInfo<VersionVo>> listDigitalThreadVersionPage(@RequestParam("projectCode") Long projectCode,
                                                                         @RequestParam("code") Long code,
                                                                         @RequestParam("pageNo") Long currentPage,
                                                                         @RequestParam("pageSize") Long pageSize) {
        log.info("enter VersionController.listDigitalThreadVersionPage()");

        return APIResponse.success(this.versionService.listVersionPage(projectCode, code, currentPage, pageSize,
                IntegerEnum.VERSION_TYPE_0.getCode()));
    }

    @ApiOperation(value = "分页查询任务版本")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "任务 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageNo", value = "当前页", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageSize", value = "页面大小", paramType = "query", dataType = "Long")
    })
    @PostMapping("/listTaskVersionPage")
    public APIResponse<PageInfo<VersionVo>> listTaskVersionPage(@RequestParam("projectCode") Long projectCode,
                                                                @RequestParam("code") Long code,
                                                                @RequestParam("pageNo") Long currentPage,
                                                                @RequestParam("pageSize") Long pageSize) {
        log.info("enter VersionController.listTaskVersionPage()");

        return APIResponse.success(this.versionService.listVersionPage(projectCode, code, currentPage, pageSize,
                IntegerEnum.VERSION_TYPE_1.getCode()));
    }

    @ApiOperation(value = "删除数字线程版本")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "数字线程 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "version", value = "版本号", paramType = "query", dataType = "Integer")
    })
    @PostMapping("/deleteDigitalThreadVersion")
    public APIResponse<Object> deleteDigitalThreadVersion(@RequestParam("projectCode") Long projectCode,
                                                          @RequestParam("code") Long code,
                                                          @RequestParam("version") Integer version) {
        log.info("enter VersionController.deleteDigitalThreadVersion()");

        this.versionService.deleteVersion(projectCode, code, version, IntegerEnum.VERSION_TYPE_0.getCode());

        return APIResponse.success();
    }

    @ApiOperation(value = "删除任务版本")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "任务 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "version", value = "版本号", paramType = "query", dataType = "Integer")
    })
    @PostMapping("/deleteTaskVersion")
    public APIResponse<Object> deleteTaskVersion(@RequestParam("projectCode") Long projectCode,
                                                 @RequestParam("code") Long code,
                                                 @RequestParam("version") Integer version) {
        log.info("enter VersionController.deleteTaskVersion()");

        this.versionService.deleteVersion(projectCode, code, version, IntegerEnum.VERSION_TYPE_1.getCode());

        return APIResponse.success();
    }
}
