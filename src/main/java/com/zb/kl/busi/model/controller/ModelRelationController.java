package com.zb.kl.busi.model.controller;


import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.digitaltwin.dto.TwinRelation;
import com.zb.kl.busi.model.entity.ModelRelation;
import com.zb.kl.busi.model.service.IModelRelationService;
import com.zb.kl.busi.model.vo.*;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.utils.response.Response;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 关系（孪生体）控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:25:53
 */
@Slf4j
@Api(value = "[MODEL] 关系（孪生体）",tags = "[MODEL] 关系（孪生体）")
@RestController
@RequestMapping("/modelRelation")
public class ModelRelationController {

    @Resource
    private IModelRelationService modelRelationService;

    @ApiOperation(value = "列表（分页）",notes = "关系（孪生体）的分页查询列表")
    @GetMapping(value = "/getModelRelationPageList")
    public APIResponse<PageInfo<ModelRelation>> getModelRelationPageList(ModelRelationVo modelRelation){
        log.info("ModelRelationController.getModelRelationPageList:关系（孪生体）的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelRelation));
        APIResponse<PageInfo<ModelRelation>> response = modelRelationService.getModelRelationPageList(modelRelation);
        log.info("ModelRelationController.getModelRelationPageList:关系（孪生体）的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（分页、搜索）",notes = "关系（孪生体）的构建后的完整分页查询列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String", required = true, example = "44d41970353849fd816352badbfc1017"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "小学"),
            @ApiImplicitParam(paramType = "query",name = "sourceType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）",dataType = "String",required = false,example = "UserDef"),
            @ApiImplicitParam(paramType = "query",name = "current",value = "当前页",dataType = "Long",required = true,example = "1"),
            @ApiImplicitParam(paramType = "query",name = "size",value = "页大小",dataType = "Long",required = true,example = "20")
    })
    @GetMapping(value = "/getModelRelationFullPageList")
    public APIResponse<IPage<ModelRelationVo>> getModelRelationFullPageList(String modelId, String search, String sourceType,
                                                                          @RequestParam(value = "current", defaultValue = "0") long current,
                                                                          @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("ModelRelationController.getModelRelationFullPageList:关系（孪生体）的构建后的完整分页查询列表请求参数为:{}, {}, {}, {}, {}", modelId, search, sourceType, current, size);
        APIResponse<IPage<ModelRelationVo>> response = modelRelationService.getModelRelationFullPageList(modelId, search, sourceType, current, size);
        log.info("ModelRelationController.getModelRelationFullPageList:关系（孪生体）的构建后的完整分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（搜索）",notes = "关系（孪生体）的构建后的完整查询列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String", required = true, example = "44d41970353849fd816352badbfc1017"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "小学"),
            @ApiImplicitParam(paramType = "query",name = "sourceType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）",dataType = "String",required = false,example = "UserDef")
    })
    @GetMapping(value = "/getModelRelationFullList")
    public APIResponse<List<ModelRelationVo>> getModelRelationFullList(String modelId, String search, String sourceType){
        log.info("ModelRelationController.getModelRelationFullList:关系（孪生体）的构建后的完整查询列表请求参数为:{}, {}, {}", modelId, search, sourceType);
        APIResponse<List<ModelRelationVo>> response = modelRelationService.getModelRelationFullList(modelId, search, sourceType);
        log.info("ModelRelationController.getModelRelationFullList:关系（孪生体）的查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "列表",notes = "关系（孪生体）的查询列表")
    @GetMapping(value = "/getModelRelationList")
    public APIResponse<List<ModelRelation>> getModelRelationList(ModelRelation modelRelation){
        log.info("ModelRelationController.getModelRelationList:关系（孪生体）的查询列表请求参数为:{}", JSONObject.toJSONString(modelRelation));
        APIResponse<List<ModelRelation>> response = modelRelationService.getModelRelationList(modelRelation);
        log.info("ModelRelationController.getModelRelationList:关系（孪生体）的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "详情（id）",notes = "根据id查询关系（孪生体）的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/getModelRelationDetailById")
    public APIResponse<ModelRelationInsertVo> getModelRelationDetailById(String id){
        log.info("ModelRelationController.getModelRelationDetailById:根据id查询关系（孪生体）的详情的请求参数id为:{}", id);
        APIResponse<ModelRelationInsertVo> response=new APIResponse<>();
        response=modelRelationService.getModelRelationDetailById(id);
        log.info("ModelRelationController.getModelRelationDetailById:根据id查询关系（孪生体）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "保存或更新",notes = "关系（孪生体）的保存或更新接口")
    @PostMapping(value = "/saveOrUpdateModelRelation")
    public APIResponse saveOrUpdateModelRelation(@RequestBody ModelRelationInsertVo modelRelationInsertVo){
        log.info("ModelRelationController.saveOrUpdateModelRelation:关系（孪生体）的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelRelationInsertVo));
        APIResponse<List<ModelRelation>> response=new APIResponse<>();
        response=modelRelationService.saveOrUpdateModelRelation(modelRelationInsertVo);
        log.info("ModelRelationController.saveOrUpdateModelRelation:关系（孪生体）的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "能力中心-实体管理-添加实体",notes = "能力中心-实体管理-添加实体")
    @PostMapping(value = "/addEntityAndRelation")
    public APIResponse addEntityAndRelation(@RequestBody EntityAndRelationAddVo request){
        log.info("ModelRelationController.addEntityAndRelation请求参数为:{}", JSONObject.toJSONString(request));
        return modelRelationService.addEntityAndRelation(request);
    }

    @ApiOperation(value = "能力中心-实体管理-更新实体",notes = "能力中心-实体管理-更新实体")
    @PostMapping(value = "/updateEntityAndRelation")
    public APIResponse updateEntityAndRelation(@RequestBody EntityAndRelationAddVo request){
        log.info("ModelRelationController.updateEntityAndRelation请求参数为:{}", JSONObject.toJSONString(request));
        return modelRelationService.updateEntityAndRelation(request);
    }

    @ApiOperation(value = "Magic添加实体",notes = "Magic添加实体")
    @PostMapping(value = "/addEntityAndRelationMagic")
    public APIResponse addEntityAndRelationMagic(@RequestBody EntityAndRelationAddVo request){
        log.info("ModelRelationController.addEntityAndRelationMagic请求参数为:{}", JSONObject.toJSONString(request));
        return modelRelationService.addEntityAndRelationMagic(request);
    }

    @ApiOperation(value = "Magic更新实体",notes = "Magic更新实体")
    @PostMapping(value = "/updateEntityAndRelationMagic")
    public APIResponse updateEntityAndRelationMagic(@RequestBody EntityAndRelationAddVo request){
        log.info("ModelRelationController.updateEntityAndRelationMagic请求参数为:{}", JSONObject.toJSONString(request));
        return modelRelationService.updateEntityAndRelationMagic(request);
    }

    @ApiOperation(value = "删除（ids）",notes = "关系（孪生体）的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteModelRelation")
    public APIResponse<Object> deleteModelRelation(String ids){
        log.info("ModelRelationController.deleteModelRelation:关系（孪生体）的删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = modelRelationService.deleteModelRelation(ids);
        log.info("ModelRelationController.deleteModelRelation:关系（孪生体）的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体关系图",notes = "查询孪生体关系图")
    @PostMapping(value = "/getTwinRelationGraph")
    public APIResponse getTwinRelationGraph(@RequestBody ModelRelationGraphRequestVo request){
        log.info("ModelRelationController.getTwinRelationGraph:查询孪生体关系图请求参数为:{}", JSONObject.toJSONString(request));
        APIResponse<List<ModelRelationGraphResponseVo>> response=new APIResponse<>();
        response=modelRelationService.getTwinRelationGraph(request);
        log.info("ModelRelationController.getTwinRelationGraph:查询孪生体关系图响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "组织-关系名称", notes = "根据孪生体code和关联孪生体code获取关联信息")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinCode", value = "孪生体code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "twinRelationCode", value = "关联孪生体code", dataType = "String", required = true)
    })
    @GetMapping(value = "/getOrganizationRelation")
    public APIResponse<List<TwinRelation>> getOrganizationRelation(String twinCode, String twinRelationCode){
        if(StringUtils.isEmpty(twinCode) || StringUtils.isEmpty(twinRelationCode)){
            return APIResponse.failure(7,"孪生体code和孪生体关系code不能为空");
        }
        return APIResponse.success(modelRelationService.getOrganizationRelation(twinCode, twinRelationCode));
    }

    @ApiOperation(value = "获取当前实体所属孪生体所关联孪生体的所有实体", notes = "获取当前实体所属孪生体所关联孪生体的所有实体")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinCode", value = "孪生体code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "entityId", value = "当前实体id", dataType = "String", required = true)
    })
    @GetMapping(value = "/getTwinRelationEntity")
    public APIResponse<List<DigitalTwinEntityVo>> getTwinRelationEntity(String twinCode, String entityId){
        if(StringUtils.isEmpty(twinCode) || StringUtils.isEmpty(entityId)){
            return APIResponse.failure(7,"孪生体code和entityId不能为空");
        }
        return APIResponse.success(modelRelationService.getTwinRelationEntity(twinCode, entityId));
    }

    @ApiOperation(value = "获取当前实体所属孪生体所关联孪生体的所有实体", notes = "获取当前实体所属孪生体所关联孪生体的所有实体")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "abilityCode", value = "能力code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "organizationIds", value = "组织id，多个以逗号分割", dataType = "String"),
            @ApiImplicitParam(paramType = "query", name = "entityIds", value = "管理中心实体id,多个以逗号分割", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "entityType", value = "实体类型，1：组织实体，2：元素实体", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "twinCode", value = "孪生体code", dataType = "String", required = true)
    })
    @GetMapping(value = "/manageCenterAddEntity")
    public APIResponse<Object> manageCenterAddEntity(String abilityCode, String organizationIds, String entityIds, int entityType, String twinCode){
        if(entityType == 2 && StrUtil.isEmpty(organizationIds)){
            return APIResponse.failure(-1, "请选择组织");
        }
        return APIResponse.success(modelRelationService.manageCenterAddEntity(abilityCode, organizationIds, entityIds, entityType, twinCode));
    }
}
