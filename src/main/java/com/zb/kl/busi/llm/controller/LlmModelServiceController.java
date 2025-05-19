package com.zb.kl.busi.llm.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.llm.entity.LlmModelService;
import com.zb.kl.busi.llm.vo.LlmModelServiceVo;
import com.zb.kl.busi.llm.service.ILlmModelServiceService;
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
 * LLM数字模型服务控制器
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:59:05
 */
@Slf4j
@Tag(name = "[LLM] 模型服务",description = "[LLM] 模型服务")
@RestController
@RequestMapping("/llmModelService")
public class LlmModelServiceController {

    @Resource
    private ILlmModelServiceService llmModelServiceService;

    @Operation(summary = "列表（分页）",description = "列表（分页）接口")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<LlmModelService>> page(LlmModelServiceVo llmModelService){
        log.info("LlmModelServiceController.page:列表（分页）接口请求参数为:{}", JSONObject.toJSONString(llmModelService));
        APIResponse<PageInfo<LlmModelService>> response = new APIResponse<>();
        response = llmModelServiceService.getPage(llmModelService);
        log.info("LlmModelServiceController.page:列表（分页）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表",description = "列表接口")
    @GetMapping(value = "/list")
    public APIResponse<List<LlmModelService>> list(LlmModelService llmModelService){
        log.info("LlmModelServiceController.list:LLM数字模型服务的查询列表请求参数为:{}", JSONObject.toJSONString(llmModelService));
        APIResponse<List<LlmModelService>> response = new APIResponse<>();
        response = llmModelServiceService.getList(llmModelService);
        log.info("LlmModelServiceController.list:LLM数字模型服务的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "完整列表（分页、搜索）",
            description = "服务（孪生体、数字模型等）的完整分页查询列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = true, example = "28378584ec6840bfae2cd470d339c5cb"),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "测试"),
                    @Parameter(name = "sourceType", description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）", required = false, example = "UserDef"),
                    @Parameter(name = "processType", description = "辅助代码类型（js、drools）", required = false, example = "js"),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1"),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20")
            }
    )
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

    @Operation(
            summary = "详情（id）",
            description = "详情（id）接口",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailById")
    public APIResponse<LlmModelService> detailById(String id){
        log.info("LlmModelServiceController.detailById:详情（id）接口请求参数id为:{}", id);
        APIResponse<LlmModelService> response=new APIResponse<>();
        response=llmModelServiceService.getDetailById(id);
        log.info("LlmModelServiceController.detailById:详情（id）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "保存或更新",description = "保存或更新接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody LlmModelServiceVo modelServiceVo){
        log.info("LlmModelServiceController.saveOrUpdate:保存或更新请求参数为:{}", JSONObject.toJSONString(modelServiceVo));
        APIResponse<Object> response = new APIResponse<>();
        response = llmModelServiceService.saveOrUpdate2(modelServiceVo);
        log.info("LlmModelServiceController.saveOrUpdate:保存或更新响应结果为:{}", JSONObject.toJSONString(response));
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
        log.info("LlmModelServiceController.delete:删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = llmModelServiceService.deleteByIds(ids);
        log.info("LlmModelServiceController.delete:删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
