package com.zb.kl.busi.twinArrange.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinProperty;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinPropertyService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinPropertyVo;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
@Api(value = "孪生体编排属性控制器",tags = "孪生体编排属性表控制器")
@RestController
@RequestMapping("/arrangeDigitalTwinProperty")
public class ArrangeDigitalTwinPropertyController {

    @Autowired
    private IArrangeDigitalTwinPropertyService arrangeDigitalTwinPropertyService;

    @ApiOperation(value = "查询孪生体属性列表",notes = "查询孪生体属性列表")
    @GetMapping(value = "/getArrangeDigitalTwinPropertyList")
    public APIResponse<List<ArrangeDigitalTwinProperty>> getArrangeDigitalTwinPropertyList(ArrangeDigitalTwinPropertyVo arrangeDigitalTwinProperty){
        log.info("ArrangeDigitalTwinPropertyController.getArrangeDigitalTwinPropertyList:孪生体编排属性表的分页查询列表请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinProperty));
        APIResponse<List<ArrangeDigitalTwinProperty>> response=new APIResponse<>();
        response=arrangeDigitalTwinPropertyService.getArrangeDigitalTwinPropertyList(arrangeDigitalTwinProperty);
        log.info("ArrangeDigitalTwinManageMenuController.getArrangeDigitalTwinManageMenuPageList:孪生体编排表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

}
