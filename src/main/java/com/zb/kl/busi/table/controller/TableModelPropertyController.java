package com.zb.kl.busi.table.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.table.entity.TableModelProperty;
import com.zb.kl.busi.table.vo.TableModelPropertyVo;
import com.zb.kl.busi.table.service.ITableModelPropertyService;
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
 * 数据表模型属性控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:08:58
 */
@Slf4j
@Tag(name = "[TABLE] 属性",description = "[TABLE] 属性")
@RestController
@RequestMapping("/tableModelProperty")
public class TableModelPropertyController {

    @Resource
    private ITableModelPropertyService tableModelPropertyService;

    @Operation(summary = "列表（分页）",description = "列表（分页）接口")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<TableModelProperty>> page(TableModelPropertyVo tableModelProperty){
        log.info("TableModelPropertyController.page:列表（分页）接口请求参数为:{}", JSONObject.toJSONString(tableModelProperty));
        APIResponse<PageInfo<TableModelProperty>> response = new APIResponse<>();
        response = tableModelPropertyService.getTableModelPropertyPageList(tableModelProperty);
        log.info("TableModelPropertyController.page:列表（分页）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表",description = "列表接口")
    @GetMapping(value = "/list")
    public APIResponse<List<TableModelProperty>> list(TableModelProperty tableModelProperty){
        log.info("TableModelPropertyController.list:列表接口请求参数为:{}", JSONObject.toJSONString(tableModelProperty));
        APIResponse<List<TableModelProperty>> response = new APIResponse<>();
        response = tableModelPropertyService.getTableModelPropertyList(tableModelProperty);
        log.info("TableModelPropertyController.list:列表接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（搜索）",
            description = "模型属性（数据表）的查询构建后的完整列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "28378584ec6840bfae2cd470d339c5cb", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "测试", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/fullList")
    public APIResponse<List<TableModelPropertyVo>> fullList(String modelId, String search){
        log.info("TableModelPropertyController.fullList:模型属性（数据表）的查询构建后的完整列表请求参数为: modelId:{}，search:{}", modelId, search);
        APIResponse<List<TableModelPropertyVo>> response = new APIResponse<>();
        response = tableModelPropertyService.getModelPropertyFullList(modelId, search);
        log.info("TableModelPropertyController.fullList:模型属性（数据表）的查询构建后的完整列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（分页、搜索）",
            description = "模型属性（数据表）的查询构建后的完整分页列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "28378584ec6840bfae2cd470d339c5cb", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "测试", in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY)
            }
    )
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

    @Operation(
            summary = "详情（id）",
            description = "详情（id）接口",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailById")
    public APIResponse<TableModelProperty> detailById(String id){
        log.info("TableModelPropertyController.detailById::详情（id）接口请求参数id为::{}", id);
        APIResponse<TableModelProperty> response = new APIResponse<>();
        response = tableModelPropertyService.getTableModelPropertyDetailById(id);
        log.info("TableModelPropertyController.detailById::详情（id）接口响应结果为::{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "新增或编辑",description = "新增或编辑接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody TableModelPropertyVo tableModelProperty){
        log.info("TableModelPropertyController.saveOrUpdate:新增或编辑接口请求参数为:{}", JSONObject.toJSONString(tableModelProperty));
        APIResponse<Object> response = new APIResponse<>();
        response = tableModelPropertyService.saveOrUpdateTableModelProperty(tableModelProperty);
        log.info("TableModelPropertyController.saveOrUpdate:新增或编辑接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "删除",
            description = "删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("TableModelPropertyController.delete:删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = tableModelPropertyService.deleteTableModelProperty(ids);
        log.info("TableModelPropertyController.delete:删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
