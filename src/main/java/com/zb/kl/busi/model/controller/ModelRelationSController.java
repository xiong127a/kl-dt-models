package com.zb.kl.busi.model.controller;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.entity.ModelRelation;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.busi.model.service.IModelRelationService;
import com.zb.kl.busi.model.vo.ModelInformationVo;
import com.zb.kl.busi.model.vo.ModelRelationInsertVo;
import com.zb.kl.busi.model.vo.full.ModelRelationSVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtmetadata.types.LinkType;
import com.zb.kl.kldtmetadata.types.RelationshipType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * .
 *
 * @author qianyue
 * @since 2025-09-24
 */
@Slf4j
@Tag(name = "[精简][MODEL] 模型（孪生体）",description = "[MODEL] 模型（孪生体）")
@RestController
@RequestMapping("/modelRelationS")
public class ModelRelationSController {

    @Resource
    private IModelRelationService modelRelationService;
    @Resource
    private IModelInformationService modelInformationService;

    @Operation(
            summary = "列表（分页）",
            description = "模型关系（孪生体）的分页查询列表",
            parameters = {
                    @Parameter(name = "modelId", description = "模型id", required = false, example = "c0771e783a83473c9d2bf1b627c9cc99", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/list")
    public APIResponse<IPage<ModelInformationVo>> list(String modelId, String search,
                                                                              @RequestParam(value = "current", defaultValue = "1") long current,
                                                                              @RequestParam(value = "size", defaultValue = "10") long size){
        log.info("ModelInformationSController.list:模型关系（孪生体）的分页查询列表请求参数为:{}，{}，{}", search, current, size);
        APIResponse<IPage<ModelInformationVo>> response = new APIResponse<>();
        log.info("ModelInformationSController.list:模型关系（孪生体）的分页查询列表响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "详情（id）",
            description = "根据id查询关系（孪生体）的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailById")
    public APIResponse<ModelRelationInsertVo> detailById(String id){
        log.info("ModelRelationController.detailById:根据id查询关系（孪生体）的详情的请求参数id为:{}", id);
        APIResponse<ModelRelationInsertVo> response=new APIResponse<>();
        response = modelRelationService.getModelRelationDetailById(id);
        log.info("ModelRelationController.detailById:根据id查询关系（孪生体）的详情的响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "保存",description = "关系（孪生体）的保存接口")
    @PostMapping(value = "/save")
    public APIResponse save(@RequestBody ModelRelationSVo modelRelationSVo){
        log.info("ModelRelationSController.save:关系（孪生体）的保存接口请求参数为:{}", JSONObject.toJSONString(modelRelationSVo));
        APIResponse response = APIResponse.failure();
        ModelRelationInsertVo vo = new ModelRelationInsertVo();
        vo.setCode(modelRelationSVo.getCode());
        vo.setName(modelRelationSVo.getName());
        vo.setModelId(modelRelationSVo.getModelId());
        vo.setRelationId(modelRelationSVo.getRelationId());
        if (modelRelationSVo.getExtraInfos() != null) {
            vo.setExtraInfos(JSON.toJSONString(modelRelationSVo.getExtraInfos()));
        }
        vo.setLinkType(LinkType.O2M);
        vo.setRelationType(RelationshipType.ASSOCIATION);
        if (StrUtil.isEmpty(vo.getModelId())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "属性[modelId]不能为空！");
        }
        if (StrUtil.isEmpty(vo.getRelationId())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "属性[relationId]不能为空！");
        }
        ModelInformation sourceModel = modelInformationService.getById(vo.getModelId());
        if (sourceModel == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "起始本体不存在！");
        }
        ModelInformation targetModel = modelInformationService.getById(vo.getRelationId());
        if (targetModel == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "终止本体不存在！");
        }
        vo.setModelCode(sourceModel.getCode());
        vo.setModelName(sourceModel.getName());
        vo.setRelationCode(targetModel.getCode());
        vo.setRelationName(targetModel.getName());
        response = modelRelationService.saveOrUpdateModelRelation(vo);
        if (ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
            if (response.getData() != null && response.getData() instanceof String dataStr) {
                String[] split = dataStr.split(",");
                String modelId = split[0];
                String relationId = split[1];
                JSONObject dataObj = new JSONObject();
                dataObj.put("modelId", modelId);
                dataObj.put("relationId", relationId);
                response = APIResponse.success(dataObj);
            }
        }
        log.info("ModelRelationSController.save:关系（孪生体）的保存接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "删除（ids）",
            description = "关系（孪生体）的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<Object> delete(String ids){
        log.info("ModelRelationController.delete:关系（孪生体）的删除接口请求参数为:{}", ids);
        APIResponse<Object> response = APIResponse.failure();
        response = modelRelationService.deleteModelRelation(ids);
        log.info("ModelRelationController.delete:关系（孪生体）的删除接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }
}
