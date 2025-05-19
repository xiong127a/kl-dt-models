package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelEventSupport;
import com.zb.kl.busi.model.vo.ModelEventSupportVo;
import com.zb.kl.busi.model.service.IModelEventSupportService;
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
 * 模型（孪生体）事件支撑控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-09-26 16:48:13
 */
@Slf4j
@Tag(name = "模型（孪生体）事件支撑控制器",description = "模型（孪生体）事件支撑控制器")
@RestController
@RequestMapping("/modelEventSupport")
public class ModelEventSupportController {

    @Resource
    private IModelEventSupportService modelEventSupportService;

    @Operation(summary = "模型（孪生体）事件支撑的分页查询列表",description = "模型（孪生体）事件支撑的分页查询列表")
    @GetMapping(value = "/getModelEventSupportPageList")
    public APIResponse<PageInfo<ModelEventSupport>> getModelEventSupportPageList(ModelEventSupportVo modelEventSupport){
        log.info("ModelEventSupportController.getModelEventSupportPageList:模型（孪生体）事件支撑的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelEventSupport));
        APIResponse<PageInfo<ModelEventSupport>> response=new APIResponse<>();
        response=modelEventSupportService.getModelEventSupportPageList(modelEventSupport);
        log.info("ModelEventSupportController.getModelEventSupportPageList:模型（孪生体）事件支撑的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "模型（孪生体）事件支撑的查询列表",description = "模型（孪生体）事件支撑的查询列表")
    @GetMapping(value = "/getModelEventSupportList")
    public APIResponse<List<ModelEventSupport>> getModelEventSupportList(ModelEventSupport modelEventSupport){
        log.info("ModelEventSupportController.getModelEventSupportList:模型（孪生体）事件支撑的查询列表请求参数为:{}", JSONObject.toJSONString(modelEventSupport));
        APIResponse<List<ModelEventSupport>> response=new APIResponse<>();
        response=modelEventSupportService.getModelEventSupportList(modelEventSupport);
        log.info("ModelEventSupportController.getModelEventSupportList:模型（孪生体）事件支撑的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "根据id查询模型（孪生体）事件支撑的详情",
            description = "根据id查询模型（孪生体）事件支撑的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelEventSupportDetailById")
    public APIResponse<ModelEventSupport> getModelEventSupportDetailById(String id){
        log.info("ModelEventSupportController.getModelEventSupportDetailById:根据id查询模型（孪生体）事件支撑的详情的请求参数id为:{}", id);
        APIResponse<ModelEventSupport> response=new APIResponse<>();
        response=modelEventSupportService.getModelEventSupportDetailById(id);
        log.info("ModelEventSupportController.getModelEventSupportDetailById:根据id查询模型（孪生体）事件支撑的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "模型（孪生体）事件支撑的新增或者保存接口",description = "模型（孪生体）事件支撑的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelEventSupport")
    public APIResponse saveOrUpdateModelEventSupport(@RequestBody ModelEventSupport modelEventSupport){
        log.info("ModelEventSupportController.saveOrUpdateModelEventSupport:模型（孪生体）事件支撑的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelEventSupport));
        APIResponse<List<ModelEventSupport>> response=new APIResponse<>();
        response=modelEventSupportService.saveOrUpdateModelEventSupport(modelEventSupport);
        log.info("ModelEventSupportController.saveOrUpdateModelEventSupport:模型（孪生体）事件支撑的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "模型（孪生体）事件支撑的删除接口",
            description = "模型（孪生体）事件支撑的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/deleteModelEventSupport")
    public APIResponse deleteModelEventSupport(String ids){
        log.info("ModelEventSupportController.deleteModelEventSupport:模型（孪生体）事件支撑的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelEventSupport>> response=new APIResponse<>();
        response=modelEventSupportService.deleteModelEventSupport(ids);
        log.info("ModelEventSupportController.deleteModelEventSupport:模型（孪生体）事件支撑的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
