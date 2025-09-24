package com.zb.kl.busi.model.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.busi.model.service.IModelRelationService;
import com.zb.kl.busi.model.vo.ModelInformationVo;
import com.zb.kl.busi.model.vo.ModelRelationInsertVo;
import com.zb.kl.busi.model.vo.ModelRelationVo2;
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
@RequestMapping("/modelInformationS")
public class ModelInformationSController {

    @Resource
    private IModelInformationService modelInformationService;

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

    @Operation(summary = "获取指定孪生体的所有子孪生体（支持通过孪生体名称检索）", parameters = {
            @Parameter(name = "twinCode", description = "孪生体编码（若未指定 则返回所有孪生体）", in = ParameterIn.QUERY),
            @Parameter(name = "search", description = "孪生体名称", in = ParameterIn.QUERY)
    })
    @GetMapping("/subModelList")
    public APIResponse<List<ModelInformation>> listAllChildren(@RequestParam(name = "twinCode", required = false) String twinCode,
                                                               @RequestParam(name = "search", required = false) String search) {
        return APIResponse.success(this.modelInformationService.listAllChildren(twinCode, null, search));
    }

    @Operation(summary = "获取指定孪生体的所有本体关系", parameters = {
            @Parameter(name = "parentId", description = "指定孪生体 id（若未指定 则返回所有关系）", in = ParameterIn.QUERY),
            @Parameter(name = "current", required = true, description = "当前页（值为 -1 时不分页）", in = ParameterIn.QUERY),
            @Parameter(name = "size", required = true, description = "页面大小（值为 -1 时不分页）", in = ParameterIn.QUERY)
    })
    @GetMapping("/subModelRelationList")
    public APIResponse<IPage<ModelRelationVo2>> listAllChildrenRelation(@RequestParam(name = "parentId", required = false) String parentId,
                                                                        @RequestParam("current") int current,
                                                                        @RequestParam("size") int size) {
        return APIResponse.success(this.modelRelationService.listAllChildrenRelation(parentId, current, size));
    }

    @Operation(summary = "获取指定孪生体的所有本体关系", parameters = {
            @Parameter(name = "modelId", required = true, description = "起始本体 id", in = ParameterIn.QUERY),
            @Parameter(name = "relationId", required = true, description = "终止本体 id", in = ParameterIn.QUERY)
    })
    @GetMapping("/fatModelRelationList")
    public APIResponse<List<ModelRelationVo2>> listRelationByStartEnd(@RequestParam("modelId") String modelId,
                                                                        @RequestParam("relationId") String relationId) {
        return APIResponse.success(this.modelRelationService.listRelationByStartEnd(modelId, relationId));
    }
}
