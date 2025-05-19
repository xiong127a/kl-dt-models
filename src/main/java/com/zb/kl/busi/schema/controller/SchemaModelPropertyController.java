package com.zb.kl.busi.schema.controller;


import com.alibaba.fastjson.JSONObject;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import com.zb.kl.busi.schema.vo.SchemaModelPropertyVo;
import com.zb.kl.busi.schema.service.ISchemaModelPropertyService;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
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
@Tag(name = "[SCHEMA] 属性",description = "[SCHEMA] 属性")
@RestController
@RequestMapping("/schemaModelProperty")
public class SchemaModelPropertyController {

    @Resource
    private ISchemaModelPropertyService schemaModelPropertyService;

    @Operation(summary = "列表（分页）",description = "数据模型（DataSchema）属性的分页查询列表")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<SchemaModelProperty>> page(SchemaModelPropertyVo schemaModelProperty){
        log.info("SchemaModelPropertyController.page:数据模型（DataSchema）属性的分页查询列表请求参数为:{}", JSONObject.toJSONString(schemaModelProperty));
        APIResponse<PageInfo<SchemaModelProperty>> response=new APIResponse<>();
        response=schemaModelPropertyService.getSchemaModelPropertyPageList(schemaModelProperty);
        log.info("SchemaModelPropertyController.page:数据模型（DataSchema）属性的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表",description = "数据模型（DataSchema）属性的查询列表")
    @GetMapping(value = "/list")
    public APIResponse<List<SchemaModelProperty>> list(SchemaModelProperty schemaModelProperty){
        log.info("SchemaModelPropertyController.list:数据模型（DataSchema）属性的查询列表请求参数为:{}", JSONObject.toJSONString(schemaModelProperty));
        APIResponse<List<SchemaModelProperty>> response=new APIResponse<>();
        response=schemaModelPropertyService.getSchemaModelPropertyList(schemaModelProperty);
        log.info("SchemaModelPropertyController.list:数据模型（DataSchema）属性的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（搜索）",
            description = "数据模型（DataSchema）属性的查询构建后的完整列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "28378584ec6840bfae2cd470d339c5cb", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "测试", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/fullList")
    public APIResponse<List<SchemaModelPropertyVo>> fullList(String modelId, String search){
        log.info("SchemaModelPropertyController.fullList:数据模型（DataSchema）属性的查询构建后的完整列表请求参数为: modelId:{}，search:{}", modelId, search);
        APIResponse<List<SchemaModelPropertyVo>> response = new APIResponse<>();
        response = schemaModelPropertyService.getModelPropertyFullList(modelId, search);
        log.info("SchemaModelPropertyController.fullList:数据模型（DataSchema）属性的查询构建后的完整列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（分页、搜索）",
            description = "数据模型（DataSchema）属性的查询构建后的完整分页列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "28378584ec6840bfae2cd470d339c5cb", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "测试", in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY)
            }
    )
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

    @Operation(
            summary = "详情（id）",
            description = "数据模型（DataSchema）属性详情接口",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailById")
    public APIResponse<SchemaModelProperty> detailById(String id){
        log.info("SchemaModelPropertyController.detailById:数据模型（DataSchema）属性详情接口请求参数id为:{}", id);
        APIResponse<SchemaModelProperty> response=new APIResponse<>();
        response=schemaModelPropertyService.getSchemaModelPropertyDetailById(id);
        log.info("SchemaModelPropertyController.detailById:数据模型（DataSchema）属性详情接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "保存或更新",description = "数据模型（DataSchema）属性保存或更新接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody SchemaModelProperty schemaModelProperty){
        log.info("SchemaModelPropertyController.saveOrUpdate:数据模型（DataSchema）属性保存或更新接口请求参数为:{}", JSONObject.toJSONString(schemaModelProperty));
        APIResponse<Object> response = new APIResponse<>();
        response = schemaModelPropertyService.saveOrUpdateSchemaModelProperty(schemaModelProperty);
        log.info("SchemaModelPropertyController.saveOrUpdate:数据模型（DataSchema）属性保存或更新接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "删除",
            description = "数据模型（DataSchema）删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("SchemaModelPropertyController.delete:数据模型（DataSchema）属性删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = schemaModelPropertyService.deleteSchemaModelProperty(ids);
        log.info("SchemaModelPropertyController.delete:数据模型（DataSchema）属性删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
