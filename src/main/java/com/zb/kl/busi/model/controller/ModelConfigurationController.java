package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelConfiguration;
import com.zb.kl.busi.model.vo.ModelConfigurationVo;
import com.zb.kl.busi.model.service.IModelConfigurationService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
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
@Api(value = "[MODEL] 配置（孪生体）",tags = "[MODEL] 配置（孪生体）")
@RestController
@RequestMapping("/modelConfiguration")
public class ModelConfigurationController {

    @Resource
    private IModelConfigurationService modelConfigurationService;

    @ApiOperation(value = "完整列表（搜索）",notes = "模型配置（孪生体）的查询构建后的完整列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String",required = true,example = "44d41970353849fd816352badbfc1017"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "小学"),
            @ApiImplicitParam(paramType = "query",name = "sourceType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）",dataType = "String",required = false,example = "UserDef")
    })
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

    @ApiOperation(value = "完整列表（分页、搜索）",notes = "模型配置（孪生体）的查询构建后的完整分页列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String",required = true,example = "44d41970353849fd816352badbfc1017"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "小学"),
            @ApiImplicitParam(paramType = "query",name = "sourceType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）",dataType = "String",required = false,example = "UserDef"),
            @ApiImplicitParam(paramType = "query",name = "current",value = "当前页",dataType = "Long",required = true,example = "1"),
            @ApiImplicitParam(paramType = "query",name = "size",value = "页大小",dataType = "Long",required = true,example = "20")
    })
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

    @ApiOperation(value = "列表（分页、搜索）",notes = "模型（孪生体模型）配置的分页查询列表")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<ModelConfiguration>> page(ModelConfigurationVo modelConfiguration){
        log.info("ModelConfigurationController.page:模型（孪生体模型）配置的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelConfiguration));
        APIResponse<PageInfo<ModelConfiguration>> response = new APIResponse<>();
        response = modelConfigurationService.getModelConfigurationPageList(modelConfiguration);
        log.info("ModelConfigurationController.page:模型（孪生体模型）配置的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "列表（搜索）",notes = "模型（孪生体模型）配置的查询列表")
    @GetMapping(value = "/list")
    public APIResponse<List<ModelConfiguration>> list(ModelConfiguration modelConfiguration){
        log.info("ModelConfigurationController.list:模型（孪生体模型）配置的查询列表请求参数为:{}", JSONObject.toJSONString(modelConfiguration));
        APIResponse<List<ModelConfiguration>> response = new APIResponse<>();
        response = modelConfigurationService.getModelConfigurationList(modelConfiguration);
        log.info("ModelConfigurationController.list:模型（孪生体模型）配置的查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "详情（id）",notes = "根据id查询模型配置（孪生体）的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/detailById")
    public APIResponse<ModelConfigurationVo> detailById(String id){
        log.info("ModelConfigurationController.detailById:根据id查询模型配置（孪生体）的详情的请求参数id为:{}", id);
        APIResponse<ModelConfigurationVo> response = new APIResponse<>();
        response = modelConfigurationService.getModelConfigurationDetailById(id);
        log.info("ModelConfigurationController.detailById:根据id查询模型配置（孪生体）的详情的响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "新增或编辑",notes = "新增或编辑接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody ModelConfigurationVo modelConfigurationVo){
        log.info("ModelConfigurationController.saveOrUpdate:模型（孪生体模型）配置的新增或编辑接口请求参数为:{}", JSONObject.toJSONString(modelConfigurationVo));
        APIResponse<Object> response=new APIResponse<>();
        response = modelConfigurationService.saveOrUpdateModelConfiguration(modelConfigurationVo);
        log.info("ModelConfigurationController.saveOrUpdate:模型（孪生体模型）配置的新增或编辑接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除",notes = "删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("ModelConfigurationController.delete:模型（孪生体模型）配置的删除接口请求参数为:{}", ids);
        APIResponse<Object> response;
        response = modelConfigurationService.deleteModelConfiguration(ids);
        log.info("ModelConfigurationController.delete:模型（孪生体模型）配置的删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
