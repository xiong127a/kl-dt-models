package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelSubscription;
import com.zb.kl.busi.model.vo.ModelSubscriptionVo;
import com.zb.kl.busi.model.service.IModelSubscriptionService;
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
 * 模型（孪生体模型）订阅控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-09-18 11:15:13
 */
@Slf4j
@Api(value = "[MODEL] 订阅（孪生体）",tags = "[MODEL] 订阅（孪生体）")
@RestController
@RequestMapping("/modelSubscription")
public class ModelSubscriptionController {

    @Resource
    private IModelSubscriptionService modelSubscriptionService;

    @ApiOperation(value = "完整列表（分页、搜索）",notes = "模型（孪生体模型）订阅的分页查询构建后的完整列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String",required = true,example = "44d41970353849fd816352badbfc1017"),
            @ApiImplicitParam(paramType = "query",name = "eventName",value = "事件名称",dataType = "String",required = false,example = ""),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = ""),
            @ApiImplicitParam(paramType = "query",name = "isEnable",value = "是否启用 true:启用，false:停用",dataType = "Boolean",required = false,example = ""),
            @ApiImplicitParam(paramType = "query",name = "current",value = "当前页",dataType = "Long",required = true,example = "1"),
            @ApiImplicitParam(paramType = "query",name = "size",value = "页大小",dataType = "Long",required = true,example = "20")
    })
    @GetMapping(value = "/fullPageList")
    public APIResponse<IPage<ModelSubscriptionVo>> fullPageList(String modelId, String eventName, String search, Boolean isEnable,
                                                              @RequestParam(value = "current", defaultValue = "1") long current,
                                                              @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("ModelSubscriptionController.fullPageList:模型（孪生体模型）订阅的分页查询列表请求参数为:{}, {}, {}, {}, {}, {}", modelId, eventName, search, isEnable, current, search);
        APIResponse<IPage<ModelSubscriptionVo>> response = new APIResponse<>();
        response = modelSubscriptionService.getModelSubscriptionFullPageList(modelId, eventName, search, isEnable, current, size);
        log.info("ModelSubscriptionController.fullPageList:模型（孪生体模型）订阅的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "列表（分页）",notes = "模型（孪生体模型）订阅的分页查询列表")
    @GetMapping(value = "/pageList")
    public APIResponse<PageInfo<ModelSubscription>> pageList(ModelSubscriptionVo modelSubscription){
        log.info("ModelSubscriptionController.pageList:模型（孪生体模型）订阅的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelSubscription));
        APIResponse<PageInfo<ModelSubscription>> response=new APIResponse<>();
        response=modelSubscriptionService.getModelSubscriptionPageList(modelSubscription);
        log.info("ModelSubscriptionController.pageList:模型（孪生体模型）订阅的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "列表",notes = "模型（孪生体模型）订阅的查询列表")
    @GetMapping(value = "/list")
    public APIResponse<List<ModelSubscription>> list(ModelSubscription modelSubscription){
        log.info("ModelSubscriptionController.list:模型（孪生体模型）订阅的查询列表请求参数为:{}", JSONObject.toJSONString(modelSubscription));
        APIResponse<List<ModelSubscription>> response=new APIResponse<>();
        response=modelSubscriptionService.getModelSubscriptionList(modelSubscription);
        log.info("ModelSubscriptionController.list:模型（孪生体模型）订阅的查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（搜索）",notes = "模型（孪生体模型）订阅的查询构建后的完整列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String",required = true,example = "44d41970353849fd816352badbfc1017"),
            @ApiImplicitParam(paramType = "query",name = "eventName",value = "事件名称",dataType = "String",required = false,example = ""),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = ""),
            @ApiImplicitParam(paramType = "query",name = "isEnable",value = "是否启用 true:启用，false:停用",dataType = "Boolean",required = false,example = "")
    })
    @GetMapping(value = "/fullList")
    public APIResponse<List<ModelSubscriptionVo>> fullList(String modelId, String eventName, String search, Boolean isEnable){
        log.info("ModelSubscriptionController.getModelSubscriptionList:模型（孪生体模型）订阅的查询列表请求参数为:{}, {}, {}, {}", modelId, eventName, search, isEnable);
        APIResponse<List<ModelSubscriptionVo>> response = new APIResponse<>();
        response = modelSubscriptionService.getModelSubscriptionFullList(modelId, eventName, search, isEnable);
        log.info("ModelSubscriptionController.fullList:模型（孪生体模型）订阅的查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "详情（id）",notes = "根据id查询模型（孪生体模型）订阅的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/detailById")
    public APIResponse<ModelSubscriptionVo> detailById(String id){
        log.info("ModelSubscriptionController.detailById:根据id查询模型（孪生体模型）订阅的详情的请求参数id为:{}", id);
        APIResponse<ModelSubscriptionVo> response=new APIResponse<>();
        response=modelSubscriptionService.getModelSubscriptionDetailById(id);
        log.info("ModelSubscriptionController.detailById:根据id查询模型（孪生体模型）订阅的详情的响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "新增或编辑",notes = "模型（孪生体模型）订阅的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody ModelSubscriptionVo subscriptionVo){
        log.info("ModelSubscriptionController.saveOrUpdate:模型（孪生体模型）订阅的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(subscriptionVo));
        APIResponse<Object> response = new APIResponse<>();
        response = modelSubscriptionService.saveOrUpdateModelSubscription(subscriptionVo);
        log.info("ModelSubscriptionController.saveOrUpdate:模型（孪生体模型）订阅的新增或者保存接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "启用或停用",notes = "模型（孪生体模型）订阅的启用或停用接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "订阅，主键id",dataType = "String",required = true,example = "4df9f450f49c437fb18849a42c1211f7"),
            @ApiImplicitParam(paramType = "query",name = "enable",value = "是否启用（true:启用，false:停用）",dataType = "Boolean",required = true,example = "false")
    })
    @PostMapping(value = "/saveEnable")
    public APIResponse<Object> saveEnable(@RequestParam("id") String id, @RequestParam("enable") boolean enable){
        log.info("ModelSubscriptionController.saveEnable:模型（孪生体模型）订阅的启用或停用接口请求参数为:订阅id:{} 是否启用状态:{}", id, enable);
        APIResponse<Object> response = APIResponse.failure();
        boolean status = modelSubscriptionService.enable(id, enable);
        log.info("ModelSubscriptionController.saveEnable:模型（孪生体模型）订阅的启用或停用接口响应结果为:{}", JSONObject.toJSONString(response));
        return status ? APIResponse.success() : response;
    }

    @ApiOperation(value = "删除（ids）",notes = "模型（孪生体模型）订阅的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("ModelSubscriptionController.delete:模型（孪生体模型）订阅的删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = modelSubscriptionService.deleteModelSubscription(ids);
        log.info("ModelSubscriptionController.delete:模型（孪生体模型）订阅的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
