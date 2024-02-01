package com.zb.kl.busi.twinArrange.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinManageMenuVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * <p>
 * 孪生体编排表控制器
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:44:19
 */
@Slf4j
@Api(value = "孪生体编排表控制器", tags = "孪生体编排表控制器")
@RestController
@RequestMapping("/arrangeDigitalTwinManageMenu")
public class ArrangeDigitalTwinManageMenuController {

    @Resource
    private IArrangeDigitalTwinManageMenuService arrangeDigitalTwinManageMenuService;

    @ApiOperation(value = "孪生体编排表的分页查询列表", notes = "孪生体编排表的分页查询列表")
    @GetMapping(value = "/getArrangeDigitalTwinManageMenuPageList")
    public APIResponse<PageInfo<ArrangeDigitalTwinManageMenu>> getArrangeDigitalTwinManageMenuPageList(ArrangeDigitalTwinManageMenuVo arrangeDigitalTwinManageMenu) {
        log.info("ArrangeDigitalTwinManageMenuController.getArrangeDigitalTwinManageMenuPageList:孪生体编排表的分页查询列表请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinManageMenu));
        APIResponse<PageInfo<ArrangeDigitalTwinManageMenu>> response = arrangeDigitalTwinManageMenuService.getArrangeDigitalTwinManageMenuPageList(arrangeDigitalTwinManageMenu);
        log.info("ArrangeDigitalTwinManageMenuController.getArrangeDigitalTwinManageMenuPageList:孪生体编排表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体编排基本信息保存", notes = "孪生体编排基本信息保存")
    @PostMapping(value = "/twinSaveOrUpdate")
    public APIResponse<Boolean> twinSaveOrUpdate(@RequestBody ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu) {
        log.info("ArrangeDigitalTwinManageMenuController.twinSaveOrUpdate:孪生体编排基本信息保存请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinManageMenu));
        APIResponse<Boolean> response = arrangeDigitalTwinManageMenuService.twinSaveOrUpdate(arrangeDigitalTwinManageMenu);
        log.info("ArrangeDigitalTwinManageMenuController.twinSaveOrUpdate:孪生体编排基本信息保存响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体编排查询详情", notes = "孪生体编排查询详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体主键id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "能力中心id", dataType = "String", required = true, example = "11")
    })
    @GetMapping(value = "/findArrangeTwinById")
    public APIResponse<ArrangeDigitalTwinManageMenu> findArrangeTwinById(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.findArrangeTwinById:孪生体编排查询详情请求参数为:twinId{}， abilityId{}", twinId, abilityId);
        APIResponse<ArrangeDigitalTwinManageMenu> response = arrangeDigitalTwinManageMenuService.findArrangeTwinById(twinId, abilityId);
        log.info("ArrangeDigitalTwinManageMenuController.findArrangeTwinById:孪生体编排查询详情响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体删除", notes = "孪生体删除")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体主键id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "能力中心id", dataType = "String", required = true, example = "11")
    })
    @GetMapping(value = "/deleteArrangeTwinByTwinId")
    public APIResponse<Void> deleteArrangeTwinByTwinId(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.deleteArrangeTwinByTwinId:孪生体编排删除请求参数为:twinId{}， abilityId{}", twinId, abilityId);
        APIResponse<Void> response = arrangeDigitalTwinManageMenuService.deleteArrangeTwinByTwinId(twinId, abilityId);
        log.info("ArrangeDigitalTwinManageMenuController.deleteArrangeTwinByTwinId:孪生体编排删除响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "发布编排孪生体", notes = "发布编排孪生体")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体主键id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "能力中心id", dataType = "String", required = true, example = "11")
    })
    @GetMapping(value = "/publishArrangeTwin")
    public APIResponse<Void> publishArrangeTwin(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.publishArrangeTwin:发布编排孪生体删除请求参数为:twinId{}， abilityId{}", twinId, abilityId);
        APIResponse<Void> response = arrangeDigitalTwinManageMenuService.publishArrangeTwin(twinId, abilityId);
        log.info("ArrangeDigitalTwinManageMenuController.publishArrangeTwin:发布编排孪生体删除响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "撤销发布编排孪生体", notes = "撤销发布编排孪生体")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体主键id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "能力中心id", dataType = "String", required = true, example = "11")
    })
    @GetMapping(value = "/unpublishArrangeTwin")
    public APIResponse<Void> unpublishArrangeTwin(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.unpublishArrangeTwin:撤销发布编排孪生体请求参数为:twinId{}， abilityId{}", twinId, abilityId);
        APIResponse<Void> response = arrangeDigitalTwinManageMenuService.unpublishArrangeTwin(twinId, abilityId);
        log.info("ArrangeDigitalTwinManageMenuController.unpublishArrangeTwin:撤销发布编排孪生体响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


    @ApiOperation(value = "发布可编排孪生体-测试使用", notes = "发布可编排孪生体-测试使用")
    @PostMapping(value = "/unpublishArrangeTwin")
    public APIResponse<Void> unpublishArrangeTwin(@RequestBody ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu) {
        log.info("ArrangeDigitalTwinManageMenuController.unpublishArrangeTwin:撤销发布编排孪生体请求参数为:{}", arrangeDigitalTwinManageMenu);
        arrangeDigitalTwinManageMenuService.publishArrangeTwin(arrangeDigitalTwinManageMenu);
        return APIResponse.success();
    }

}
