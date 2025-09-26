package com.zb.kl.busi.model.controller;


import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.digitaltwin.dto.TwinRelation;
import com.zb.kl.busi.model.entity.ModelRelation;
import com.zb.kl.busi.model.service.IModelRelationService;
import com.zb.kl.busi.model.vo.*;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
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
@Tag(name = "[MODEL] 关系（孪生体）",description = "[MODEL] 关系（孪生体）")
@RestController
@RequestMapping("/modelRelation")
public class ModelRelationController {

    @Resource
    private IModelRelationService modelRelationService;

    @Operation(summary = "列表（分页）",description = "关系（孪生体）的分页查询列表")
    @GetMapping(value = "/getModelRelationPageList")
    public APIResponse<PageInfo<ModelRelation>> getModelRelationPageList(ModelRelationVo modelRelation){
        log.info("ModelRelationController.getModelRelationPageList:关系（孪生体）的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelRelation));
        APIResponse<PageInfo<ModelRelation>> response = modelRelationService.getModelRelationPageList(modelRelation);
        log.info("ModelRelationController.getModelRelationPageList:关系（孪生体）的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "查询当前本体和关联本体,不分页",description = "查询当前本体的关系,不分页")
    @GetMapping(value = "/getModelAndRelationModels")
    public APIResponse<ModelAndRelationVo> getModelAndRelationModels(ModelRelationVo modelRelation){
        log.info("ModelRelationController.getModelAndRelationModels:查询当前本体和关联本体的请求参数为:{}", JSONObject.toJSONString(modelRelation));
        APIResponse<ModelAndRelationVo> response = modelRelationService.getModelAndRelationModels(modelRelation);
        log.info("ModelRelationController.getModelAndRelationModels:查询当前本体和关联本体的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（分页、搜索）",
            description = "关系（孪生体）的构建后的完整分页查询列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "sourceType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）", required = false, example = "UserDef", in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelRelationFullPageList")
    public APIResponse<IPage<ModelRelationVo>> getModelRelationFullPageList(String modelId, String search, String sourceType,
                                                                          @RequestParam(value = "current", defaultValue = "0") long current,
                                                                          @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("ModelRelationController.getModelRelationFullPageList:关系（孪生体）的构建后的完整分页查询列表请求参数为:{}, {}, {}, {}, {}", modelId, search, sourceType, current, size);
        APIResponse<IPage<ModelRelationVo>> response = modelRelationService.getModelRelationFullPageList(modelId, search, sourceType, current, size);
        log.info("ModelRelationController.getModelRelationFullPageList:关系（孪生体）的构建后的完整分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（搜索）",
            description = "关系（孪生体）的构建后的完整查询列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "sourceType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）", required = false, example = "UserDef", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelRelationFullList")
    public APIResponse<List<ModelRelationVo>> getModelRelationFullList(String modelId, String search, String sourceType){
        log.info("ModelRelationController.getModelRelationFullList:关系（孪生体）的构建后的完整查询列表请求参数为:{}, {}, {}", modelId, search, sourceType);
        APIResponse<List<ModelRelationVo>> response = modelRelationService.getModelRelationFullList(modelId, search, sourceType);
        log.info("ModelRelationController.getModelRelationFullList:关系（孪生体）的查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表",description = "关系（孪生体）的查询列表")
    @GetMapping(value = "/getModelRelationList")
    public APIResponse<List<ModelRelation>> getModelRelationList(ModelRelation modelRelation){
        log.info("ModelRelationController.getModelRelationList:关系（孪生体）的查询列表请求参数为:{}", JSONObject.toJSONString(modelRelation));
        APIResponse<List<ModelRelation>> response = modelRelationService.getModelRelationList(modelRelation);
        log.info("ModelRelationController.getModelRelationList:关系（孪生体）的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "详情（id）",
            description = "根据id查询关系（孪生体）的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelRelationDetailById")
    public APIResponse<ModelRelationInsertVo> getModelRelationDetailById(String id){
        log.info("ModelRelationController.getModelRelationDetailById:根据id查询关系（孪生体）的详情的请求参数id为:{}", id);
        APIResponse<ModelRelationInsertVo> response=new APIResponse<>();
        response=modelRelationService.getModelRelationDetailById(id);
        log.info("ModelRelationController.getModelRelationDetailById:根据id查询关系（孪生体）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "保存或更新",description = "关系（孪生体）的保存或更新接口")
    @PostMapping(value = "/saveOrUpdateModelRelation")
    public APIResponse saveOrUpdateModelRelation(@RequestBody ModelRelationInsertVo modelRelationInsertVo){
        log.info("ModelRelationController.saveOrUpdateModelRelation:关系（孪生体）的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelRelationInsertVo));
        APIResponse<List<ModelRelation>> response=new APIResponse<>();
        response=modelRelationService.saveOrUpdateModelRelation(modelRelationInsertVo);
        log.info("ModelRelationController.saveOrUpdateModelRelation:关系（孪生体）的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "能力中心-实体管理-添加实体",description = "能力中心-实体管理-添加实体")
    @PostMapping(value = "/addEntityAndRelation")
    public APIResponse addEntityAndRelation(@RequestBody EntityAndRelationAddVo request){
        log.info("ModelRelationController.addEntityAndRelation请求参数为:{}", JSONObject.toJSONString(request));
        return modelRelationService.addEntityAndRelation(request);
    }

    @Operation(summary = "能力中心-实体管理-更新实体",description = "能力中心-实体管理-更新实体")
    @PostMapping(value = "/updateEntityAndRelation")
    public APIResponse updateEntityAndRelation(@RequestBody EntityAndRelationAddVo request){
        log.info("ModelRelationController.updateEntityAndRelation请求参数为:{}", JSONObject.toJSONString(request));
        return modelRelationService.updateEntityAndRelation(request);
    }

    @Operation(summary = "Magic添加实体",description = "Magic添加实体")
    @PostMapping(value = "/addEntityAndRelationMagic")
    public APIResponse addEntityAndRelationMagic(@RequestBody EntityAndRelationAddVo request){
        log.info("ModelRelationController.addEntityAndRelationMagic请求参数为:{}", JSONObject.toJSONString(request));
        return modelRelationService.addEntityAndRelationMagic(request);
    }

    @Operation(summary = "Magic更新实体",description = "Magic更新实体")
    @PostMapping(value = "/updateEntityAndRelationMagic")
    public APIResponse updateEntityAndRelationMagic(@RequestBody EntityAndRelationAddVo request){
        log.info("ModelRelationController.updateEntityAndRelationMagic请求参数为:{}", JSONObject.toJSONString(request));
        return modelRelationService.updateEntityAndRelationMagic(request);
    }

    @Operation(
            summary = "删除（ids）",
            description = "关系（孪生体）的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/deleteModelRelation")
    public APIResponse<Object> deleteModelRelation(String ids){
        log.info("ModelRelationController.deleteModelRelation:关系（孪生体）的删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = modelRelationService.deleteModelRelation(ids);
        log.info("ModelRelationController.deleteModelRelation:关系（孪生体）的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "孪生体关系图",description = "查询孪生体关系图")
    @PostMapping(value = "/getTwinRelationGraph")
    public APIResponse getTwinRelationGraph(@RequestBody ModelRelationGraphRequestVo request){
        log.info("ModelRelationController.getTwinRelationGraph:查询孪生体关系图请求参数为:{}", JSONObject.toJSONString(request));
        APIResponse<List<ModelRelationGraphResponseVo>> response=new APIResponse<>();
        response=modelRelationService.getTwinRelationGraph(request);
        log.info("ModelRelationController.getTwinRelationGraph:查询孪生体关系图响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "组织-关系名称",
            description = "根据孪生体code和关联孪生体code获取关联信息",
            parameters = {
                    @Parameter(name = "twinCode", description = "孪生体code", required = true, in = ParameterIn.QUERY),
                    @Parameter(name = "twinRelationCode", description = "关联孪生体code", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getOrganizationRelation")
    public APIResponse<List<TwinRelation>> getOrganizationRelation(String twinCode, String twinRelationCode){
        if(StringUtils.isEmpty(twinCode) || StringUtils.isEmpty(twinRelationCode)){
            return APIResponse.failure(7,"孪生体code和孪生体关系code不能为空");
        }
        return APIResponse.success(modelRelationService.getOrganizationRelation(twinCode, twinRelationCode));
    }

    @Operation(
            summary = "获取当前实体所属孪生体所关联孪生体的所有实体",
            description = "获取当前实体所属孪生体所关联孪生体的所有实体",
            parameters = {
                    @Parameter(name = "twinCode", description = "孪生体code", required = true, in = ParameterIn.QUERY),
                    @Parameter(name = "entityId", description = "当前实体id", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getTwinRelationEntity")
    public APIResponse<List<DigitalTwinEntityVo>> getTwinRelationEntity(String twinCode, String entityId){
        if(StringUtils.isEmpty(twinCode) || StringUtils.isEmpty(entityId)){
            return APIResponse.failure(7,"孪生体code和entityId不能为空");
        }
        return APIResponse.success(modelRelationService.getTwinRelationEntity(twinCode, entityId));
    }

    @Operation(
            summary = "获取当前实体所属孪生体所关联孪生体的所有实体",
            description = "获取当前实体所属孪生体所关联孪生体的所有实体",
            parameters = {
                    @Parameter(name = "abilityCode", description = "能力code", required = true, in = ParameterIn.QUERY),
                    @Parameter(name = "organizationIds", description = "组织id，多个以逗号分割", in = ParameterIn.QUERY),
                    @Parameter(name = "entityIds", description = "管理中心实体id,多个以逗号分割", required = true, in = ParameterIn.QUERY),
                    @Parameter(name = "entityType", description = "实体类型，1：组织实体，2：元素实体", required = true, in = ParameterIn.QUERY),
                    @Parameter(name = "twinCode", description = "孪生体code", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/manageCenterAddEntity")
    public APIResponse<Object> manageCenterAddEntity(String abilityCode, String organizationIds, String entityIds, int entityType, String twinCode){
        if(entityType == 2 && StrUtil.isEmpty(organizationIds)){
            return APIResponse.failure(-1, "请选择组织");
        }
        return APIResponse.success(modelRelationService.manageCenterAddEntity(abilityCode, organizationIds, entityIds, entityType, twinCode));
    }
}
