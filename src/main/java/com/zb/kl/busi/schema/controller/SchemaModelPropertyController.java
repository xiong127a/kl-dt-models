package com.zb.kl.busi.schema.controller;


import com.alibaba.fastjson.JSONObject;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.table.vo.TableModelPropertyVo;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import com.zb.kl.busi.schema.vo.SchemaModelPropertyVo;
import com.zb.kl.busi.schema.service.ISchemaModelPropertyService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.util.List;

/**
 * <p>
 * 自定义模型中的模型定义表控制器-(数据模型)孪生体属性字段
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:26:44
 */
@Slf4j
//@ApiIgnore
@Api(value = "模型属性（数据模型DataSchema）",tags = "模型属性（数据模型DataSchema）")
@RestController
@RequestMapping("/schemaModelProperty")
public class SchemaModelPropertyController {

    @Resource
    private ISchemaModelPropertyService schemaModelPropertyService;

    @ApiOperation(value = "列表（分页）",notes = "数据模型（DataSchema）属性的分页查询列表")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<SchemaModelProperty>> page(SchemaModelPropertyVo schemaModelProperty){
        log.info("SchemaModelPropertyController.page:数据模型（DataSchema）属性的分页查询列表请求参数为:{}", JSONObject.toJSONString(schemaModelProperty));
        APIResponse<PageInfo<SchemaModelProperty>> response=new APIResponse<>();
        response=schemaModelPropertyService.getSchemaModelPropertyPageList(schemaModelProperty);
        log.info("SchemaModelPropertyController.page:数据模型（DataSchema）属性的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "列表",notes = "数据模型（DataSchema）属性的查询列表")
    @GetMapping(value = "/list")
    public APIResponse<List<SchemaModelProperty>> list(SchemaModelProperty schemaModelProperty){
        log.info("SchemaModelPropertyController.list:数据模型（DataSchema）属性的查询列表请求参数为:{}", JSONObject.toJSONString(schemaModelProperty));
        APIResponse<List<SchemaModelProperty>> response=new APIResponse<>();
        response=schemaModelPropertyService.getSchemaModelPropertyList(schemaModelProperty);
        log.info("SchemaModelPropertyController.list:数据模型（DataSchema）属性的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（搜索）",notes = "数据模型（DataSchema）属性的查询构建后的完整列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String",required = true,example = "28378584ec6840bfae2cd470d339c5cb"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "测试")
    })
    @GetMapping(value = "/fullList")
    public APIResponse<List<SchemaModelPropertyVo>> fullList(String modelId, String search){
        log.info("SchemaModelPropertyController.fullList:数据模型（DataSchema）属性的查询构建后的完整列表请求参数为: modelId:{}，search:{}", modelId, search);
        APIResponse<List<SchemaModelPropertyVo>> response = new APIResponse<>();
        response = schemaModelPropertyService.getModelPropertyFullList(modelId, search);
        log.info("SchemaModelPropertyController.fullList:数据模型（DataSchema）属性的查询构建后的完整列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（分页、搜索）",notes = "数据模型（DataSchema）属性的查询构建后的完整分页列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String",required = true,example = "28378584ec6840bfae2cd470d339c5cb"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "测试"),
            @ApiImplicitParam(paramType = "query",name = "current",value = "当前页",dataType = "Long",required = true,example = "1"),
            @ApiImplicitParam(paramType = "query",name = "size",value = "页大小",dataType = "Long",required = true,example = "20")
    })
    @GetMapping(value = "/fullPage")
    public APIResponse<IPage<SchemaModelPropertyVo>> fullPage(String modelId,
                                                             String search,
                                                             @RequestParam(value = "current", defaultValue = "1") long current,
                                                             @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("SchemaModelPropertyController.fullPage:数据模型（DataSchema）属性的查询构建后的完整列表（分页）请求参数为: modelId:{}，search:{}", modelId, search);
        APIResponse<IPage<SchemaModelPropertyVo>> response = new APIResponse<>();
        response = schemaModelPropertyService.getModelPropertyFullPageList(modelId, search, current, size);
        log.info("SchemaModelPropertyController.fullPage:数据模型（DataSchema）属性的查询构建后的完整列表（分页）响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "详情（id）",notes = "数据模型（DataSchema）属性详情接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/detailById")
    public APIResponse<SchemaModelProperty> detailById(String id){
        log.info("SchemaModelPropertyController.detailById:数据模型（DataSchema）属性详情接口请求参数id为:{}", id);
        APIResponse<SchemaModelProperty> response=new APIResponse<>();
        response=schemaModelPropertyService.getSchemaModelPropertyDetailById(id);
        log.info("SchemaModelPropertyController.detailById:数据模型（DataSchema）属性详情接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "保存或更新",notes = "数据模型（DataSchema）属性保存或更新接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody SchemaModelProperty schemaModelProperty){
        log.info("SchemaModelPropertyController.saveOrUpdate:数据模型（DataSchema）属性保存或更新接口请求参数为:{}", JSONObject.toJSONString(schemaModelProperty));
        APIResponse<Object> response = new APIResponse<>();
        response = schemaModelPropertyService.saveOrUpdateSchemaModelProperty(schemaModelProperty);
        log.info("SchemaModelPropertyController.saveOrUpdate:数据模型（DataSchema）属性保存或更新接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除",notes = "数据模型（DataSchema）删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("SchemaModelPropertyController.delete:数据模型（DataSchema）属性删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = schemaModelPropertyService.deleteSchemaModelProperty(ids);
        log.info("SchemaModelPropertyController.delete:数据模型（DataSchema）属性删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
