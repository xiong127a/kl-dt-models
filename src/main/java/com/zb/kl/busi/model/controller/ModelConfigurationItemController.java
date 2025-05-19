package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelConfigurationItem;
import com.zb.kl.busi.model.vo.ModelConfigurationItemVo;
import com.zb.kl.busi.model.service.IModelConfigurationItemService;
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
 * 模型（孪生体模型）配置项控制器
 * </p>
 *
 * @author qianyue
 * @since 2025-03-23 16:53:05
 */
@Slf4j
@Tag(name = "[MODEL] 配置项（孪生体）",description = "[MODEL] 配置项（孪生体）")
@RestController
@RequestMapping("/modelConfigurationItem")
public class ModelConfigurationItemController {

    @Resource
    private IModelConfigurationItemService modelConfigurationItemService;

    @Operation(summary = "模型（孪生体模型）配置项的分页查询列表",description = "模型（孪生体模型）配置项的分页查询列表")
    @GetMapping(value = "/getModelConfigurationItemPageList")
    public APIResponse<PageInfo<ModelConfigurationItem>> getModelConfigurationItemPageList(ModelConfigurationItemVo modelConfigurationItem){
        log.info("ModelConfigurationItemController.getModelConfigurationItemPageList:模型（孪生体模型）配置项的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelConfigurationItem));
        APIResponse<PageInfo<ModelConfigurationItem>> response=new APIResponse<>();
        response=modelConfigurationItemService.getModelConfigurationItemPageList(modelConfigurationItem);
        log.info("ModelConfigurationItemController.getModelConfigurationItemPageList:模型（孪生体模型）配置项的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "模型（孪生体模型）配置项的查询列表",description = "模型（孪生体模型）配置项的查询列表")
    @GetMapping(value = "/getModelConfigurationItemList")
    public APIResponse<List<ModelConfigurationItem>> getModelConfigurationItemList(ModelConfigurationItem modelConfigurationItem){
        log.info("ModelConfigurationItemController.getModelConfigurationItemList:模型（孪生体模型）配置项的查询列表请求参数为:{}", JSONObject.toJSONString(modelConfigurationItem));
        APIResponse<List<ModelConfigurationItem>> response=new APIResponse<>();
        response=modelConfigurationItemService.getModelConfigurationItemList(modelConfigurationItem);
        log.info("ModelConfigurationItemController.getModelConfigurationItemList:模型（孪生体模型）配置项的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "根据id查询模型（孪生体模型）配置项的详情",
            description = "根据id查询模型（孪生体模型）配置项的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelConfigurationItemDetailById")
    public APIResponse<ModelConfigurationItem> getModelConfigurationItemDetailById(String id){
        log.info("ModelConfigurationItemController.getModelConfigurationItemDetailById:根据id查询模型（孪生体模型）配置项的详情的请求参数id为:{}", id);
        APIResponse<ModelConfigurationItem> response=new APIResponse<>();
        response=modelConfigurationItemService.getModelConfigurationItemDetailById(id);
        log.info("ModelConfigurationItemController.getModelConfigurationItemDetailById:根据id查询模型（孪生体模型）配置项的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "模型（孪生体模型）配置项的新增或者保存接口",description = "模型（孪生体模型）配置项的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelConfigurationItem")
    public APIResponse saveOrUpdateModelConfigurationItem(@RequestBody ModelConfigurationItem modelConfigurationItem){
        log.info("ModelConfigurationItemController.saveOrUpdateModelConfigurationItem:模型（孪生体模型）配置项的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelConfigurationItem));
        APIResponse<List<ModelConfigurationItem>> response=new APIResponse<>();
        response=modelConfigurationItemService.saveOrUpdateModelConfigurationItem(modelConfigurationItem);
        log.info("ModelConfigurationItemController.saveOrUpdateModelConfigurationItem:模型（孪生体模型）配置项的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "模型（孪生体模型）配置项的删除接口",
            description = "模型（孪生体模型）配置项的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/deleteModelConfigurationItem")
    public APIResponse deleteModelConfigurationItem(String ids){
        log.info("ModelConfigurationItemController.deleteModelConfigurationItem:模型（孪生体模型）配置项的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelConfigurationItem>> response=new APIResponse<>();
        response=modelConfigurationItemService.deleteModelConfigurationItem(ids);
        log.info("ModelConfigurationItemController.deleteModelConfigurationItem:模型（孪生体模型）配置项的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
