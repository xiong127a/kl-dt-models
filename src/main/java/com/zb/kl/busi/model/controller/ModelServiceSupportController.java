package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelServiceSupport;
import com.zb.kl.busi.model.vo.ModelServiceSupportVo;
import com.zb.kl.busi.model.service.IModelServiceSupportService;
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
 * 模型（孪生体、数字模型等）服务支撑表控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-09-20 16:11:28
 */
@Slf4j
@Tag(name = "模型（孪生体、数字模型等）服务支撑表控制器",description = "模型（孪生体、数字模型等）服务支撑表控制器")
@RestController
@RequestMapping("/modelServiceSupport")
public class ModelServiceSupportController {

    @Resource
    private IModelServiceSupportService modelServiceSupportService;

    @Operation(summary = "模型（孪生体、数字模型等）服务支撑表的分页查询列表",description = "模型（孪生体、数字模型等）服务支撑表的分页查询列表")
    @GetMapping(value = "/getModelServiceSupportPageList")
    public APIResponse<PageInfo<ModelServiceSupport>> getModelServiceSupportPageList(ModelServiceSupportVo modelServiceSupport){
        log.info("ModelServiceSupportController.getModelServiceSupportPageList:模型（孪生体、数字模型等）服务支撑表的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelServiceSupport));
        APIResponse<PageInfo<ModelServiceSupport>> response=new APIResponse<>();
        response=modelServiceSupportService.getModelServiceSupportPageList(modelServiceSupport);
        log.info("ModelServiceSupportController.getModelServiceSupportPageList:模型（孪生体、数字模型等）服务支撑表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "模型（孪生体、数字模型等）服务支撑表的查询列表",description = "模型（孪生体、数字模型等）服务支撑表的查询列表")
    @GetMapping(value = "/getModelServiceSupportList")
    public APIResponse<List<ModelServiceSupport>> getModelServiceSupportList(ModelServiceSupport modelServiceSupport){
        log.info("ModelServiceSupportController.getModelServiceSupportList:模型（孪生体、数字模型等）服务支撑表的查询列表请求参数为:{}", JSONObject.toJSONString(modelServiceSupport));
        APIResponse<List<ModelServiceSupport>> response=new APIResponse<>();
        response=modelServiceSupportService.getModelServiceSupportList(modelServiceSupport);
        log.info("ModelServiceSupportController.getModelServiceSupportList:模型（孪生体、数字模型等）服务支撑表的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "根据id查询模型（孪生体、数字模型等）服务支撑表的详情",
            description = "根据id查询模型（孪生体、数字模型等）服务支撑表的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelServiceSupportDetailById")
    public APIResponse<ModelServiceSupport> getModelServiceSupportDetailById(String id){
        log.info("ModelServiceSupportController.getModelServiceSupportDetailById:根据id查询模型（孪生体、数字模型等）服务支撑表的详情的请求参数id为:{}", id);
        APIResponse<ModelServiceSupport> response=new APIResponse<>();
        response=modelServiceSupportService.getModelServiceSupportDetailById(id);
        log.info("ModelServiceSupportController.getModelServiceSupportDetailById:根据id查询模型（孪生体、数字模型等）服务支撑表的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "模型（孪生体、数字模型等）服务支撑表的新增或者保存接口",description = "模型（孪生体、数字模型等）服务支撑表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelServiceSupport")
    public APIResponse saveOrUpdateModelServiceSupport(@RequestBody ModelServiceSupport modelServiceSupport){
        log.info("ModelServiceSupportController.saveOrUpdateModelServiceSupport:模型（孪生体、数字模型等）服务支撑表的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelServiceSupport));
        APIResponse<List<ModelServiceSupport>> response=new APIResponse<>();
        response=modelServiceSupportService.saveOrUpdateModelServiceSupport(modelServiceSupport);
        log.info("ModelServiceSupportController.saveOrUpdateModelServiceSupport:模型（孪生体、数字模型等）服务支撑表的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "模型（孪生体、数字模型等）服务支撑表的删除接口",
            description = "模型（孪生体、数字模型等）服务支撑表的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/deleteModelServiceSupport")
    public APIResponse deleteModelServiceSupport(String ids){
        log.info("ModelServiceSupportController.deleteModelServiceSupport:模型（孪生体、数字模型等）服务支撑表的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelServiceSupport>> response=new APIResponse<>();
        response=modelServiceSupportService.deleteModelServiceSupport(ids);
        log.info("ModelServiceSupportController.deleteModelServiceSupport:模型（孪生体、数字模型等）服务支撑表的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
