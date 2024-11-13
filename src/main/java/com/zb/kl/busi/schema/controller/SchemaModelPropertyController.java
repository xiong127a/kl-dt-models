package com.zb.kl.busi.schema.controller;


import com.alibaba.fastjson.JSONObject;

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
@ApiIgnore
@Api(value = "模型属性（数据模型DataSchema）",tags = "模型属性（数据模型DataSchema）")
@RestController
@RequestMapping("/schemaModelProperty")
public class SchemaModelPropertyController {

    @Resource
    private ISchemaModelPropertyService schemaModelPropertyService;

    @ApiOperation(value = "自定义模型中的模型定义表的分页查询列表",notes = "自定义模型中的模型定义表的分页查询列表")
    @GetMapping(value = "/getSchemaModelPropertyPageList")
    public APIResponse<PageInfo<SchemaModelProperty>> getSchemaModelPropertyPageList(SchemaModelPropertyVo schemaModelProperty){
        log.info("SchemaModelPropertyController.getSchemaModelPropertyPageList:自定义模型中的模型定义表的分页查询列表请求参数为:{}", JSONObject.toJSONString(schemaModelProperty));
        APIResponse<PageInfo<SchemaModelProperty>> response=new APIResponse<>();
        response=schemaModelPropertyService.getSchemaModelPropertyPageList(schemaModelProperty);
        log.info("SchemaModelPropertyController.getSchemaModelPropertyPageList:自定义模型中的模型定义表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型中的模型定义表的查询列表",notes = "自定义模型中的模型定义表的查询列表")
    @GetMapping(value = "/getSchemaModelPropertyList")
    public APIResponse<List<SchemaModelProperty>> getSchemaModelPropertyList(SchemaModelProperty schemaModelProperty){
        log.info("SchemaModelPropertyController.getSchemaModelPropertyList:自定义模型中的模型定义表的查询列表请求参数为:{}", JSONObject.toJSONString(schemaModelProperty));
        APIResponse<List<SchemaModelProperty>> response=new APIResponse<>();
        response=schemaModelPropertyService.getSchemaModelPropertyList(schemaModelProperty);
        log.info("SchemaModelPropertyController.getSchemaModelPropertyList:自定义模型中的模型定义表的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据id查询自定义模型中的模型定义表的详情",notes = "根据id查询自定义模型中的模型定义表的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/getSchemaModelPropertyDetailById")
    public APIResponse<SchemaModelProperty> getSchemaModelPropertyDetailById(String id){
        log.info("SchemaModelPropertyController.getSchemaModelPropertyDetailById:根据id查询自定义模型中的模型定义表的详情的请求参数id为:{}", id);
        APIResponse<SchemaModelProperty> response=new APIResponse<>();
        response=schemaModelPropertyService.getSchemaModelPropertyDetailById(id);
        log.info("SchemaModelPropertyController.getSchemaModelPropertyDetailById:根据id查询自定义模型中的模型定义表的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型中的模型定义表的新增或者保存接口",notes = "自定义模型中的模型定义表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateSchemaModelProperty")
    public APIResponse saveOrUpdateSchemaModelProperty(@RequestBody SchemaModelProperty schemaModelProperty){
        log.info("SchemaModelPropertyController.saveOrUpdateSchemaModelProperty:自定义模型中的模型定义表的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(schemaModelProperty));
        APIResponse<List<SchemaModelProperty>> response=new APIResponse<>();
        response=schemaModelPropertyService.saveOrUpdateSchemaModelProperty(schemaModelProperty);
        log.info("SchemaModelPropertyController.saveOrUpdateSchemaModelProperty:自定义模型中的模型定义表的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型中的模型定义表的删除接口",notes = "自定义模型中的模型定义表的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteSchemaModelProperty")
    public APIResponse deleteSchemaModelProperty(String ids){
        log.info("SchemaModelPropertyController.deleteSchemaModelProperty:自定义模型中的模型定义表的删除接口请求参数为:{}", ids);
        APIResponse<List<SchemaModelProperty>> response=new APIResponse<>();
        response=schemaModelPropertyService.deleteSchemaModelProperty(ids);
        log.info("SchemaModelPropertyController.deleteSchemaModelProperty:自定义模型中的模型定义表的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
