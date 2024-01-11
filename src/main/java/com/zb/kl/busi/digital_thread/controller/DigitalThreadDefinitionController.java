package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.busi.digital_thread.entity.DigitalThreadDefinitionEntity;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadDefinitionService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * @author: guo hao
 * @date: 2024/1/10 11:27
 * @description: 数字线程定义 controller
 */
@Slf4j
@Api(tags = "数字线程")
@RestController
@RequestMapping("/digitalThread/{projectCode}")
@RequiredArgsConstructor
public class DigitalThreadDefinitionController {

    private final IDigitalThreadDefinitionService digitalThreadDefinitionService;

    @ApiOperation(value = "数字线程编排")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "pageNo", value = "当前页", required = true, paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageSize", value = "页面大小", required = true, paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "searchVal", value = "查询内容", required = true, paramType = "query", dataType = "String")
    })
    @GetMapping("/listPage")
    public APIResponse<PageInfo<DigitalThreadDefinitionEntity>> listPage(@PathVariable Long projectCode,
                                                                         @RequestParam("pageNo") Long pageNo,
                                                                         @RequestParam("pageSize") Long pageSize,
                                                                         @RequestParam("searchVal") String searchVal) {
        log.info("enter DigitalThreadDefinitionController.listPage()");

        return APIResponse.success(this.digitalThreadDefinitionService.listPage(pageNo, pageSize, searchVal));
    }

    @ApiOperation(value = "创建数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "name", value = "名称", required = true, paramType = "query", dataType = "name")
    })
    @PostMapping("/add")
    public APIResponse<Object> add(@PathVariable Long projectCode,
                                   @RequestParam("name") String name) {
        log.info("enter DigitalThreadDefinitionController.add()");

        this.digitalThreadDefinitionService.add(projectCode, name);

        return APIResponse.success();
    }

}
