package com.zb.kl.busi.tools.controller;

import com.zb.kl.client.BuilderToolsClient;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.metadata.AiToolsDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 工具
 *
 * @author qianyue
 * @since 2025-03-20
 */
@Slf4j
@Api(value = "工具",tags = "工具")
@RestController
@RequestMapping("/tools")
public class ToolsController {

    @Resource
    private BuilderToolsClient toolsClient;

    @ApiOperation(value = "列表（内置）", notes = "工具列表（内置）")
    @GetMapping(value = "/list")
    public APIResponse<Object> list() {
        List<AiToolsDefinition> list = toolsClient.list();
        List<ServiceDefinition> services = list.stream()
                .flatMap(aiToolsDefinition -> aiToolsDefinition.getServices().stream())
                .toList();

        return APIResponse.success(services);
    }

    @ApiOperation(value = "详情（内置）[待完善]", notes = "根据工具编码查询工具详情（内置）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(paramType = "query", name = "code", value = "工具code", required = true, dataType = "String")
    })
    @GetMapping(value = "/detail")
    public APIResponse<Object> detail(@RequestParam("code") String code) {
        return APIResponse.success(toolsClient.detail(code));
    }
}
