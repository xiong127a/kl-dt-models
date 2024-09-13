package com.zb.kl.busi.schema.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.vo.SchemaModelInformationVo;
import com.zb.kl.busi.schema.service.ISchemaModelInformationService;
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
 * 自定义模型列表控制器-数据模型（孪生体属性）
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:22:05
 */
@Slf4j
@Api(value = "自定义模型(数据模型)列表控制器",tags = "自定义模型(数据模型)列表控制器")
@RestController
@RequestMapping("/schemaModelInformation")
public class SchemaModelInformationController {

    @Resource
    private ISchemaModelInformationService schemaModelInformationService;

    @ApiOperation(value = "自定义模型列表的分页查询列表",notes = "自定义模型列表的分页查询列表")
    @GetMapping(value = "/getSchemaModelInformationPageList")
    public APIResponse<PageInfo<SchemaModelInformation>> getSchemaModelInformationPageList(SchemaModelInformationVo schemaModelInformation){
        log.info("SchemaModelInformationController.getSchemaModelInformationPageList:自定义模型列表的分页查询列表请求参数为:{}", JSONObject.toJSONString(schemaModelInformation));
        APIResponse<PageInfo<SchemaModelInformation>> response=new APIResponse<>();
        response=schemaModelInformationService.getSchemaModelInformationPageList(schemaModelInformation);
        log.info("SchemaModelInformationController.getSchemaModelInformationPageList:自定义模型列表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型列表的查询列表",notes = "自定义模型列表的查询列表")
    @GetMapping(value = "/getSchemaModelInformationList")
    public APIResponse<List<SchemaModelInformation>> getSchemaModelInformationList(SchemaModelInformation schemaModelInformation){
        log.info("SchemaModelInformationController.getSchemaModelInformationList:自定义模型列表的查询列表请求参数为:{}", JSONObject.toJSONString(schemaModelInformation));
        APIResponse<List<SchemaModelInformation>> response=new APIResponse<>();
        response=schemaModelInformationService.getSchemaModelInformationList(schemaModelInformation);
        log.info("SchemaModelInformationController.getSchemaModelInformationList:自定义模型列表的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据id查询自定义模型列表的详情",notes = "根据id查询自定义模型列表的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/getSchemaModelInformationDetailById")
    public APIResponse<SchemaModelInformation> getSchemaModelInformationDetailById(String id){
        log.info("SchemaModelInformationController.getSchemaModelInformationDetailById:根据id查询自定义模型列表的详情的请求参数id为:{}", id);
        APIResponse<SchemaModelInformation> response=new APIResponse<>();
        response=schemaModelInformationService.getSchemaModelInformationDetailById(id);
        log.info("SchemaModelInformationController.getSchemaModelInformationDetailById:根据id查询自定义模型列表的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型列表的新增或者保存接口",notes = "自定义模型列表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateSchemaModelInformation")
    public APIResponse saveOrUpdateSchemaModelInformation(@RequestBody SchemaModelInformation schemaModelInformation){
        log.info("SchemaModelInformationController.saveOrUpdateSchemaModelInformation:自定义模型列表的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(schemaModelInformation));
        APIResponse<List<SchemaModelInformation>> response=new APIResponse<>();
        response=schemaModelInformationService.saveOrUpdateSchemaModelInformation(schemaModelInformation);
        log.info("SchemaModelInformationController.saveOrUpdateSchemaModelInformation:自定义模型列表的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型列表的删除接口",notes = "自定义模型列表的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/deleteSchemaModelInformation")
    public APIResponse deleteSchemaModelInformation(String ids){
        log.info("SchemaModelInformationController.deleteSchemaModelInformation:自定义模型列表的删除接口请求参数为:{}", ids);
        APIResponse<List<SchemaModelInformation>> response=new APIResponse<>();
        response=schemaModelInformationService.deleteSchemaModelInformation(ids);
        log.info("SchemaModelInformationController.deleteSchemaModelInformation:自定义模型列表的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
