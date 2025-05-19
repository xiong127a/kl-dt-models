package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelEventField;
import com.zb.kl.busi.model.vo.ModelEventFieldVo;
import com.zb.kl.busi.model.service.IModelEventFieldService;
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
 * 模型（孪生体模型）事件参数控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:07:33
 */
@Slf4j
@Tag(name = "[MODEL] 事件字段（孪生体模型）",description = "[MODEL] 事件字段（孪生体模型）")
@RestController
@RequestMapping("/modelEventField")
public class ModelEventFieldController {

    @Resource
    private IModelEventFieldService modelEventParamService;

    @Operation(summary = "模型（孪生体模型）事件参数的分页查询列表",description = "模型（孪生体模型）事件参数的分页查询列表")
    @GetMapping(value = "/getModelEventFieldPageList")
    public APIResponse<PageInfo<ModelEventField>> getModelEventFieldPageList(ModelEventFieldVo modelEventField){
        log.info("ModelEventParamController.getModelEventFieldPageList:模型（孪生体模型）事件参数的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelEventField));
        APIResponse<PageInfo<ModelEventField>> response=new APIResponse<>();
        response=modelEventParamService.getModelEventFieldPageList(modelEventField);
        log.info("ModelEventParamController.getModelEventFieldPageList:模型（孪生体模型）事件参数的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "模型（孪生体模型）事件参数的查询列表",description = "模型（孪生体模型）事件参数的查询列表")
    @GetMapping(value = "/getModelEventFieldList")
    public APIResponse<List<ModelEventField>> getModelEventFieldList(ModelEventField modelEventField){
        log.info("ModelEventParamController.getModelEventFieldList:模型（孪生体模型）事件参数的查询列表请求参数为:{}", JSONObject.toJSONString(modelEventField));
        APIResponse<List<ModelEventField>> response=new APIResponse<>();
        response=modelEventParamService.getModelEventFieldList(modelEventField);
        log.info("ModelEventParamController.getModelEventFieldList:模型（孪生体模型）事件参数的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "根据id查询模型（孪生体模型）事件字段的详情",
            description = "根据id查询模型（孪生体模型）事件字段的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelEventFieldDetailById")
    public APIResponse<ModelEventField> getModelEventFieldDetailById(String id){
        log.info("ModelEventParamController.getModelEventFieldDetailById:根据id查询模型（孪生体模型）事件字段的详情的请求参数id为:{}", id);
        APIResponse<ModelEventField> response=new APIResponse<>();
        response=modelEventParamService.getModelEventFieldDetailById(id);
        log.info("ModelEventParamController.getModelEventFieldDetailById:根据id查询模型（孪生体模型）事件字段的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "模型（孪生体模型）事件字段的新增或者保存接口",description = "模型（孪生体模型）事件字段的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelEventField")
    public APIResponse saveOrUpdateModelEventField(@RequestBody ModelEventField modelEventField){
        log.info("ModelEventParamController.saveOrUpdateModelEventField:模型（孪生体模型）事件字段的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelEventField));
        APIResponse<List<ModelEventField>> response=new APIResponse<>();
        response=modelEventParamService.saveOrUpdateModelEventField(modelEventField);
        log.info("ModelEventParamController.saveOrUpdateModelEventField:模型（孪生体模型）事件字段的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "模型（孪生体模型）事件字段的删除接口",
            description = "模型（孪生体模型）事件字段的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/deleteModelEventField")
    public APIResponse deleteModelEventField(String ids){
        log.info("ModelEventParamController.deleteModelEventField:模型（孪生体模型）事件字段的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelEventField>> response=new APIResponse<>();
        response=modelEventParamService.deleteModelEventField(ids);
        log.info("ModelEventParamController.deleteModelEventField:模型（孪生体模型）事件字段的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
