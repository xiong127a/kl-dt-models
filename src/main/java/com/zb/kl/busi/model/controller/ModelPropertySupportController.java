package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelPropertySupport;
import com.zb.kl.busi.model.vo.ModelPropertySupportVo;
import com.zb.kl.busi.model.service.IModelPropertySupportService;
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
 * 模型（孪生体、数字模型等）属性支撑表控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-09-20 15:44:16
 */
@Slf4j
@Tag(name = "模型（孪生体、数字模型等）属性支撑表控制器",description = "模型（孪生体、数字模型等）属性支撑表控制器")
@RestController
@RequestMapping("/modelPropertySupport")
public class ModelPropertySupportController {

    @Resource
    private IModelPropertySupportService modelPropertySupportService;

    @Operation(summary = "模型（孪生体、数字模型等）属性支撑表的分页查询列表",description = "模型（孪生体、数字模型等）属性支撑表的分页查询列表")
    @GetMapping(value = "/getModelPropertySupportPageList")
    public APIResponse<PageInfo<ModelPropertySupport>> getModelPropertySupportPageList(ModelPropertySupportVo modelPropertySupport){
        log.info("ModelPropertySupportController.getModelPropertySupportPageList:模型（孪生体、数字模型等）属性支撑表的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelPropertySupport));
        APIResponse<PageInfo<ModelPropertySupport>> response=new APIResponse<>();
        response=modelPropertySupportService.getModelPropertySupportPageList(modelPropertySupport);
        log.info("ModelPropertySupportController.getModelPropertySupportPageList:模型（孪生体、数字模型等）属性支撑表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "模型（孪生体、数字模型等）属性支撑表的查询列表",description = "模型（孪生体、数字模型等）属性支撑表的查询列表")
    @GetMapping(value = "/getModelPropertySupportList")
    public APIResponse<List<ModelPropertySupport>> getModelPropertySupportList(ModelPropertySupport modelPropertySupport){
        log.info("ModelPropertySupportController.getModelPropertySupportList:模型（孪生体、数字模型等）属性支撑表的查询列表请求参数为:{}", JSONObject.toJSONString(modelPropertySupport));
        APIResponse<List<ModelPropertySupport>> response=new APIResponse<>();
        response=modelPropertySupportService.getModelPropertySupportList(modelPropertySupport);
        log.info("ModelPropertySupportController.getModelPropertySupportList:模型（孪生体、数字模型等）属性支撑表的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "根据id查询模型（孪生体、数字模型等）属性支撑表的详情",
            description = "根据id查询模型（孪生体、数字模型等）属性支撑表的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelPropertySupportDetailById")
    public APIResponse<ModelPropertySupport> getModelPropertySupportDetailById(String id){
        log.info("ModelPropertySupportController.getModelPropertySupportDetailById:根据id查询模型（孪生体、数字模型等）属性支撑表的详情的请求参数id为:{}", id);
        APIResponse<ModelPropertySupport> response=new APIResponse<>();
        response=modelPropertySupportService.getModelPropertySupportDetailById(id);
        log.info("ModelPropertySupportController.getModelPropertySupportDetailById:根据id查询模型（孪生体、数字模型等）属性支撑表的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "模型（孪生体、数字模型等）属性支撑表的新增或者保存接口",description = "模型（孪生体、数字模型等）属性支撑表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelPropertySupport")
    public APIResponse saveOrUpdateModelPropertySupport(@RequestBody ModelPropertySupport modelPropertySupport){
        log.info("ModelPropertySupportController.saveOrUpdateModelPropertySupport:模型（孪生体、数字模型等）属性支撑表的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelPropertySupport));
        APIResponse<List<ModelPropertySupport>> response=new APIResponse<>();
        response=modelPropertySupportService.saveOrUpdateModelPropertySupport(modelPropertySupport);
        log.info("ModelPropertySupportController.saveOrUpdateModelPropertySupport:模型（孪生体、数字模型等）属性支撑表的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "模型（孪生体、数字模型等）属性支撑表的删除接口",
            description = "模型（孪生体、数字模型等）属性支撑表的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/deleteModelPropertySupport")
    public APIResponse deleteModelPropertySupport(String ids){
        log.info("ModelPropertySupportController.deleteModelPropertySupport:模型（孪生体、数字模型等）属性支撑表的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelPropertySupport>> response=new APIResponse<>();
        response=modelPropertySupportService.deleteModelPropertySupport(ids);
        log.info("ModelPropertySupportController.deleteModelPropertySupport:模型（孪生体、数字模型等）属性支撑表的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
