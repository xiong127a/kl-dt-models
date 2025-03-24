package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelTag;
import com.zb.kl.busi.model.vo.ModelTagVo;
import com.zb.kl.busi.model.service.IModelTagService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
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
@Api(value = "[MODEL] 标签（孪生体）",tags = "[MODEL] 标签（孪生体）")
@RestController
@RequestMapping("/modelTag")
public class ModelTagController {

    @Resource
    private IModelTagService modelTagService;

    @ApiOperation(value = "模型标签（别名）的分页查询列表",notes = "模型标签（别名）的分页查询列表")
    @GetMapping(value = "/getModelTagPageList")
    public APIResponse<PageInfo<ModelTag>> getModelTagPageList(ModelTagVo modelTag){
        log.info("ModelTagController.getModelTagPageList:模型标签（别名）的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelTag));
        APIResponse<PageInfo<ModelTag>> response=new APIResponse<>();
        response=modelTagService.getModelTagPageList(modelTag);
        log.info("ModelTagController.getModelTagPageList:模型标签（别名）的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型标签（别名）的查询列表",notes = "模型标签（别名）的查询列表")
    @GetMapping(value = "/getModelTagList")
    public APIResponse<List<ModelTag>> getModelTagList(ModelTag modelTag){
        log.info("ModelTagController.getModelTagList:模型标签（别名）的查询列表请求参数为:{}", JSONObject.toJSONString(modelTag));
        APIResponse<List<ModelTag>> response=new APIResponse<>();
        response=modelTagService.getModelTagList(modelTag);
        log.info("ModelTagController.getModelTagList:模型标签（别名）的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据id查询模型标签（别名）的详情",notes = "根据id查询模型标签（别名）的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/getModelTagDetailById")
    public APIResponse<ModelTag> getModelTagDetailById(String id){
        log.info("ModelTagController.getModelTagDetailById:根据id查询模型标签（别名）的详情的请求参数id为:{}", id);
        APIResponse<ModelTag> response=new APIResponse<>();
        response=modelTagService.getModelTagDetailById(id);
        log.info("ModelTagController.getModelTagDetailById:根据id查询模型标签（别名）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "新增或编辑",notes = "模型标签（别名）的新增或者编辑接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody ModelTag modelTag){
        log.info("ModelTagController.saveOrUpdate:模型标签（别名）的新增或者编辑接口请求参数为:{}", JSONObject.toJSONString(modelTag));
        APIResponse<Object> response = new APIResponse<>();
        response = modelTagService.saveOrUpdateModelTag(modelTag);
        log.info("ModelTagController.saveOrUpdate:模型标签（别名）的新增或者编辑接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除",notes = "模型标签（别名）的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("ModelTagController.delete:模型标签（别名）的删除接口请求参数为:{}", ids);
        APIResponse<Object> response=new APIResponse<>();
        response = modelTagService.deleteModelTag(ids);
        log.info("ModelTagController.delete:模型标签（别名）的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
