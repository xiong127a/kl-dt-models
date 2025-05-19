package com.zb.kl.busi.llm.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.llm.entity.LlmModelServiceParam;
import com.zb.kl.busi.llm.vo.LlmModelServiceParamVo;
import com.zb.kl.busi.llm.service.ILlmModelServiceParamService;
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
 * LLM数字模型服务参数控制器
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:59:33
 */
@Slf4j
@Tag(name = "[LLM] 模型服务参数",description = "[LLM] 模型服务参数")
@RestController
@RequestMapping("/llmModelServiceParam")
public class LlmModelServiceParamController {

    @Resource
    private ILlmModelServiceParamService llmModelServiceParamService;

    @Operation(summary = "列表（分页）",description = "列表（分页）接口")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<LlmModelServiceParam>> page(LlmModelServiceParamVo llmModelServiceParam){
        log.info("LlmModelServiceParamController.page:列表（分页）接口请求参数为:{}", JSONObject.toJSONString(llmModelServiceParam));
        APIResponse<PageInfo<LlmModelServiceParam>> response = new APIResponse<>();
        response = llmModelServiceParamService.getPage(llmModelServiceParam);
        log.info("LlmModelServiceParamController.page:列表（分页）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表",description = "列表接口")
    @GetMapping(value = "/list")
    public APIResponse<List<LlmModelServiceParam>> list(LlmModelServiceParam llmModelServiceParam){
        log.info("LlmModelServiceParamController.list:列表接口请求参数为:{}", JSONObject.toJSONString(llmModelServiceParam));
        APIResponse<List<LlmModelServiceParam>> response = new APIResponse<>();
        response = llmModelServiceParamService.getList(llmModelServiceParam);
        log.info("LlmModelServiceParamController.list:列表接口响应结果为:{}", JSONObject.toJSONString(response));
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
    public APIResponse<LlmModelServiceParam> detailById(String id){
        log.info("LlmModelServiceParamController.detailById:详情（id）接口请求参数id为:{}", id);
        APIResponse<LlmModelServiceParam> response = new APIResponse<>();
        response = llmModelServiceParamService.getDetailById(id);
        log.info("LlmModelServiceParamController.detailById:详情（id）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "保存或更新",description = "保存或更新接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody LlmModelServiceParam llmModelServiceParam){
        log.info("LlmModelServiceParamController.saveOrUpdate:保存或更新接口请求参数为:{}", JSONObject.toJSONString(llmModelServiceParam));
        APIResponse<Object> response = new APIResponse<>();
        response = llmModelServiceParamService.saveOrUpdate2(llmModelServiceParam);
        log.info("LlmModelServiceParamController.saveOrUpdate:保存或更新接口响应结果为:{}", JSONObject.toJSONString(response));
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
        log.info("LlmModelServiceParamController.delete:删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = llmModelServiceParamService.deleteByIds(ids);
        log.info("LlmModelServiceParamController.delete:删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
