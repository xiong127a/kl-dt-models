package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.digitaltwin.dto.TwinRelation;
import com.zb.kl.busi.model.vo.ModelRelationGraphRequestVo;
import com.zb.kl.busi.model.vo.ModelRelationGraphResponseVo;
import com.zb.kl.busi.model.vo.ModelRelationInsertVo;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelRelation;
import com.zb.kl.busi.model.vo.ModelRelationVo;
import com.zb.kl.busi.model.service.IModelRelationService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 关系（孪生体）控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:25:53
 */
@Slf4j
@Api(value = "关系（孪生体）控制器",tags = "关系（孪生体）控制器")
@RestController
@RequestMapping("/modelRelation")
public class ModelRelationController {

    @Resource
    private IModelRelationService modelRelationService;

    @ApiOperation(value = "关系（孪生体）的分页查询列表",notes = "关系（孪生体）的分页查询列表")
    @GetMapping(value = "/getModelRelationPageList")
    public APIResponse<PageInfo<ModelRelation>> getModelRelationPageList(ModelRelationVo modelRelation){
        log.info("ModelRelationController.getModelRelationPageList:关系（孪生体）的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelRelation));
        APIResponse<PageInfo<ModelRelation>> response = modelRelationService.getModelRelationPageList(modelRelation);
        log.info("ModelRelationController.getModelRelationPageList:关系（孪生体）的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "关系（孪生体）的查询列表",notes = "关系（孪生体）的查询列表")
    @GetMapping(value = "/getModelRelationList")
    public APIResponse<List<ModelRelation>> getModelRelationList(ModelRelation modelRelation){
        log.info("ModelRelationController.getModelRelationList:关系（孪生体）的查询列表请求参数为:{}", JSONObject.toJSONString(modelRelation));
        APIResponse<List<ModelRelation>> response = modelRelationService.getModelRelationList(modelRelation);
        log.info("ModelRelationController.getModelRelationList:关系（孪生体）的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据id查询关系（孪生体）的详情",notes = "根据id查询关系（孪生体）的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/getModelRelationDetailById")
    public APIResponse<ModelRelationInsertVo> getModelRelationDetailById(String id){
        log.info("ModelRelationController.getModelRelationDetailById:根据id查询关系（孪生体）的详情的请求参数id为:{}", id);
        APIResponse<ModelRelationInsertVo> response=new APIResponse<>();
        response=modelRelationService.getModelRelationDetailById(id);
        log.info("ModelRelationController.getModelRelationDetailById:根据id查询关系（孪生体）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "关系（孪生体）的新增或者保存接口",notes = "关系（孪生体）的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelRelation")
    public APIResponse saveOrUpdateModelRelation(@RequestBody ModelRelationInsertVo modelRelationInsertVo){
        log.info("ModelRelationController.saveOrUpdateModelRelation:关系（孪生体）的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelRelationInsertVo));
        APIResponse<List<ModelRelation>> response=new APIResponse<>();
        response=modelRelationService.saveOrUpdateModelRelation(modelRelationInsertVo);
        log.info("ModelRelationController.saveOrUpdateModelRelation:关系（孪生体）的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "关系（孪生体）的删除接口",notes = "关系（孪生体）的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteModelRelation")
    public APIResponse deleteModelRelation(String ids){
        log.info("ModelRelationController.deleteModelRelation:关系（孪生体）的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelRelation>> response=new APIResponse<>();
        response=modelRelationService.deleteModelRelation(ids);
        log.info("ModelRelationController.deleteModelRelation:关系（孪生体）的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "查询孪生体关系图",notes = "查询孪生体关系图")
    @PostMapping(value = "/getTwinRelationGraph")
    public APIResponse getTwinRelationGraph(@RequestBody ModelRelationGraphRequestVo request){
        log.info("ModelRelationController.getTwinRelationGraph:查询孪生体关系图请求参数为:{}", JSONObject.toJSONString(request));
        APIResponse<List<ModelRelationGraphResponseVo>> response=new APIResponse<>();
        response=modelRelationService.getTwinRelationGraph(request);
        log.info("ModelRelationController.getTwinRelationGraph:查询孪生体关系图响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "组织-关系名称", notes = "根据孪生体code和关联孪生体code获取关联信息")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinCode", value = "孪生体code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "twinRelationCode", value = "关联孪生体code", dataType = "String", required = true)
    })
    @GetMapping(value = "/getOrganizationRelation")
    public APIResponse<List<TwinRelation>> getOrganizationRelation(String twinCode, String twinRelationCode){
        if(StringUtils.isEmpty(twinCode) || StringUtils.isEmpty(twinRelationCode)){
            return APIResponse.failure(7,"孪生体code和孪生体关系code不能为空");
        }
        return APIResponse.success(modelRelationService.getOrganizationRelation(twinCode, twinRelationCode));
    }

}
