package com.zb.kl.busi.twinArrange.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinManageMenuVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * <p>
 * 孪生体编排表控制器
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:44:19
 */
@Slf4j
@Api(value = "孪生体编排表控制器", tags = "孪生体编排表控制器")
@RestController
@RequestMapping("/arrangeDigitalTwinManageMenu")
public class ArrangeDigitalTwinManageMenuController {

    @Resource
    private IArrangeDigitalTwinManageMenuService arrangeDigitalTwinManageMenuService;

    @ApiOperation(value = "孪生体编排表的分页查询列表", notes = "孪生体编排表的分页查询列表")
    @GetMapping(value = "/getArrangeDigitalTwinManageMenuPageList")
    public APIResponse<PageInfo<ArrangeDigitalTwinManageMenu>> getArrangeDigitalTwinManageMenuPageList(ArrangeDigitalTwinManageMenuVo arrangeDigitalTwinManageMenu) {
        log.info("ArrangeDigitalTwinManageMenuController.getArrangeDigitalTwinManageMenuPageList:孪生体编排表的分页查询列表请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinManageMenu));
        APIResponse<PageInfo<ArrangeDigitalTwinManageMenu>> response = arrangeDigitalTwinManageMenuService.getArrangeDigitalTwinManageMenuPageList(arrangeDigitalTwinManageMenu);
        log.info("ArrangeDigitalTwinManageMenuController.getArrangeDigitalTwinManageMenuPageList:孪生体编排表的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "孪生体编排基本信息保存", notes = "孪生体编排基本信息保存")
    @PostMapping(value = "/twinSave")
    public APIResponse<Boolean> twinSave(@RequestBody ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu) {
        log.info("ArrangeDigitalTwinManageMenuController.twinSave:孪生体编排基本信息保存请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinManageMenu));
        APIResponse<Boolean> response = arrangeDigitalTwinManageMenuService.twinSave(arrangeDigitalTwinManageMenu);
        log.info("ArrangeDigitalTwinManageMenuController.twinSave:孪生体编排基本信息保存响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

}
