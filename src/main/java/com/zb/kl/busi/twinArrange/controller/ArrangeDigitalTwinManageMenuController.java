package com.zb.kl.busi.twinArrange.controller;


import com.alibaba.fastjson.JSON;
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
import com.zb.kl.kldtcommons.ability_center.AbilityCenterStatisticsRequestParam;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
@Tag(name = "孪生体编排表控制器", description = "孪生体编排表控制器")
@RestController
@RequestMapping("/arrangeDigitalTwinManageMenu")
public class ArrangeDigitalTwinManageMenuController {

    @Resource
    private IArrangeDigitalTwinManageMenuService arrangeDigitalTwinManageMenuService;

    @Operation(summary = "孪生体编排表的分页查询列表", description = "孪生体编排表的分页查询列表")
    @GetMapping(value = "/getArrangeDigitalTwinManageMenuPageList")
    public APIResponse<PageInfo<ArrangeDigitalTwinManageMenu>> getArrangeDigitalTwinManageMenuPageList(ArrangeDigitalTwinManageMenuVo arrangeDigitalTwinManageMenu) {
        log.info("ArrangeDigitalTwinManageMenuController.getArrangeDigitalTwinManageMenuPageList:孪生体编排表的分页查询列表请求参数为:{}", JSON.toJSONString(arrangeDigitalTwinManageMenu));
        APIResponse<PageInfo<ArrangeDigitalTwinManageMenu>> response = APIResponse.success(arrangeDigitalTwinManageMenuService.getArrangeDigitalTwinManageMenuPageList(arrangeDigitalTwinManageMenu));
        log.info("ArrangeDigitalTwinManageMenuController.getArrangeDigitalTwinManageMenuPageList:孪生体编排表的分页查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "孪生体编排基本信息保存", description = "孪生体编排基本信息保存")
    @PostMapping(value = "/twinSaveOrUpdate")
    public APIResponse<Void> twinSaveOrUpdate(@RequestBody ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu) {
        log.info("ArrangeDigitalTwinManageMenuController.twinSaveOrUpdate:孪生体编排基本信息保存请求参数为:{}", JSON.toJSONString(arrangeDigitalTwinManageMenu));
        arrangeDigitalTwinManageMenuService.twinSaveOrUpdate(arrangeDigitalTwinManageMenu);
        return APIResponse.success();
    }

    @Operation(
            summary = "孪生体编排查询详情",
            description = "孪生体编排查询详情",
            parameters = {
                    @Parameter(name = "twinId", description = "孪生体主键id", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "abilityId", description = "能力中心id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/findArrangeTwinById")
    public APIResponse<ArrangeDigitalTwinManageMenu> findArrangeTwinById(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.findArrangeTwinById:孪生体编排查询详情请求参数为:twinId{}， abilityId{}", twinId, abilityId);
        APIResponse<ArrangeDigitalTwinManageMenu> response = APIResponse.success(arrangeDigitalTwinManageMenuService.findArrangeTwinById(twinId, abilityId));
        log.info("ArrangeDigitalTwinManageMenuController.findArrangeTwinById:孪生体编排查询详情响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "孪生体删除",
            description = "孪生体删除",
            parameters = {
                    @Parameter(name = "twinId", description = "孪生体主键id", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "abilityId", description = "能力中心id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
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
    @Operation(
            summary = "同步已编排孪生体",
            description = "同步已编排孪生体",
            parameters = {
                    @Parameter(name = "twinId", description = "孪生体主键id", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "abilityId", description = "能力中心id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/syncArrangedTwin")
    public APIResponse<Void> syncArrangedTwin(String twinId, String abilityId) {

        log.info("ArrangeDigitalTwinManageMenuController.syncArrangedTwin:同步已编排孪生体请求参数为:twinId{}， abilityId{}", twinId, abilityId);

        arrangeDigitalTwinManageMenuService.syncArrangedTwin(twinId, abilityId);

        return APIResponse.success();
    }

    @Operation(
            summary = "发布编排孪生体",
            description = "发布编排孪生体",
            parameters = {
                    @Parameter(name = "twinId", description = "孪生体主键id", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "abilityId", description = "能力中心id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/publishArrangeTwin")
    public APIResponse<Void> publishArrangeTwin(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.publishArrangeTwin:发布编排孪生体删除请求参数为:twinId{}， abilityId{}", twinId, abilityId);
        arrangeDigitalTwinManageMenuService.publishArrangeTwin(twinId, abilityId);
        return APIResponse.success();
    }

    @Operation(
            summary = "撤销发布编排孪生体",
            description = "撤销发布编排孪生体",
            parameters = {
                    @Parameter(name = "twinId", description = "孪生体主键id", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "abilityId", description = "能力中心id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/unpublishArrangeTwin")
    public APIResponse<Void> unpublishArrangeTwin(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.unpublishArrangeTwin:撤销发布编排孪生体请求参数为:twinId{}， abilityId{}", twinId, abilityId);
        APIResponse<Void> response = arrangeDigitalTwinManageMenuService.unpublishArrangeTwin(twinId, abilityId);
        log.info("ArrangeDigitalTwinManageMenuController.unpublishArrangeTwin:撤销发布编排孪生体响应参数为:{}", JSON.toJSONString(response));
        return response;
    }


    /*@ApiOperation(value = "发布可编排孪生体-测试使用", notes = "发布可编排孪生体-测试使用")
    @PostMapping(value = "/publishArrangeTwin")
    public APIResponse<Void> publishArrangeTwin(@RequestBody ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu) {
        log.info("ArrangeDigitalTwinManageMenuController.unpublishArrangeTwin:撤销发布编排孪生体请求参数为:{}", arrangeDigitalTwinManageMenu);
        arrangeDigitalTwinManageMenuService.publishArrangeTwin(arrangeDigitalTwinManageMenu);
        return APIResponse.success();
    }*/

    @Operation(
            summary = "已发布孪生体查询详情",
            description = "已发布孪生体查询详情-查询构建后的",
            parameters = {
                    @Parameter(name = "arrangeTwinId", description = "孪生体编排id", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "twinId", description = "孪生体主键id", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "abilityId", description = "能力中心id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getPublishTwinDetail")
    public APIResponse<TwinningDefinition> getPublishTwinDetail(String twinId, String abilityId, String arrangeTwinId) {
        log.info("ArrangeDigitalTwinManageMenuController.getPublishTwinDetail:已发布孪生体查询详情请求参数为twinId:{}, abilityId:{}， arrangeTwinId：{}", twinId, abilityId, arrangeTwinId);
        TwinningDefinition publishTwinDetail = arrangeDigitalTwinManageMenuService.getPublishTwinDetail(twinId, abilityId,arrangeTwinId);
        log.info("ArrangeDigitalTwinManageMenuController.getPublishTwinDetail:已发布孪生体查询详情响应参数为:{}", JSON.toJSONString(publishTwinDetail));
        if (publishTwinDetail == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "该孪生体模型未发布或不存在！");
        }
        return APIResponse.success(publishTwinDetail);
    }

    @Operation(
            summary = "已发布模型查询详情",
            description = "已发布模型查询详情-查询构建后的",
            parameters = {
                    @Parameter(name = "aspectId", description = "模型主键id", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "propertyName", description = "孪生体属性名称", required = true, example = "10", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getPublishAspectDetail")
    public APIResponse<JSONObject> getPublishAspectDetail(String aspectId, String propertyName) {
        log.info("ArrangeDigitalTwinManageMenuController.getPublishAspectDetail:已发布模型查询详情： aspectId:{}, propertyName:{}", aspectId, propertyName);
        AspectDefinition publishAspectDetail = arrangeDigitalTwinManageMenuService.getPublishAspectDetail(aspectId);
        JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(publishAspectDetail));
        log.info("ArrangeDigitalTwinManageMenuController.getPublishAspectDetail:已发布模型查询详情响应参数为:{}", JSON.toJSONString(jsonObject));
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


    @Operation(
            summary = "授权保存",
            description = "授权保存",
            parameters = {
                    @Parameter(name = "twinIds", description = "孪生体主键id列表", required = true, example = "10,11", in = ParameterIn.QUERY),
                    @Parameter(name = "abilityId", description = "所在能力中心", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "abilityIds", description = "被授权能力中心ids,多个用逗号拼接", required = true, example = "11,12", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/authorization")
    public APIResponse<String> authorization(String twinIds, String abilityIds, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.authorization:twinIds:{}, abilityIds:{}, abilityId:{}", twinIds, abilityIds, abilityId);
        String response = arrangeDigitalTwinManageMenuService.authorization(twinIds, abilityIds, abilityId);
        log.info("ArrangeDigitalTwinManageMenuController.authorization:孪生体授权响应参数为:{}", JSON.toJSONString(response));
        return APIResponse.success(response);
    }

    @Operation(
            summary = "能力中心列表",
            description = "能力中心列表-孪生体编排基本信息使用",
            parameters = {
                    @Parameter(name = "twinId", description = "孪生体主键id", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "abilityId", description = "所在能力中心", required = true, example = "10", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/twinAbilityList")
    public APIResponse<List<AbilityCenterVo>> twinAbilityList(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.twinAbilityList:twinId:{}, abilityId:{}", twinId, abilityId);
        List<AbilityCenterVo> response = arrangeDigitalTwinManageMenuService.twinAbilityList(twinId, abilityId);
        log.info("ArrangeDigitalTwinManageMenuController.twinAbilityList:孪生体能力中心列表响应参数为:{}", JSON.toJSONString(response));
        return APIResponse.success(response);
    }

    @Operation(
            summary = "计算中心列表",
            description = "计算中心列表-孪生体编排基本信息使用",
            parameters = {
                    @Parameter(name = "twinId", description = "孪生体主键id", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "abilityId", description = "所在能力中心", required = true, example = "10", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/twinCalculateList")
    public APIResponse<List<TwinCalculateCenterEntity>> twinCalculateList(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.twinCalculateList孪生体计算中心列表请求参数：twinId:{}, abilityId:{}", twinId, abilityId);
        List<TwinCalculateCenterEntity> response = arrangeDigitalTwinManageMenuService.twinCalculateList(twinId, abilityId);
        log.info("ArrangeDigitalTwinManageMenuController.twinCalculateList:孪生体计算中心列表响应参数为:{}", JSON.toJSONString(response));
        return APIResponse.success(response);
    }

    @Operation(
            summary = "树形图",
            description = "树形图",
            parameters = {
                    @Parameter(name = "twinId", description = "孪生体主键id", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "abilityId", description = "所在能力中心", required = true, example = "10", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/twinTree")
    public APIResponse<TwinTreeVo> twinTree(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.twinTree:twinId:{}, abilityId:{}", twinId, abilityId);
        TwinTreeVo response = arrangeDigitalTwinManageMenuService.twinTree(twinId, abilityId);
        log.info("ArrangeDigitalTwinManageMenuController.twinTree:孪生体树形图响应参数为:{}", JSON.toJSONString(response));
        return APIResponse.success(response);
    }

    @Operation(
            summary = "孪生体导出",
            description = "孪生体导出",
            parameters = {
                    @Parameter(name = "processType", description = "类型", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "twinId", description = "孪生体主键id", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "abilityId", description = "所在能力中心", required = true, example = "10", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/twinExport")
    public void twinExport(HttpServletRequest request, HttpServletResponse response, String processType, String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.twinExport:twinId:{}, abilityId:{}", twinId, abilityId);
        arrangeDigitalTwinManageMenuService.twinExport(request, response, processType, twinId, abilityId);
    }

    @Operation(
            summary = "数字系统列表",
            description = "数字系统列表",
            parameters = {
                    @Parameter(name = "name", description = "数字系统名称", required = true, example = "10", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/listDataSource")
    public APIResponse<Object> listDataSource(String name) {
        log.info("ArrangeDigitalTwinManageMenuController.listDataSource:name:{}", name);
        return APIResponse.success(arrangeDigitalTwinManageMenuService.listDataSource(name));
    }

    @Operation(
            summary = "首页孪生体库统计-测试",
            description = "首页孪生体库统计-测试",
            parameters = {
                    @Parameter(name = "name", description = "数字系统名称", required = true, example = "10", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/twinStatistics")
    public APIResponse<Object> twinStatistics(AbilityCenterStatisticsRequestParam param) {
        log.info("ArrangeDigitalTwinManageMenuController.twinStatistics:param:{}", param);
        return APIResponse.success(arrangeDigitalTwinManageMenuService.twinStatistics(param));
    }


    @Operation(summary = "孪生体列表-能力中心首页统计", description = "孪生体列表-能力中心首页统计")
    @GetMapping(value = "/twinList")
    public APIResponse<Object> twinList() {
        log.info("ArrangeDigitalTwinManageMenuController.twinList");
        return APIResponse.success(arrangeDigitalTwinManageMenuService.twinList());
    }

}
