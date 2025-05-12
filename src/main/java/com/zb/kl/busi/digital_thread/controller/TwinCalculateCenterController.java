package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.busi.abilityCenter.vo.AbilityCenterVo;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateCenterEntity;
import com.zb.kl.busi.digital_thread.service.ITwinCalculateCenterService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * @author: guo hao
 * @date: 2024/1/19 9:59
 * @description: 孪生计算中心 controller
 */
@Slf4j
@Tag(name = "孪生计算中心")
@RestController
@RequestMapping("/twinCalculateCenter")
@RequiredArgsConstructor
public class TwinCalculateCenterController {

    private final ITwinCalculateCenterService twinCalculateCenterService;

    @Operation(
            summary = "分页查询孪生计算中心列表",
            description = "分页查询孪生计算中心列表",
            parameters = {
                    @Parameter(name = "currentPage", description = "当前页（默认 1）", required = true),
                    @Parameter(name = "pageSize", description = "页面大小（默认 10）", required = true),
                    @Parameter(name = "searchContent", description = "查询内容", required = false)
            }
    )
    @PostMapping("/listTwinCalculateCenterPage")
    public APIResponse<PageInfo<TwinCalculateCenterEntity>> listTwinCalculateCenterPage(@RequestParam("currentPage") Long currentPage,
                                                                                        @RequestParam("pageSize") Long pageSize,
                                                                                        @RequestParam(value = "searchContent", required = false) String searchContent) {
        log.info("enter TwinCalculateCenterController.listTwinCalculateCenterPage()");

        return APIResponse.success(this.twinCalculateCenterService.listTwinCalculateCenterPage(currentPage, pageSize, searchContent));
    }

    @Operation(
            summary = "获取孪生计算中心详情",
            description = "获取孪生计算中心详情",
            parameters = {
                    @Parameter(name = "id", description = "孪生计算中心 id", required = true)
            }
    )
    @PostMapping("/getTwinCalculateCenter")
    public APIResponse<TwinCalculateCenterEntity> getTwinCalculateCenter(@RequestParam("id") Long id) {
        log.info("enter TwinCalculateCenterController.getTwinCalculateCenter()");

        return APIResponse.success(this.twinCalculateCenterService.getTwinCalculateCenter(id));
    }

    @Operation(
            summary = "分页查询孪生能力中心列表",
            description = "分页查询孪生能力中心列表",
            parameters = {
                    @Parameter(name = "currentPage", description = "当前页（默认 1）", required = true, example = "1"),
                    @Parameter(name = "pageSize", description = "页面大小（默认 10）", required = true, example = "10"),
                    @Parameter(name = "id", description = "孪生计算中心 id", required = true),
                    @Parameter(name = "searchContent", description = "查询内容", required = false)
            }
    )
    @PostMapping("/listTwinAbilityCenterPage")
    public APIResponse<PageInfo<AbilityCenterVo>> listTwinAbilityCenterPage(@RequestParam("currentPage") Long currentPage,
                                                                            @RequestParam("pageSize") Long pageSize,
                                                                            @RequestParam("id") Long id,
                                                                            @RequestParam(value = "searchContent", required = false) String searchContent) {
        log.info("enter TwinCalculateCenterController.listTwinAbilityCenterPage()");

        return APIResponse.success(this.twinCalculateCenterService.listTwinAbilityCenterPage(currentPage, pageSize, id, searchContent));
    }

    @Operation(
            summary = "分页查询孪生服务列表",
            description = "分页查询孪生服务列表",
            parameters = {
                    @Parameter(name = "currentPage", description = "当前页（默认 1）", required = true, example = "1"),
                    @Parameter(name = "pageSize", description = "页面大小（默认 10）", required = true, example = "10"),
                    @Parameter(name = "id", description = "孪生计算中心 id", required = true),
                    @Parameter(name = "searchContent", description = "查询内容", required = false)
            }
    )
    @PostMapping("/listTwinServicePage")
    public APIResponse<PageInfo<Object>> listTwinServicePage(@RequestParam("currentPage") Long currentPage,
                                                             @RequestParam("pageSize") Long pageSize,
                                                             @RequestParam("id") Long id,
                                                             @RequestParam(value = "searchContent", required = false) String searchContent) {
        log.info("enter TwinCalculateCenterController.listTwinServicePage()");

        return APIResponse.success(this.twinCalculateCenterService.listTwinServicePage(currentPage, pageSize, id, searchContent));
    }

    @Operation(summary = "新增孪生计算中心")
    @PostMapping("/addTwinCalculateCenter")
    public APIResponse<Object> addTwinCalculateCenter(@RequestBody TwinCalculateCenterEntity entity) {
        log.info("enter TwinCalculateCenterController.addTwinCalculateCenter()");

        this.twinCalculateCenterService.addTwinCalculateCenter(entity);

        return APIResponse.success();
    }

    @Operation(
            summary = "删除孪生计算中心",
            description = "删除孪生计算中心",
            parameters = {
                    @Parameter(name = "id", description = "孪生计算中心 id", required = true)
            }
    )
    @PostMapping("/deleteTwinCalculateCenter")
    public APIResponse<Object> deleteTwinCalculateCenter(@RequestParam("id") Long id) {
        log.info("enter TwinCalculateCenterController.deleteTwinCalculateCenter()");

        this.twinCalculateCenterService.deleteTwinCalculateCenter(id);

        return APIResponse.success();
    }

    @Operation(summary = "更新孪生计算中心")
    @PostMapping("/updateTwinCalculateCenter")
    public APIResponse<Object> updateTwinCalculateCenter(@RequestBody TwinCalculateCenterEntity entity) {
        log.info("enter TwinCalculateCenterController.updateTwinCalculateCenter()");

        this.twinCalculateCenterService.updateTwinCalculateCenter(entity);

        return APIResponse.success();
    }

    @Operation(
            summary = "计算概览",
            description = "计算概览",
            parameters = {
                    @Parameter(name = "id", description = "计算中心 id", required = false),
                    @Parameter(name = "start", description = "开始时间", required = false),
                    @Parameter(name = "end", description = "结束事件", required = false)
            }
    )
    @PostMapping("/instanceStatistics")
    public APIResponse<Object> instanceStatistics(@RequestParam("id") Long id,
                                                  @RequestParam("start") String start,
                                                  @RequestParam("end") String end) {
        log.info("enter TwinCalculateCenterController.instanceStatistics()");

        return APIResponse.success(this.twinCalculateCenterService.instanceStatistics(id, start, end));
    }
}
