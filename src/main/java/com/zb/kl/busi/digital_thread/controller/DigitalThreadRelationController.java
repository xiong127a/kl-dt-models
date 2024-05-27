package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.busi.digital_thread.service.IDigitalThreadRelationService;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadRelationVo;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/1/23 17:33
 * @description: 数字线程关系 controller
 */
@Slf4j
@Api(tags = "数字线程关系")
@RestController
@RequestMapping("/digitalThreadRelation")
@RequiredArgsConstructor
public class DigitalThreadRelationController {

    private final IDigitalThreadRelationService digitalThreadRelationService;

    @ApiOperation(value = "数字线程列表")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "digitalThreadName", value = "数字线程名称", paramType = "query", dataType = "String")
    })
    @PostMapping("/listDigitalThreadRelation")
    public APIResponse<List<DigitalThreadRelationVo>> listDigitalThreadRelation(@RequestParam("projectCode") Long projectCode,
                                                                                @RequestParam(value = "digitalThreadName", required = false) String digitalThreadName) {
        log.info("enter DigitalThreadRelationController.listDigitalThreadRelation()");

        return APIResponse.success(this.digitalThreadRelationService.listDigitalThreadRelation(projectCode, digitalThreadName));
    }

    @ApiOperation(value = "数字线程关系")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long")
    })
    @PostMapping("/getDigitalThreadRelation")
    public APIResponse<Map<String, Object>> getDigitalThreadRelation(@RequestParam("projectCode") Long projectCode) {
        log.info("enter DigitalThreadRelationController.getDigitalThreadRelation()");

        return APIResponse.success(this.digitalThreadRelationService.getDigitalThreadRelation(projectCode));
    }
}
