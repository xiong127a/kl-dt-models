package com.zb.kl.busi.table.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.model.vo.ModelServiceVo;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.table.entity.TableModelService;
import com.zb.kl.busi.table.vo.TableModelServiceVo;
import com.zb.kl.busi.table.service.ITableModelServiceService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.util.List;

/**
 * <p>
 * 数据表模型服务控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:09:25
 */
@Slf4j
@Api(value = "[TABLE] 服务",tags = "[TABLE] 服务")
@RestController
@RequestMapping("/tableModelService")
public class TableModelServiceController {

    @Resource
    private ITableModelServiceService tableModelServiceService;

    @ApiOperation(value = "列表（分页）",notes = "列表（分页）接口")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<TableModelService>> page(TableModelServiceVo tableModelService){
        log.info("TableModelServiceController.page:列表（分页）接口请求参数为:{}", JSONObject.toJSONString(tableModelService));
        APIResponse<PageInfo<TableModelService>> response = new APIResponse<>();
        response = tableModelServiceService.getTableModelServicePageList(tableModelService);
        log.info("TableModelServiceController.page:列表（分页）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "列表",notes = "列表接口")
    @GetMapping(value = "/list")
    public APIResponse<List<TableModelService>> list(TableModelService tableModelService){
        log.info("TableModelServiceController.list:列表接口请求参数为:{}", JSONObject.toJSONString(tableModelService));
        APIResponse<List<TableModelService>> response = new APIResponse<>();
        response = tableModelServiceService.getTableModelServiceList(tableModelService);
        log.info("TableModelServiceController.list:列表接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（搜索）",notes = "服务（数据表）的构建后的完整服务查询列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String", required = true, example = "28378584ec6840bfae2cd470d339c5cb"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "测试"),
            @ApiImplicitParam(paramType = "query",name = "sourceType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）",dataType = "String",required = false,example = "UserDef"),
            @ApiImplicitParam(paramType = "query",name = "processType",value = "辅助代码类型（js、drools）",dataType = "String",required = false,example = "js")
    })
    @GetMapping(value = "/getModelServiceFullList")
    public APIResponse<List<TableModelServiceVo>> getModelServiceFullList(String modelId,
                                                                     String search,
                                                                     String sourceType,
                                                                     String processType){
        log.info("TableModelServiceController.getModelServiceFullList:服务（数据表）的查询构建后的完整服务列表请求参数为: modelId:{}，search:{}，sourceType:{}，processType:{}", modelId, search, sourceType, processType);
        APIResponse<List<TableModelServiceVo>> response = new APIResponse<>();
        response = tableModelServiceService.getModelServiceFullList(modelId, search, sourceType, processType);
        log.info("TableModelServiceController.getModelServiceFullList:服务（数据表）的查询构建后的完整服务列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（分页、搜索）",notes = "服务（孪生体、数字模型等）的完整分页查询列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String",required = true,example = "28378584ec6840bfae2cd470d339c5cb"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "测试"),
            @ApiImplicitParam(paramType = "query",name = "sourceType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）",dataType = "OriginType",required = false,example = "UserDef"),
            @ApiImplicitParam(paramType = "query",name = "processType",value = "辅助代码类型（js、drools）",dataType = "String",required = false,example = "js"),
            @ApiImplicitParam(paramType = "query",name = "current",value = "当前页",dataType = "Long",required = true,example = "1"),
            @ApiImplicitParam(paramType = "query",name = "size",value = "页大小",dataType = "Long",required = true,example = "20")
    })
    @GetMapping(value = "/getModelServiceFullPageList")
    public APIResponse<IPage<TableModelServiceVo>> getModelServiceFullPageList(String modelId,
                                                                          String search,
                                                                          String sourceType,
                                                                          String processType,
                                                                          @RequestParam(value = "current", defaultValue = "0") long current,
                                                                          @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("TableModelServiceController.getModelServiceFullPageList:服务（数据表）的分页查询列表请求参数为: modelId:{}，search:{}，sourceType:{}，processType:{}，current:{}，size:{}", modelId, search, sourceType, processType, current, size);
        APIResponse<IPage<TableModelServiceVo>> response = new APIResponse<>();
        response = tableModelServiceService.getModelServiceFullPageList(modelId, search, sourceType, processType, current, size);
        log.info("TableModelServiceController.getModelServiceFullPageList:服务（数据表）的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "详情（id）",notes = "详情（id）接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/detailById")
    public APIResponse<TableModelService> detailById(String id){
        log.info("TableModelServiceController.detailById:详情（id）接口请求参数id为:{}", id);
        APIResponse<TableModelService> response = new APIResponse<>();
        response = tableModelServiceService.getTableModelServiceDetailById(id);
        log.info("TableModelServiceController.detailById:详情（id）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "新增或编辑",notes = "新增或编辑接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody TableModelServiceVo modelServiceVo){
        log.info("TableModelServiceController.saveOrUpdate:新增或编辑接口请求参数为:{}", JSONObject.toJSONString(modelServiceVo));
        APIResponse<Object> response = new APIResponse<>();
        response = tableModelServiceService.saveOrUpdateTableModelService(modelServiceVo);
        log.info("TableModelServiceController.saveOrUpdate:新增或编辑接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除",notes = "删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("TableModelServiceController.delete:删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = tableModelServiceService.deleteTableModelService(ids);
        log.info("TableModelServiceController.delete:删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }
}
