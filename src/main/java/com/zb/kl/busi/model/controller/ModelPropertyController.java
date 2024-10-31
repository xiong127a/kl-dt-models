package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.schema.dto.SchemaModelCmd;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelProperty;
import com.zb.kl.busi.model.vo.ModelPropertyVo;
import com.zb.kl.busi.model.service.IModelPropertyService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.types.OriginType;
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
 * 模型属性（孪生体、数字模型等）控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-08-27 17:43:20
 */
@Slf4j
@Api(value = "模型属性（孪生体、数字模型等）",tags = "模型属性（孪生体、数字模型等）")
@RestController
@RequestMapping("/modelProperty")
public class ModelPropertyController {

    @Resource
    private IModelPropertyService modelPropertyService;

    @ApiOperation(value = "列表（分页、搜索）",notes = "模型属性（孪生体、数字模型等）的分页查询列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String",required = true,example = "a1950f4d9ab042eca9daa405661f8eb4"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "小学"),
            @ApiImplicitParam(paramType = "query",name = "sourceType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）",dataType = "String",required = false,example = "UserDef"),
            @ApiImplicitParam(paramType = "query",name = "aspectId",value = "数字模型id",dataType = "String",required = false,example = "5deffbc687c84f6985a4d0bb7bc7a615"),
            @ApiImplicitParam(paramType = "query",name = "current",value = "当前页",dataType = "Long",required = true,example = "1"),
            @ApiImplicitParam(paramType = "query",name = "size",value = "页大小",dataType = "Long",required = true,example = "20")
    })
    @GetMapping(value = "/getModelPropertyPageList")
    public APIResponse<IPage<ModelProperty>> getModelPropertyPageList(String modelId,
                                                                      String search,
                                                                      String sourceType,
                                                                      String aspectId,
                                                                      @RequestParam(value = "current", defaultValue = "0") long current,
                                                                      @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("ModelPropertyController.getModelPropertyPageList:模型属性（孪生体、数字模型等）的分页查询列表请求参数为: search:{}，sourceType:{}，aspectId:{}，current:{}，size:{}", search, sourceType, aspectId, current, size);
        APIResponse<IPage<ModelProperty>> response = new APIResponse<>();
        response = modelPropertyService.getModelPropertyPageList(modelId, search, sourceType, aspectId, current, size);
        log.info("ModelPropertyController.getModelPropertyPageList:模型属性（孪生体、数字模型等）的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "列表（搜索）",notes = "模型属性（孪生体、数字模型等）的查询列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String",required = true,example = "a1950f4d9ab042eca9daa405661f8eb4"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "小学"),
            @ApiImplicitParam(paramType = "query",name = "sourceType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）",dataType = "String",required = false,example = "UserDef"),
            @ApiImplicitParam(paramType = "query",name = "aspectId",value = "数字模型id",dataType = "String",required = false,example = "5deffbc687c84f6985a4d0bb7bc7a615")
    })
    @GetMapping(value = "/getModelPropertyList")
    public APIResponse<List<ModelProperty>> getModelPropertyList(String modelId,
                                                                 String search,
                                                                 String sourceType,
                                                                 String aspectId){
        log.info("ModelPropertyController.getModelPropertyList:模型属性（孪生体、数字模型等）的查询列表请求参数为: modelId:{}，search:{}，sourceType:{}，aspectId:{}", modelId, search, sourceType, aspectId);
        APIResponse<List<ModelProperty>> response = new APIResponse<>();
        response = modelPropertyService.getModelPropertyList(modelId, search, sourceType, aspectId);
        log.info("ModelPropertyController.getModelPropertyList:模型属性（孪生体、数字模型等）的查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（搜索）",notes = "模型属性（孪生体、数字模型等）的查询构建后的完整列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String",required = true,example = "44d41970353849fd816352badbfc1017"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "小学"),
            @ApiImplicitParam(paramType = "query",name = "sourceType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）",dataType = "String",required = false,example = "UserDef"),
            @ApiImplicitParam(paramType = "query",name = "aspectParentCategoryId",value = "数字模型父分类id",dataType = "String",required = false,example = "时空模型")
//            @ApiImplicitParam(paramType = "query",name = "aspectId",value = "数字模型id",dataType = "String",required = false,example = "5deffbc687c84f6985a4d0bb7bc7a615")
    })
    @GetMapping(value = "/getModelPropertyFullList")
    public APIResponse<List<ModelPropertyVo>> getModelPropertyFullList(String modelId,
                                                                 String search,
                                                                 String sourceType,
                                                                 String aspectParentCategoryId){
        log.info("ModelPropertyController.getModelPropertyFullList:模型属性（孪生体、数字模型等）的查询构建后的完整列表请求参数为: modelId:{}，search:{}，sourceType:{}，aspectParentCategoryId:{}", modelId, search, sourceType, aspectParentCategoryId);
        APIResponse<List<ModelPropertyVo>> response = new APIResponse<>();
        response = modelPropertyService.getModelPropertyFullList(modelId, search, sourceType, aspectParentCategoryId);
        log.info("ModelPropertyController.getModelPropertyFullList:模型属性（孪生体、数字模型等）的查询构建后的完整列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（分页、搜索）",notes = "模型属性（孪生体、数字模型等）的查询构建后的完整分页列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String",required = true,example = "44d41970353849fd816352badbfc1017"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "小学"),
            @ApiImplicitParam(paramType = "query",name = "sourceType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：继承）",dataType = "String",required = false,example = "UserDef"),
            @ApiImplicitParam(paramType = "query",name = "aspectParentCategoryId",value = "数字模型父分类id",dataType = "String",required = false,example = "时空模型"),
//            @ApiImplicitParam(paramType = "query",name = "aspectId",value = "数字模型id",dataType = "String",required = false,example = "5deffbc687c84f6985a4d0bb7bc7a615"),
            @ApiImplicitParam(paramType = "query",name = "current",value = "当前页",dataType = "Long",required = true,example = "1"),
            @ApiImplicitParam(paramType = "query",name = "size",value = "页大小",dataType = "Long",required = true,example = "20")
    })
    @GetMapping(value = "/getModelPropertyFullPageList")
    public APIResponse<IPage<ModelPropertyVo>> getModelPropertyFullPageList(String modelId,
                                                                     String search,
                                                                     String sourceType,
                                                                     String aspectParentCategoryId,
                                                                     @RequestParam(value = "current", defaultValue = "1") long current,
                                                                     @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("ModelPropertyController.getModelPropertyFullPageList:模型属性（孪生体、数字模型等）的查询构建后的完整列表（分页）请求参数为: modelId:{}，search:{}，sourceType:{}，aspectParentCategoryId:{}", modelId, search, sourceType, aspectParentCategoryId);
        APIResponse<IPage<ModelPropertyVo>> response = new APIResponse<>();
        response = modelPropertyService.getModelPropertyFullPageList(modelId, search, sourceType, aspectParentCategoryId, current, size);
        log.info("ModelPropertyController.getModelPropertyFullPageList:模型属性（孪生体、数字模型等）的查询构建后的完整列表（分页）响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "详情（id）",notes = "根据id查询模型属性（孪生体、数字模型等）的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/detailById")
    public APIResponse<ModelPropertyVo> detailById(String id){
        log.info("ModelPropertyController.detailById:根据id查询模型属性（孪生体、数字模型等）的详情的请求参数id为:{}", id);
        APIResponse<ModelPropertyVo> response = new APIResponse<>();
        response = modelPropertyService.getModelPropertyDetailById(id);
        log.info("ModelPropertyController.detailById:根据id查询模型属性（孪生体、数字模型等）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "保存或更新（自定义模型）",notes = "模型属性（孪生体、数字模型等）的保存或更新（自定义模型）接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody ModelPropertyVo modelPropertyVo){
        log.info("ModelPropertyController.saveOrUpdate:模型属性（孪生体、数字模型等）的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelPropertyVo));
        APIResponse<Object> response = new APIResponse<>();
        response = modelPropertyService.saveOrUpdateModelProperty(modelPropertyVo);
        log.info("ModelPropertyController.saveOrUpdate:模型属性（孪生体、数字模型等）的新增或者保存接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除、批量删除",notes = "模型属性（孪生体、数字模型等）的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("ModelPropertyController.delete:模型属性（孪生体、数字模型等）的删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = modelPropertyService.deleteModelProperty(ids);
        log.info("ModelPropertyController.delete:模型属性（孪生体、数字模型等）的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
