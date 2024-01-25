package com.zb.kl.busi.twinArrange.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinServiceService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinServiceVo;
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
import java.util.List;

/**
 * <p>
 * 孪生体编排服务表控制器
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:39:59
 */
@Slf4j
@Api(value = "孪生体编排服务表控制器", tags = "孪生体编排服务表控制器")
@RestController
@RequestMapping("/arrangeDigitalTwinService")
public class ArrangeDigitalTwinServiceController {

    @Resource
    private IArrangeDigitalTwinServiceService arrangeDigitalTwinServiceService;

    @ApiOperation(value = "孪生体编排服务表的分页查询列表", notes = "孪生体编排服务表的分页查询列表")
    @GetMapping(value = "/getArrangeDigitalTwinServicePageList")
    public APIResponse<PageInfo<ArrangeDigitalTwinService>> getArrangeDigitalTwinServicePageList(ArrangeDigitalTwinServiceVo arrangeDigitalTwinService) {
        log.info("ArrangeDigitalTwinServiceController.getArrangeDigitalTwinServicePageList:孪生体编排服务表的分页查询列表请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinService));
        APIResponse<PageInfo<ArrangeDigitalTwinService>> response = new APIResponse<>();
        response = arrangeDigitalTwinServiceService.getArrangeDigitalTwinServicePageList(arrangeDigitalTwinService);
        log.info("ArrangeDigitalTwinServiceController.getArrangeDigitalTwinServicePageList:孪生体编排服务表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体编排服务表的查询列表", notes = "孪生体编排服务表的查询列表")
    @GetMapping(value = "/getArrangeDigitalTwinServiceList")
    public APIResponse<List<ArrangeDigitalTwinService>> getArrangeDigitalTwinServiceList(ArrangeDigitalTwinService arrangeDigitalTwinService) {
        log.info("ArrangeDigitalTwinServiceController.getArrangeDigitalTwinServiceList:孪生体编排服务表的查询列表请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinService));
        APIResponse<List<ArrangeDigitalTwinService>> response = new APIResponse<>();
        response = arrangeDigitalTwinServiceService.getArrangeDigitalTwinServiceList(arrangeDigitalTwinService);
        log.info("ArrangeDigitalTwinServiceController.getArrangeDigitalTwinServiceList:孪生体编排服务表的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体编排服务表的新增或者保存接口", notes = "孪生体编排服务表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateArrangeDigitalTwinService")
    public APIResponse saveOrUpdateArrangeDigitalTwinService(@RequestBody ArrangeDigitalTwinService arrangeDigitalTwinService) {
        log.info("ArrangeDigitalTwinServiceController.saveOrUpdateArrangeDigitalTwinService:孪生体编排服务表的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinService));
        APIResponse<List<ArrangeDigitalTwinService>> response =  arrangeDigitalTwinServiceService.saveOrUpdateArrangeDigitalTwinService(arrangeDigitalTwinService);
        log.info("ArrangeDigitalTwinServiceController.saveOrUpdateArrangeDigitalTwinService:孪生体编排服务表的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体编排服务表的删除接口", notes = "孪生体编排服务表的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "ids", value = "主键id,多个之间用逗号分隔", dataType = "String", required = true, example = "10,11")
    })
    @GetMapping(value = "/deleteArrangeDigitalTwinService")
    public APIResponse deleteArrangeDigitalTwinService(String ids) {
        log.info("ArrangeDigitalTwinServiceController.deleteArrangeDigitalTwinService:孪生体编排服务表的删除接口请求参数为:{}", ids);
        APIResponse<List<ArrangeDigitalTwinService>> response = arrangeDigitalTwinServiceService.deleteArrangeDigitalTwinService(ids);
        log.info("ArrangeDigitalTwinServiceController.deleteArrangeDigitalTwinService:孪生体编排服务表的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "服务查询详情", notes = "服务查询详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "id", value = "主键id", dataType = "String", required = true, example = "10")
    })
    @GetMapping(value = "/findArrangeDigitalTwinServiceById")
    public APIResponse<ArrangeDigitalTwinService> findById(String id) {
        log.info("ArrangeDigitalTwinServiceController.findById:孪生体编排服务详情接口请求参数为:{}", id);
        APIResponse<ArrangeDigitalTwinService> response = arrangeDigitalTwinServiceService.findById(id);
        log.info("ArrangeDigitalTwinServiceController.findById:孪生体编排服务详情接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


    @ApiOperation(value = "对外服务保存", notes = "对外服务保存")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "ids", value = "主键id, 多个用，号拼接", dataType = "String", required = true, example = "10,11"),
            @ApiImplicitParam(paramType = "query", name = "arrangeTwinId", value = "主键id, 多个用，号拼接", dataType = "String", required = true, example = "10")
    })
    @GetMapping(value = "/updateExternalService")
    public APIResponse<ArrangeDigitalTwinService> updateExternalService(String ids, String arrangeTwinId) {
        log.info("ArrangeDigitalTwinServiceController.updateExternalService:孪生体编排服务对外服务保存请求参数为:ids{}, arrangeTwinId:{}", ids, arrangeTwinId);
        APIResponse<ArrangeDigitalTwinService> response = arrangeDigitalTwinServiceService.updateExternalService(ids, arrangeTwinId);
        log.info("ArrangeDigitalTwinServiceController.updateExternalService:孪生体编排服务对外服务保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }
}
