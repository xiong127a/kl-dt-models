package com.zb.kl.busi.schema.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.schema.dto.SchemaModelCmd;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.vo.SchemaModelInformationVo;
import com.zb.kl.busi.schema.service.ISchemaModelInformationService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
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
 * 自定义模型列表控制器-数据模型（孪生体属性）
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:22:05
 */
@Slf4j
@Tag(name = "[SCHEMA] 模型",description = "[SCHEMA] 模型")
@RestController
@RequestMapping("/schemaModelInformation")
public class SchemaModelInformationController {

    @Resource
    private ISchemaModelInformationService schemaModelInformationService;

    @Operation(summary = "列表（分页）",description = "数据模型（DataSchema）列表的分页查询")
    @GetMapping(value = "/getSchemaModelInformationPageList")
    public APIResponse<PageInfo<SchemaModelInformation>> getSchemaModelInformationPageList(SchemaModelInformationVo schemaModelInformation){
        log.info("SchemaModelInformationController.getSchemaModelInformationPageList:数据模型（DataSchema）列表的分页查询请求参数为:{}", JSONObject.toJSONString(schemaModelInformation));
        APIResponse<PageInfo<SchemaModelInformation>> response=new APIResponse<>();
        schemaModelInformation.setModelType(ModelType.AspectModel);
        response=schemaModelInformationService.getSchemaModelInformationPageList(schemaModelInformation);
        log.info("SchemaModelInformationController.getSchemaModelInformationPageList:数据模型（DataSchema）列表的分页查询响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表",description = "数据模型（DataSchema）列表")
    @GetMapping(value = "/getSchemaModelInformationList")
    public APIResponse<List<SchemaModelInformation>> getSchemaModelInformationList(SchemaModelInformation schemaModelInformation){
        log.info("SchemaModelInformationController.getSchemaModelInformationList:数据模型（DataSchema）列表请求参数为:{}", JSONObject.toJSONString(schemaModelInformation));
        APIResponse<List<SchemaModelInformation>> response=new APIResponse<>();
        response=schemaModelInformationService.getSchemaModelInformationList(schemaModelInformation);
        log.info("SchemaModelInformationController.getSchemaModelInformationList:数据模型（DataSchema）列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "详情（id）",
            description = "数据模型（DataSchema）详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailById")
    public APIResponse<SchemaModelCmd> detailById(String id){
        log.info("SchemaModelInformationController.detailById:数据模型（DataSchema）详情的请求参数id为:{}", id);
        APIResponse<SchemaModelCmd> response = new APIResponse<>();
        response = schemaModelInformationService.getSchemaModelInformationDetailById(id);
        log.info("SchemaModelInformationController.detailById:数据模型（DataSchema）详情的响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "定义详情（id）",
            description = "数据模型（DataSchema）模型定义详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/definitionDetailById")
    public APIResponse<AspectDefinition> definitionDetailById(String id){
        log.info("SchemaModelInformationController.definitionDetailById:数据模型（DataSchema）定义详情的请求参数id为:{}", id);
        APIResponse<AspectDefinition> response = new APIResponse<>();
        response = schemaModelInformationService.definitionDetailById(id);
        log.info("SchemaModelInformationController.definitionDetailById:数据模型（DataSchema）定义详情的响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "保存或更新",description = "数据模型（DataSchema）保存或更新接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody SchemaModelCmd cmd){
        log.info("SchemaModelInformationController.saveOrUpdate:数据模型（DataSchema）保存或更新接口请求参数为:{}", JSONObject.toJSONString(cmd));
        APIResponse<Object> response = new APIResponse<>();
        response = schemaModelInformationService.saveOrUpdateSchemaModelInformation(cmd);
        log.info("SchemaModelInformationController.saveOrUpdate:数据模型（DataSchema）保存或更新接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "删除（单个、批量）",
            description = "数据模型（DataSchema）删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("SchemaModelInformationController.delete:数据模型（DataSchema）删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = schemaModelInformationService.deleteSchemaModelInformation(ids);
        log.info("SchemaModelInformationController.delete:数据模型（DataSchema）删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "发布",
            description = "模型（数据模型）的发布接口",
            parameters = {
                    @Parameter(name = "id", description = "模型id", required = true, example = "0f70ee0b1eb049b7993f4f54bf637eed", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/release")
    public APIResponse<Object> release(String id){
        log.info("SchemaModelInformationController.release:模型（数据模型）的发布接口请求参数为:{}", id);
        APIResponse<Object> response = schemaModelInformationService.release(id);
        log.info("SchemaModelInformationController.release:模型（数据模型）的发布接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

}
