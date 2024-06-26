package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.busi.abilityCenter.vo.AbilityCenterVo;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateCenterEntity;
import com.zb.kl.busi.digital_thread.service.ITwinCalculateCenterService;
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
 * @date: 2024/1/19 9:59
 * @description: 孪生计算中心 controller
 */
@Slf4j
@Api(tags = "孪生计算中心")
@RestController
@RequestMapping("/twinCalculateCenter")
@RequiredArgsConstructor
public class TwinCalculateCenterController {

    private final ITwinCalculateCenterService twinCalculateCenterService;

    @ApiOperation(value = "分页查询孪生计算中心列表")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "currentPage", value = "当前页（默认 1）", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageSize", value = "页面大小（默认 10）", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "searchContent", value = "查询内容", paramType = "query", dataType = "String")
    })
    @PostMapping("/listTwinCalculateCenterPage")
    public APIResponse<PageInfo<TwinCalculateCenterEntity>> listTwinCalculateCenterPage(@RequestParam("currentPage") Long currentPage,
                                                                                        @RequestParam("pageSize") Long pageSize,
                                                                                        @RequestParam(value = "searchContent", required = false) String searchContent) {
        log.info("enter TwinCalculateCenterController.listTwinCalculateCenterPage()");

        return APIResponse.success(this.twinCalculateCenterService.listTwinCalculateCenterPage(currentPage, pageSize, searchContent));
    }

    @ApiOperation(value = "获取孪生计算中心详情")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "id", value = "孪生计算中心 id", paramType = "query", dataType = "Long")
    })
    @PostMapping("/getTwinCalculateCenter")
    public APIResponse<TwinCalculateCenterEntity> getTwinCalculateCenter(@RequestParam("id") Long id) {
        log.info("enter TwinCalculateCenterController.getTwinCalculateCenter()");

        return APIResponse.success(this.twinCalculateCenterService.getTwinCalculateCenter(id));
    }

    @ApiOperation(value = "分页查询孪生能力中心列表")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "currentPage", value = "当前页（默认 1）", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageSize", value = "页面大小（默认 10）", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "id", value = "孪生计算中心 id", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "searchContent", value = "查询内容", paramType = "query", dataType = "String")
    })
    @PostMapping("/listTwinAbilityCenterPage")
    public APIResponse<PageInfo<AbilityCenterVo>> listTwinAbilityCenterPage(@RequestParam("currentPage") Long currentPage,
                                                                            @RequestParam("pageSize") Long pageSize,
                                                                            @RequestParam("id") Long id,
                                                                            @RequestParam(value = "searchContent", required = false) String searchContent) {
        log.info("enter TwinCalculateCenterController.listTwinAbilityCenterPage()");

        return APIResponse.success(this.twinCalculateCenterService.listTwinAbilityCenterPage(currentPage, pageSize, id, searchContent));
    }

    @ApiOperation(value = "分页查询孪生服务列表")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "currentPage", value = "当前页（默认 1）", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageSize", value = "页面大小（默认 10）", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "id", value = "孪生计算中心 id", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "searchContent", value = "查询内容", paramType = "query", dataType = "String")
    })
    @PostMapping("/listTwinServicePage")
    public APIResponse<PageInfo<Object>> listTwinServicePage(@RequestParam("currentPage") Long currentPage,
                                                             @RequestParam("pageSize") Long pageSize,
                                                             @RequestParam("id") Long id,
                                                             @RequestParam(value = "searchContent", required = false) String searchContent) {
        log.info("enter TwinCalculateCenterController.listTwinServicePage()");

        return APIResponse.success(this.twinCalculateCenterService.listTwinServicePage(currentPage, pageSize, id, searchContent));
    }

    @ApiOperation(value = "新增孪生计算中心")
    @PostMapping("/addTwinCalculateCenter")
    public APIResponse<Object> addTwinCalculateCenter(@RequestBody TwinCalculateCenterEntity entity) {
        log.info("enter TwinCalculateCenterController.addTwinCalculateCenter()");

        this.twinCalculateCenterService.addTwinCalculateCenter(entity);

        return APIResponse.success();
    }

    @ApiOperation(value = "删除孪生计算中心")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "id", value = "孪生计算中心 id", paramType = "query", dataType = "Long")
    })
    @PostMapping("/deleteTwinCalculateCenter")
    public APIResponse<Object> deleteTwinCalculateCenter(@RequestParam("id") Long id) {
        log.info("enter TwinCalculateCenterController.deleteTwinCalculateCenter()");

        this.twinCalculateCenterService.deleteTwinCalculateCenter(id);

        return APIResponse.success();
    }

    @ApiOperation(value = "更新孪生计算中心")
    @PostMapping("/updateTwinCalculateCenter")
    public APIResponse<Object> updateTwinCalculateCenter(@RequestBody TwinCalculateCenterEntity entity) {
        log.info("enter TwinCalculateCenterController.updateTwinCalculateCenter()");

        this.twinCalculateCenterService.updateTwinCalculateCenter(entity);

        return APIResponse.success();
    }

    @ApiOperation(value = "计算概览")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "id", value = "计算中心 id", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "start", value = "开始时间", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "end", value = "结束事件", paramType = "query", dataType = "String")
    })
    @PostMapping("/instanceStatistics")
    public APIResponse<Object> instanceStatistics(@RequestParam("id") Long id,
                                                  @RequestParam("start") String start,
                                                  @RequestParam("end") String end) {
        log.info("enter TwinCalculateCenterController.instanceStatistics()");

        return APIResponse.success(this.twinCalculateCenterService.instanceStatistics(id, start, end));
    }
}
