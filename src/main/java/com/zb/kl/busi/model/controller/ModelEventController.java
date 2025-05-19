package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelEvent;
import com.zb.kl.busi.model.vo.ModelEventVo;
import com.zb.kl.busi.model.service.IModelEventService;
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
 * 模型（孪生体）事件控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:05:43
 */
@Slf4j
@Tag(name = "[MODEL] 事件（孪生体）",description = "[MODEL] 事件（孪生体）")
@RestController
@RequestMapping("/modelEvent")
public class ModelEventController {

    @Resource
    private IModelEventService modelEventService;

    @Operation(summary = "自定义列表（分页、搜索）",description = "模型（孪生体）事件的分页查询列表")
    @GetMapping(value = "/getModelEventPageList")
    public APIResponse<PageInfo<ModelEvent>> getModelEventPageList(ModelEventVo modelEvent){
        log.info("ModelEventController.getModelEventPageList:模型（孪生体）事件的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelEvent));
        APIResponse<PageInfo<ModelEvent>> response=new APIResponse<>();
        response=modelEventService.getModelEventPageList(modelEvent);
        log.info("ModelEventController.getModelEventPageList:模型（孪生体）事件的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（分页、搜索）",
            description = "模型（孪生体）事件的查询列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "sourceType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）", required = false, example = "UserDef", in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY)
            }
    )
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

    @Operation(summary = "自定义列表（搜索）",description = "模型（孪生体）事件的查询列表")
    @GetMapping(value = "/getModelEventList")
    public APIResponse<List<ModelEvent>> getModelEventList(ModelEvent modelEvent){
        log.info("ModelEventController.getModelEventList:模型（孪生体）事件的查询列表请求参数为:{}", JSONObject.toJSONString(modelEvent));
        APIResponse<List<ModelEvent>> response = new APIResponse<>();
        response = modelEventService.getModelEventList(modelEvent);
        log.info("ModelEventController.getModelEventList:模型（孪生体）事件的查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（搜索）",
            description = "模型（孪生体）事件的查询列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "sourceType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）", required = false, example = "UserDef", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelEventFullList")
    public APIResponse<List<ModelEventVo>> getModelEventFullList(String modelId, String search, String sourceType){
        log.info("ModelEventController.getModelEventFullList:模型（孪生体）事件的查询完整列表请求参数为:{}, {}, {}", modelId, search, sourceType);
        APIResponse<List<ModelEventVo>> response = new APIResponse<>();
        response = modelEventService.getModelEventFullList(modelId, search, sourceType);
        log.info("ModelEventController.getModelEventFullList:模型（孪生体）事件的查询完整列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "详情（id）",
            description = "根据id查询模型（孪生体）事件的详情",
            parameters = {
                    @Parameter(name = "id", description = "事件id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailById")
    public APIResponse<ModelEventVo> detailById(String id){
        log.info("ModelEventController.detailById:根据id查询模型（孪生体）事件的详情的请求参数id为:{}", id);
        APIResponse<ModelEventVo> response = new APIResponse<>();
        response = modelEventService.getModelEventDetailById(id);
        log.info("ModelEventController.detailById:根据id查询模型（孪生体）事件的详情的响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "新增或编辑",description = "模型（孪生体）事件的新增或者编辑接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody ModelEventVo modelEventVo){
        log.info("ModelEventController.saveOrUpdate:模型（孪生体）事件的新增或者编辑接口请求参数为:{}", JSONObject.toJSONString(modelEventVo));
        APIResponse<Object> response = new APIResponse<>();
        response = modelEventService.saveOrUpdateModelEvent(modelEventVo);
        log.info("ModelEventController.saveOrUpdate:模型（孪生体）事件的新增或者编辑接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "删除（ids）",
            description = "模型（孪生体）事件的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("ModelEventController.delete:模型（孪生体）事件的删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = modelEventService.deleteModelEvent(ids);
        log.info("ModelEventController.delete:模型（孪生体）事件的删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
