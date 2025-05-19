package com.zb.kl.busi.twinArrange.controller;


import com.alibaba.fastjson.JSON;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinProperty;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinPropertyService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinPropertyVo;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 孪生体编排属性表控制器
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:40:46
 */
@Slf4j
@Tag(name = "孪生体编排属性控制器", description = "孪生体编排属性表控制器")
@RestController
@RequestMapping("/arrangeDigitalTwinProperty")
public class ArrangeDigitalTwinPropertyController {

    @Autowired
    private IArrangeDigitalTwinPropertyService arrangeDigitalTwinPropertyService;

    @Operation(summary = "查询孪生体属性列表", description = "查询孪生体属性列表")
    @GetMapping(value = "/getArrangeDigitalTwinPropertyList")
    public APIResponse<List<ArrangeDigitalTwinProperty>> getArrangeDigitalTwinPropertyList(ArrangeDigitalTwinPropertyVo arrangeDigitalTwinProperty) {
        log.info("ArrangeDigitalTwinPropertyController.getArrangeDigitalTwinPropertyList:孪生体编排属性列表请求参数为:{}", JSON.toJSONString(arrangeDigitalTwinProperty));
        APIResponse<List<ArrangeDigitalTwinProperty>> response = arrangeDigitalTwinPropertyService.getArrangeDigitalTwinPropertyList(arrangeDigitalTwinProperty);
        log.info("ArrangeDigitalTwinManageMenuController.getArrangeDigitalTwinPropertyList:孪生体编排属性列表响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "查询孪生体属性列表-已保存", description = "查询孪生体属性列表-已保存")
    @GetMapping(value = "/getTwinPropertyListByAbilityId")
    public APIResponse<List<ArrangeDigitalTwinProperty>> getTwinPropertyListByAbilityId(String dtmmId, String abilityId) {
        log.info("ArrangeDigitalTwinPropertyController.getTwinPropertyListByAbilityId:孪生体编排属性列表已保存请求参数为:dtmmId:{}, abilityId:{}", dtmmId,abilityId);
        APIResponse<List<ArrangeDigitalTwinProperty>> response = APIResponse.success(arrangeDigitalTwinPropertyService.getTwinPropertyListByAbilityId(dtmmId, abilityId));
        log.info("ArrangeDigitalTwinManageMenuController.getTwinPropertyListByAbilityId:孪生体编排属性列表已保存响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

}
