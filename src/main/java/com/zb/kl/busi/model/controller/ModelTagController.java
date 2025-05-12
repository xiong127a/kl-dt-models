package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelTag;
import com.zb.kl.busi.model.vo.ModelTagVo;
import com.zb.kl.busi.model.service.IModelTagService;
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
 * 模型标签（别名）控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-11-26 17:29:33
 */
@Slf4j
@Tag(name = "[MODEL] 标签（孪生体）",description = "[MODEL] 标签（孪生体）")
@RestController
@RequestMapping("/modelTag")
public class ModelTagController {

    @Resource
    private IModelTagService modelTagService;

    @Operation(summary = "模型标签（别名）的分页查询列表",description = "模型标签（别名）的分页查询列表")
    @GetMapping(value = "/getModelTagPageList")
    public APIResponse<PageInfo<ModelTag>> getModelTagPageList(ModelTagVo modelTag){
        log.info("ModelTagController.getModelTagPageList:模型标签（别名）的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelTag));
        APIResponse<PageInfo<ModelTag>> response=new APIResponse<>();
        response=modelTagService.getModelTagPageList(modelTag);
        log.info("ModelTagController.getModelTagPageList:模型标签（别名）的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "模型标签（别名）的查询列表",description = "模型标签（别名）的查询列表")
    @GetMapping(value = "/getModelTagList")
    public APIResponse<List<ModelTag>> getModelTagList(ModelTag modelTag){
        log.info("ModelTagController.getModelTagList:模型标签（别名）的查询列表请求参数为:{}", JSONObject.toJSONString(modelTag));
        APIResponse<List<ModelTag>> response=new APIResponse<>();
        response=modelTagService.getModelTagList(modelTag);
        log.info("ModelTagController.getModelTagList:模型标签（别名）的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "根据id查询模型标签（别名）的详情",
            description = "根据id查询模型标签（别名）的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelTagDetailById")
    public APIResponse<ModelTag> getModelTagDetailById(String id){
        log.info("ModelTagController.getModelTagDetailById:根据id查询模型标签（别名）的详情的请求参数id为:{}", id);
        APIResponse<ModelTag> response=new APIResponse<>();
        response=modelTagService.getModelTagDetailById(id);
        log.info("ModelTagController.getModelTagDetailById:根据id查询模型标签（别名）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "新增或编辑",description = "模型标签（别名）的新增或者编辑接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody ModelTag modelTag){
        log.info("ModelTagController.saveOrUpdate:模型标签（别名）的新增或者编辑接口请求参数为:{}", JSONObject.toJSONString(modelTag));
        APIResponse<Object> response = new APIResponse<>();
        response = modelTagService.saveOrUpdateModelTag(modelTag);
        log.info("ModelTagController.saveOrUpdate:模型标签（别名）的新增或者编辑接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "删除",
            description = "模型标签（别名）的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("ModelTagController.delete:模型标签（别名）的删除接口请求参数为:{}", ids);
        APIResponse<Object> response=new APIResponse<>();
        response = modelTagService.deleteModelTag(ids);
        log.info("ModelTagController.delete:模型标签（别名）的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
