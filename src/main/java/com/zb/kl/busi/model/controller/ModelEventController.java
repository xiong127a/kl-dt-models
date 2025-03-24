package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelEvent;
import com.zb.kl.busi.model.vo.ModelEventVo;
import com.zb.kl.busi.model.service.IModelEventService;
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
 * 模型（孪生体）事件控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:05:43
 */
@Slf4j
@Api(value = "[MODEL] 事件（孪生体）",tags = "[MODEL] 事件（孪生体）")
@RestController
@RequestMapping("/modelEvent")
public class ModelEventController {

    @Resource
    private IModelEventService modelEventService;

    @ApiOperation(value = "自定义列表（分页、搜索）",notes = "模型（孪生体）事件的分页查询列表")
    @GetMapping(value = "/getModelEventPageList")
    public APIResponse<PageInfo<ModelEvent>> getModelEventPageList(ModelEventVo modelEvent){
        log.info("ModelEventController.getModelEventPageList:模型（孪生体）事件的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelEvent));
        APIResponse<PageInfo<ModelEvent>> response=new APIResponse<>();
        response=modelEventService.getModelEventPageList(modelEvent);
        log.info("ModelEventController.getModelEventPageList:模型（孪生体）事件的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（分页、搜索）",notes = "模型（孪生体）事件的查询列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String", required = true, example = "44d41970353849fd816352badbfc1017"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "小学"),
            @ApiImplicitParam(paramType = "query",name = "sourceType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）",dataType = "String",required = false,example = "UserDef"),
            @ApiImplicitParam(paramType = "query",name = "current",value = "当前页",dataType = "Long",required = true,example = "1"),
            @ApiImplicitParam(paramType = "query",name = "size",value = "页大小",dataType = "Long",required = true,example = "20")
    })
    @GetMapping(value = "/getModelEventFullPageList")
    public APIResponse<IPage<ModelEventVo>> getModelEventFullPageList(String modelId, String search, String sourceType,
                                                                      @RequestParam(value = "current", defaultValue = "0") long current,
                                                                      @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("ModelEventController.getModelEventFullPageList:模型（孪生体）事件的查询分页完整列表请求参数为:{}, {}, {}, {}, {}", modelId, search, sourceType, current, size);
        APIResponse<IPage<ModelEventVo>> response = new APIResponse<>();
        response = modelEventService.getModelEventFullPageList(modelId, search, sourceType, current, size);
        log.info("ModelEventController.getModelEventFullPageList:模型（孪生体）事件的查询分页完整列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义列表（搜索）",notes = "模型（孪生体）事件的查询列表")
    @GetMapping(value = "/getModelEventList")
    public APIResponse<List<ModelEvent>> getModelEventList(ModelEvent modelEvent){
        log.info("ModelEventController.getModelEventList:模型（孪生体）事件的查询列表请求参数为:{}", JSONObject.toJSONString(modelEvent));
        APIResponse<List<ModelEvent>> response = new APIResponse<>();
        response = modelEventService.getModelEventList(modelEvent);
        log.info("ModelEventController.getModelEventList:模型（孪生体）事件的查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（搜索）",notes = "模型（孪生体）事件的查询列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String", required = true, example = "44d41970353849fd816352badbfc1017"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "小学"),
            @ApiImplicitParam(paramType = "query",name = "sourceType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）",dataType = "String",required = false,example = "UserDef")
    })
    @GetMapping(value = "/getModelEventFullList")
    public APIResponse<List<ModelEventVo>> getModelEventFullList(String modelId, String search, String sourceType){
        log.info("ModelEventController.getModelEventFullList:模型（孪生体）事件的查询完整列表请求参数为:{}, {}, {}", modelId, search, sourceType);
        APIResponse<List<ModelEventVo>> response = new APIResponse<>();
        response = modelEventService.getModelEventFullList(modelId, search, sourceType);
        log.info("ModelEventController.getModelEventFullList:模型（孪生体）事件的查询完整列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "详情（id）",notes = "根据id查询模型（孪生体）事件的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "事件id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/detailById")
    public APIResponse<ModelEventVo> detailById(String id){
        log.info("ModelEventController.detailById:根据id查询模型（孪生体）事件的详情的请求参数id为:{}", id);
        APIResponse<ModelEventVo> response = new APIResponse<>();
        response = modelEventService.getModelEventDetailById(id);
        log.info("ModelEventController.detailById:根据id查询模型（孪生体）事件的详情的响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "新增或编辑",notes = "模型（孪生体）事件的新增或者编辑接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody ModelEventVo modelEventVo){
        log.info("ModelEventController.saveOrUpdate:模型（孪生体）事件的新增或者编辑接口请求参数为:{}", JSONObject.toJSONString(modelEventVo));
        APIResponse<Object> response = new APIResponse<>();
        response = modelEventService.saveOrUpdateModelEvent(modelEventVo);
        log.info("ModelEventController.saveOrUpdate:模型（孪生体）事件的新增或者编辑接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除（ids）",notes = "模型（孪生体）事件的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("ModelEventController.delete:模型（孪生体）事件的删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = modelEventService.deleteModelEvent(ids);
        log.info("ModelEventController.delete:模型（孪生体）事件的删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
