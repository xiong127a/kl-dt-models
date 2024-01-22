package com.zb.kl.busi.twinArrange.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinRelation;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinRelationService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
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
@Api(value = "孪生体编排关系表控制器",tags = "孪生体编排关系表控制器")
@RestController
@RequestMapping("/arrangeDigitalTwinRelation")
public class ArrangeDigitalTwinRelationController {
    @Resource
    private IArrangeDigitalTwinRelationService arrangeDigitalTwinRelationService;

    @ApiOperation(value = "孪生体编排关系表的查询列表",notes = "孪生体编排关系表的查询列表")
    @GetMapping(value = "/getArrangeDigitalTwinRelationList")
    public APIResponse<List<ArrangeDigitalTwinManageMenu>> getArrangeDigitalTwinRelationList(ArrangeDigitalTwinRelation arrangeDigitalTwinRelation){
        log.info("ArrangeDigitalTwinRelationController.getArrangeDigitalTwinRelationList:孪生体编排关表的查询列表请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinRelation));
        APIResponse<List<ArrangeDigitalTwinManageMenu>> response=arrangeDigitalTwinRelationService.getArrangeDigitalTwinRelationList(arrangeDigitalTwinRelation);
        log.info("ArrangeDigitalTwinRelationController.getArrangeDigitalTwinRelationList:孪生体编排关表的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }


}
