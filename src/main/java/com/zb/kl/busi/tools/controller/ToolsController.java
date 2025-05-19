package com.zb.kl.busi.tools.controller;

import com.zb.kl.client.BuilderToolsClient;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.metadata.AiToolsDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 工具
 *
 * @author qianyue
 * @since 2025-03-20
 */
@Slf4j
@Tag(name = "工具",description = "工具")
@RestController
@RequestMapping("/tools")
public class ToolsController {

    @Resource
    private BuilderToolsClient toolsClient;

    @Operation(summary = "列表（内置）", description = "工具列表（内置）")
    @GetMapping(value = "/list")
    public APIResponse<Object> list() {
        List<AiToolsDefinition> list = toolsClient.list();
        List<ServiceDefinition> services = list.stream()
                .flatMap(aiToolsDefinition -> aiToolsDefinition.getServices().stream())
                .toList();

        return APIResponse.success(services);
    }

    @Operation(
            summary = "列表（分页、含内置、自定义）",
            description = "列表（分页、含内置、自定义）",
            parameters = {
                    @Parameter(name = "toolCodes", description = "工具code集合", required = false, example = "magicAgentTool_90e76c83-34ef-4360-881c-e9b338700268,magicAgentTool_4870e6b6-a759-48e5-9542-880c44389034", in = ParameterIn.QUERY),
                    @Parameter(name = "userId", description = "用户id", required = false, example = "110438", in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/fullPage")
    public APIResponse<Object> fullPage(@RequestParam(required = false) List<String> toolCodes,
                                        @RequestParam(required = false) String userId,
                                        @RequestParam(value = "current", defaultValue = "1") Long current,
                                        @RequestParam(value = "current", defaultValue = "1") Long size) {
        return APIResponse.success(toolsClient.fullPage(toolCodes, userId, current, size));
    }

    @Operation(
            summary = "列表（含内置、自定义）",
            description = "列表（含内置、自定义）",
            parameters = {
                    @Parameter(name = "toolCodes", description = "工具code集合", required = false, example = "magicAgentTool_90e76c83-34ef-4360-881c-e9b338700268,magicAgentTool_4870e6b6-a759-48e5-9542-880c44389034", in = ParameterIn.QUERY),
                    @Parameter(name = "userId", description = "用户id", required = false, example = "110438", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/fullList")
    public APIResponse<Object> fullList(@RequestParam(required = false) List<String> toolCodes, @RequestParam(required = false) String userId) {
        return APIResponse.success(toolsClient.fullList(toolCodes, userId));
    }

    @Operation(
            summary = "详情（内置）[待完善]",
            description = "根据工具编码查询工具详情（内置）",
            parameters = {
                    @Parameter(name = "code", description = "工具code", required = true, in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detail")
    public APIResponse<Object> detail(@RequestParam("code") String code) {
        return APIResponse.success(toolsClient.detail(code));
    }
}
