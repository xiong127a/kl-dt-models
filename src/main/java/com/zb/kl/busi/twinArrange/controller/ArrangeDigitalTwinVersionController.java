package com.zb.kl.busi.twinArrange.controller;

import com.alibaba.fastjson.JSON;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinVersionService;
import com.zb.kl.busi.twinArrange.vo.ArrangeTwinVersionEnableVo;
import com.zb.kl.busi.twinArrange.vo.ArrangeTwinVersionVo;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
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
@Tag(name = "孪生体编排版本控制器", description = "孪生体编排版本控制器")
@RestController
@RequestMapping("/arrangeDigitalTwinVersion")
public class ArrangeDigitalTwinVersionController {

    @Autowired
    private IArrangeDigitalTwinVersionService arrangeDigitalTwinVersionService;

    @Operation(
            summary = "孪生体发布版本列表",
            description = "孪生体发布版本列表",
            parameters = {
                    @Parameter(name = "twinId", description = "孪生体主键id", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "abilityId", description = "所在能力中心", required = true, example = "10", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/twinVersion")
    public APIResponse<List<ArrangeTwinVersionVo>> twinVersion(String twinId, String abilityId) {
        log.info("ArrangeDigitalTwinManageMenuController.twinVersion:twinId:{}, abilityId:{}", twinId, abilityId);
        List<ArrangeTwinVersionVo> response = arrangeDigitalTwinVersionService.twinVersion(twinId, abilityId);
        log.info("ArrangeDigitalTwinManageMenuController.twinVersion:孪生体授权响应参数为:{}", JSON.toJSONString(response));
        return APIResponse.success(response);
    }

    @Operation(
            summary = "孪生体版本启用",
            description = "孪生体发布版本列表",
            parameters = {
                    @Parameter(name = "twinId", description = "孪生体主键id", required = true, example = "10", in = ParameterIn.QUERY),
                    @Parameter(name = "abilityId", description = "所在能力中心", required = true, example = "10", in = ParameterIn.QUERY)
            }
    )
    @PostMapping(value = "/twinVersionEnable")
    public APIResponse<Void> twinVersionEnable(@RequestBody ArrangeTwinVersionEnableVo versionEnableVo) {
        log.info("ArrangeDigitalTwinManageMenuController.twinVersionEnable:versionEnableVo:{}", versionEnableVo);
        arrangeDigitalTwinVersionService.twinVersionEnable(versionEnableVo);
        return APIResponse.success();
    }

}
