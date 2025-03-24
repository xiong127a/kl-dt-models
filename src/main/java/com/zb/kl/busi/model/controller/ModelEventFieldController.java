package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelEventField;
import com.zb.kl.busi.model.vo.ModelEventFieldVo;
import com.zb.kl.busi.model.service.IModelEventFieldService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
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
@Api(value = "[MODEL] 事件字段（孪生体模型）",tags = "[MODEL] 事件字段（孪生体模型）")
@RestController
@RequestMapping("/modelEventField")
public class ModelEventFieldController {

    @Resource
    private IModelEventFieldService modelEventParamService;

    @ApiOperation(value = "模型（孪生体模型）事件参数的分页查询列表",notes = "模型（孪生体模型）事件参数的分页查询列表")
    @GetMapping(value = "/getModelEventFieldPageList")
    public APIResponse<PageInfo<ModelEventField>> getModelEventFieldPageList(ModelEventFieldVo modelEventField){
        log.info("ModelEventParamController.getModelEventFieldPageList:模型（孪生体模型）事件参数的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelEventField));
        APIResponse<PageInfo<ModelEventField>> response=new APIResponse<>();
        response=modelEventParamService.getModelEventFieldPageList(modelEventField);
        log.info("ModelEventParamController.getModelEventFieldPageList:模型（孪生体模型）事件参数的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体模型）事件参数的查询列表",notes = "模型（孪生体模型）事件参数的查询列表")
    @GetMapping(value = "/getModelEventFieldList")
    public APIResponse<List<ModelEventField>> getModelEventFieldList(ModelEventField modelEventField){
        log.info("ModelEventParamController.getModelEventFieldList:模型（孪生体模型）事件参数的查询列表请求参数为:{}", JSONObject.toJSONString(modelEventField));
        APIResponse<List<ModelEventField>> response=new APIResponse<>();
        response=modelEventParamService.getModelEventFieldList(modelEventField);
        log.info("ModelEventParamController.getModelEventFieldList:模型（孪生体模型）事件参数的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据id查询模型（孪生体模型）事件字段的详情",notes = "根据id查询模型（孪生体模型）事件字段的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/getModelEventFieldDetailById")
    public APIResponse<ModelEventField> getModelEventFieldDetailById(String id){
        log.info("ModelEventParamController.getModelEventFieldDetailById:根据id查询模型（孪生体模型）事件字段的详情的请求参数id为:{}", id);
        APIResponse<ModelEventField> response=new APIResponse<>();
        response=modelEventParamService.getModelEventFieldDetailById(id);
        log.info("ModelEventParamController.getModelEventFieldDetailById:根据id查询模型（孪生体模型）事件字段的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体模型）事件字段的新增或者保存接口",notes = "模型（孪生体模型）事件字段的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelEventField")
    public APIResponse saveOrUpdateModelEventField(@RequestBody ModelEventField modelEventField){
        log.info("ModelEventParamController.saveOrUpdateModelEventField:模型（孪生体模型）事件字段的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelEventField));
        APIResponse<List<ModelEventField>> response=new APIResponse<>();
        response=modelEventParamService.saveOrUpdateModelEventField(modelEventField);
        log.info("ModelEventParamController.saveOrUpdateModelEventField:模型（孪生体模型）事件字段的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型（孪生体模型）事件字段的删除接口",notes = "模型（孪生体模型）事件字段的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteModelEventField")
    public APIResponse deleteModelEventField(String ids){
        log.info("ModelEventParamController.deleteModelEventField:模型（孪生体模型）事件字段的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelEventField>> response=new APIResponse<>();
        response=modelEventParamService.deleteModelEventField(ids);
        log.info("ModelEventParamController.deleteModelEventField:模型（孪生体模型）事件字段的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
