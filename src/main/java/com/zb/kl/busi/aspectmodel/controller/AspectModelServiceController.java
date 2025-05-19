package com.zb.kl.busi.aspectmodel.controller;


import com.alibaba.fastjson.JSON;
import com.zb.kl.busi.aspectmodel.entity.AspectModelService;
import com.zb.kl.busi.aspectmodel.service.IAspectModelServiceService;
import com.zb.kl.busi.aspectmodel.vo.AspectModelServiceVo;
import com.zb.kl.busi.aspectmodel.vo.ServiceDefinitionVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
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
 * 数字模型的服务定义表控制器
 * </p>
 *
 * @author hhw
 * @since 2024-04-17 15:24:38
 */
@Slf4j
@Tag(name = "模型服务（数字模型）", description = "模型服务（数字模型）")
@RestController
@RequestMapping("/aspectModelService")
public class AspectModelServiceController {

    @Resource
    private IAspectModelServiceService aspectModelServiceService;

    @Operation(summary = "列表（分页）", description = "数字模型的服务的分页查询列表")
    @GetMapping(value = "/getAspectModelServicePageList")
    public APIResponse<PageInfo<AspectModelService>> getAspectModelServicePageList(AspectModelServiceVo aspectModelService) {
        log.info("AspectModelServiceController.getAspectModelServicePageList:数字模型的服务的分页查询列表请求参数为:{}", JSON.toJSONString(aspectModelService));
        APIResponse<PageInfo<AspectModelService>> response = new APIResponse<>();
        response = aspectModelServiceService.getAspectModelServicePageList(aspectModelService);
        log.info("AspectModelServiceController.getAspectModelServicePageList:数字模型的服务的分页查询列表响应结果为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表", description = "数字模型的服务的查询列表")
    @GetMapping(value = "/getAspectModelServiceList")
    public APIResponse<List<ServiceDefinitionVo>> getAspectModelServiceList(AspectModelService aspectModelService) {
        log.info("AspectModelServiceController.getAspectModelServiceList:数字模型的服务的查询列表请求参数为:{}", JSON.toJSONString(aspectModelService));
        APIResponse<List<ServiceDefinitionVo>> response = new APIResponse<>();
        List<ServiceDefinitionVo> serviceDefinition = aspectModelServiceService.getAspectModelServices(aspectModelService);
        response = APIResponse.success(serviceDefinition);
        log.info("AspectModelServiceController.getAspectModelServiceList:数字模型的服务的查询列表响应结果为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "详情（id）",
            description = "根据id查询数字模型的服务的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11")
            }
    )
    @GetMapping(value = "/getAspectModelServiceDetailById")
    public APIResponse<AspectModelService> getAspectModelServiceDetailById(String id) {
        log.info("AspectModelServiceController.getAspectModelServiceDetailById:根据id查询数字模型的服务的详情的请求参数id为:{}", id);
        APIResponse<AspectModelService> response = new APIResponse<>();
        response = aspectModelServiceService.getAspectModelServiceDetailById(id);
        log.info("AspectModelServiceController.getAspectModelServiceDetailById:根据id查询数字模型的服务的详情的响应结果为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "新增或编辑", description = "数字模型服务的新增或者编辑接口")
    @PostMapping(value = "/saveOrUpdateAspectModelService")
    public APIResponse saveOrUpdateAspectModelService(@RequestBody AspectModelService aspectModelService) {
        log.info("AspectModelServiceController.saveOrUpdateAspectModelService:数字模型服务的新增或者编辑接口请求参数为:{}", JSON.toJSONString(aspectModelService));
        APIResponse<List<AspectModelService>> response = new APIResponse<>();
        response = aspectModelServiceService.saveOrUpdateAspectModelService(aspectModelService);
        log.info("AspectModelServiceController.saveOrUpdateAspectModelService:数字模型服务的新增或者编辑接口响应结果为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "删除（ids）",
            description = "数字模型的服务的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11")
            }
    )
    @GetMapping(value = "/deleteAspectModelService")
    public APIResponse deleteAspectModelService(String ids) {
        log.info("AspectModelServiceController.deleteAspectModelService:数字模型的服务的删除接口请求参数为:{}", ids);
        APIResponse<List<AspectModelService>> response = new APIResponse<>();
        response = aspectModelServiceService.deleteAspectModelService(ids);
        log.info("AspectModelServiceController.deleteAspectModelService:数字模型的服务的删除接口响应结果为:{}", JSON.toJSONString(response));
        return response;
    }


}
