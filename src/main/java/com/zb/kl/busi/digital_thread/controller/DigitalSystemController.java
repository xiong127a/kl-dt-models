package com.zb.kl.busi.digital_thread.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.digital_thread.entity.DigitalSystemEntity;
import com.zb.kl.busi.digital_thread.service.IDigitalSystemService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.exception.GlobalException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: guo hao
 * @date: 2024/2/22 18:01
 * @description: digital system controller
 */
@Slf4j
@Api(tags = "数字系统")
@RestController
@RequestMapping("/digitalSystem")
@RequiredArgsConstructor
public class DigitalSystemController {

    private final IDigitalSystemService digitalSystemService;

    private final ObjectMapper objectMapper;

    @ApiOperation(value = "数字系统列表-分页")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "currentPage", value = "当前页（默认 1）", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageSize", value = "页面大小（默认 10）", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "searchVal", value = "查询内容", paramType = "query", dataType = "String")
    })
    @GetMapping("/listDigitalSystemPage")
    public APIResponse<PageInfo<DigitalSystemEntity>> listDigitalSystemPage(@RequestParam("currentPage") Long currentPage,
                                                                            @RequestParam("pageSize") Long pageSize,
                                                                            @RequestParam("searchVal") String searchVal) {
        log.info("enter DigitalSystemController.listDigitalSystemPage()");

        DigitalSystemEntity entity = DigitalSystemEntity.builder()
                .currentPage(currentPage)
                .pageSize(pageSize)
                .searchVal(searchVal).build();

        return APIResponse.success(this.digitalSystemService.listDigitalSystemPage(entity));
    }

    @ApiOperation(value = "数字系统详情")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "id", value = "数字系统 id", paramType = "query", dataType = "Long")
    })
    @GetMapping("/getDigitalSystem")
    public APIResponse<DigitalSystemEntity> getDigitalSystem(@RequestParam("id") Long id) {
        log.info("enter DigitalSystemController.getDigitalSystem()");

        return APIResponse.success(this.digitalSystemService.getDigitalSystem(id));
    }

    @ApiOperation(value = "新增数字系统")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "dataSourceParam", value = "数字系统定义", paramType = "query", dataType = "String")
    })
    @GetMapping("/addDigitalSystem")
    public APIResponse<DigitalSystemEntity> addDigitalSystem(@RequestParam("dataSourceParam") String dataSourceParam) {
        log.info("enter DigitalSystemController.addDigitalSystem()");

        DigitalSystemEntity entity;
        try {
            entity = this.objectMapper.readValue(dataSourceParam, DigitalSystemEntity.class);
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.DATA_INVALID, dataSourceParam);
        }

        this.digitalSystemService.addDigitalSystem(entity);

        return APIResponse.success();
    }

    @ApiOperation(value = "删除数字系统")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "id", value = "数字系统 id", paramType = "query", dataType = "Long")
    })
    @GetMapping("/deleteDigitalSystem")
    public APIResponse<DigitalSystemEntity> deleteDigitalSystem(@RequestParam("id") Long id) {
        log.info("enter DigitalSystemController.deleteDigitalSystem()");

        this.digitalSystemService.deleteDigitalSystem(id);

        return APIResponse.success();
    }

    @ApiOperation(value = "更新数字系统")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "dataSourceParam", value = "数字系统定义", paramType = "query", dataType = "String")
    })
    @GetMapping("/updateDigitalSystem")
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

    @ApiOperation(value = "测试连接")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "dataSourceParam", value = "数字系统定义", paramType = "query", dataType = "String")
    })
    @GetMapping("/testConnect")
    public APIResponse<Object> testConnect(@RequestParam("dataSourceParam") String dataSourceParam) {
        log.info("enter DigitalSystemController.testConnect()");

        DigitalSystemEntity entity;
        try {
            entity = this.objectMapper.readValue(dataSourceParam, DigitalSystemEntity.class);
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.DATA_INVALID, dataSourceParam);
        }

        return APIResponse.success(this.digitalSystemService.testConnect(entity));
    }
}
