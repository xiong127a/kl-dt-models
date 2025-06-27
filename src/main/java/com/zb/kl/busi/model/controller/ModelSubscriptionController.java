package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelSubscription;
import com.zb.kl.busi.model.vo.ModelSubscriptionVo;
import com.zb.kl.busi.model.service.IModelSubscriptionService;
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
 * 模型（孪生体模型）订阅控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-09-18 11:15:13
 */
@Slf4j
@Tag(name = "[MODEL] 订阅（孪生体）",description = "[MODEL] 订阅（孪生体）")
@RestController
@RequestMapping("/modelSubscription")
public class ModelSubscriptionController {

    @Resource
    private IModelSubscriptionService modelSubscriptionService;

    @Operation(
            summary = "完整列表（分页、搜索）",
            description = "模型（孪生体模型）订阅的分页查询构建后的完整列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY),
                    @Parameter(name = "eventName", description = "事件名称", required = false, example = "", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "", in = ParameterIn.QUERY),
                    @Parameter(name = "isEnable", description = "是否启用 true:启用，false:停用", required = false, example = "false", in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY),
                    @Parameter(name = "entityCode", description = "实体code，如果有值则按条件过滤，没有则是全部，非必填", required = false, example = "ENTITY_zxdystcs", in = ParameterIn.QUERY),
            }
    )
    @GetMapping(value = "/fullPageList")
    public APIResponse<IPage<ModelSubscriptionVo>> fullPageList(String modelId, String eventName, String search, Boolean isEnable,
                                                              @RequestParam(value = "current", defaultValue = "1") long current,
                                                              @RequestParam(value = "size", defaultValue = "20") long size,String entityCode){
        log.info("ModelSubscriptionController.fullPageList:模型（孪生体模型）订阅的分页查询列表请求参数为:{}, {}, {}, {}, {}, {},{}", modelId, eventName, search, isEnable, current, search, entityCode);
        APIResponse<IPage<ModelSubscriptionVo>> response = new APIResponse<>();
        response = modelSubscriptionService.getModelSubscriptionFullPageList(modelId, eventName, search, isEnable, current, size,entityCode);
        log.info("ModelSubscriptionController.fullPageList:模型（孪生体模型）订阅的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表（分页）",description = "模型（孪生体模型）订阅的分页查询列表")
    @GetMapping(value = "/pageList")
    public APIResponse<PageInfo<ModelSubscription>> pageList(ModelSubscriptionVo modelSubscription){
        log.info("ModelSubscriptionController.pageList:模型（孪生体模型）订阅的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelSubscription));
        APIResponse<PageInfo<ModelSubscription>> response=new APIResponse<>();
        response=modelSubscriptionService.getModelSubscriptionPageList(modelSubscription);
        log.info("ModelSubscriptionController.pageList:模型（孪生体模型）订阅的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表",description = "模型（孪生体模型）订阅的查询列表")
    @GetMapping(value = "/list")
    public APIResponse<List<ModelSubscription>> list(ModelSubscription modelSubscription){
        log.info("ModelSubscriptionController.list:模型（孪生体模型）订阅的查询列表请求参数为:{}", JSONObject.toJSONString(modelSubscription));
        APIResponse<List<ModelSubscription>> response=new APIResponse<>();
        response=modelSubscriptionService.getModelSubscriptionList(modelSubscription);
        log.info("ModelSubscriptionController.list:模型（孪生体模型）订阅的查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（搜索）",
            description = "模型（孪生体模型）订阅的查询构建后的完整列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY),
                    @Parameter(name = "eventName", description = "事件名称", required = false, example = "", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "", in = ParameterIn.QUERY),
                    @Parameter(name = "isEnable", description = "是否启用 true:启用，false:停用", required = false, example = "false", in = ParameterIn.QUERY),
                    @Parameter(name = "entityCode", description = "实体code，如果有值则按条件过滤，没有则是全部，非必填", required = false, example = "ENTITY_zxdystcs", in = ParameterIn.QUERY),
            }
    )
    @GetMapping(value = "/fullList")
    public APIResponse<List<ModelSubscriptionVo>> fullList(String modelId, String eventName, String search, Boolean isEnable,String entityCode){
        log.info("ModelSubscriptionController.getModelSubscriptionList:模型（孪生体模型）订阅的查询列表请求参数为:{}, {}, {}, {},{}", modelId, eventName, search, isEnable, entityCode);
        APIResponse<List<ModelSubscriptionVo>> response = new APIResponse<>();
        response = modelSubscriptionService.getModelSubscriptionFullList(modelId, eventName, search, isEnable,entityCode);
        log.info("ModelSubscriptionController.fullList:模型（孪生体模型）订阅的查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "详情（id）",
            description = "根据id查询模型（孪生体模型）订阅的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailById")
    public APIResponse<ModelSubscriptionVo> detailById(String id){
        log.info("ModelSubscriptionController.detailById:根据id查询模型（孪生体模型）订阅的详情的请求参数id为:{}", id);
        APIResponse<ModelSubscriptionVo> response=new APIResponse<>();
        response=modelSubscriptionService.getModelSubscriptionDetailById(id);
        log.info("ModelSubscriptionController.detailById:根据id查询模型（孪生体模型）订阅的详情的响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "新增或编辑",description = "模型（孪生体模型）订阅的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody ModelSubscriptionVo subscriptionVo){
        log.info("ModelSubscriptionController.saveOrUpdate:模型（孪生体模型）订阅的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(subscriptionVo));
        APIResponse<Object> response = new APIResponse<>();
        response = modelSubscriptionService.saveOrUpdateModelSubscription(subscriptionVo);
        log.info("ModelSubscriptionController.saveOrUpdate:模型（孪生体模型）订阅的新增或者保存接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "启用或停用",
            description = "模型（孪生体模型）订阅的启用或停用接口",
            parameters = {
                    @Parameter(name = "id", description = "订阅，主键id", required = true, example = "4df9f450f49c437fb18849a42c1211f7", in = ParameterIn.QUERY),
                    @Parameter(name = "enable", description = "是否启用（true:启用，false:停用）", required = true, example = "false", in = ParameterIn.QUERY)
            }
    )
    @PostMapping(value = "/saveEnable")
    public APIResponse<Object> saveEnable(@RequestParam("id") String id, @RequestParam("enable") boolean enable){
        log.info("ModelSubscriptionController.saveEnable:模型（孪生体模型）订阅的启用或停用接口请求参数为:订阅id:{} 是否启用状态:{}", id, enable);
        APIResponse<Object> response = APIResponse.failure();
        String modelId = modelSubscriptionService.enable(id, enable);
        log.info("ModelSubscriptionController.saveEnable:模型（孪生体模型）订阅的启用或停用接口响应结果为:{}", JSONObject.toJSONString(response));
        return APIResponse.success(modelId);
    }

    @Operation(
            summary = "删除（ids）",
            description = "模型（孪生体模型）订阅的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("ModelSubscriptionController.delete:模型（孪生体模型）订阅的删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = modelSubscriptionService.deleteModelSubscription(ids);
        log.info("ModelSubscriptionController.delete:模型（孪生体模型）订阅的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
