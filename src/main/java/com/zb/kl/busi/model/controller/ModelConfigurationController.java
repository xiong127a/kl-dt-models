package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelConfiguration;
import com.zb.kl.busi.model.vo.ModelConfigurationVo;
import com.zb.kl.busi.model.service.IModelConfigurationService;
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
 * 模型（孪生体模型）配置控制器
 * </p>
 *
 * @author qianyue
 * @since 2025-03-23 16:51:07
 */
@Slf4j
@Tag(name = "[MODEL] 配置（孪生体）",description = "[MODEL] 配置（孪生体）")
@RestController
@RequestMapping("/modelConfiguration")
public class ModelConfigurationController {

    @Resource
    private IModelConfigurationService modelConfigurationService;

    @Operation(
            summary = "完整列表（搜索）",
            description = "模型配置（孪生体）的查询构建后的完整列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "sourceType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）", required = false, example = "UserDef", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/fullList")
    public APIResponse<List<ModelConfigurationVo>> fullList(String modelId,
                                                                       String search,
                                                                       String sourceType){
        log.info("ModelConfigurationController.fullList:模型配置（孪生体）的查询构建后的完整列表请求参数为: modelId:{}，search:{}，sourceType:{}", modelId, search, sourceType);
        APIResponse<List<ModelConfigurationVo>> response = new APIResponse<>();
        response = modelConfigurationService.fullList(modelId, search, sourceType);
        log.info("ModelConfigurationController.fullList:模型配置（孪生体）的查询构建后的完整列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（分页、搜索）",
            description = "模型配置（孪生体）的查询构建后的完整分页列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "sourceType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）", required = false, example = "UserDef", in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/fullPageList")
    public APIResponse<IPage<ModelConfigurationVo>> fullPageList(String modelId,
                                                                            String search,
                                                                            String sourceType,
                                                                            @RequestParam(value = "current", defaultValue = "1") long current,
                                                                            @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("ModelConfigurationController.fullPageList:模型配置（孪生体）的查询构建后的完整列表（分页）请求参数为: modelId:{}，search:{}，sourceType:{}", modelId, search, sourceType);
        APIResponse<IPage<ModelConfigurationVo>> response = new APIResponse<>();
        response = modelConfigurationService.fullPageList(modelId, search, sourceType, current, size);
        log.info("ModelConfigurationController.fullPageList:模型配置（孪生体）的查询构建后的完整列表（分页）响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表（分页、搜索）",description = "模型（孪生体模型）配置的分页查询列表")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<ModelConfiguration>> page(ModelConfigurationVo modelConfiguration){
        log.info("ModelConfigurationController.page:模型（孪生体模型）配置的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelConfiguration));
        APIResponse<PageInfo<ModelConfiguration>> response = new APIResponse<>();
        response = modelConfigurationService.getModelConfigurationPageList(modelConfiguration);
        log.info("ModelConfigurationController.page:模型（孪生体模型）配置的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表（搜索）",description = "模型（孪生体模型）配置的查询列表")
    @GetMapping(value = "/list")
    public APIResponse<List<ModelConfiguration>> list(ModelConfiguration modelConfiguration){
        log.info("ModelConfigurationController.list:模型（孪生体模型）配置的查询列表请求参数为:{}", JSONObject.toJSONString(modelConfiguration));
        APIResponse<List<ModelConfiguration>> response = new APIResponse<>();
        response = modelConfigurationService.getModelConfigurationList(modelConfiguration);
        log.info("ModelConfigurationController.list:模型（孪生体模型）配置的查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "详情（id）",
            description = "根据id查询模型配置（孪生体）的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailById")
    public APIResponse<ModelConfigurationVo> detailById(String id){
        log.info("ModelConfigurationController.detailById:根据id查询模型配置（孪生体）的详情的请求参数id为:{}", id);
        APIResponse<ModelConfigurationVo> response = new APIResponse<>();
        response = modelConfigurationService.getModelConfigurationDetailById(id);
        log.info("ModelConfigurationController.detailById:根据id查询模型配置（孪生体）的详情的响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "新增或编辑",description = "新增或编辑接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody ModelConfigurationVo modelConfigurationVo){
        log.info("ModelConfigurationController.saveOrUpdate:模型（孪生体模型）配置的新增或编辑接口请求参数为:{}", JSONObject.toJSONString(modelConfigurationVo));
        APIResponse<Object> response=new APIResponse<>();
        response = modelConfigurationService.saveOrUpdateModelConfiguration(modelConfigurationVo);
        log.info("ModelConfigurationController.saveOrUpdate:模型（孪生体模型）配置的新增或编辑接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "删除",
            description = "删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("ModelConfigurationController.delete:模型（孪生体模型）配置的删除接口请求参数为:{}", ids);
        APIResponse<Object> response;
        response = modelConfigurationService.deleteModelConfiguration(ids);
        log.info("ModelConfigurationController.delete:模型（孪生体模型）配置的删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "预览",
            description = "配置可视化接口",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "ToolAgent", in = ParameterIn.QUERY),
                    @Parameter(name = "confCode", description = "配置code", required = true, example = "prompt", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/preview")
    public APIResponse<Object> preview(String modelId, String confCode){
        log.info("ModelConfigurationController.preview:模型（孪生体模型）配置的预览接口请求参数为:: modelId:{}, confCode:{}", modelId, confCode);
        APIResponse<Object> response;
        response = modelConfigurationService.preview(modelId, confCode);
        log.info("ModelConfigurationController.preview:模型（孪生体模型）配置的预览接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }
   

}
