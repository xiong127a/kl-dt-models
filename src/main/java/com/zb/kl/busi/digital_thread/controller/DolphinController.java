package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: guo hao
 * @date: 2024/3/4 14:44
 * @description: dolphin controller
 */
@Slf4j
@Tag(name = "dolphin")
@RestController
@RequestMapping("/dolphin")
@RequiredArgsConstructor
public class DolphinController {

    @Value("${app.dolphin.token}")
    private String dolphinToken;

    @Operation(summary = "获取 dolphin 授权 token")
    @PostMapping("/getDolphinToken")
    public APIResponse<String> getDolphinToken() {
        log.info("enter DolphinController.getDolphinToken()");

        return APIResponse.success(this.dolphinToken);
    }

}
