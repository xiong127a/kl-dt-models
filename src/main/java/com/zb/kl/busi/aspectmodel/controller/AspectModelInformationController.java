package com.zb.kl.busi.aspectmodel.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.aspectmodel.entity.AspectModelInformation;
import com.zb.kl.busi.aspectmodel.entity.AspectModelProperty;
import com.zb.kl.busi.aspectmodel.request.AspectModelInformationRequest;
import com.zb.kl.busi.aspectmodel.request.AspectModelServersRequest;
import com.zb.kl.busi.aspectmodel.service.IAspectModelInformationService;
import com.zb.kl.busi.aspectmodel.service.IAspectModelPropertyService;
import com.zb.kl.busi.aspectmodel.vo.AspectModelInformationVo;
import com.zb.kl.busi.aspectmodel.vo.AspectModelPropertyVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 数字模型列表控制器
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 17:16:28
 */
@Slf4j
@Tag(name = "数字模型", description = "数字模型")
@RestController
@RequestMapping("/aspectModelInformation")
public class AspectModelInformationController {

    @Resource
    private IAspectModelInformationService aspectModelInformationService;
    @Resource
    private IAspectModelPropertyService aspectModelPropertyService;



    @Operation(
            summary = "根据id查询数字模型(包含内置数字系统)的详情",
            description = "根据id查询数字模型的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "1e5f443fd27e46bc93569155613ffc60")
            }
    )
    @GetMapping(value = "/getModelAndPropertyDetailById")
    public APIResponse<AspectModelInformationRequest> getModelAndPropertyDetailById(@RequestParam("id") String id, String name) {
        log.info("AspectModelInformationController.getModelAndPropertyDetailById:根据id查询数字模型的详情的请求参数为:{},{}", id, name);
        APIResponse<AspectModelInformationRequest> response = new APIResponse<>();
        response = aspectModelInformationService.getModelAndPropertyDetailById(id, name);
        log.info("AspectModelInformationController.getModelAndPropertyDetailById:根据id查询数字模型的详情的响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "列表（分页）", description = "数字模型列表的分页查询列表")
    @GetMapping(value = "/getAspectModelInformationPageList")
    public APIResponse<PageInfo<AspectModelInformation>> getAspectModelInformationPageList(AspectModelInformationVo aspectModelInformation) {
        log.info("AspectModelInformationController.getAspectModelInformationPageList:数字模型列表的分页查询列表请求参数为:{}", JSON.toJSONString(aspectModelInformation));
        APIResponse<PageInfo<AspectModelInformation>> response = new APIResponse<>();
        response = aspectModelInformationService.getAspectModelInformationPageList(aspectModelInformation);
        log.info("AspectModelInformationController.getAspectModelInformationPageList:数字模型列表的分页查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

//    @ApiOperation(value = "多模型合一列表（分页）", notes = "数字模型（通用模型、数据模型、数据表模型）列表的分页查询列表")
//    @GetMapping(value = "/mergePageList")
//    public APIResponse<IPage<Object>> mergePageList(AspectModelInformationVo aspectModelInformation) {
//        log.info("AspectModelInformationController.mergePageList:数字模型列表的分页查询列表请求参数为:{}", JSON.toJSONString(aspectModelInformation));
//        APIResponse<IPage<AspectModelInformation>> response = new APIResponse<>();
//        response = aspectModelInformationService.getAspectModelInformationPageList(aspectModelInformation);
//        log.info("AspectModelInformationController.mergePageList:数字模型列表的分页查询列表响应参数为:{}", JSON.toJSONString(response));
//        return response;
//    }

    @Operation(summary = "属性列表（分页）", description = "数字模型列表的分页查询")
    @GetMapping(value = "/getAspectModelPropertyPageList")
    public APIResponse<PageInfo<AspectModelProperty>> getAspectModelPropertyPageList(AspectModelPropertyVo aspectModelProperty) {
        log.info("AspectModelInformationController.getAspectModelInformationPageList:数字模型属性列表的分页查询请求参数为:{}", JSON.toJSONString(aspectModelProperty));
        APIResponse<PageInfo<AspectModelProperty>> response = new APIResponse<>();
        response = aspectModelInformationService.getAspectModelPropertyPageList(aspectModelProperty);
        log.info("AspectModelInformationController.getAspectModelInformationPageList:数字模型属性列表的分页查询应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "新增或编辑（数字模型）", description = "数字模型的新增或者编辑接口")
    @PostMapping(value = "/saveOrUpdateAspectModelInformation")
    public APIResponse saveOrUpdateAspectModelInformation(@RequestBody AspectModelInformationRequest aspectModelInformation) {
        log.info("AspectModelInformationController.saveOrUpdateAspectModelInformation:数字模型列表的新增或者保存接口请求参数为:{}", JSON.toJSONString(aspectModelInformation));
        APIResponse<List<AspectModelInformation>> response = new APIResponse<>();
        response = aspectModelInformationService.saveOrUpdateAspectModelInformation(aspectModelInformation);
        log.info("AspectModelInformationController.saveOrUpdateAspectModelInformation:数字模型列表的新增或者保存接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "属性新增或编辑", description = "数字模型属性的新增或者编辑接口")
    @PostMapping(value = "/aspectModelProperty")
    public APIResponse saveOrUpdateAspectModelProperty(@RequestBody List<AspectModelProperty> propertyList) {
        log.info("AspectModelInformationController.saveOrUpdateAspectModelProperty:数字模型列表与属性的新增或者保存接口请求参数为:{}", JSON.toJSONString(propertyList));
        APIResponse response = new APIResponse<>();
        if (propertyList.isEmpty()) {
            return APIResponse.failure(1, "属性数据不能为空");
        }
        if (StringUtils.isEmpty(propertyList.get(0).getAmiId())) {
            return APIResponse.failure(1, "数字模型id不能为空");
        }
        response = aspectModelInformationService.aspectModelProperty(propertyList, propertyList.get(0).getAmiId());
        log.info("AspectModelInformationController.saveOrUpdateAspectModelProperty:数字模型列表与属性的新增或者保存接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "属性保存", description = "数字模型属性的保存接口")
    @PostMapping(value = "/saveAspectModelProperty")
    public APIResponse saveAspectModelProperty(@RequestBody AspectModelProperty property) {
        log.info("AspectModelInformationController.saveAspectModelProperty:数字模型属性的保存接口请求参数为:{}", JSON.toJSONString(property));
        APIResponse response = new APIResponse<>();
        if (StringUtils.isEmpty(property.getAmiId())) {
            return APIResponse.failure(0, "数字模型id不能为空");
        }
        response = aspectModelInformationService.saveAspectModelProperty(property);
        log.info("AspectModelInformationController.saveAspectModelProperty:数字模型属性的保存接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "属性详情（id）",
            description = "根据id查询数字模型列表的接口",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "1e5f443fd27e46bc93569155613ffc60")
            }
    )
    @GetMapping(value = "/queryModelPropertyById")
    public APIResponse<AspectModelProperty> queryModelPropertyById(String id) {
        log.info("AspectModelInformationController.queryModelsByIds:根据id查询数字模型属性详情接口请求参数为:{}", id);
        APIResponse response = new APIResponse<>();
        if (StringUtils.isEmpty(id)) {
            return APIResponse.failure(0, "id不能为空");
        }
        response = aspectModelInformationService.queryModelPropertyById(id);
        log.info("AspectModelInformationController.queryModelsByIds:根据id查询数字模型属性详情接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "删除（ids）",
            description = "数字模型列表的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "1e5f443fd27e46bc93569155613ffc60")
            }
    )
    @GetMapping(value = "/deleteAspectModelInformation")
    public APIResponse deleteAspectModelInformation(String ids) {
        log.info("AspectModelInformationController.deleteAspectModelInformation:数字模型列表的删除接口请求参数为:{}", ids);
        APIResponse response = new APIResponse<>();
        response = aspectModelInformationService.deleteAspectModelInformation(ids);
        log.info("AspectModelInformationController.deleteAspectModelInformation:数字模型列表的删除接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "属性删除（ids）", description = "数字模型属性的删除接口")
    @GetMapping(value = "/deleteAspectModelProperty")
    public APIResponse deleteAspectModelProperty(String ids) {
        log.info("AspectModelInformationController.deleteAspectModelProperty:数字模型属性的删除接口请求参数为:{}", ids);
        APIResponse response = new APIResponse<>();
        response = aspectModelPropertyService.deleteAspectModelProperty(ids);
        log.info("AspectModelInformationController.deleteAspectModelProperty:数字模型属性的删除接口响应结果为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "列表（ids）",
            description = "根据id查询数字模型列表的接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔(当id为空值时查询的全量的模型列表)", required = true, example = "1e5f443fd27e46bc93569155613ffc60")
            }
    )
    @GetMapping(value = "/queryModelsByIds")
    public APIResponse<List<AspectModelInformation>> queryModelsByIds(String ids) {
        log.info("AspectModelInformationController.queryModelsByIds:数字模型列表的查询接口请求参数为:{}", ids);
        APIResponse<List<AspectModelInformation>> response = new APIResponse<>();
        List<AspectModelInformation> list = aspectModelInformationService.queryModelsByIds(ids);
        response = APIResponse.success(list);
        log.info("AspectModelInformationController.queryModelsByIds:数字模型列表的查询接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "模型完整定义（id、组装）",
            description = "根据id查询数字模型基本信息、属性、服务，并拼装上根数字模型的服务",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "1e5f443fd27e46bc93569155613ffc60")
            }
    )
    @GetMapping(value = "/queryModelCombinationById")
    public APIResponse<AspectDefinition> queryModelCombinationById(String id) {
        log.info("AspectModelInformationController.queryModelCombinationById:数字模型列表的查询接口请求参数为:{}", id);
        APIResponse<AspectDefinition> response = new APIResponse<>();
        AspectDefinition modelled = aspectModelInformationService.modelCombination(id, Constent.DETAIL);
        response = APIResponse.success(modelled);
        log.info("AspectModelInformationController.queryModelCombinationById:数字模型列表的查询接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "模型定义详情（id）",
            description = "根据id查询模型（孪生体、数字模型）定义的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "3e9660a468de48bdb6ba1703fe0c722d")
            }
    )
    @GetMapping(value = "/definitionDetailById")
    public APIResponse<AspectDefinition> definitionDetailById(String id){
        log.info("AspectModelInformationController.definitionDetailById:根据id查询数字模型的详情的请求参数id为:{}", id);
        APIResponse<AspectDefinition> response = new APIResponse<>();
        response = aspectModelInformationService.definitionDetailById(id);
        log.info("AspectModelInformationController.definitionDetailById:根据id查询数字模型的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "服务列表", description = "服务查看接口")
    @GetMapping(value = "/getAllServersPageList")
    public APIResponse getAllServersPageList(AspectModelServersRequest request) {
        log.info("AspectModelInformationController.getAllServersPageList:服务查看接口请求参数的为:{}", JSON.toJSONString(request));
        APIResponse response = new APIResponse<>();
        response = aspectModelInformationService.getAllServersPageList(request);
        log.info("AspectModelInformationController.getAllServersPageList:服务查看接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "属性列表（id）",
            description = "根据模型id查询属性列表接口",
            parameters = {
                    @Parameter(name = "id", description = "模型的id", required = true, example = "1e5f443fd27e46bc93569155613ffc60")
            }
    )
    @GetMapping(value = "/getPropertyByModelId")
    public APIResponse<List<AspectModelProperty>> getPropertyByModelId(String id) {
        log.info("AspectModelInformationController.getPropertyByModelId:根据模型id查询属性列表接口请求参数的id为:{}", id);
        APIResponse response = new APIResponse<>();
        response = aspectModelInformationService.getPropertyByModelId(id);
        log.info("AspectModelInformationController.getPropertyByModelId:根据模型id查询属性列表接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }


    @Operation(summary = "列表（含内置）", description = "模型列表-包含内置模型和数字模型")
    @GetMapping(value = "/getAspectModelList")
    public APIResponse<PageInfo<AspectModelInformation>> getAspectModelList(AspectModelInformationVo aspectModelInformation) {
        log.info("AspectModelInformationController.getAspectModelList:模型列表的列表包含内置模型请求参数为:{}", JSON.toJSONString(aspectModelInformation));
        APIResponse<PageInfo<AspectModelInformation>> response = new APIResponse<>();
        response = APIResponse.success(aspectModelInformationService.getAspectModelList(aspectModelInformation));
        log.info("AspectModelInformationController.getAspectModelList:模型列表的列表包含内置模型响应参数为:{}", JSON.toJSONString(response));
        return response;
    }


    @Operation(summary = "数字系统-模型列表", description = "数字系统-模型列表(数字系统选择)")
    @GetMapping(value = "/getDigitalSystemListModels")
    public APIResponse getDigitalSystemListModels(String name, String description) {
        log.info("AspectModelInformationController.getDigitalSystemListModels:服务查看接口请求参数的为:{}", "");
        APIResponse response = new APIResponse<>();
        response = aspectModelInformationService.getDigitalSystemListModels(name, description);
        log.info("AspectModelInformationController.getDigitalSystemListModels:服务查看接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }


    @Operation(
            summary = "数字系统-模型详情",
            description = "数字系统-模型详情",
            parameters = {
                    @Parameter(name = "digitalSystemCode", description = "数字系统code", required = true, example = "NOAH")
            }
    )
    @GetMapping(value = "/getDigitalSystemModel")
    public APIResponse getDigitalSystemModel(String digitalSystemCode) {
        log.info("AspectModelInformationController.getDigitalSystemModel:服务查看接口请求参数的为:{}", "");
        APIResponse response = new APIResponse<>();
        response = aspectModelInformationService.getDigitalSystemModel(digitalSystemCode);
        log.info("AspectModelInformationController.getDigitalSystemModel:服务查看接口响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "测试-模型原始定义生成",
            description = "模型（数字模型）的原始定义接口",
            parameters = {
                    @Parameter(name = "id", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017")
            }
    )
    @GetMapping(value = "/definition")
    public APIResponse<AspectDefinition> definition(String id){
        log.info("AspectModelInformationController.definition:模型（数字模型）的原始定义接口请求参数为:{}", id);
        APIResponse<AspectDefinition> response = APIResponse.failure();
        AspectDefinition definition = aspectModelInformationService.definition(id);
        if (definition == null) {
            response = APIResponse.failure(ResponseCode.FAILED.getCode(), "参数错误！当前id对应的数字模型不存在！");
        } else {
            response = APIResponse.success(definition);
        }
        log.info("AspectModelInformationController.definition:模型（数字模型）的原始定义接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

}
