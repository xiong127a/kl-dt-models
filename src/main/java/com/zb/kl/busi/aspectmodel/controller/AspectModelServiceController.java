package com.zb.kl.busi.aspectmodel.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.aspectmodel.entity.AspectModelServiceImplEntity;
import com.zb.kl.busi.aspectmodel.service.IAspectModelServiceService;
import com.zb.kl.busi.aspectmodel.vo.AspectModelServiceVo;
import com.zb.kl.busi.aspectmodel.vo.ServiceDefinitionVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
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
 * 自定义模型的服务定义表控制器
 * </p>
 *
 * @author hhw
 * @since 2024-04-17 15:24:38
 */
@Slf4j
@Api(value = "自定义模型的服务定义表控制器", tags = "自定义模型的服务定义表控制器")
@RestController
@RequestMapping("/aspectModelService")
public class AspectModelServiceController {

    @Resource
    private IAspectModelServiceService aspectModelServiceService;

    @ApiOperation(value = "自定义模型的服务定义表的分页查询列表", notes = "自定义模型的服务定义表的分页查询列表")
    @GetMapping(value = "/getAspectModelServicePageList")
    public APIResponse<PageInfo<AspectModelServiceImplEntity>> getAspectModelServicePageList(AspectModelServiceVo aspectModelService) {
        log.info("AspectModelServiceController.getAspectModelServicePageList:自定义模型的服务定义表的分页查询列表请求参数为:{}", JSON.toJSONString(aspectModelService));
        APIResponse<PageInfo<AspectModelServiceImplEntity>> response = new APIResponse<>();
        response = aspectModelServiceService.getAspectModelServicePageList(aspectModelService);
        log.info("AspectModelServiceController.getAspectModelServicePageList:自定义模型的服务定义表的分页查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型的服务定义表的查询列表", notes = "自定义模型的服务定义表的查询列表")
    @GetMapping(value = "/getAspectModelServiceList")
    public APIResponse<List<ServiceDefinitionVo>> getAspectModelServiceList(AspectModelServiceImplEntity aspectModelService) {
        log.info("AspectModelServiceController.getAspectModelServiceList:自定义模型的服务定义表的查询列表请求参数为:{}", JSON.toJSONString(aspectModelService));
        APIResponse<List<ServiceDefinitionVo>> response = new APIResponse<>();
        List<ServiceDefinitionVo> serviceDefinition = aspectModelServiceService.getAspectModelServices(aspectModelService);
        response = APIResponse.success(serviceDefinition);
        log.info("AspectModelServiceController.getAspectModelServiceList:自定义模型的服务定义表的查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "根据id查询自定义模型的服务定义表的详情", notes = "根据id查询自定义模型的服务定义表的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "id", value = "主键id", dataType = "String", required = true, example = "11")
    })
    @GetMapping(value = "/getAspectModelServiceDetailById")
    public APIResponse<AspectModelServiceImplEntity> getAspectModelServiceDetailById(String id) {
        log.info("AspectModelServiceController.getAspectModelServiceDetailById:根据id查询自定义模型的服务定义表的详情的请求参数id为:{}", id);
        APIResponse<AspectModelServiceImplEntity> response = new APIResponse<>();
        response = aspectModelServiceService.getAspectModelServiceDetailById(id);
        log.info("AspectModelServiceController.getAspectModelServiceDetailById:根据id查询自定义模型的服务定义表的详情的响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型的服务定义表的新增或者保存接口", notes = "自定义模型的服务定义表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdateAspectModelService")
    public APIResponse saveOrUpdateAspectModelService(@RequestBody AspectModelServiceImplEntity aspectModelService) {
        log.info("AspectModelServiceController.saveOrUpdateAspectModelService:自定义模型的服务定义表的新增或者保存接口请求参数为:{}", JSON.toJSONString(aspectModelService));
        APIResponse<List<AspectModelServiceImplEntity>> response = new APIResponse<>();
        response = aspectModelServiceService.saveOrUpdateAspectModelService(aspectModelService);
        log.info("AspectModelServiceController.saveOrUpdateAspectModelService:自定义模型的服务定义表的新增或者保存接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "自定义模型的服务定义表的删除接口", notes = "自定义模型的服务定义表的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "ids", value = "主键id,多个之间用逗号分隔", dataType = "String", required = true, example = "10,11")
    })
    @GetMapping(value = "/deleteAspectModelService")
    public APIResponse deleteAspectModelService(String ids) {
        log.info("AspectModelServiceController.deleteAspectModelService:自定义模型的服务定义表的删除接口请求参数为:{}", ids);
        APIResponse<List<AspectModelServiceImplEntity>> response = new APIResponse<>();
        response = aspectModelServiceService.deleteAspectModelService(ids);
        log.info("AspectModelServiceController.deleteAspectModelService:自定义模型的服务定义表的删除接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }


}
