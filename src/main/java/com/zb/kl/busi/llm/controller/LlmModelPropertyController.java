package com.zb.kl.busi.llm.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.llm.entity.LlmModelProperty;
import com.zb.kl.busi.llm.vo.LlmModelPropertyVo;
import com.zb.kl.busi.llm.service.ILlmModelPropertyService;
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
 * LLM数字模型属性控制器
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:53:36
 */
@Slf4j
@Tag(name = "[LLM] 模型属性",description = "[LLM] 模型属性")
@RestController
@RequestMapping("/llmModelProperty")
public class LlmModelPropertyController {

    @Resource
    private ILlmModelPropertyService propertyService;

    @Operation(summary = "列表（分页）",description = "列表（分页）接口")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<LlmModelProperty>> page(LlmModelPropertyVo llmModelProperty){
        log.info("LlmModelPropertyController.page:列表（分页）接口请求参数为:{}", JSONObject.toJSONString(llmModelProperty));
        APIResponse<PageInfo<LlmModelProperty>> response=new APIResponse<>();
        response= propertyService.getPage(llmModelProperty);
        log.info("LlmModelPropertyController.page:列表（分页）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表",description = "列表接口")
    @GetMapping(value = "/list")
    public APIResponse<List<LlmModelProperty>> list(LlmModelProperty llmModelProperty){
        log.info("LlmModelPropertyController.list:列表接口请求参数为:{}", JSONObject.toJSONString(llmModelProperty));
        APIResponse<List<LlmModelProperty>> response=new APIResponse<>();
        response= propertyService.getList(llmModelProperty);
        log.info("LlmModelPropertyController.list:列表接口响应结果为:{}", JSONObject.toJSONString(response));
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
    public APIResponse<List<LlmModelPropertyVo>> fullList(String modelId, String search){
        log.info("LlmModelPropertyController.fullList:模型属性（LLM）的查询构建后的完整列表请求参数为: modelId:{}，search:{}", modelId, search);
        APIResponse<List<LlmModelPropertyVo>> response = new APIResponse<>();
        response = propertyService.fullList(modelId, search);
        log.info("LlmModelPropertyController.fullList:模型属性（LLM）的查询构建后的完整列表响应结果为:{}", JSONObject.toJSONString(response));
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
    public APIResponse<IPage<LlmModelPropertyVo>> fullPage(String modelId,
                                                             String search,
                                                             @RequestParam(value = "current", defaultValue = "1") long current,
                                                             @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("LlmModelPropertyController.fullPage:模型属性（数据表）的查询构建后的完整列表（分页）请求参数为: modelId:{}，search:{}", modelId, search);
        APIResponse<IPage<LlmModelPropertyVo>> response = new APIResponse<>();
        response = propertyService.fullPage(modelId, search, current, size);
        log.info("LlmModelPropertyController.fullPage:模型属性（数据表）的查询构建后的完整列表（分页）响应结果为:{}", JSONObject.toJSONString(response));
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
    public APIResponse<LlmModelProperty> detailById(String id){
        log.info("LlmModelPropertyController.detailById:详情（id）接口请求参数id为:{}", id);
        APIResponse<LlmModelProperty> response = new APIResponse<>();
        response = propertyService.getDetailById(id);
        log.info("LlmModelPropertyController.detailById:详情（id）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "保存或更新",description = "保存或更新接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody LlmModelPropertyVo propertyVo){
        log.info("LlmModelPropertyController.saveOrUpdate:保存或更新接口请求参数为:{}", JSONObject.toJSONString(propertyVo));
        APIResponse<Object> response = new APIResponse<>();
        response = propertyService.saveOrUpdate2(propertyVo);
        log.info("LlmModelPropertyController.saveOrUpdate:保存或更新接口响应结果为:{}", JSONObject.toJSONString(response));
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
        log.info("LlmModelPropertyController.delete:删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = propertyService.deleteByIds(ids);
        log.info("LlmModelPropertyController.delete:删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
