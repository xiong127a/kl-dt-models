package com.zb.kl.busi.table.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.model.vo.ModelPropertyVo;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.table.entity.TableModelProperty;
import com.zb.kl.busi.table.vo.TableModelPropertyVo;
import com.zb.kl.busi.table.service.ITableModelPropertyService;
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
 * 数据表模型属性控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:08:58
 */
@Slf4j
@Api(value = "[TABLE] 属性",tags = "[TABLE] 属性")
@RestController
@RequestMapping("/tableModelProperty")
public class TableModelPropertyController {

    @Resource
    private ITableModelPropertyService tableModelPropertyService;

    @ApiOperation(value = "列表（分页）",notes = "列表（分页）接口")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<TableModelProperty>> page(TableModelPropertyVo tableModelProperty){
        log.info("TableModelPropertyController.page:列表（分页）接口请求参数为:{}", JSONObject.toJSONString(tableModelProperty));
        APIResponse<PageInfo<TableModelProperty>> response = new APIResponse<>();
        response = tableModelPropertyService.getTableModelPropertyPageList(tableModelProperty);
        log.info("TableModelPropertyController.page:列表（分页）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "列表",notes = "列表接口")
    @GetMapping(value = "/list")
    public APIResponse<List<TableModelProperty>> list(TableModelProperty tableModelProperty){
        log.info("TableModelPropertyController.list:列表接口请求参数为:{}", JSONObject.toJSONString(tableModelProperty));
        APIResponse<List<TableModelProperty>> response = new APIResponse<>();
        response = tableModelPropertyService.getTableModelPropertyList(tableModelProperty);
        log.info("TableModelPropertyController.list:列表接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（搜索）",notes = "模型属性（数据表）的查询构建后的完整列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String",required = true,example = "28378584ec6840bfae2cd470d339c5cb"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "测试")
    })
    @GetMapping(value = "/fullList")
    public APIResponse<List<TableModelPropertyVo>> fullList(String modelId, String search){
        log.info("TableModelPropertyController.fullList:模型属性（数据表）的查询构建后的完整列表请求参数为: modelId:{}，search:{}", modelId, search);
        APIResponse<List<TableModelPropertyVo>> response = new APIResponse<>();
        response = tableModelPropertyService.getModelPropertyFullList(modelId, search);
        log.info("TableModelPropertyController.fullList:模型属性（数据表）的查询构建后的完整列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（分页、搜索）",notes = "模型属性（数据表）的查询构建后的完整分页列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String",required = true,example = "28378584ec6840bfae2cd470d339c5cb"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "测试"),
            @ApiImplicitParam(paramType = "query",name = "current",value = "当前页",dataType = "Long",required = true,example = "1"),
            @ApiImplicitParam(paramType = "query",name = "size",value = "页大小",dataType = "Long",required = true,example = "20")
    })
    @GetMapping(value = "/fullPage")
    public APIResponse<IPage<TableModelPropertyVo>> fullPage(String modelId,
                                                             String search,
                                                             @RequestParam(value = "current", defaultValue = "1") long current,
                                                             @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("TableModelPropertyController.fullPage:模型属性（数据表）的查询构建后的完整列表（分页）请求参数为: modelId:{}，search:{}", modelId, search);
        APIResponse<IPage<TableModelPropertyVo>> response = new APIResponse<>();
        response = tableModelPropertyService.getModelPropertyFullPageList(modelId, search, current, size);
        log.info("TableModelPropertyController.fullPage:模型属性（数据表）的查询构建后的完整列表（分页）响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "详情（id）",notes = "详情（id）接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/detailById")
    public APIResponse<TableModelProperty> detailById(String id){
        log.info("TableModelPropertyController.detailById::详情（id）接口请求参数id为::{}", id);
        APIResponse<TableModelProperty> response = new APIResponse<>();
        response = tableModelPropertyService.getTableModelPropertyDetailById(id);
        log.info("TableModelPropertyController.detailById::详情（id）接口响应结果为::{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "新增或编辑",notes = "新增或编辑接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody TableModelPropertyVo tableModelProperty){
        log.info("TableModelPropertyController.saveOrUpdate:新增或编辑接口请求参数为:{}", JSONObject.toJSONString(tableModelProperty));
        APIResponse<Object> response = new APIResponse<>();
        response = tableModelPropertyService.saveOrUpdateTableModelProperty(tableModelProperty);
        log.info("TableModelPropertyController.saveOrUpdate:新增或编辑接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除",notes = "删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("TableModelPropertyController.delete:删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = tableModelPropertyService.deleteTableModelProperty(ids);
        log.info("TableModelPropertyController.delete:删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
