package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelPropertySupport;
import com.zb.kl.busi.model.vo.ModelPropertySupportVo;
import com.zb.kl.busi.model.service.IModelPropertySupportService;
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
 * 模型（孪生体、数字模型等）属性支撑表控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-09-20 15:44:16
 */
@Slf4j
@Api(value = "模型（孪生体、数字模型等）属性支撑表控制器",tags = "模型（孪生体、数字模型等）属性支撑表控制器")
@RestController
@RequestMapping("/modelPropertySupport")
public class ModelPropertySupportController {

    @Resource
    private IModelPropertySupportService modelPropertySupportService;

    @ApiOperation(value = "模型（孪生体、数字模型等）属性支撑表的分页查询列表",notes = "模型（孪生体、数字模型等）属性支撑表的分页查询列表")
    @GetMapping(value = "/getModelPropertySupportPageList")
    public APIResponse<PageInfo<ModelPropertySupport>> getModelPropertySupportPageList(ModelPropertySupportVo modelPropertySupport){
        log.info("ModelPropertySupportController.getModelPropertySupportPageList:模型（孪生体、数字模型等）属性支撑表的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelPropertySupport));
        APIResponse<PageInfo<ModelPropertySupport>> response=new APIResponse<>();
        response=modelPropertySupportService.getModelPropertySupportPageList(modelPropertySupport);
        log.info("ModelPropertySupportController.getModelPropertySupportPageList:模型（孪生体、数字模型等）属性支撑表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体、数字模型等）属性支撑表的查询列表",notes = "模型（孪生体、数字模型等）属性支撑表的查询列表")
    @GetMapping(value = "/getModelPropertySupportList")
    public APIResponse<List<ModelPropertySupport>> getModelPropertySupportList(ModelPropertySupport modelPropertySupport){
        log.info("ModelPropertySupportController.getModelPropertySupportList:模型（孪生体、数字模型等）属性支撑表的查询列表请求参数为:{}", JSONObject.toJSONString(modelPropertySupport));
        APIResponse<List<ModelPropertySupport>> response=new APIResponse<>();
        response=modelPropertySupportService.getModelPropertySupportList(modelPropertySupport);
        log.info("ModelPropertySupportController.getModelPropertySupportList:模型（孪生体、数字模型等）属性支撑表的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据id查询模型（孪生体、数字模型等）属性支撑表的详情",notes = "根据id查询模型（孪生体、数字模型等）属性支撑表的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/getModelPropertySupportDetailById")
    public APIResponse<ModelPropertySupport> getModelPropertySupportDetailById(String id){
        log.info("ModelPropertySupportController.getModelPropertySupportDetailById:根据id查询模型（孪生体、数字模型等）属性支撑表的详情的请求参数id为:{}", id);
        APIResponse<ModelPropertySupport> response=new APIResponse<>();
        response=modelPropertySupportService.getModelPropertySupportDetailById(id);
        log.info("ModelPropertySupportController.getModelPropertySupportDetailById:根据id查询模型（孪生体、数字模型等）属性支撑表的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体、数字模型等）属性支撑表的新增或者保存接口",notes = "模型（孪生体、数字模型等）属性支撑表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelPropertySupport")
    public APIResponse saveOrUpdateModelPropertySupport(@RequestBody ModelPropertySupport modelPropertySupport){
        log.info("ModelPropertySupportController.saveOrUpdateModelPropertySupport:模型（孪生体、数字模型等）属性支撑表的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelPropertySupport));
        APIResponse<List<ModelPropertySupport>> response=new APIResponse<>();
        response=modelPropertySupportService.saveOrUpdateModelPropertySupport(modelPropertySupport);
        log.info("ModelPropertySupportController.saveOrUpdateModelPropertySupport:模型（孪生体、数字模型等）属性支撑表的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体、数字模型等）属性支撑表的删除接口",notes = "模型（孪生体、数字模型等）属性支撑表的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteModelPropertySupport")
    public APIResponse deleteModelPropertySupport(String ids){
        log.info("ModelPropertySupportController.deleteModelPropertySupport:模型（孪生体、数字模型等）属性支撑表的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelPropertySupport>> response=new APIResponse<>();
        response=modelPropertySupportService.deleteModelPropertySupport(ids);
        log.info("ModelPropertySupportController.deleteModelPropertySupport:模型（孪生体、数字模型等）属性支撑表的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
