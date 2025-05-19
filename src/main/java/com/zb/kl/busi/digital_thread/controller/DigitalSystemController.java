package com.zb.kl.busi.digital_thread.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.digital_thread.entity.DigitalSystemEntity;
import com.zb.kl.busi.digital_thread.service.IDigitalSystemService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.exception.GlobalException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * @author: guo hao
 * @date: 2024/2/22 18:01
 * @description: digital system controller
 */
@Slf4j
@Tag(name = "数字系统")
@RestController
@RequestMapping("/digitalSystem")
@RequiredArgsConstructor
public class DigitalSystemController {

    private final IDigitalSystemService digitalSystemService;

    private final ObjectMapper objectMapper;

    @Operation(
            summary = "数字系统列表-分页",
            description = "数字系统列表-分页",
            parameters = {
                    @Parameter(name = "currentPage", description = "当前页（默认 1）", required = false),
                    @Parameter(name = "pageSize", description = "页面大小（默认 10）", required = false),
                    @Parameter(name = "searchVal", description = "查询内容", required = false)
            }
    )
    @PostMapping("/listDigitalSystemPage")
    public APIResponse<PageInfo<DigitalSystemEntity>> listDigitalSystemPage(@RequestParam("currentPage") Long currentPage,
                                                                            @RequestParam("pageSize") Long pageSize,
                                                                            @RequestParam(value = "searchVal", required = false) String searchVal) {
        log.info("enter DigitalSystemController.listDigitalSystemPage()");

        DigitalSystemEntity entity = DigitalSystemEntity.builder()
                .currentPage(currentPage)
                .pageSize(pageSize)
                .searchVal(searchVal).build();

        return APIResponse.success(this.digitalSystemService.listDigitalSystemPage(entity));
    }

    @Operation(
            summary = "数字系统详情",
            description = "数字系统详情",
            parameters = {
                    @Parameter(name = "id", description = "数字系统 id", required = true)
            }
    )
    @PostMapping("/getDigitalSystem")
    public APIResponse<DigitalSystemEntity> getDigitalSystem(@RequestParam("id") Long id) {
        log.info("enter DigitalSystemController.getDigitalSystem()");

        return APIResponse.success(this.digitalSystemService.getDigitalSystem(id));
    }

    @Operation(summary = "新增数字系统")
    @PostMapping("/addDigitalSystem")
    public APIResponse<DigitalSystemEntity> addDigitalSystem(@RequestBody DigitalSystemEntity entity) throws JsonProcessingException {
        log.info("enter DigitalSystemController.addDigitalSystem()");

        this.digitalSystemService.addDigitalSystem(entity);

        return APIResponse.success();
    }

    @Operation(
            summary = "删除数字系统",
            description = "删除数字系统",
            parameters = {
                    @Parameter(name = "id", description = "数字系统 id", required = true)
            }
    )
    @PostMapping("/deleteDigitalSystem")
    public APIResponse<DigitalSystemEntity> deleteDigitalSystem(@RequestParam("id") Long id) {
        log.info("enter DigitalSystemController.deleteDigitalSystem()");

        this.digitalSystemService.deleteDigitalSystem(id);

        return APIResponse.success();
    }

    @Operation(
            summary = "更新数字系统",
            description = "更新数字系统",
            parameters = {
                    @Parameter(name = "dataSourceParam", description = "数字系统定义", required = true)
            }
    )
    @PostMapping("/updateDigitalSystem")
    public APIResponse<DigitalSystemEntity> updateDigitalSystem(@RequestParam("dataSourceParam") String dataSourceParam) {
        log.info("enter DigitalSystemController.updateDigitalSystem()");

        DigitalSystemEntity entity;
        try {
            entity = this.objectMapper.readValue(dataSourceParam, DigitalSystemEntity.class);
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.DATA_INVALID, dataSourceParam);
        }

        this.digitalSystemService.updateDigitalSystem(entity);

        return APIResponse.success();
    }

    @Operation(summary = "测试连接")
    @PostMapping("/testConnect")
    public APIResponse<Object> testConnect(@RequestBody DigitalSystemEntity entity) {
        log.info("enter DigitalSystemController.testConnect()");

        return APIResponse.success(this.digitalSystemService.testConnect(entity));
    }
}
