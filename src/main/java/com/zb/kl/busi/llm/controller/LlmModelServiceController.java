package com.zb.kl.busi.llm.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.table.vo.TableModelServiceVo;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.llm.entity.LlmModelService;
import com.zb.kl.busi.llm.vo.LlmModelServiceVo;
import com.zb.kl.busi.llm.service.ILlmModelServiceService;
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
 * LLM数字模型服务控制器
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:59:05
 */
@Slf4j
@Api(value = "[LLM] 模型服务",tags = "[LLM] 模型服务")
@RestController
@RequestMapping("/llmModelService")
public class LlmModelServiceController {

    @Resource
    private ILlmModelServiceService llmModelServiceService;

    @ApiOperation(value = "列表（分页）",notes = "列表（分页）接口")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<LlmModelService>> page(LlmModelServiceVo llmModelService){
        log.info("LlmModelServiceController.page:列表（分页）接口请求参数为:{}", JSONObject.toJSONString(llmModelService));
        APIResponse<PageInfo<LlmModelService>> response = new APIResponse<>();
        response = llmModelServiceService.getPage(llmModelService);
        log.info("LlmModelServiceController.page:列表（分页）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "列表",notes = "列表接口")
    @GetMapping(value = "/list")
    public APIResponse<List<LlmModelService>> list(LlmModelService llmModelService){
        log.info("LlmModelServiceController.list:LLM数字模型服务的查询列表请求参数为:{}", JSONObject.toJSONString(llmModelService));
        APIResponse<List<LlmModelService>> response = new APIResponse<>();
        response = llmModelServiceService.getList(llmModelService);
        log.info("LlmModelServiceController.list:LLM数字模型服务的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "完整列表（搜索）",notes = "服务（数据表）的构建后的完整服务查询列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "modelId",value = "模型id",dataType = "String", required = true, example = "28378584ec6840bfae2cd470d339c5cb"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "测试"),
            @ApiImplicitParam(paramType = "query",name = "sourceType",value = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）",dataType = "String",required = false,example = "UserDef"),
            @ApiImplicitParam(paramType = "query",name = "processType",value = "辅助代码类型（js、drools）",dataType = "String",required = false,example = "js")
    })
    @GetMapping(value = "/fullList")
    public APIResponse<List<LlmModelServiceVo>> fullList(String modelId,
                                                          String search,
                                                          String sourceType,
                                                          String processType){
        log.info("LlmModelServiceController.fullList:服务（LLM）的查询构建后的完整服务列表请求参数为: modelId:{}，search:{}，sourceType:{}，processType:{}", modelId, search, sourceType, processType);
        APIResponse<List<LlmModelServiceVo>> response = new APIResponse<>();
        response = llmModelServiceService.fullList(modelId, search, sourceType, processType);
        log.info("LlmModelServiceController.fullList:服务（LLM）的查询构建后的完整服务列表响应结果为:{}", JSONObject.toJSONString(response));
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
    @GetMapping(value = "/fullPage")
    public APIResponse<IPage<LlmModelServiceVo>> fullPage(String modelId,
                                                           String search,
                                                           String sourceType,
                                                           String processType,
                                                           @RequestParam(value = "current", defaultValue = "0") long current,
                                                           @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("LlmModelServiceController.fullPage:服务（LLM）的分页查询列表请求参数为: modelId:{}，search:{}，sourceType:{}，processType:{}，current:{}，size:{}", modelId, search, sourceType, processType, current, size);
        APIResponse<IPage<LlmModelServiceVo>> response = new APIResponse<>();
        response = llmModelServiceService.fullPage(modelId, search, sourceType, processType, current, size);
        log.info("LlmModelServiceController.fullPage:服务（LLM）的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "详情（id）",notes = "详情（id）接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/detailById")
    public APIResponse<LlmModelService> detailById(String id){
        log.info("LlmModelServiceController.detailById:详情（id）接口请求参数id为:{}", id);
        APIResponse<LlmModelService> response=new APIResponse<>();
        response=llmModelServiceService.getDetailById(id);
        log.info("LlmModelServiceController.detailById:详情（id）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "保存或更新",notes = "保存或更新接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody LlmModelServiceVo modelServiceVo){
        log.info("LlmModelServiceController.saveOrUpdate:保存或更新请求参数为:{}", JSONObject.toJSONString(modelServiceVo));
        APIResponse<Object> response = new APIResponse<>();
        response = llmModelServiceService.saveOrUpdate2(modelServiceVo);
        log.info("LlmModelServiceController.saveOrUpdate:保存或更新响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除",notes = "删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("LlmModelServiceController.delete:删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = llmModelServiceService.deleteByIds(ids);
        log.info("LlmModelServiceController.delete:删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
