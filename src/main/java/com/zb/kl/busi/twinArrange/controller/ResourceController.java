package com.zb.kl.busi.twinArrange.controller;

import com.zb.kl.busi.twinArrange.service.IResourceService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 *
 * @author 辅助函数和方法
 * @since 2024-02-01
 */
@Slf4j
@Api(value = "辅助函数和方法",tags = "辅助函数和方法")
@RestController
@RequestMapping("/resource")
public class ResourceController {


    @Autowired
    private IResourceService resourceService;


    @ApiOperation(value = "辅助方法", notes = "辅助方法")
    @GetMapping(path = "/functionList")
    public Object functionList() {

        return APIResponse.success(resourceService.functionList());
    }

    @ApiOperation(value = "辅助资源", notes = "辅助资源")
    @GetMapping(path = "/resourceList")
    public Object resourceList() {

        return APIResponse.success(resourceService.resourceList());
    }

    @ApiOperation(value = "辅助资源的元数据", notes = "辅助资源的元数据")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "resourceName", value = "模型主键id", dataType = "String", required = true, example = "10")
    })
    @GetMapping(path = "/resource/selfMetadata")
    public Object resourceSelfMetadata(String resourceName) {

        return APIResponse.success(resourceService.resourceSelfMetadata(resourceName));
    }
}
