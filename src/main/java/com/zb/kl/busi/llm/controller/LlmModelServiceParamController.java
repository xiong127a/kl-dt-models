package com.zb.kl.busi.llm.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.llm.entity.LlmModelServiceParam;
import com.zb.kl.busi.llm.vo.LlmModelServiceParamVo;
import com.zb.kl.busi.llm.service.ILlmModelServiceParamService;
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
 * LLM数字模型服务参数控制器
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:59:33
 */
@Slf4j
@Api(value = "[LLM] 模型服务参数",tags = "[LLM] 模型服务参数")
@RestController
@RequestMapping("/llmModelServiceParam")
public class LlmModelServiceParamController {

    @Resource
    private ILlmModelServiceParamService llmModelServiceParamService;

    @ApiOperation(value = "列表（分页）",notes = "列表（分页）接口")
    @GetMapping(value = "/page")
    public APIResponse<PageInfo<LlmModelServiceParam>> page(LlmModelServiceParamVo llmModelServiceParam){
        log.info("LlmModelServiceParamController.page:列表（分页）接口请求参数为:{}", JSONObject.toJSONString(llmModelServiceParam));
        APIResponse<PageInfo<LlmModelServiceParam>> response = new APIResponse<>();
        response = llmModelServiceParamService.getPage(llmModelServiceParam);
        log.info("LlmModelServiceParamController.page:列表（分页）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "列表",notes = "列表接口")
    @GetMapping(value = "/list")
    public APIResponse<List<LlmModelServiceParam>> list(LlmModelServiceParam llmModelServiceParam){
        log.info("LlmModelServiceParamController.list:列表接口请求参数为:{}", JSONObject.toJSONString(llmModelServiceParam));
        APIResponse<List<LlmModelServiceParam>> response = new APIResponse<>();
        response = llmModelServiceParamService.getList(llmModelServiceParam);
        log.info("LlmModelServiceParamController.list:列表接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "详情（id）",notes = "详情（id）接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/detailById")
    public APIResponse<LlmModelServiceParam> detailById(String id){
        log.info("LlmModelServiceParamController.detailById:详情（id）接口请求参数id为:{}", id);
        APIResponse<LlmModelServiceParam> response = new APIResponse<>();
        response = llmModelServiceParamService.getDetailById(id);
        log.info("LlmModelServiceParamController.detailById:详情（id）接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "保存或更新",notes = "保存或更新接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody LlmModelServiceParam llmModelServiceParam){
        log.info("LlmModelServiceParamController.saveOrUpdate:保存或更新接口请求参数为:{}", JSONObject.toJSONString(llmModelServiceParam));
        APIResponse<Object> response = new APIResponse<>();
        response = llmModelServiceParamService.saveOrUpdate2(llmModelServiceParam);
        log.info("LlmModelServiceParamController.saveOrUpdate:保存或更新接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除",notes = "删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("LlmModelServiceParamController.delete:删除接口请求参数为:{}", ids);
        APIResponse<Object> response = new APIResponse<>();
        response = llmModelServiceParamService.deleteByIds(ids);
        log.info("LlmModelServiceParamController.delete:删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
