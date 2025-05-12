package com.zb.kl.busi.table.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.table.entity.TableModelService;
import com.zb.kl.busi.table.vo.TableModelServiceVo;
import com.zb.kl.busi.table.service.ITableModelServiceService;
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
 * 数据表模型服务控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:09:25
 */
@Slf4j
@Tag(name = "[TABLE] 服务",description = "[TABLE] 服务")
@RestController
@RequestMapping("/tableModelService")
public class TableModelServiceController {

    @Resource
    private ITableModelServiceService tableModelServiceService;

    @Operation(summary = "列表（分页）",description = "列表（分页）接口")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<TableModelService>> page(TableModelServiceVo tableModelService){
        log.info("TableModelServiceController.page:列表（分页）接口请求参数为:{}", JSONObject.toJSONString(tableModelService));
        APIResponse<PageInfo<TableModelService>> response = new APIResponse<>();
        response = tableModelServiceService.getTableModelServicePageList(tableModelService);
        log.info("TableModelServiceController.page:列表（分页）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表",description = "列表接口")
    @GetMapping(value = "/list")
    public APIResponse<List<TableModelService>> list(TableModelService tableModelService){
        log.info("TableModelServiceController.list:列表接口请求参数为:{}", JSONObject.toJSONString(tableModelService));
        APIResponse<List<TableModelService>> response = new APIResponse<>();
        response = tableModelServiceService.getTableModelServiceList(tableModelService);
        log.info("TableModelServiceController.list:列表接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（搜索）",
            description = "服务（数据表）的构建后的完整服务查询列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "28378584ec6840bfae2cd470d339c5cb", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "测试", in = ParameterIn.QUERY),
                    @Parameter(name = "sourceType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）", required = false, example = "UserDef", in = ParameterIn.QUERY),
                    @Parameter(name = "processType", description = "辅助代码类型（js、drools）", required = false, example = "js", in = ParameterIn.QUERY)
            }
    )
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

    @Operation(
            summary = "完整列表（分页、搜索）",
            description = "服务（孪生体、数字模型等）的完整分页查询列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "28378584ec6840bfae2cd470d339c5cb", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "测试", in = ParameterIn.QUERY),
                    @Parameter(name = "sourceType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）", required = false, example = "UserDef", in = ParameterIn.QUERY),
                    @Parameter(name = "processType", description = "辅助代码类型（js、drools）", required = false, example = "js", in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY)
            }
    )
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

    @Operation(
            summary = "详情（id）",
            description = "详情（id）接口",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailById")
    public APIResponse<TableModelService> detailById(String id){
        log.info("TableModelServiceController.detailById:详情（id）接口请求参数id为:{}", id);
        APIResponse<TableModelService> response = new APIResponse<>();
        response = tableModelServiceService.getTableModelServiceDetailById(id);
        log.info("TableModelServiceController.detailById:详情（id）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "新增或编辑",description = "新增或编辑接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody TableModelServiceVo modelServiceVo){
        log.info("TableModelServiceController.saveOrUpdate:新增或编辑接口请求参数为:{}", JSONObject.toJSONString(modelServiceVo));
        APIResponse<Object> response = new APIResponse<>();
        response = tableModelServiceService.saveOrUpdateTableModelService(modelServiceVo);
        log.info("TableModelServiceController.saveOrUpdate:新增或编辑接口响应结果为:{}", JSONObject.toJSONString(response));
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
        log.info("TableModelServiceController.delete:删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = tableModelServiceService.deleteTableModelService(ids);
        log.info("TableModelServiceController.delete:删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }
}
