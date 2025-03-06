package com.zb.kl.busi.llm.controller;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.llm.entity.LlmModelInformation;
import com.zb.kl.busi.llm.vo.LlmModelInformationVo;
import com.zb.kl.busi.llm.service.ILlmModelInformationService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * LLM数字模型主体控制器
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:43:59
 */
@Slf4j
@Api(value = "[LLM] 模型",tags = "[LLM] 模型")
@RestController
@RequestMapping("/llmModelInformation")
public class LlmModelInformationController {

    @Resource
    private ILlmModelInformationService llmModelInformationService;

    @ApiOperation(value = "列表（分页）",notes = "列表（分页）接口")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<LlmModelInformation>> page(LlmModelInformationVo llmModelInformation){
        log.info("LlmModelInformationController.page:列表（分页）接口请求参数为:{}", JSONObject.toJSONString(llmModelInformation));
        APIResponse<PageInfo<LlmModelInformation>> response = new APIResponse<>();
        response = llmModelInformationService.getPage(llmModelInformation);
        log.info("LlmModelInformationController.page:列表（分页）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "列表",notes = "列表接口")
    @GetMapping(value = "/list")
    public APIResponse<List<LlmModelInformation>> list(LlmModelInformation llmModelInformation){
        log.info("LlmModelInformationController.list:列表接口请求参数为:{}", JSONObject.toJSONString(llmModelInformation));
        APIResponse<List<LlmModelInformation>> response = new APIResponse<>();
        response = llmModelInformationService.getList(llmModelInformation);
        log.info("LlmModelInformationController.list:列表接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "详情（id）",notes = "详情（id）接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/detailById")
    public APIResponse<LlmModelInformationVo> detailById(String id){
        log.info("LlmModelInformationController.detailById:详情（id）接口请求参数id为:{}", id);
        APIResponse<LlmModelInformationVo> response = new APIResponse<>();
        response = llmModelInformationService.getDetailById(id);
        log.info("LlmModelInformationController.detailById:详情（id）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "保存或更新",notes = "保存或更新接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody LlmModelInformationVo llmModelInformation){
        log.info("LlmModelInformationController.saveOrUpdate:保存或更新接口请求参数为:{}", JSONObject.toJSONString(llmModelInformation));
        APIResponse<Object> response = new APIResponse<>();
        response = llmModelInformationService.saveOrUpdate2(llmModelInformation);
        log.info("LlmModelInformationController.saveOrUpdate:保存或更新接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除",notes = "删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("LlmModelInformationController.delete:删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = llmModelInformationService.deleteByIds(ids);
        log.info("LlmModelInformationController.delete:删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "测试-模型原始定义生成",notes = "数据表模型的定义生成接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "模型id",dataType = "String",required = true,example = "44d41970353849fd816352badbfc1017")
    })
    @GetMapping(value = "/definitionGen")
    public APIResponse<BaseModelDefinition> definitionGen(String id){
        log.info("TableModelInformationController.definitionGen:模型（数据表模型）的定义接口请求参数为:{}", id);
        APIResponse<BaseModelDefinition> response = APIResponse.success(llmModelInformationService.definitionGen(id));
        log.info("TableModelInformationController.definitionGen:模型（数据表模型）的定义接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "发布",notes = "模型（数据表模型）的发布接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "模型id",dataType = "String",required = true,example = "0f70ee0b1eb049b7993f4f54bf637eed")
    })
    @GetMapping(value = "/release")
    public APIResponse<Object> release(String id){
        log.info("TableModelInformationController.release:模型（数据表模型）的发布接口请求参数为:{}", id);
        APIResponse<Object> response = llmModelInformationService.release(id);
        log.info("TableModelInformationController.release:模型（数据表模型）的发布接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }
   

}
