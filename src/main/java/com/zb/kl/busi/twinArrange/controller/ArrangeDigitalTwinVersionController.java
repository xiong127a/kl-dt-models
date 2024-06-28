package com.zb.kl.busi.twinArrange.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinVersionService;
import com.zb.kl.busi.twinArrange.vo.ArrangeTwinVersionEnableVo;
import com.zb.kl.busi.twinArrange.vo.ArrangeTwinVersionVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.exception.GlobalException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 孪生体编排版本控制器
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:44:19
 */
@Slf4j
@Api(value = "孪生体编排版本控制器", tags = "孪生体编排版本控制器")
@RestController
@RequestMapping("/arrangeDigitalTwinVersion")
public class ArrangeDigitalTwinVersionController {

    @Autowired
    private IArrangeDigitalTwinVersionService arrangeDigitalTwinVersionService;

    @ApiOperation(value = "孪生体发布版本列表", notes = "孪生体发布版本列表")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体主键id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "所在能力中心", dataType = "String", required = true, example = "10")
    })
    @GetMapping(value = "/twinVersion")
    public APIResponse<List<ArrangeTwinVersionVo>> twinVersion(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.twinVersion:twinId:{}, abilityId:{}", twinId, abilityId);
        List<ArrangeTwinVersionVo> response = arrangeDigitalTwinVersionService.twinVersion(twinId, abilityId);
        log.info("ArrangeDigitalTwinManageMenuController.twinVersion:孪生体授权响应参数为:{}", JSON.toJSONString(response));
        return APIResponse.success(response);
    }

    @ApiOperation(value = "孪生体版本启用", notes = "孪生体发布版本列表")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "twinId", value = "孪生体主键id", dataType = "String", required = true, example = "10"),
            @ApiImplicitParam(paramType = "query", name = "abilityId", value = "所在能力中心", dataType = "String", required = true, example = "10")
    })
    @PostMapping(value = "/twinVersionEnable")
    public APIResponse<Void> twinVersionEnable(@RequestBody ArrangeTwinVersionEnableVo versionEnableVo) {
        log.info("ArrangeDigitalTwinManageMenuController.twinVersionEnable:versionEnableVo:{}", versionEnableVo);
        arrangeDigitalTwinVersionService.twinVersionEnable(versionEnableVo);
        return APIResponse.success();
    }

}
