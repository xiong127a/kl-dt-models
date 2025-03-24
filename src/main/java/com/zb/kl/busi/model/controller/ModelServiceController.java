package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.model.vo.ModelServiceExternalVo;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelService;
import com.zb.kl.busi.model.vo.ModelServiceVo;
import com.zb.kl.busi.model.service.IModelServiceService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtmetadata.types.ProcessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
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
@Api(value = "[MODEL] 服务（孪生体、数字模型）",tags = "[MODEL] 服务（孪生体、数字模型）")
@RestController
@RequestMapping("/modelService")
public class ModelServiceController {

    @Resource
    private IModelServiceService modelServiceService;

    @ApiOperation(value = "列表（分页、搜索）",notes = "服务（孪生体、数字模型等）的分页查询列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String",required = true,example = "44d41970353849fd816352badbfc1017"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "小学"),
            @ApiImplicitParam(paramType = "query",name = "originType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）",dataType = "OriginType",required = false,example = "UserDef"),
            @ApiImplicitParam(paramType = "query",name = "processType",value = "辅助代码类型（js、drools）",dataType = "String",required = false,example = "js"),
            @ApiImplicitParam(paramType = "query",name = "current",value = "当前页",dataType = "Long",required = true,example = "1"),
            @ApiImplicitParam(paramType = "query",name = "size",value = "页大小",dataType = "Long",required = true,example = "20")
    })
    @GetMapping(value = "/getModelServicePageList")
    public APIResponse<IPage<ModelService>> getModelServicePageList(String modelId,
                                                                    String search,
                                                                    String sourceType,
                                                                    String processType,
                                                                    @RequestParam(value = "current", defaultValue = "0") long current,
                                                                    @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("ModelServiceController.getModelServicePageList:服务（孪生体、数字模型等）的分页查询列表请求参数为: modelId:{}，search:{}，sourceType:{}，processType:{}，current:{}，size:{}", modelId, search, sourceType, processType, current, size);
        APIResponse<IPage<ModelService>> response = new APIResponse<>();
        response = modelServiceService.getModelServicePageList(modelId, search, sourceType, processType, current, size);
        log.info("ModelServiceController.getModelServicePageList:服务（孪生体、数字模型等）的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（分页、搜索）",notes = "服务（孪生体、数字模型等）的完整分页查询列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String",required = true,example = "44d41970353849fd816352badbfc1017"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "小学"),
            @ApiImplicitParam(paramType = "query",name = "originType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）",dataType = "OriginType",required = false,example = "UserDef"),
            @ApiImplicitParam(paramType = "query",name = "processType",value = "辅助代码类型（js、drools）",dataType = "String",required = false,example = "js"),
            @ApiImplicitParam(paramType = "query",name = "current",value = "当前页",dataType = "Long",required = true,example = "1"),
            @ApiImplicitParam(paramType = "query",name = "size",value = "页大小",dataType = "Long",required = true,example = "20")
    })
    @GetMapping(value = "/getModelServiceFullPageList")
    public APIResponse<IPage<ModelServiceVo>> getModelServiceFullPageList(String modelId,
                                                                    String search,
                                                                    String sourceType,
                                                                    String processType,
                                                                    @RequestParam(value = "current", defaultValue = "0") long current,
                                                                    @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("ModelServiceController.getModelServiceFullPageList:服务（孪生体、数字模型等）的分页查询列表请求参数为: modelId:{}，search:{}，sourceType:{}，processType:{}，current:{}，size:{}", modelId, search, sourceType, processType, current, size);
        APIResponse<IPage<ModelServiceVo>> response = new APIResponse<>();
        response = modelServiceService.getModelServiceFullPageList(modelId, search, sourceType, processType, current, size);
        log.info("ModelServiceController.getModelServiceFullPageList:服务（孪生体、数字模型等）的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "列表（搜索）",notes = "服务（孪生体、数字模型等）的查询列表")
    @GetMapping(value = "/getModelServiceList")
    public APIResponse<List<ModelService>> getModelServiceList(ModelService modelService){
        log.info("ModelServiceController.getModelServiceList:服务（孪生体、数字模型等）的查询列表请求参数为:{}", JSONObject.toJSONString(modelService));
        APIResponse<List<ModelService>> response=new APIResponse<>();
        response=modelServiceService.getModelServiceList(modelService);
        log.info("ModelServiceController.getModelServiceList:服务（孪生体、数字模型等）的查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（搜索）",notes = "服务（孪生体、数字模型等）的构建后的完整服务查询列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String", required = true, example = "44d41970353849fd816352badbfc1017"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "小学"),
            @ApiImplicitParam(paramType = "query",name = "sourceType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）",dataType = "String",required = false,example = "UserDef"),
            @ApiImplicitParam(paramType = "query",name = "processType",value = "辅助代码类型（js、drools）",dataType = "String",required = false,example = "js")
    })
    @GetMapping(value = "/getModelServiceFullList")
    public APIResponse<List<ModelServiceVo>> getModelServiceFullList(String modelId,
                                                                        String search,
                                                                        String sourceType,
                                                                        String processType){
        log.info("ModelServiceController.getModelServiceFullList:服务（孪生体、数字模型等）的查询构建后的完整服务列表请求参数为: modelId:{}，search:{}，sourceType:{}，processType:{}", modelId, search, sourceType, processType);
        APIResponse<List<ModelServiceVo>> response = new APIResponse<>();
        response = modelServiceService.getModelServiceFullList(modelId, search, sourceType, processType);
        log.info("ModelServiceController.getModelServiceFullList:服务（孪生体、数字模型等）的查询构建后的完整服务列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "详情（id）",notes = "根据id查询服务（孪生体、数字模型等）的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/detailById")
    public APIResponse<ModelServiceVo> detailById(String id){
        log.info("ModelServiceController.detailById:根据id查询服务（孪生体、数字模型等）的详情的请求参数id为:{}", id);
        APIResponse<ModelServiceVo> response = new APIResponse<>();
        response = modelServiceService.getModelServiceDetailById(id);
        log.info("ModelServiceController.detailById:根据id查询服务（孪生体、数字模型等）的详情的响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "保存或更新",notes = "服务（孪生体、数字模型等）的保存或更新接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody ModelServiceVo modelServiceVo){
        log.info("ModelServiceController.saveOrUpdate:服务（孪生体、数字模型等）的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelServiceVo));
        APIResponse<Object> response = new APIResponse<>();
        response = modelServiceService.saveOrUpdateModelService(modelServiceVo);
        log.info("ModelServiceController.saveOrUpdate:服务（孪生体、数字模型等）的新增或者保存接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除、批量删除",notes = "服务（孪生体、数字模型等）的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("ModelServiceController.delete:服务（孪生体、数字模型等）的删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = modelServiceService.deleteModelService(ids);
        log.info("ModelServiceController.delete:服务（孪生体、数字模型等）的删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "对外服务",notes = "对外服务操作接口")
    @PostMapping(value = "/external")
    public APIResponse<Object> external(@RequestBody List<ModelServiceExternalVo> externalVoList){
        log.info("ModelServiceController.external:服务（孪生体、数字模型等）的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(externalVoList));
        APIResponse<Object> response = new APIResponse<>();
        response = modelServiceService.external(externalVoList);
        log.info("ModelServiceController.external:服务（孪生体、数字模型等）的新增或者保存接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }
   

}
