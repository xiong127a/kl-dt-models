package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.busi.digital_thread.service.IDigitalThreadRelationService;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadRelationVo;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "数字线程关系")
@RestController
@RequestMapping("/digitalThreadRelation")
@RequiredArgsConstructor
public class DigitalThreadRelationController {

    private final IDigitalThreadRelationService digitalThreadRelationService;

    @Operation(
            summary = "数字线程列表",
            description = "数字线程列表",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = true),
                    @Parameter(name = "digitalThreadName", description = "数字线程名称", required = false)
            }
    )
    @PostMapping("/listDigitalThreadRelation")
    public APIResponse<List<DigitalThreadRelationVo>> listDigitalThreadRelation(@RequestParam("projectCode") Long projectCode,
                                                                                @RequestParam(value = "digitalThreadName", required = false) String digitalThreadName) {
        log.info("enter DigitalThreadRelationController.listDigitalThreadRelation()");

        return APIResponse.success(this.digitalThreadRelationService.listDigitalThreadRelation(projectCode, digitalThreadName));
    }

    @Operation(
            summary = "数字线程关系",
            description = "数字线程关系",
            parameters = {
                    @Parameter(name = "projectCode", description = "孪生能力中心 code", required = true)
            }
    )
    @PostMapping("/getDigitalThreadRelation")
    public APIResponse<Map<String, Object>> getDigitalThreadRelation(@RequestParam("projectCode") Long projectCode) {
        log.info("enter DigitalThreadRelationController.getDigitalThreadRelation()");

        return APIResponse.success(this.digitalThreadRelationService.getDigitalThreadRelation(projectCode));
    }
}
