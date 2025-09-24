package com.zb.kl.busi.model.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.model.service.IModelRelationService;
import com.zb.kl.busi.model.vo.ModelInformationVo;
import com.zb.kl.busi.model.vo.ModelRelationInsertVo;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
}
