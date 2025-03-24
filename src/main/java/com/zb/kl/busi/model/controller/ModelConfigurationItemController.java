package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelConfigurationItem;
import com.zb.kl.busi.model.vo.ModelConfigurationItemVo;
import com.zb.kl.busi.model.service.IModelConfigurationItemService;
import com.zb.kl.common.APIResponse;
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
 * 模型（孪生体模型）配置项控制器
 * </p>
 *
 * @author qianyue
 * @since 2025-03-23 16:53:05
 */
@Slf4j
@Api(value = "[MODEL] 配置项（孪生体）",tags = "[MODEL] 配置项（孪生体）")
@RestController
@RequestMapping("/modelConfigurationItem")
public class ModelConfigurationItemController {

    @Resource
    private IModelConfigurationItemService modelConfigurationItemService;

    @ApiOperation(value = "模型（孪生体模型）配置项的分页查询列表",notes = "模型（孪生体模型）配置项的分页查询列表")
    @GetMapping(value = "/getModelConfigurationItemPageList")
    public APIResponse<PageInfo<ModelConfigurationItem>> getModelConfigurationItemPageList(ModelConfigurationItemVo modelConfigurationItem){
        log.info("ModelConfigurationItemController.getModelConfigurationItemPageList:模型（孪生体模型）配置项的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelConfigurationItem));
        APIResponse<PageInfo<ModelConfigurationItem>> response=new APIResponse<>();
        response=modelConfigurationItemService.getModelConfigurationItemPageList(modelConfigurationItem);
        log.info("ModelConfigurationItemController.getModelConfigurationItemPageList:模型（孪生体模型）配置项的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体模型）配置项的查询列表",notes = "模型（孪生体模型）配置项的查询列表")
    @GetMapping(value = "/getModelConfigurationItemList")
    public APIResponse<List<ModelConfigurationItem>> getModelConfigurationItemList(ModelConfigurationItem modelConfigurationItem){
        log.info("ModelConfigurationItemController.getModelConfigurationItemList:模型（孪生体模型）配置项的查询列表请求参数为:{}", JSONObject.toJSONString(modelConfigurationItem));
        APIResponse<List<ModelConfigurationItem>> response=new APIResponse<>();
        response=modelConfigurationItemService.getModelConfigurationItemList(modelConfigurationItem);
        log.info("ModelConfigurationItemController.getModelConfigurationItemList:模型（孪生体模型）配置项的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据id查询模型（孪生体模型）配置项的详情",notes = "根据id查询模型（孪生体模型）配置项的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/getModelConfigurationItemDetailById")
    public APIResponse<ModelConfigurationItem> getModelConfigurationItemDetailById(String id){
        log.info("ModelConfigurationItemController.getModelConfigurationItemDetailById:根据id查询模型（孪生体模型）配置项的详情的请求参数id为:{}", id);
        APIResponse<ModelConfigurationItem> response=new APIResponse<>();
        response=modelConfigurationItemService.getModelConfigurationItemDetailById(id);
        log.info("ModelConfigurationItemController.getModelConfigurationItemDetailById:根据id查询模型（孪生体模型）配置项的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体模型）配置项的新增或者保存接口",notes = "模型（孪生体模型）配置项的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelConfigurationItem")
    public APIResponse saveOrUpdateModelConfigurationItem(@RequestBody ModelConfigurationItem modelConfigurationItem){
        log.info("ModelConfigurationItemController.saveOrUpdateModelConfigurationItem:模型（孪生体模型）配置项的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelConfigurationItem));
        APIResponse<List<ModelConfigurationItem>> response=new APIResponse<>();
        response=modelConfigurationItemService.saveOrUpdateModelConfigurationItem(modelConfigurationItem);
        log.info("ModelConfigurationItemController.saveOrUpdateModelConfigurationItem:模型（孪生体模型）配置项的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体模型）配置项的删除接口",notes = "模型（孪生体模型）配置项的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteModelConfigurationItem")
    public APIResponse deleteModelConfigurationItem(String ids){
        log.info("ModelConfigurationItemController.deleteModelConfigurationItem:模型（孪生体模型）配置项的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelConfigurationItem>> response=new APIResponse<>();
        response=modelConfigurationItemService.deleteModelConfigurationItem(ids);
        log.info("ModelConfigurationItemController.deleteModelConfigurationItem:模型（孪生体模型）配置项的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
