package com.zb.kl.busi.twinArrange.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinServiceService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinServiceVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.metadata.ServiceDefinition;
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
        APIResponse<PageInfo<ArrangeDigitalTwinService>> response = arrangeDigitalTwinServiceService.getArrangeDigitalTwinServicePageList(arrangeDigitalTwinService);
        log.info("ArrangeDigitalTwinServiceController.getArrangeDigitalTwinServicePageList:孪生体编排服务表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体编排服务表的查询列表", notes = "孪生体编排服务表的查询列表")
    @GetMapping(value = "/getArrangeDigitalTwinServiceList")
    public APIResponse<List<ArrangeDigitalTwinService>> getArrangeDigitalTwinServiceList(String processType, String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinServiceController.getArrangeDigitalTwinServiceList:孪生体编排服务表的查询列表请求参数为:twinId：{}, abilityId{}：", twinId, abilityId);
        APIResponse<List<ArrangeDigitalTwinService>> response = APIResponse.success(arrangeDigitalTwinServiceService.getArrangeDigitalTwinServiceList(processType, twinId, abilityId));
        log.info("ArrangeDigitalTwinServiceController.getArrangeDigitalTwinServiceList:孪生体编排服务表的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体编排服务表的查询列表2", notes = "孪生体编排服务表的查询列表-包含父节点已发布的孪生体服务")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "processType", value = "类型", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "能力中心id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "exclude", value = "排除的服务名称,多个之间用逗号分隔", dataType = "String", required = true, example = "10,11")
    })
    @GetMapping(value = "/getArrangeDigitalTwinServiceListAll")
    public APIResponse<List<ServiceDefinition>> getArrangeDigitalTwinServiceListAll(String processType, String twinId, String abilityId, String exclude) {
        log.info("ArrangeDigitalTwinServiceController.getArrangeDigitalTwinServiceListAll:孪生体编排服务表的查询列表请求参数为:twinId：{}, abilityId{}, exclude:{}", twinId, abilityId, exclude);
        APIResponse<List<ServiceDefinition>> response = APIResponse.success(arrangeDigitalTwinServiceService.getArrangeDigitalTwinServiceListAll(processType, twinId, abilityId, exclude));
        log.info("ArrangeDigitalTwinServiceController.getArrangeDigitalTwinServiceListAll:孪生体编排服务表的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体编排服务表的新增或者保存接口", notes = "孪生体编排服务表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateArrangeDigitalTwinService")
    public APIResponse<Void> saveOrUpdateArrangeDigitalTwinService(@RequestBody ArrangeDigitalTwinService arrangeDigitalTwinService) {
        log.info("ArrangeDigitalTwinServiceController.saveOrUpdateArrangeDigitalTwinService:孪生体编排服务表的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinService));
        APIResponse<Void> response = arrangeDigitalTwinServiceService.saveOrUpdateArrangeDigitalTwinService(arrangeDigitalTwinService);
        log.info("ArrangeDigitalTwinServiceController.saveOrUpdateArrangeDigitalTwinService:孪生体编排服务表的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体编排服务表的删除接口", notes = "孪生体编排服务表的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "ids", value = "主键id,多个之间用逗号分隔", dataType = "String", required = true, example = "10,11")
    })
    @GetMapping(value = "/deleteArrangeDigitalTwinService")
    public APIResponse<Void> deleteArrangeDigitalTwinService(String ids) {
        log.info("ArrangeDigitalTwinServiceController.deleteArrangeDigitalTwinService:孪生体编排服务表的删除接口请求参数为:{}", ids);
        APIResponse<Void> response = arrangeDigitalTwinServiceService.deleteArrangeDigitalTwinService(ids);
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
            @ApiImplicitParam(paramType = "query", name = "ids", value = "主键id, 多个用，号拼接", dataType = "String", required = true, example = "10,11")
    })
    @GetMapping(value = "/updateExternalService")
    public APIResponse<Void> updateExternalService(String ids) {
        log.info("ArrangeDigitalTwinServiceController.updateExternalService:孪生体编排服务对外服务保存请求参数为:ids{}", ids);
        APIResponse<Void> response = arrangeDigitalTwinServiceService.updateExternalService(ids);
        log.info("ArrangeDigitalTwinServiceController.updateExternalService:孪生体编排服务对外服务保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体规则服务的分页查询列表", notes = "孪生体规则服务的分页查询列表")
    @GetMapping(value = "/getRuleServicePageList")
    public APIResponse<PageInfo<ArrangeDigitalTwinService>> getRuleServicePageList(ArrangeDigitalTwinServiceVo arrangeDigitalTwinService) {
        log.info("ArrangeDigitalTwinServiceController.getRuleServicePageList:孪生体编排服务表的分页查询列表请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinService));
        APIResponse<PageInfo<ArrangeDigitalTwinService>> response = arrangeDigitalTwinServiceService.getRuleServicePageList(arrangeDigitalTwinService);
        log.info("ArrangeDigitalTwinServiceController.getRuleServicePageList:孪生体编排服务表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }
}
