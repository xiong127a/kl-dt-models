package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: guo hao
 * @date: 2024/3/4 14:44
 * @description: dolphin token controller
 */
@Slf4j
@Api(tags = "孪生计算中心")
@RestController
@RequestMapping("/dolphinToken")
@RequiredArgsConstructor
public class DolphinTokenController {

    @Value("${app.dolphin.token}")
    private String dolphinToken;

    @ApiOperation(value = "获取 dolphin 授权 token")
    @PostMapping("/getDolphinToken")
    public APIResponse<String> getDolphinToken() {
        log.info("enter DolphinTokenController.getDolphinToken()");

        return APIResponse.success(this.dolphinToken);
    }

}
