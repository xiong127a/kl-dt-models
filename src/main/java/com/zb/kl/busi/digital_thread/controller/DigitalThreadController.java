package com.zb.kl.busi.digital_thread.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadLogEntity;
import com.zb.kl.busi.digital_thread.enums.ExecutionTypeEnum;
import com.zb.kl.busi.digital_thread.enums.LineStateEnum;
import com.zb.kl.busi.digital_thread.enums.RunningStateEnum;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadService;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadInfoVo;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.util.CodeGenerateUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/1/10 11:27
 * @description: 数字线程 controller
 */
@Slf4j
@Api(tags = "数字线程")
@RestController
@RequestMapping("/digitalThread/{projectCode}")
@RequiredArgsConstructor
public class DigitalThreadController {

    private final IDigitalThreadService digitalThreadService;

    @ApiOperation(value = "数字线程编排")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "项目 code", paramType = "path", dataType = "Long"),
            @ApiImplicitParam(name = "pageNo", value = "当前页", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageSize", value = "页面大小", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "searchVal", value = "查询内容", paramType = "query", dataType = "String")
    })
    @GetMapping("/listDigitalThreadPage")
    public APIResponse<PageInfo<DigitalThreadEntity>> listDigitalThreadPage(@PathVariable Long projectCode,
                                                                            @RequestParam("pageNo") Long currentPage,
                                                                            @RequestParam("pageSize") Long pageSize,
                                                                            @RequestParam(value = "searchVal", required = false) String searchVal) {
        log.info("enter DigitalThreadController.listDigitalThreadPage()");

        return APIResponse.success(this.digitalThreadService.listDigitalThreadPage(projectCode, currentPage, pageSize, searchVal));
    }

    @ApiOperation(value = "数字线程详情")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "项目 code", paramType = "path", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "code", paramType = "query", dataType = "Long"),
    })
    @GetMapping("/getDigitalThread/{code}")
    public APIResponse<DigitalThreadInfoVo> getDigitalThread(@PathVariable Long projectCode,
                                                @PathVariable Long code) {
        log.info("enter DigitalThreadController.getDigitalThread()");

        return APIResponse.success(this.digitalThreadService.getDigitalThread(projectCode, code));
    }

    @ApiOperation(value = "数字线程列表")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "项目 code", paramType = "path", dataType = "Long"),
            @ApiImplicitParam(name = "name", value = "数字线程名称", paramType = "query", dataType = "String"),
    })
    @GetMapping("/listDigitalThread")
    public APIResponse<List<DigitalThreadVo>> listDigitalThread(@PathVariable Long projectCode,
                                               @RequestParam(value = "name", required = false) String name) {
        log.info("enter DigitalThreadController.listDigitalThread()");

        return APIResponse.success(this.digitalThreadService.listDigitalThread(projectCode, name));
    }

    @ApiOperation(value = "创建数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "项目 code", paramType = "path", dataType = "Long"),
            @ApiImplicitParam(name = "name", value = "名称", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "taskDefinitionJson", value = "任务定义 json", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "taskRelationJson", value = "任务关系 json", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "locations", value = "任务节点位置信息 json", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "executionType", value = "执行类型", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "timeout", value = "超时时间", paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "globalParams", value = "全局参数", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "otherParamsJson", value = "其它参数 json", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "description", value = "描述", paramType = "query", dataType = "String")
    })
    @PutMapping("/addDigitalThread")
    public APIResponse<Object> addDigitalThread(@PathVariable Long projectCode,
                                   @RequestParam("name") String name,
                                   @RequestParam("taskDefinitionJson") String taskDefinitionJson,
                                   @RequestParam("taskRelationJson") String taskRelationJson,
                                   @RequestParam("locations") String locations,
                                   @RequestParam(value = "executionType", required = false) ExecutionTypeEnum executionType,
                                   @RequestParam(value = "timeout", required = false) Integer timeout,
                                   @RequestParam(value = "globalParams", required = false) String globalParams,
                                   @RequestParam(value = "otherParamsJson", required = false) String otherParamsJson,
                                   @RequestParam(value = "description", required = false) String description) {
        log.info("enter DigitalThreadController.addDigitalThread()");

        this.digitalThreadService.addDigitalThread(projectCode, name, taskDefinitionJson, taskRelationJson, locations,
                executionType, timeout, globalParams, otherParamsJson, description);

        return APIResponse.success();
    }

    @ApiOperation(value = "删除数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "项目 code", paramType = "path", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "code", paramType = "path", dataType = "Long")
    })
    @DeleteMapping("/deleteDigitalThread/{code}")
    public APIResponse<Object> deleteDigitalThread(@PathVariable Long projectCode,
                                                   @PathVariable Long code) {
        log.info("enter DigitalThreadController.deleteDigitalThread() projectCode = {} code = {}", projectCode, code);

        this.digitalThreadService.deleteDigitalThread(projectCode, code);

        return APIResponse.success();
    }

    @ApiOperation(value = "更新数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "项目 code", paramType = "path", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "code", paramType = "path", dataType = "Long"),
            @ApiImplicitParam(name = "name", value = "名称", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "taskDefinitionJson", value = "任务定义 json", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "taskRelationJson", value = "任务关系 json", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "locations", value = "任务节点位置信息 json", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "executionType", value = "执行类型", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "timeout", value = "超时时间", paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "globalParams", value = "全局参数", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "otherParamsJson", value = "其它参数 json", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "description", value = "描述", paramType = "query", dataType = "String")
    })
    @PutMapping("/updateDigitalThread/{code}")
    public APIResponse<Object> updateDigitalThread(@PathVariable Long projectCode,
                                                @PathVariable Long code,
                                                @RequestParam("name") String name,
                                                @RequestParam("taskDefinitionJson") String taskDefinitionJson,
                                                @RequestParam("taskRelationJson") String taskRelationJson,
                                                @RequestParam("locations") String locations,
                                                @RequestParam(value = "executionType", required = false) ExecutionTypeEnum executionType,
                                                @RequestParam(value = "timeout", required = false) Integer timeout,
                                                @RequestParam(value = "globalParams", required = false) String globalParams,
                                                @RequestParam(value = "otherParamsJson", required = false) String otherParamsJson,
                                                @RequestParam(value = "description", required = false) String description) {
        log.info("enter DigitalThreadController.updateDigitalThread()");

        this.digitalThreadService.updateDigitalThread(projectCode, code, name, taskDefinitionJson, taskRelationJson, locations,
                executionType, timeout, globalParams, otherParamsJson, description);

        return APIResponse.success();
    }

    @ApiOperation(value = "发布/撤销数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "项目 code", paramType = "path", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "code", paramType = "path", dataType = "Long"),
            @ApiImplicitParam(name = "releaseState", value = "发布/撤销状态", paramType = "query", dataType = "String")
    })
    @PostMapping("/release/{code}")
    public APIResponse<Object> releaseDigitalThread(@PathVariable Long projectCode,
                                                    @PathVariable Long code,
                                                    @RequestParam("releaseState") LineStateEnum releaseState) {
        log.info("enter DigitalThreadController.releaseDigitalThread()");

        switch (releaseState) {
            case ON_LINE:
                this.digitalThreadService.releaseDigitalThread(projectCode, code);
                break;
            case OFF_LINE:
                this.digitalThreadService.revokeDigitalThread(projectCode, code);
                break;
            default:
                throw new GlobalException(ResponseEnum.DATA_INVALID, releaseState);
        }

        return APIResponse.success();
    }

    @ApiOperation(value = "上线/暂停/下线/重跑/数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "项目 code", paramType = "path", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "code", paramType = "path", dataType = "Long"),
            @ApiImplicitParam(name = "releaseState", value = "发布/撤销状态", paramType = "query", dataType = "String")
    })
    @PostMapping("/running/{code}")
    public APIResponse<Object> runningDigitalThread(@PathVariable Long projectCode,
                                                    @PathVariable Long code,
                                                    @RequestParam("runningState") RunningStateEnum runningState) {
        log.info("enter DigitalThreadController.runningDigitalThread()");

        switch (runningState) {
            case OFFLINE:
                this.digitalThreadService.offlineDigitalThread(projectCode, code);
                break;
            case RUNNING:
                this.digitalThreadService.onlineDigitalThread(projectCode, code);
                break;
            default:
                throw new GlobalException(ResponseEnum.DATA_INVALID, runningState);
        }

        return APIResponse.success();
    }

    @PostMapping("/test")
    public APIResponse<Object> test(@PathVariable Long projectCode,
                                    @RequestParam("json") String json) throws JsonProcessingException {
        DigitalThreadEntity entity = new DigitalThreadEntity();
        entity.setCode(CodeGenerateUtil.getInstance().genCode());
        this.digitalThreadService.save(DigitalThreadLogEntity.builder().code(CodeGenerateUtil.getInstance().genCode()).build());
        return APIResponse.success();
    }

}
