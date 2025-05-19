package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.busi.digital_thread.service.IVersionService;
import com.zb.kl.busi.digital_thread.vo.VersionVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.IntegerEnum;
import com.zb.kl.common.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * @author: guo hao
 * @date: 2024/1/22 16:36
 * @description: 版本 controller
 */
@Slf4j
@Tag(name = "版本（数字线程、任务）")
@RestController
@RequestMapping("/version")
@RequiredArgsConstructor
public class VersionController {

    private final IVersionService versionService;

    @Operation(
            summary = "分页查询数字线程版本",
            description = "分页查询数字线程版本",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = true),
                    @Parameter(name = "code", description = "数字线程 code", required = true),
                    @Parameter(name = "pageNo", description = "当前页", required = true, example = "1"),
                    @Parameter(name = "pageSize", description = "页面大小", required = true, example = "20")
            }
    )
    @PostMapping("/listDigitalThreadVersionPage")
    public APIResponse<PageInfo<VersionVo>> listDigitalThreadVersionPage(@RequestParam("projectCode") Long projectCode,
                                                                         @RequestParam("code") Long code,
                                                                         @RequestParam("pageNo") Long currentPage,
                                                                         @RequestParam("pageSize") Long pageSize) {
        log.info("enter VersionController.listDigitalThreadVersionPage()");

        return APIResponse.success(this.versionService.listVersionPage(projectCode, code, currentPage, pageSize,
                IntegerEnum.VERSION_TYPE_0.getCode()));
    }

    @Operation(
            summary = "分页查询任务版本",
            description = "分页查询任务版本",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = true),
                    @Parameter(name = "code", description = "任务 code", required = true),
                    @Parameter(name = "pageNo", description = "当前页", required = true, example = "1"),
                    @Parameter(name = "pageSize", description = "页面大小", required = true, example = "20")
            }
    )
    @PostMapping("/listTaskVersionPage")
    public APIResponse<PageInfo<VersionVo>> listTaskVersionPage(@RequestParam("projectCode") Long projectCode,
                                                                @RequestParam("code") Long code,
                                                                @RequestParam("pageNo") Long currentPage,
                                                                @RequestParam("pageSize") Long pageSize) {
        log.info("enter VersionController.listTaskVersionPage()");

        return APIResponse.success(this.versionService.listVersionPage(projectCode, code, currentPage, pageSize,
                IntegerEnum.VERSION_TYPE_1.getCode()));
    }

    @Operation(
            summary = "删除数字线程版本",
            description = "删除数字线程版本",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = true),
                    @Parameter(name = "code", description = "数字线程 code", required = true),
                    @Parameter(name = "version", description = "版本号", required = true)
            }
    )
    @PostMapping("/deleteDigitalThreadVersion")
    public APIResponse<Object> deleteDigitalThreadVersion(@RequestParam("projectCode") Long projectCode,
                                                          @RequestParam("code") Long code,
                                                          @RequestParam("version") Integer version) {
        log.info("enter VersionController.deleteDigitalThreadVersion()");

        this.versionService.deleteVersion(projectCode, code, version, IntegerEnum.VERSION_TYPE_0.getCode());

        return APIResponse.success();
    }

    @Operation(
            summary = "删除任务版本",
            description = "删除任务版本",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = true),
                    @Parameter(name = "code", description = "任务 code", required = true),
                    @Parameter(name = "version", description = "版本号", required = true)
            }
    )
    @PostMapping("/deleteTaskVersion")
    public APIResponse<Object> deleteTaskVersion(@RequestParam("projectCode") Long projectCode,
                                                 @RequestParam("code") Long code,
                                                 @RequestParam("version") Integer version) {
        log.info("enter VersionController.deleteTaskVersion()");

        this.versionService.deleteVersion(projectCode, code, version, IntegerEnum.VERSION_TYPE_1.getCode());

        return APIResponse.success();
    }
}
