package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.model.vo.ModelServiceExternalVo;
import com.zb.kl.busi.model.entity.ModelService;
import com.zb.kl.busi.model.vo.ModelServiceVo;
import com.zb.kl.busi.model.service.IModelServiceService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.types.CategoryType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.StringToClassMapItem;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 服务（孪生体、数字模型等）控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-08-29 14:26:31
 */
@Slf4j
@Tag(name = "[MODEL] 服务（孪生体、数字模型）",description = "[MODEL] 服务（孪生体、数字模型）")
@RestController
@RequestMapping("/modelService")
public class ModelServiceController {

    @Resource
    private IModelServiceService modelServiceService;

    @Operation(
            summary = "列表（分页、搜索）",
            description = "服务（孪生体、数字模型等）的分页查询列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "originType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）", required = false, example = "UserDef", in = ParameterIn.QUERY),
                    @Parameter(name = "processType", description = "辅助代码类型（js、drools）", required = false, example = "js", in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelServicePageList")
    public APIResponse<IPage<ModelServiceVo>> getModelServicePageList(String modelId,
                                                                    String search,
                                                                    String sourceType,
                                                                    String processType,
                                                                    @RequestParam(value = "current", defaultValue = "0") long current,
                                                                    @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("ModelServiceController.getModelServicePageList:服务（孪生体、数字模型等）的分页查询列表请求参数为: modelId:{}，search:{}，sourceType:{}，processType:{}，current:{}，size:{}", modelId, search, sourceType, processType, current, size);
        APIResponse<IPage<ModelServiceVo>> response = new APIResponse<>();
        response = modelServiceService.getModelServicePageList(modelId, search, sourceType, processType, current, size);
        log.info("ModelServiceController.getModelServicePageList:服务（孪生体、数字模型等）的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（分页、搜索）",
            description = "服务（孪生体、数字模型等）的完整分页查询列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "sourceType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）", required = false, example = "UserDef", in = ParameterIn.QUERY),
                    @Parameter(name = "processType", description = "辅助代码类型（js、drools）", required = false, example = "js", in = ParameterIn.QUERY),
                    @Parameter(name = "externalMcp", description = "MCP是否对外", required = false, example = "false", in = ParameterIn.QUERY),
                    @Parameter(name = "category", description = "所属分类", required = false, example = CategoryType.UNKNOWN, in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelServiceFullPageList")
    public APIResponse<IPage<ModelServiceVo>> getModelServiceFullPageList(String modelId,
                                                                    @Nullable String search,
                                                                    @Nullable String sourceType,
                                                                    @Nullable String processType,
                                                                    @Nullable Boolean externalMcp,
                                                                    @Nullable String category,
                                                                    @RequestParam(value = "current", defaultValue = "0") long current,
                                                                    @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("ModelServiceController.getModelServiceFullPageList:服务（孪生体、数字模型等）的分页查询列表请求参数为: modelId:{}，search:{}，sourceType:{}，processType:{}，externalMcp:{}，category:{}，current:{}，size:{}", modelId, search, sourceType, processType, externalMcp, category, current, size);
        APIResponse<IPage<ModelServiceVo>> response = new APIResponse<>();
        response = modelServiceService.getModelServiceFullPageList(modelId, search, sourceType, processType, externalMcp, category, current, size);
        log.info("ModelServiceController.getModelServiceFullPageList:服务（孪生体、数字模型等）的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表（搜索）",description = "服务（孪生体、数字模型等）的查询列表")
    @GetMapping(value = "/getModelServiceList")
    public APIResponse<List<ModelService>> getModelServiceList(ModelService modelService){
        log.info("ModelServiceController.getModelServiceList:服务（孪生体、数字模型等）的查询列表请求参数为:{}", JSONObject.toJSONString(modelService));
        APIResponse<List<ModelService>> response=new APIResponse<>();
        response=modelServiceService.getModelServiceList(modelService);
        log.info("ModelServiceController.getModelServiceList:服务（孪生体、数字模型等）的查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（搜索）",
            description = "服务（孪生体、数字模型等）的构建后的完整服务查询列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "sourceType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）", required = false, example = "UserDef", in = ParameterIn.QUERY),
                    @Parameter(name = "processType", description = "辅助代码类型（js、drools）", required = false, example = "js", in = ParameterIn.QUERY),
                    @Parameter(name = "externalMcp", description = "MCP是否对外", required = false, example = "false", in = ParameterIn.QUERY),
                    @Parameter(name = "category", description = "所属分类", required = false, example = CategoryType.UNKNOWN, in = ParameterIn.QUERY),
            }
    )
    @GetMapping(value = "/getModelServiceFullList")
    public APIResponse<List<ModelServiceVo>> getModelServiceFullList(String modelId,
                                                                     @Nullable String search,
                                                                     @Nullable String sourceType,
                                                                     @Nullable String processType,
                                                                     @Nullable Boolean externalMcp,
                                                                     @Nullable String category){
        log.info("ModelServiceController.getModelServiceFullList:服务（孪生体、数字模型等）的查询构建后的完整服务列表请求参数为: modelId:{}，search:{}，sourceType:{}，processType:{}，sourceType:{}，processType:{}", modelId, search, sourceType, processType, externalMcp, category);
        APIResponse<List<ModelServiceVo>> response = new APIResponse<>();
        response = modelServiceService.getModelServiceFullList(modelId, search, sourceType, processType, externalMcp, category);
        log.info("ModelServiceController.getModelServiceFullList:服务（孪生体、数字模型等）的查询构建后的完整服务列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "详情（id）",
            description = "根据id查询服务（孪生体、数字模型等）的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY),
                    @Parameter(name = "modelId", description = "当前模型id, 若是非重写服务可忽略", required = false, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailById")
    public APIResponse<ModelServiceVo> detailById(String id, @RequestParam(required = false) String modelId){
        log.info("ModelServiceController.detailById:根据id查询服务（孪生体、数字模型等）的详情的请求参数id为:{}, modelId:{}", id, modelId);
        APIResponse<ModelServiceVo> response = new APIResponse<>();
        response = modelServiceService.getModelServiceDetailById(id, modelId);
        log.info("ModelServiceController.detailById:根据id查询服务（孪生体、数字模型等）的详情的响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "保存或更新",description = "服务（孪生体、数字模型等）的保存或更新接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody ModelServiceVo modelServiceVo){
        log.info("ModelServiceController.saveOrUpdate:服务（孪生体、数字模型等）的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelServiceVo));
        APIResponse<Object> response = new APIResponse<>();
        response = modelServiceService.saveOrUpdateModelService(modelServiceVo);
        log.info("ModelServiceController.saveOrUpdate:服务（孪生体、数字模型等）的新增或者保存接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "保存或更新服务（是否对外）",description = "服务（MCP，是否对外）的保存或更新接口", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            description = "服务信息，包括服务id和MCP是否对外",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(
                            type = "object",
                            requiredProperties = {"externalMcp"},
                            properties = {
                                    @StringToClassMapItem(
                                            key = "id",
                                            value = String.class
                                    ),
                                    @StringToClassMapItem(
                                            key = "modelId",
                                            value = String.class
                                    ),
                                    @StringToClassMapItem(
                                            key = "code",
                                            value = String.class
                                    ),
                                    @StringToClassMapItem(
                                            key = "externalMcp",
                                            value = Boolean.class
                                    )
                            }
                    ),
                    examples = @ExampleObject(
                            name = "示例请求",
                            value = """
                                    {
                                        "modelId": "ToolAgent",
                                        "code": "SERV_t13",
                                        "externalMcp": true
                                    }"""
                    )
            )
    ))
    @PostMapping(value = "/saveOrUpdateService")
    public APIResponse<Object> saveOrUpdateService(@RequestBody ModelServiceVo modelServiceVo){
        log.info("ModelServiceController.saveOrUpdateService:服务（MCP，是否对外）的保存或更新接口请求参数为:{}", JSONObject.toJSONString(modelServiceVo));
        APIResponse<Object> response;
        response = modelServiceService.saveOrUpdateService(modelServiceVo);
        log.info("ModelServiceController.saveOrUpdateService:服务（MCP，是否对外）的保存或更新接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "删除、批量删除",
            description = "服务（孪生体、数字模型等）的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY),
                    @Parameter(name = "modelId", description = "当前模型id", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids, @RequestParam(required = true) String modelId){
        log.info("ModelServiceController.delete:服务（孪生体、数字模型等）的删除接口请求参数为:ids:{}, modelId:{}", ids, modelId);
        APIResponse<Object> response = new APIResponse<>();
        response = modelServiceService.deleteModelService(ids, modelId);
        log.info("ModelServiceController.delete:服务（孪生体、数字模型等）的删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "对外服务",description = "对外服务操作接口")
    @PostMapping(value = "/external")
    public APIResponse<Object> external(@RequestBody List<ModelServiceExternalVo> externalVoList){
        log.info("ModelServiceController.external:服务（孪生体、数字模型等）的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(externalVoList));
        APIResponse<Object> response = new APIResponse<>();
        response = modelServiceService.external(externalVoList);
        log.info("ModelServiceController.external:服务（孪生体、数字模型等）的新增或者保存接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "所属分类列表",description = "服务所属分类列表")
    @GetMapping(value = "/categories")
    public APIResponse<Object> categories(){
        APIResponse<Object> response = modelServiceService.categories();
        log.info("ModelServiceController.categories:服务所属分类列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

}
