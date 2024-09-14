package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelEventParam;
import com.zb.kl.busi.model.vo.ModelEventParamVo;
import com.zb.kl.busi.model.service.IModelEventParamService;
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
 * 模型（孪生体模型）事件参数控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:07:33
 */
@Slf4j
@Api(value = "模型（孪生体模型）事件参数控制器",tags = "模型（孪生体模型）事件参数控制器")
@RestController
@RequestMapping("/modelEventParam")
public class ModelEventParamController {

    @Resource
    private IModelEventParamService modelEventParamService;

    @ApiOperation(value = "模型（孪生体模型）事件参数的分页查询列表",notes = "模型（孪生体模型）事件参数的分页查询列表")
    @GetMapping(value = "/getModelEventParamPageList")
    public APIResponse<PageInfo<ModelEventParam>> getModelEventParamPageList(ModelEventParamVo modelEventParam){
        log.info("ModelEventParamController.getModelEventParamPageList:模型（孪生体模型）事件参数的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelEventParam));
        APIResponse<PageInfo<ModelEventParam>> response=new APIResponse<>();
        response=modelEventParamService.getModelEventParamPageList(modelEventParam);
        log.info("ModelEventParamController.getModelEventParamPageList:模型（孪生体模型）事件参数的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体模型）事件参数的查询列表",notes = "模型（孪生体模型）事件参数的查询列表")
    @GetMapping(value = "/getModelEventParamList")
    public APIResponse<List<ModelEventParam>> getModelEventParamList(ModelEventParam modelEventParam){
        log.info("ModelEventParamController.getModelEventParamList:模型（孪生体模型）事件参数的查询列表请求参数为:{}", JSONObject.toJSONString(modelEventParam));
        APIResponse<List<ModelEventParam>> response=new APIResponse<>();
        response=modelEventParamService.getModelEventParamList(modelEventParam);
        log.info("ModelEventParamController.getModelEventParamList:模型（孪生体模型）事件参数的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据id查询模型（孪生体模型）事件参数的详情",notes = "根据id查询模型（孪生体模型）事件参数的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/getModelEventParamDetailById")
    public APIResponse<ModelEventParam> getModelEventParamDetailById(String id){
        log.info("ModelEventParamController.getModelEventParamDetailById:根据id查询模型（孪生体模型）事件参数的详情的请求参数id为:{}", id);
        APIResponse<ModelEventParam> response=new APIResponse<>();
        response=modelEventParamService.getModelEventParamDetailById(id);
        log.info("ModelEventParamController.getModelEventParamDetailById:根据id查询模型（孪生体模型）事件参数的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体模型）事件参数的新增或者保存接口",notes = "模型（孪生体模型）事件参数的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelEventParam")
    public APIResponse saveOrUpdateModelEventParam(@RequestBody ModelEventParam modelEventParam){
        log.info("ModelEventParamController.saveOrUpdateModelEventParam:模型（孪生体模型）事件参数的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelEventParam));
        APIResponse<List<ModelEventParam>> response=new APIResponse<>();
        response=modelEventParamService.saveOrUpdateModelEventParam(modelEventParam);
        log.info("ModelEventParamController.saveOrUpdateModelEventParam:模型（孪生体模型）事件参数的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体模型）事件参数的删除接口",notes = "模型（孪生体模型）事件参数的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteModelEventParam")
    public APIResponse deleteModelEventParam(String ids){
        log.info("ModelEventParamController.deleteModelEventParam:模型（孪生体模型）事件参数的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelEventParam>> response=new APIResponse<>();
        response=modelEventParamService.deleteModelEventParam(ids);
        log.info("ModelEventParamController.deleteModelEventParam:模型（孪生体模型）事件参数的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
