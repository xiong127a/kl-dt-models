package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelSubscriptionSupport;
import com.zb.kl.busi.model.vo.ModelSubscriptionSupportVo;
import com.zb.kl.busi.model.service.IModelSubscriptionSupportService;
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
 * 模型（孪生体）订阅支撑控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-09-26 17:27:49
 */
@Slf4j
@Tag(name = "模型（孪生体）订阅支撑控制器",description = "模型（孪生体）订阅支撑控制器")
@RestController
@RequestMapping("/modelSubscriptionSupport")
public class ModelSubscriptionSupportController {

    @Resource
    private IModelSubscriptionSupportService modelSubscriptionSupportService;

    @Operation(summary = "模型（孪生体）订阅支撑的分页查询列表",description = "模型（孪生体）订阅支撑的分页查询列表")
    @GetMapping(value = "/getModelSubscriptionSupportPageList")
    public APIResponse<PageInfo<ModelSubscriptionSupport>> getModelSubscriptionSupportPageList(ModelSubscriptionSupportVo modelSubscriptionSupport){
        log.info("ModelSubscriptionSupportController.getModelSubscriptionSupportPageList:模型（孪生体）订阅支撑的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelSubscriptionSupport));
        APIResponse<PageInfo<ModelSubscriptionSupport>> response=new APIResponse<>();
        response=modelSubscriptionSupportService.getModelSubscriptionSupportPageList(modelSubscriptionSupport);
        log.info("ModelSubscriptionSupportController.getModelSubscriptionSupportPageList:模型（孪生体）订阅支撑的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "模型（孪生体）订阅支撑的查询列表",description = "模型（孪生体）订阅支撑的查询列表")
    @GetMapping(value = "/getModelSubscriptionSupportList")
    public APIResponse<List<ModelSubscriptionSupport>> getModelSubscriptionSupportList(ModelSubscriptionSupport modelSubscriptionSupport){
        log.info("ModelSubscriptionSupportController.getModelSubscriptionSupportList:模型（孪生体）订阅支撑的查询列表请求参数为:{}", JSONObject.toJSONString(modelSubscriptionSupport));
        APIResponse<List<ModelSubscriptionSupport>> response=new APIResponse<>();
        response=modelSubscriptionSupportService.getModelSubscriptionSupportList(modelSubscriptionSupport);
        log.info("ModelSubscriptionSupportController.getModelSubscriptionSupportList:模型（孪生体）订阅支撑的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "根据id查询模型（孪生体）订阅支撑的详情",
            description = "根据id查询模型（孪生体）订阅支撑的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelSubscriptionSupportDetailById")
    public APIResponse<ModelSubscriptionSupport> getModelSubscriptionSupportDetailById(String id){
        log.info("ModelSubscriptionSupportController.getModelSubscriptionSupportDetailById:根据id查询模型（孪生体）订阅支撑的详情的请求参数id为:{}", id);
        APIResponse<ModelSubscriptionSupport> response=new APIResponse<>();
        response=modelSubscriptionSupportService.getModelSubscriptionSupportDetailById(id);
        log.info("ModelSubscriptionSupportController.getModelSubscriptionSupportDetailById:根据id查询模型（孪生体）订阅支撑的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "模型（孪生体）订阅支撑的新增或者保存接口",description = "模型（孪生体）订阅支撑的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelSubscriptionSupport")
    public APIResponse saveOrUpdateModelSubscriptionSupport(@RequestBody ModelSubscriptionSupport modelSubscriptionSupport){
        log.info("ModelSubscriptionSupportController.saveOrUpdateModelSubscriptionSupport:模型（孪生体）订阅支撑的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelSubscriptionSupport));
        APIResponse<List<ModelSubscriptionSupport>> response=new APIResponse<>();
        response=modelSubscriptionSupportService.saveOrUpdateModelSubscriptionSupport(modelSubscriptionSupport);
        log.info("ModelSubscriptionSupportController.saveOrUpdateModelSubscriptionSupport:模型（孪生体）订阅支撑的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "模型（孪生体）订阅支撑的删除接口",
            description = "模型（孪生体）订阅支撑的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/deleteModelSubscriptionSupport")
    public APIResponse deleteModelSubscriptionSupport(String ids){
        log.info("ModelSubscriptionSupportController.deleteModelSubscriptionSupport:模型（孪生体）订阅支撑的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelSubscriptionSupport>> response=new APIResponse<>();
        response=modelSubscriptionSupportService.deleteModelSubscriptionSupport(ids);
        log.info("ModelSubscriptionSupportController.deleteModelSubscriptionSupport:模型（孪生体）订阅支撑的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
