package com.zb.kl.busi.twinArrange.controller;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.abilityCenter.vo.AbilityCenterVo;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateCenterEntity;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinManageMenuVo;
import com.zb.kl.busi.twinArrange.vo.TwinTreeVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.ability_center.AbilityCenterStatisticsRequestParam;
import com.zb.kl.kldtcommons.metadata.AspectDefinition;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Objects;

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
        APIResponse<PageInfo<ArrangeDigitalTwinManageMenu>> response = APIResponse.success(arrangeDigitalTwinManageMenuService.getArrangeDigitalTwinManageMenuPageList(arrangeDigitalTwinManageMenu));
        log.info("ArrangeDigitalTwinManageMenuController.getArrangeDigitalTwinManageMenuPageList:孪生体编排表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体编排基本信息保存", notes = "孪生体编排基本信息保存")
    @PostMapping(value = "/twinSaveOrUpdate")
    public APIResponse<Void> twinSaveOrUpdate(@RequestBody ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu) {
        log.info("ArrangeDigitalTwinManageMenuController.twinSaveOrUpdate:孪生体编排基本信息保存请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinManageMenu));
        arrangeDigitalTwinManageMenuService.twinSaveOrUpdate(arrangeDigitalTwinManageMenu);
        return APIResponse.success();
    }

    @ApiOperation(value = "孪生体编排查询详情", notes = "孪生体编排查询详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体主键id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "能力中心id", dataType = "String", required = true, example = "11")
    })
    @GetMapping(value = "/findArrangeTwinById")
    public APIResponse<ArrangeDigitalTwinManageMenu> findArrangeTwinById(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.findArrangeTwinById:孪生体编排查询详情请求参数为:twinId{}， abilityId{}", twinId, abilityId);
        APIResponse<ArrangeDigitalTwinManageMenu> response = APIResponse.success(arrangeDigitalTwinManageMenuService.findArrangeTwinById(twinId, abilityId));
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
        arrangeDigitalTwinManageMenuService.deleteArrangeTwinByTwinId(twinId, abilityId);
        return APIResponse.success();
    }

    /**
     *
     *@author wangxy
     *@since 2024-04-02
     */
    @ApiOperation(value = "同步已编排孪生体", notes = "同步已编排孪生体")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体主键id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "能力中心id", dataType = "String", required = true, example = "11")
    })
    @GetMapping(value = "/syncArrangedTwin")
    public APIResponse<Void> syncArrangedTwin(String twinId, String abilityId) {

        log.info("ArrangeDigitalTwinManageMenuController.syncArrangedTwin:同步已编排孪生体请求参数为:twinId{}， abilityId{}", twinId, abilityId);

        arrangeDigitalTwinManageMenuService.syncArrangedTwin(twinId, abilityId);

        return APIResponse.success();
    }

    @ApiOperation(value = "发布编排孪生体", notes = "发布编排孪生体")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体主键id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "能力中心id", dataType = "String", required = true, example = "11")
    })
    @GetMapping(value = "/publishArrangeTwin")
    public APIResponse<Void> publishArrangeTwin(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.publishArrangeTwin:发布编排孪生体删除请求参数为:twinId{}， abilityId{}", twinId, abilityId);
        arrangeDigitalTwinManageMenuService.publishArrangeTwin(twinId, abilityId);
        return APIResponse.success();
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


    /*@ApiOperation(value = "发布可编排孪生体-测试使用", notes = "发布可编排孪生体-测试使用")
    @PostMapping(value = "/publishArrangeTwin")
    public APIResponse<Void> publishArrangeTwin(@RequestBody ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu) {
        log.info("ArrangeDigitalTwinManageMenuController.unpublishArrangeTwin:撤销发布编排孪生体请求参数为:{}", arrangeDigitalTwinManageMenu);
        arrangeDigitalTwinManageMenuService.publishArrangeTwin(arrangeDigitalTwinManageMenu);
        return APIResponse.success();
    }*/

    @ApiOperation(value = "已发布孪生体查询详情", notes = "已发布孪生体查询详情-查询构建后的")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "arrangeTwinId", value = "孪生体编排id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体主键id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "能力中心id", dataType = "String", required = true, example = "11")
    })
    @GetMapping(value = "/getPublishTwinDetail")
    public APIResponse<TwinningDefinition> getPublishTwinDetail(String twinId, String abilityId, String arrangeTwinId) {
        log.info("ArrangeDigitalTwinManageMenuController.getPublishTwinDetail:已发布孪生体查询详情请求参数为twinId:{}, abilityId:{}， arrangeTwinId：{}", twinId, abilityId, arrangeTwinId);
        TwinningDefinition publishTwinDetail = arrangeDigitalTwinManageMenuService.getPublishTwinDetail(twinId, abilityId,arrangeTwinId);
        log.info("ArrangeDigitalTwinManageMenuController.getPublishTwinDetail:已发布孪生体查询详情响应参数为:{}", JSONObject.toJSONString(publishTwinDetail));
        if (publishTwinDetail == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "该孪生体模型未发布或不存在！");
        }
        return APIResponse.success(publishTwinDetail);
    }

    @ApiOperation(value = "已发布模型查询详情", notes = "已发布模型查询详情-查询构建后的")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "aspectId", value = "模型主键id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "propertyName", value = "孪生体属性名称", dataType = "String", required = true, example = "10")
    })
    @GetMapping(value = "/getPublishAspectDetail")
    public APIResponse<JSONObject> getPublishAspectDetail(String aspectId, String propertyName) {
        log.info("ArrangeDigitalTwinManageMenuController.getPublishAspectDetail:已发布模型查询详情： aspectId:{}, propertyName:{}", aspectId, propertyName);
        AspectDefinition publishAspectDetail = arrangeDigitalTwinManageMenuService.getPublishAspectDetail(aspectId);
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(publishAspectDetail));
        log.info("ArrangeDigitalTwinManageMenuController.getPublishAspectDetail:已发布模型查询详情响应参数为:{}", JSONObject.toJSONString(jsonObject));
        if(Objects.isNull(jsonObject)) {
            return APIResponse.success(jsonObject);
        }
        JSONArray properties = jsonObject.getJSONArray("properties");
        if(!CollectionUtils.isEmpty(properties)){
            properties.forEach(property -> ((JSONObject)property).put("propertyName", propertyName));
        }
        JSONArray services = jsonObject.getJSONArray("services");
        if(!CollectionUtils.isEmpty(services)){
            services.forEach(service -> ((JSONObject)service).put("propertyName", propertyName));
        }
        return APIResponse.success(jsonObject);
    }


    @ApiOperation(value = "授权保存", notes = "授权保存")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinIds", value = "孪生体主键id列表", dataType = "String", required = true, example = "10,11"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "所在能力中心", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityIds", value = "被授权能力中心ids,多个用逗号拼接", dataType = "String", required = true, example = "11,12")
    })
    @GetMapping(value = "/authorization")
    public APIResponse<String> authorization(String twinIds, String abilityIds, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.authorization:twinIds:{}, abilityIds:{}, abilityId:{}", twinIds, abilityIds, abilityId);
        String response = arrangeDigitalTwinManageMenuService.authorization(twinIds, abilityIds, abilityId);
        log.info("ArrangeDigitalTwinManageMenuController.authorization:孪生体授权响应参数为:{}", JSONObject.toJSONString(response));
        return APIResponse.success(response);
    }

    @ApiOperation(value = "能力中心列表", notes = "能力中心列表-孪生体编排基本信息使用")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体主键id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "所在能力中心", dataType = "String", required = true, example = "10")
    })
    @GetMapping(value = "/twinAbilityList")
    public APIResponse<List<AbilityCenterVo>> twinAbilityList(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.twinAbilityList:twinId:{}, abilityId:{}", twinId, abilityId);
        List<AbilityCenterVo> response = arrangeDigitalTwinManageMenuService.twinAbilityList(twinId, abilityId);
        log.info("ArrangeDigitalTwinManageMenuController.twinAbilityList:孪生体能力中心列表响应参数为:{}", JSONObject.toJSONString(response));
        return APIResponse.success(response);
    }

    @ApiOperation(value = "计算中心列表", notes = "计算中心列表-孪生体编排基本信息使用")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体主键id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "所在能力中心", dataType = "String", required = true, example = "10")
    })
    @GetMapping(value = "/twinCalculateList")
    public APIResponse<List<TwinCalculateCenterEntity>> twinCalculateList(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.twinCalculateList孪生体计算中心列表请求参数：twinId:{}, abilityId:{}", twinId, abilityId);
        List<TwinCalculateCenterEntity> response = arrangeDigitalTwinManageMenuService.twinCalculateList(twinId, abilityId);
        log.info("ArrangeDigitalTwinManageMenuController.twinCalculateList:孪生体计算中心列表响应参数为:{}", JSONObject.toJSONString(response));
        return APIResponse.success(response);
    }

    @ApiOperation(value = "树形图", notes = "树形图")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体主键id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "所在能力中心", dataType = "String", required = true, example = "10")
    })
    @GetMapping(value = "/twinTree")
    public APIResponse<TwinTreeVo> twinTree(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.twinTree:twinId:{}, abilityId:{}", twinId, abilityId);
        TwinTreeVo response = arrangeDigitalTwinManageMenuService.twinTree(twinId, abilityId);
        log.info("ArrangeDigitalTwinManageMenuController.twinTree:孪生体树形图响应参数为:{}", JSONObject.toJSONString(response));
        return APIResponse.success(response);
    }

    @ApiOperation(value = "孪生体导出", notes = "孪生体导出")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "processType", value = "类型", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体主键id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "所在能力中心", dataType = "String", required = true, example = "10")
    })
    @GetMapping(value = "/twinExport")
    public void twinExport(HttpServletRequest request, HttpServletResponse response, String processType, String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.twinExport:twinId:{}, abilityId:{}", twinId, abilityId);
        arrangeDigitalTwinManageMenuService.twinExport(request, response, processType, twinId, abilityId);
    }

    @ApiOperation(value = "数字系统列表", notes = "数字系统列表")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "name", value = "数字系统名称", dataType = "String", required = true, example = "10")
    })
    @GetMapping(value = "/listDataSource")
    public APIResponse<Object> listDataSource(String name) {
        log.info("ArrangeDigitalTwinManageMenuController.listDataSource:name:{}", name);
        return APIResponse.success(arrangeDigitalTwinManageMenuService.listDataSource(name));
    }

    @ApiOperation(value = "首页孪生体库统计-测试", notes = "首页孪生体库统计-测试")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "name", value = "数字系统名称", dataType = "String", required = true, example = "10")
    })
    @GetMapping(value = "/twinStatistics")
    public APIResponse<Object> twinStatistics(AbilityCenterStatisticsRequestParam param) {
        log.info("ArrangeDigitalTwinManageMenuController.twinStatistics:param:{}", param);
        return APIResponse.success(arrangeDigitalTwinManageMenuService.twinStatistics(param));
    }


    @ApiOperation(value = "孪生体列表-能力中心首页统计", notes = "孪生体列表-能力中心首页统计")
    @GetMapping(value = "/twinList")
    public APIResponse<Object> twinList() {
        log.info("ArrangeDigitalTwinManageMenuController.twinList");
        return APIResponse.success(arrangeDigitalTwinManageMenuService.twinList());
    }

}
