package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelService;
import com.zb.kl.busi.model.vo.ModelServiceVo;
import com.zb.kl.busi.model.service.IModelServiceService;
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
 * 服务（孪生体、数字模型等）控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-08-29 14:26:31
 */
@Slf4j
@Api(value = "模型服务（孪生体、数字模型）",tags = "模型服务（孪生体、数字模型）")
@RestController
@RequestMapping("/modelService")
public class ModelServiceController {

    @Resource
    private IModelServiceService modelServiceService;

    @ApiOperation(value = "列表（分页、搜索）",notes = "服务（孪生体、数字模型等）的分页查询列表")
    @GetMapping(value = "/getModelServicePageList")
    public APIResponse<PageInfo<ModelService>> getModelServicePageList(ModelServiceVo modelService){
        log.info("ModelServiceController.getModelServicePageList:服务（孪生体、数字模型等）的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelService));
        APIResponse<PageInfo<ModelService>> response=new APIResponse<>();
        response=modelServiceService.getModelServicePageList(modelService);
        log.info("ModelServiceController.getModelServicePageList:服务（孪生体、数字模型等）的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "列表（搜索）",notes = "服务（孪生体、数字模型等）的查询列表")
    @GetMapping(value = "/getModelServiceList")
    public APIResponse<List<ModelService>> getModelServiceList(ModelService modelService){
        log.info("ModelServiceController.getModelServiceList:服务（孪生体、数字模型等）的查询列表请求参数为:{}", JSONObject.toJSONString(modelService));
        APIResponse<List<ModelService>> response=new APIResponse<>();
        response=modelServiceService.getModelServiceList(modelService);
        log.info("ModelServiceController.getModelServiceList:服务（孪生体、数字模型等）的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "详情（id）",notes = "根据id查询服务（孪生体、数字模型等）的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/detailById")
    public APIResponse<ModelServiceVo> detailById(String id){
        log.info("ModelServiceController.detailById:根据id查询服务（孪生体、数字模型等）的详情的请求参数id为:{}", id);
        APIResponse<ModelServiceVo> response = new APIResponse<>();
        response = modelServiceService.getModelServiceDetailById(id);
        log.info("ModelServiceController.detailById:根据id查询服务（孪生体、数字模型等）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "新增或保存",notes = "服务（孪生体、数字模型等）的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody ModelServiceVo modelServiceVo){
        log.info("ModelServiceController.saveOrUpdate:服务（孪生体、数字模型等）的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelServiceVo));
        APIResponse<Object> response = new APIResponse<>();
        response = modelServiceService.saveOrUpdateModelService(modelServiceVo);
        log.info("ModelServiceController.saveOrUpdate:服务（孪生体、数字模型等）的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除、批量删除",notes = "服务（孪生体、数字模型等）的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse delete(String ids){
        log.info("ModelServiceController.delete:服务（孪生体、数字模型等）的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelService>> response=new APIResponse<>();
        response=modelServiceService.deleteModelService(ids);
        log.info("ModelServiceController.delete:服务（孪生体、数字模型等）的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
