package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.model.entity.ModelServiceInfo;
import com.zb.kl.busi.model.vo.ModelServiceInfoVo;
import com.zb.kl.busi.model.service.IModelServiceInfoService;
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
 * 模型（孪生体、数字模型等）服务参数（输入）控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-08-29 14:27:47
 */
@Slf4j
@Tag(name = "[MODEL] 服务参数（孪生体、数字模型等）",description = "[MODEL] 服务参数（孪生体、数字模型等）")
@RestController
@RequestMapping("/modelServiceInfo")
public class ModelServiceInfoController {

    @Resource
    private IModelServiceInfoService modelServiceInfoService;

    @Operation(summary = "模型（孪生体、数字模型等）服务参数（输入）的分页查询列表",description = "模型（孪生体、数字模型等）服务参数（输入）的分页查询列表")
    @GetMapping(value = "/getModelServiceInfoPageList")
    public APIResponse<PageInfo<ModelServiceInfo>> getModelServiceInfoPageList(ModelServiceInfoVo modelServiceInfo){
        log.info("ModelServiceInfoController.getModelServiceInfoPageList:模型（孪生体、数字模型等）服务参数（输入）的分页查询列表请求参数为:{}", JSONObject.toJSONString(modelServiceInfo));
        APIResponse<PageInfo<ModelServiceInfo>> response=new APIResponse<>();
        response=modelServiceInfoService.getModelServiceInfoPageList(modelServiceInfo);
        log.info("ModelServiceInfoController.getModelServiceInfoPageList:模型（孪生体、数字模型等）服务参数（输入）的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "模型（孪生体、数字模型等）服务参数（输入）的查询列表",description = "模型（孪生体、数字模型等）服务参数（输入）的查询列表")
    @GetMapping(value = "/getModelServiceInfoList")
    public APIResponse<List<ModelServiceInfo>> getModelServiceInfoList(ModelServiceInfo modelServiceInfo){
        log.info("ModelServiceInfoController.getModelServiceInfoList:模型（孪生体、数字模型等）服务参数（输入）的查询列表请求参数为:{}", JSONObject.toJSONString(modelServiceInfo));
        APIResponse<List<ModelServiceInfo>> response=new APIResponse<>();
        response=modelServiceInfoService.getModelServiceInfoList(modelServiceInfo);
        log.info("ModelServiceInfoController.getModelServiceInfoList:模型（孪生体、数字模型等）服务参数（输入）的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "根据id查询模型（孪生体、数字模型等）服务参数（输入）的详情",
            description = "根据id查询模型（孪生体、数字模型等）服务参数（输入）的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelServiceInfoDetailById")
    public APIResponse<ModelServiceInfo> getModelServiceInfoDetailById(String id){
        log.info("ModelServiceInfoController.getModelServiceInfoDetailById:根据id查询模型（孪生体、数字模型等）服务参数（输入）的详情的请求参数id为:{}", id);
        APIResponse<ModelServiceInfo> response=new APIResponse<>();
        response=modelServiceInfoService.getModelServiceInfoDetailById(id);
        log.info("ModelServiceInfoController.getModelServiceInfoDetailById:根据id查询模型（孪生体、数字模型等）服务参数（输入）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "模型（孪生体、数字模型等）服务参数（输入）的新增或者保存接口",description = "模型（孪生体、数字模型等）服务参数（输入）的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateModelServiceInfo")
    public APIResponse saveOrUpdateModelServiceInfo(@RequestBody ModelServiceInfo modelServiceInfo){
        log.info("ModelServiceInfoController.saveOrUpdateModelServiceInfo:模型（孪生体、数字模型等）服务参数（输入）的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelServiceInfo));
        APIResponse<List<ModelServiceInfo>> response=new APIResponse<>();
        response=modelServiceInfoService.saveOrUpdateModelServiceInfo(modelServiceInfo);
        log.info("ModelServiceInfoController.saveOrUpdateModelServiceInfo:模型（孪生体、数字模型等）服务参数（输入）的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "模型（孪生体、数字模型等）服务参数（输入）的删除接口",
            description = "模型（孪生体、数字模型等）服务参数（输入）的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/deleteModelServiceInfo")
    public APIResponse deleteModelServiceInfo(String ids){
        log.info("ModelServiceInfoController.deleteModelServiceInfo:模型（孪生体、数字模型等）服务参数（输入）的删除接口请求参数为:{}", ids);
        APIResponse<List<ModelServiceInfo>> response=new APIResponse<>();
        response=modelServiceInfoService.deleteModelServiceInfo(ids);
        log.info("ModelServiceInfoController.deleteModelServiceInfo:模型（孪生体、数字模型等）服务参数（输入）的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


   

}
