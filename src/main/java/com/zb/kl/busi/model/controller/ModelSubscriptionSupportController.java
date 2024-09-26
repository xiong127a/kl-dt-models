package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelSubscriptionSupport;
import com.zb.kl.busi.model.vo.ModelSubscriptionSupportVo;
import com.zb.kl.busi.model.service.IModelSubscriptionSupportService;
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
 * 模型（孪生体）订阅支撑控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-09-26 17:27:49
 */
@Slf4j
@Api(value = "模型（孪生体）订阅支撑控制器",tags = "模型（孪生体）订阅支撑控制器")
@RestController
@RequestMapping("/modelSubscriptionSupport")
public class ModelSubscriptionSupportController {

    @Resource
    private IModelSubscriptionSupportService modelSubscriptionSupportService;

    @ApiOperation(value = "模型（孪生体）订阅支撑的分页查询列表",notes = "模型（孪生体）订阅支撑的分页查询列表")
    @GetMapping(value = "/getModelSubscriptionSupportPageList")
    public APIResponse<PageInfo<ModelSubscriptionSupport>> getModelSubscriptionSupportPageList(ModelSubscriptionSupportVo modelSubscriptionSupport){
        log.info("ModelSubscriptionSupportController.getModelSubscriptionSupportPageList:模型（孪生体）订阅支撑的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelSubscriptionSupport));
        APIResponse<PageInfo<ModelSubscriptionSupport>> response=new APIResponse<>();
        response=modelSubscriptionSupportService.getModelSubscriptionSupportPageList(modelSubscriptionSupport);
        log.info("ModelSubscriptionSupportController.getModelSubscriptionSupportPageList:模型（孪生体）订阅支撑的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体）订阅支撑的查询列表",notes = "模型（孪生体）订阅支撑的查询列表")
    @GetMapping(value = "/getModelSubscriptionSupportList")
    public APIResponse<List<ModelSubscriptionSupport>> getModelSubscriptionSupportList(ModelSubscriptionSupport modelSubscriptionSupport){
        log.info("ModelSubscriptionSupportController.getModelSubscriptionSupportList:模型（孪生体）订阅支撑的查询列表请求参数为:{}", JSONObject.toJSONString(modelSubscriptionSupport));
        APIResponse<List<ModelSubscriptionSupport>> response=new APIResponse<>();
        response=modelSubscriptionSupportService.getModelSubscriptionSupportList(modelSubscriptionSupport);
        log.info("ModelSubscriptionSupportController.getModelSubscriptionSupportList:模型（孪生体）订阅支撑的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据id查询模型（孪生体）订阅支撑的详情",notes = "根据id查询模型（孪生体）订阅支撑的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/getModelSubscriptionSupportDetailById")
    public APIResponse<ModelSubscriptionSupport> getModelSubscriptionSupportDetailById(String id){
        log.info("ModelSubscriptionSupportController.getModelSubscriptionSupportDetailById:根据id查询模型（孪生体）订阅支撑的详情的请求参数id为:{}", id);
        APIResponse<ModelSubscriptionSupport> response=new APIResponse<>();
        response=modelSubscriptionSupportService.getModelSubscriptionSupportDetailById(id);
        log.info("ModelSubscriptionSupportController.getModelSubscriptionSupportDetailById:根据id查询模型（孪生体）订阅支撑的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体）订阅支撑的新增或者保存接口",notes = "模型（孪生体）订阅支撑的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelSubscriptionSupport")
    public APIResponse saveOrUpdateModelSubscriptionSupport(@RequestBody ModelSubscriptionSupport modelSubscriptionSupport){
        log.info("ModelSubscriptionSupportController.saveOrUpdateModelSubscriptionSupport:模型（孪生体）订阅支撑的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelSubscriptionSupport));
        APIResponse<List<ModelSubscriptionSupport>> response=new APIResponse<>();
        response=modelSubscriptionSupportService.saveOrUpdateModelSubscriptionSupport(modelSubscriptionSupport);
        log.info("ModelSubscriptionSupportController.saveOrUpdateModelSubscriptionSupport:模型（孪生体）订阅支撑的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体）订阅支撑的删除接口",notes = "模型（孪生体）订阅支撑的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteModelSubscriptionSupport")
    public APIResponse deleteModelSubscriptionSupport(String ids){
        log.info("ModelSubscriptionSupportController.deleteModelSubscriptionSupport:模型（孪生体）订阅支撑的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelSubscriptionSupport>> response=new APIResponse<>();
        response=modelSubscriptionSupportService.deleteModelSubscriptionSupport(ids);
        log.info("ModelSubscriptionSupportController.deleteModelSubscriptionSupport:模型（孪生体）订阅支撑的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
