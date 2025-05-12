package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.model.entity.ModelProperty;
import com.zb.kl.busi.model.vo.ModelPropertyVo;
import com.zb.kl.busi.model.service.IModelPropertyService;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 模型属性（孪生体、数字模型等）控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-08-27 17:43:20
 */
@Slf4j
@Tag(name = "[MODEL] 属性（孪生体、数字模型等）",description = "[MODEL] 属性（孪生体、数字模型等）")
@RestController
@RequestMapping("/modelProperty")
public class ModelPropertyController {

    @Resource
    private IModelPropertyService modelPropertyService;

    @Operation(
            summary = "列表（分页、搜索）",
            description = "模型属性（孪生体、数字模型等）的分页查询列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "a1950f4d9ab042eca9daa405661f8eb4", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "sourceType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）", required = false, example = "UserDef", in = ParameterIn.QUERY),
                    @Parameter(name = "aspectId", description = "数字模型id", required = false, example = "5deffbc687c84f6985a4d0bb7bc7a615", in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelPropertyPageList")
    public APIResponse<IPage<ModelProperty>> getModelPropertyPageList(String modelId,
                                                                      String search,
                                                                      String sourceType,
                                                                      String aspectId,
                                                                      @RequestParam(value = "current", defaultValue = "0") long current,
                                                                      @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("ModelPropertyController.getModelPropertyPageList:模型属性（孪生体、数字模型等）的分页查询列表请求参数为: search:{}，sourceType:{}，aspectId:{}，current:{}，size:{}", search, sourceType, aspectId, current, size);
        APIResponse<IPage<ModelProperty>> response = new APIResponse<>();
        response = modelPropertyService.getModelPropertyPageList(modelId, search, sourceType, aspectId, current, size);
        log.info("ModelPropertyController.getModelPropertyPageList:模型属性（孪生体、数字模型等）的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "列表（搜索）",
            description = "模型属性（孪生体、数字模型等）的查询列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "a1950f4d9ab042eca9daa405661f8eb4", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "sourceType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）", required = false, example = "UserDef", in = ParameterIn.QUERY),
                    @Parameter(name = "aspectId", description = "数字模型id", required = false, example = "5deffbc687c84f6985a4d0bb7bc7a615", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelPropertyList")
    public APIResponse<List<ModelProperty>> getModelPropertyList(String modelId,
                                                                 String search,
                                                                 String sourceType,
                                                                 String aspectId){
        log.info("ModelPropertyController.getModelPropertyList:模型属性（孪生体、数字模型等）的查询列表请求参数为: modelId:{}，search:{}，sourceType:{}，aspectId:{}", modelId, search, sourceType, aspectId);
        APIResponse<List<ModelProperty>> response = new APIResponse<>();
        response = modelPropertyService.getModelPropertyList(modelId, search, sourceType, aspectId);
        log.info("ModelPropertyController.getModelPropertyList:模型属性（孪生体、数字模型等）的查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（搜索）",
            description = "模型属性（孪生体、数字模型等）的查询构建后的完整列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "sourceType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）", required = false, example = "UserDef", in = ParameterIn.QUERY),
                    @Parameter(name = "aspectType", description = "数字模型类型", required = false, example = "时空模型", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelPropertyFullList")
    public APIResponse<List<ModelPropertyVo>> getModelPropertyFullList(String modelId,
                                                                 String search,
                                                                 String sourceType,
                                                                 String aspectType){
        log.info("ModelPropertyController.getModelPropertyFullList:模型属性（孪生体、数字模型等）的查询构建后的完整列表请求参数为: modelId:{}，search:{}，sourceType:{}，aspectType:{}", modelId, search, sourceType, aspectType);
        APIResponse<List<ModelPropertyVo>> response = new APIResponse<>();
        response = modelPropertyService.getModelPropertyFullList(modelId, search, sourceType, aspectType);
        log.info("ModelPropertyController.getModelPropertyFullList:模型属性（孪生体、数字模型等）的查询构建后的完整列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（分页、搜索）",
            description = "模型属性（孪生体、数字模型等）的查询构建后的完整分页列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "sourceType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）", required = false, example = "UserDef", in = ParameterIn.QUERY),
                    @Parameter(name = "aspectType", description = "数字模型类型", required = false, example = "时空模型", in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelPropertyFullPageList")
    public APIResponse<IPage<ModelPropertyVo>> getModelPropertyFullPageList(String modelId,
                                                                     String search,
                                                                     String sourceType,
                                                                     String aspectType,
                                                                     @RequestParam(value = "current", defaultValue = "1") long current,
                                                                     @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("ModelPropertyController.getModelPropertyFullPageList:模型属性（孪生体、数字模型等）的查询构建后的完整列表（分页）请求参数为: modelId:{}，search:{}，sourceType:{}，aspectType:{}", modelId, search, sourceType, aspectType);
        APIResponse<IPage<ModelPropertyVo>> response = new APIResponse<>();
        response = modelPropertyService.getModelPropertyFullPageList(modelId, search, sourceType, aspectType, current, size);
        log.info("ModelPropertyController.getModelPropertyFullPageList:模型属性（孪生体、数字模型等）的查询构建后的完整列表（分页）响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "详情（id）",
            description = "根据id查询模型属性（孪生体、数字模型等）的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailById")
    public APIResponse<ModelPropertyVo> detailById(String id){
        log.info("ModelPropertyController.detailById:根据id查询模型属性（孪生体、数字模型等）的详情的请求参数id为:{}", id);
        APIResponse<ModelPropertyVo> response = new APIResponse<>();
        response = modelPropertyService.getModelPropertyDetailById(id);
        log.info("ModelPropertyController.detailById:根据id查询模型属性（孪生体、数字模型等）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "保存或更新（自定义模型）",description = "模型属性（孪生体、数字模型等）的保存或更新（自定义模型）接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody ModelPropertyVo modelPropertyVo){
        log.info("ModelPropertyController.saveOrUpdate:模型属性（孪生体、数字模型等）的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelPropertyVo));
        APIResponse<Object> response = new APIResponse<>();
        response = modelPropertyService.saveOrUpdateModelProperty(modelPropertyVo);
        log.info("ModelPropertyController.saveOrUpdate:模型属性（孪生体、数字模型等）的新增或者保存接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "删除、批量删除",
            description = "模型属性（孪生体、数字模型等）的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("ModelPropertyController.delete:模型属性（孪生体、数字模型等）的删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = modelPropertyService.deleteModelProperty(ids);
        log.info("ModelPropertyController.delete:模型属性（孪生体、数字模型等）的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
