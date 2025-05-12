package com.zb.kl.busi.twinArrange.controller;


import com.alibaba.fastjson.JSON;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinRelationService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.ArrangeDigitalTwinRelation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 孪生体编排关系表控制器
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:40:27
 */
@Slf4j
@Tag(name = "孪生体编排关系表控制器",description = "孪生体编排关系表控制器")
@RestController
@RequestMapping("/arrangeDigitalTwinRelation")
public class ArrangeDigitalTwinRelationController {
    @Resource
    private IArrangeDigitalTwinRelationService arrangeDigitalTwinRelationService;

    @Operation(summary = "孪生体编排关系表的查询列表",description = "孪生体编排关系表的查询列表")
    @GetMapping(value = "/getArrangeDigitalTwinRelationList")
    public APIResponse<List<ArrangeDigitalTwinRelation>> getArrangeDigitalTwinRelationList(ArrangeDigitalTwinRelation arrangeDigitalTwinRelation){
        log.info("ArrangeDigitalTwinRelationController.getArrangeDigitalTwinRelationList:孪生体编排关表的查询列表请求参数为:{}", JSON.toJSONString(arrangeDigitalTwinRelation));
        APIResponse<List<ArrangeDigitalTwinRelation>> response=arrangeDigitalTwinRelationService.getArrangeDigitalTwinRelationList(arrangeDigitalTwinRelation);
        log.info("ArrangeDigitalTwinRelationController.getArrangeDigitalTwinRelationList:孪生体编排关表的查询列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }


}
