package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelServiceInfo;
import com.zb.kl.busi.model.vo.ModelServiceInfoVo;
import com.zb.kl.busi.model.service.IModelServiceInfoService;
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
 * 模型（孪生体、数字模型等）服务参数（输入）控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-08-29 14:27:47
 */
@Slf4j
@Api(value = "模型（孪生体、数字模型等）服务参数（输入）控制器",tags = "模型（孪生体、数字模型等）服务参数（输入）控制器")
@RestController
@RequestMapping("/modelServiceInfo")
public class ModelServiceInfoController {

    @Resource
    private IModelServiceInfoService modelServiceInfoService;

    @ApiOperation(value = "模型（孪生体、数字模型等）服务参数（输入）的分页查询列表",notes = "模型（孪生体、数字模型等）服务参数（输入）的分页查询列表")
    @GetMapping(value = "/getModelServiceInfoPageList")
    public APIResponse<PageInfo<ModelServiceInfo>> getModelServiceInfoPageList(ModelServiceInfoVo modelServiceInfo){
        log.info("ModelServiceInfoController.getModelServiceInfoPageList:模型（孪生体、数字模型等）服务参数（输入）的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelServiceInfo));
        APIResponse<PageInfo<ModelServiceInfo>> response=new APIResponse<>();
        response=modelServiceInfoService.getModelServiceInfoPageList(modelServiceInfo);
        log.info("ModelServiceInfoController.getModelServiceInfoPageList:模型（孪生体、数字模型等）服务参数（输入）的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体、数字模型等）服务参数（输入）的查询列表",notes = "模型（孪生体、数字模型等）服务参数（输入）的查询列表")
    @GetMapping(value = "/getModelServiceInfoList")
    public APIResponse<List<ModelServiceInfo>> getModelServiceInfoList(ModelServiceInfo modelServiceInfo){
        log.info("ModelServiceInfoController.getModelServiceInfoList:模型（孪生体、数字模型等）服务参数（输入）的查询列表请求参数为:{}", JSONObject.toJSONString(modelServiceInfo));
        APIResponse<List<ModelServiceInfo>> response=new APIResponse<>();
        response=modelServiceInfoService.getModelServiceInfoList(modelServiceInfo);
        log.info("ModelServiceInfoController.getModelServiceInfoList:模型（孪生体、数字模型等）服务参数（输入）的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据id查询模型（孪生体、数字模型等）服务参数（输入）的详情",notes = "根据id查询模型（孪生体、数字模型等）服务参数（输入）的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/getModelServiceInfoDetailById")
    public APIResponse<ModelServiceInfo> getModelServiceInfoDetailById(String id){
        log.info("ModelServiceInfoController.getModelServiceInfoDetailById:根据id查询模型（孪生体、数字模型等）服务参数（输入）的详情的请求参数id为:{}", id);
        APIResponse<ModelServiceInfo> response=new APIResponse<>();
        response=modelServiceInfoService.getModelServiceInfoDetailById(id);
        log.info("ModelServiceInfoController.getModelServiceInfoDetailById:根据id查询模型（孪生体、数字模型等）服务参数（输入）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体、数字模型等）服务参数（输入）的新增或者保存接口",notes = "模型（孪生体、数字模型等）服务参数（输入）的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelServiceInfo")
    public APIResponse saveOrUpdateModelServiceInfo(@RequestBody ModelServiceInfo modelServiceInfo){
        log.info("ModelServiceInfoController.saveOrUpdateModelServiceInfo:模型（孪生体、数字模型等）服务参数（输入）的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelServiceInfo));
        APIResponse<List<ModelServiceInfo>> response=new APIResponse<>();
        response=modelServiceInfoService.saveOrUpdateModelServiceInfo(modelServiceInfo);
        log.info("ModelServiceInfoController.saveOrUpdateModelServiceInfo:模型（孪生体、数字模型等）服务参数（输入）的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体、数字模型等）服务参数（输入）的删除接口",notes = "模型（孪生体、数字模型等）服务参数（输入）的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteModelServiceInfo")
    public APIResponse deleteModelServiceInfo(String ids){
        log.info("ModelServiceInfoController.deleteModelServiceInfo:模型（孪生体、数字模型等）服务参数（输入）的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelServiceInfo>> response=new APIResponse<>();
        response=modelServiceInfoService.deleteModelServiceInfo(ids);
        log.info("ModelServiceInfoController.deleteModelServiceInfo:模型（孪生体、数字模型等）服务参数（输入）的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
