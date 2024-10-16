package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelServiceSupport;
import com.zb.kl.busi.model.vo.ModelServiceSupportVo;
import com.zb.kl.busi.model.service.IModelServiceSupportService;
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
 * 模型（孪生体、数字模型等）服务支撑表控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-09-20 16:11:28
 */
@Slf4j
@Api(value = "模型（孪生体、数字模型等）服务支撑表控制器",tags = "模型（孪生体、数字模型等）服务支撑表控制器")
@RestController
@RequestMapping("/modelServiceSupport")
public class ModelServiceSupportController {

    @Resource
    private IModelServiceSupportService modelServiceSupportService;

    @ApiOperation(value = "模型（孪生体、数字模型等）服务支撑表的分页查询列表",notes = "模型（孪生体、数字模型等）服务支撑表的分页查询列表")
    @GetMapping(value = "/getModelServiceSupportPageList")
    public APIResponse<PageInfo<ModelServiceSupport>> getModelServiceSupportPageList(ModelServiceSupportVo modelServiceSupport){
        log.info("ModelServiceSupportController.getModelServiceSupportPageList:模型（孪生体、数字模型等）服务支撑表的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelServiceSupport));
        APIResponse<PageInfo<ModelServiceSupport>> response=new APIResponse<>();
        response=modelServiceSupportService.getModelServiceSupportPageList(modelServiceSupport);
        log.info("ModelServiceSupportController.getModelServiceSupportPageList:模型（孪生体、数字模型等）服务支撑表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体、数字模型等）服务支撑表的查询列表",notes = "模型（孪生体、数字模型等）服务支撑表的查询列表")
    @GetMapping(value = "/getModelServiceSupportList")
    public APIResponse<List<ModelServiceSupport>> getModelServiceSupportList(ModelServiceSupport modelServiceSupport){
        log.info("ModelServiceSupportController.getModelServiceSupportList:模型（孪生体、数字模型等）服务支撑表的查询列表请求参数为:{}", JSONObject.toJSONString(modelServiceSupport));
        APIResponse<List<ModelServiceSupport>> response=new APIResponse<>();
        response=modelServiceSupportService.getModelServiceSupportList(modelServiceSupport);
        log.info("ModelServiceSupportController.getModelServiceSupportList:模型（孪生体、数字模型等）服务支撑表的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据id查询模型（孪生体、数字模型等）服务支撑表的详情",notes = "根据id查询模型（孪生体、数字模型等）服务支撑表的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/getModelServiceSupportDetailById")
    public APIResponse<ModelServiceSupport> getModelServiceSupportDetailById(String id){
        log.info("ModelServiceSupportController.getModelServiceSupportDetailById:根据id查询模型（孪生体、数字模型等）服务支撑表的详情的请求参数id为:{}", id);
        APIResponse<ModelServiceSupport> response=new APIResponse<>();
        response=modelServiceSupportService.getModelServiceSupportDetailById(id);
        log.info("ModelServiceSupportController.getModelServiceSupportDetailById:根据id查询模型（孪生体、数字模型等）服务支撑表的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体、数字模型等）服务支撑表的新增或者保存接口",notes = "模型（孪生体、数字模型等）服务支撑表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelServiceSupport")
    public APIResponse saveOrUpdateModelServiceSupport(@RequestBody ModelServiceSupport modelServiceSupport){
        log.info("ModelServiceSupportController.saveOrUpdateModelServiceSupport:模型（孪生体、数字模型等）服务支撑表的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelServiceSupport));
        APIResponse<List<ModelServiceSupport>> response=new APIResponse<>();
        response=modelServiceSupportService.saveOrUpdateModelServiceSupport(modelServiceSupport);
        log.info("ModelServiceSupportController.saveOrUpdateModelServiceSupport:模型（孪生体、数字模型等）服务支撑表的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体、数字模型等）服务支撑表的删除接口",notes = "模型（孪生体、数字模型等）服务支撑表的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteModelServiceSupport")
    public APIResponse deleteModelServiceSupport(String ids){
        log.info("ModelServiceSupportController.deleteModelServiceSupport:模型（孪生体、数字模型等）服务支撑表的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelServiceSupport>> response=new APIResponse<>();
        response=modelServiceSupportService.deleteModelServiceSupport(ids);
        log.info("ModelServiceSupportController.deleteModelServiceSupport:模型（孪生体、数字模型等）服务支撑表的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
