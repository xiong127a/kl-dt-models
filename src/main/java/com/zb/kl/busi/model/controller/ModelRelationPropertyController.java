package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelRelationProperty;
import com.zb.kl.busi.model.vo.ModelRelationPropertyVo;
import com.zb.kl.busi.model.service.IModelRelationPropertyService;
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
 * 关系（孪生体）属性控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:26:26
 */
@Slf4j
@Api(value = "关系（孪生体）属性控制器",tags = "关系（孪生体）属性控制器")
@RestController
@RequestMapping("/modelRelationProperty")
public class ModelRelationPropertyController {

    @Resource
    private IModelRelationPropertyService modelRelationPropertyService;

    @ApiOperation(value = "关系（孪生体）属性的分页查询列表",notes = "关系（孪生体）属性的分页查询列表")
    @GetMapping(value = "/getModelRelationPropertyPageList")
    public APIResponse<PageInfo<ModelRelationProperty>> getModelRelationPropertyPageList(ModelRelationPropertyVo modelRelationProperty){
        log.info("ModelRelationPropertyController.getModelRelationPropertyPageList:关系（孪生体）属性的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelRelationProperty));
        APIResponse<PageInfo<ModelRelationProperty>> response=new APIResponse<>();
        response=modelRelationPropertyService.getModelRelationPropertyPageList(modelRelationProperty);
        log.info("ModelRelationPropertyController.getModelRelationPropertyPageList:关系（孪生体）属性的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "关系（孪生体）属性的查询列表",notes = "关系（孪生体）属性的查询列表")
    @GetMapping(value = "/getModelRelationPropertyList")
    public APIResponse<List<ModelRelationProperty>> getModelRelationPropertyList(ModelRelationProperty modelRelationProperty){
        log.info("ModelRelationPropertyController.getModelRelationPropertyList:关系（孪生体）属性的查询列表请求参数为:{}", JSONObject.toJSONString(modelRelationProperty));
        APIResponse<List<ModelRelationProperty>> response=new APIResponse<>();
        response=modelRelationPropertyService.getModelRelationPropertyList(modelRelationProperty);
        log.info("ModelRelationPropertyController.getModelRelationPropertyList:关系（孪生体）属性的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据id查询关系（孪生体）属性的详情",notes = "根据id查询关系（孪生体）属性的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/getModelRelationPropertyDetailById")
    public APIResponse<ModelRelationProperty> getModelRelationPropertyDetailById(String id){
        log.info("ModelRelationPropertyController.getModelRelationPropertyDetailById:根据id查询关系（孪生体）属性的详情的请求参数id为:{}", id);
        APIResponse<ModelRelationProperty> response=new APIResponse<>();
        response=modelRelationPropertyService.getModelRelationPropertyDetailById(id);
        log.info("ModelRelationPropertyController.getModelRelationPropertyDetailById:根据id查询关系（孪生体）属性的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "关系（孪生体）属性的新增或者保存接口",notes = "关系（孪生体）属性的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelRelationProperty")
    public APIResponse saveOrUpdateModelRelationProperty(@RequestBody ModelRelationProperty modelRelationProperty){
        log.info("ModelRelationPropertyController.saveOrUpdateModelRelationProperty:关系（孪生体）属性的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelRelationProperty));
        APIResponse<List<ModelRelationProperty>> response=new APIResponse<>();
        response=modelRelationPropertyService.saveOrUpdateModelRelationProperty(modelRelationProperty);
        log.info("ModelRelationPropertyController.saveOrUpdateModelRelationProperty:关系（孪生体）属性的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "关系（孪生体）属性的删除接口",notes = "关系（孪生体）属性的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteModelRelationProperty")
    public APIResponse deleteModelRelationProperty(String ids){
        log.info("ModelRelationPropertyController.deleteModelRelationProperty:关系（孪生体）属性的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelRelationProperty>> response=new APIResponse<>();
        response=modelRelationPropertyService.deleteModelRelationProperty(ids);
        log.info("ModelRelationPropertyController.deleteModelRelationProperty:关系（孪生体）属性的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
