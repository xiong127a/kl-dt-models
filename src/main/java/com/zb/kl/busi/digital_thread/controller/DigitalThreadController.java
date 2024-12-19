package com.zb.kl.busi.digital_thread.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.zb.kl.busi.digital_thread.dto.DigitalThreadEntityDTO;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import com.zb.kl.busi.digital_thread.entity.TaskEntity;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadService;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadInfoVo;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.enums.ExecutionTypeEnum;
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
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author: guo hao
 * @date: 2024/1/10 11:27
 * @description: 数字线程 controller
 */
@Slf4j
@Api(tags = "数字线程编排")
@RestController
@RequestMapping("/digitalThread")
@RequiredArgsConstructor
public class DigitalThreadController {

    private final IDigitalThreadService digitalThreadService;

    @ApiOperation(value = "数字线程分页列表")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageNo", value = "当前页", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageSize", value = "页面大小", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "searchVal", value = "数字线程名称", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "belongEntityCode", value = "所属实体code", paramType = "query", dataType = "String")
    })
    @PostMapping("/listDigitalThreadPage")
    public APIResponse<PageInfo<DigitalThreadEntity>> listDigitalThreadPage(@RequestParam(value = "projectCode", required = false) Long projectCode,
                                                                            @RequestParam("pageNo") Long pageNo,
                                                                            @RequestParam("pageSize") Long pageSize,
                                                                            @RequestParam(value = "searchVal", required = false) String digitalThreadName,
                                                                            @RequestParam(value = "belongEntityCode", required = false) String belongEntityCode) {
        log.info("enter DigitalThreadController.listDigitalThreadPage()");

        return APIResponse.success(this.digitalThreadService.listDigitalThreadPage(projectCode, pageNo, pageSize, digitalThreadName, belongEntityCode));
    }

    @ApiOperation(value = "数字线程分页列表V2")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageNo", value = "当前页", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "pageSize", value = "页面大小", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "searchVal", value = "查询条件,", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "belongEntityCode", value = "所属实体code", paramType = "query", dataType = "String")
    })
    @PostMapping("/listDigitalThreadPageV2")
    public APIResponse<PageInfo<DigitalThreadEntity>> listDigitalThreadPageV2(@RequestParam(value = "projectCode", required = false) Long projectCode,
                                                                            @RequestParam("pageNo") Long pageNo,
                                                                            @RequestParam("pageSize") Long pageSize,
                                                                            @RequestParam(value = "searchVal", required = false) String digitalThreadName,
                                                                            @RequestParam(value = "belongEntityCode", required = false) String belongEntityCode) {
        log.info("enter DigitalThreadController.listDigitalThreadPageV2()");

        return APIResponse.success(this.digitalThreadService.listDigitalThreadPage(projectCode, pageNo, pageSize, digitalThreadName, belongEntityCode));
    }

    @ApiOperation(value = "数字线程列表,不分页")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "digitalThreadName", value = "数字线程名称", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "belongEntityCode", value = "所属实体code", paramType = "query", dataType = "String")
    })
    @PostMapping("/getDigitalThreadList")
    public APIResponse<List<DigitalThreadEntity>> getDigitalThreadList(@RequestParam(value = "projectCode", required = false) Long projectCode,
                                                                            @RequestParam(value = "digitalThreadName", required = false) String digitalThreadName,
                                                                            @RequestParam(value = "belongEntityCode", required = false) String belongEntityCode) {
        log.info("enter DigitalThreadController.getDigitalThreadList()");
        return APIResponse.success(this.digitalThreadService.getDigitalThreadList(projectCode, digitalThreadName, belongEntityCode));
    }

    @ApiOperation(value = "数字线程列表,不分页,按前端要求格式化后的")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "digitalThreadName", value = "数字线程名称", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "belongEntityCode", value = "所属实体code", paramType = "query", dataType = "String")
    })
    @PostMapping("/getDigitalThreadListV2")
    public APIResponse<List<DigitalThreadEntityDTO>> getDigitalThreadListV2(@RequestParam(value = "projectCode", required = false) Long projectCode,
                                                                            @RequestParam(value = "digitalThreadName", required = false) String digitalThreadName,
                                                                            @RequestParam(value = "belongEntityCode", required = false) String belongEntityCode) {
        log.info("enter DigitalThreadController.getDigitalThreadListV2()");
        return APIResponse.success(this.digitalThreadService.getDigitalThreadListV2(projectCode, digitalThreadName, belongEntityCode));
    }

    @ApiOperation(value = "数字线程详情")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "code", paramType = "query", dataType = "Long"),
    })
    @PostMapping("/getDigitalThread")
    public APIResponse<DigitalThreadInfoVo> getDigitalThread(@RequestParam("projectCode") Long projectCode,
                                                             @RequestParam("code") Long code) {
        log.info("enter DigitalThreadController.getDigitalThread()");

        DigitalThreadInfoVo digitalThreadInfoVo = this.digitalThreadService.getDigitalThread(projectCode, code);
        List<TaskEntity> tasks = digitalThreadInfoVo.getTasks();

        for (TaskEntity task : tasks) {
            /**
             * 数据源类型时，需要将nodeType和taskType的值反一下,nodeType是具体的数据源类型,如Mysql、KAFKA等,前端用taskTYpe展示的
             * 因为多分那就写了一种类型的插件:DIGITALSYSTEM,而前端又是通过taskType判断的
             */
            if ("DIGITALSYSTEM".equalsIgnoreCase(task.getTaskType())){
                String taskType = task.getTaskType();
                String nodeType = task.getNodeType();
                task.setTaskType(nodeType);
                task.setNodeType(taskType);
            }

        }
        return APIResponse.success(digitalThreadInfoVo);
    }

    @ApiOperation(value = "数字线程列表")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "calculateCenterId", value = "孪生计算中心 id", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "name", value = "数字线程名称", paramType = "query", dataType = "String"),
    })
    @PostMapping("/listDigitalThread")
    public APIResponse<List<DigitalThreadVo>> listDigitalThread(@RequestParam(value = "calculateCenterId", required = false) Long calculateCenterId,
                                                                @RequestParam(value = "abilityCenterId", required = false) Long abilityCenterId,
                                                                @RequestParam(value = "name", required = false) String name) {
        log.info("enter DigitalThreadController.listDigitalThread()");

        return APIResponse.success(this.digitalThreadService.listDigitalThread(calculateCenterId, abilityCenterId, name));
    }

    @ApiOperation(value = "创建数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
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
    @PostMapping("/addDigitalThread")
    public APIResponse<Object> addDigitalThread(@RequestParam("projectCode") Long projectCode,
                                   @RequestParam("name") String name,
                                   @RequestParam(value = "belongEntityId", required = false) String belongEntityId,
                                   @RequestParam(value = "belongEntityCode", required = false) String belongEntityCode,
                                   @RequestParam("taskDefinitionJson") String taskDefinitionJson,
                                   @RequestParam("taskRelationJson") String taskRelationJson,
                                   @RequestParam("locations") String locations,
                                   @RequestParam(value = "executionType", required = false) ExecutionTypeEnum executionType,
                                   @RequestParam(value = "timeout", required = false) Integer timeout,
                                   @RequestParam(value = "globalParams", required = false) String globalParams,
                                   @RequestParam(value = "otherParamsJson", required = false) String otherParamsJson,
                                   @RequestParam(value = "description", required = false) String description) {
        log.info("enter DigitalThreadController.addDigitalThread()");

        return this.digitalThreadService.addDigitalThread(projectCode, name, belongEntityId, belongEntityCode, taskDefinitionJson, taskRelationJson, locations,
                executionType, timeout, globalParams, otherParamsJson, description);

    }

    @ApiOperation(value = "删除数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "code", value = "code", paramType = "query", dataType = "Long")
    })
    @PostMapping("/deleteDigitalThread")
    public APIResponse<Object> deleteDigitalThread(@RequestParam("projectCode") Long projectCode,
                                                   @RequestParam("code") Long code) {
        log.info("enter DigitalThreadController.deleteDigitalThread() projectCode = {} code = {}", projectCode, code);

        this.digitalThreadService.deleteDigitalThread(projectCode, code);

        return APIResponse.success();
    }

    @ApiOperation(value = "批量删除数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "codes", value = "codes（逗号隔开）", paramType = "query", dataType = "String")
    })
    @PostMapping("/batchDeleteDigitalThread")
    public APIResponse<Object> batchDeleteDigitalThread(@RequestParam("projectCode") Long projectCode,
                                                      @RequestParam("codes") String codes) {
        log.info("enter DigitalThreadController.batchDeleteDigitalThread()");

        this.digitalThreadService.batchDeleteDigitalThread(projectCode, codes);

        return APIResponse.success();
    }

    @ApiOperation(value = "更新数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "belongEntityId", value = "所属实体id", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "belongEntityCode", value = "所属实体编码", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "code", value = "数字线程 code", paramType = "query", dataType = "Long"),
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
    @PostMapping("/updateDigitalThread")
    public APIResponse<Object> updateDigitalThread(@RequestParam("projectCode") Long projectCode,
                                                @RequestParam(value = "belongEntityId" ,required = false) String belongEntityId,
                                                @RequestParam(value = "belongEntityCode" ,required = false) String belongEntityCode,
                                                @RequestParam("code") Long code,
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

        this.digitalThreadService.updateDigitalThread(projectCode, belongEntityId, belongEntityCode, code, name, taskDefinitionJson, taskRelationJson, locations,
                executionType, timeout, globalParams, otherParamsJson, description);

        return APIResponse.success();
    }

    @ApiOperation(value = "批量复制数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "codes", value = "codes（逗号隔开）", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "targetProjectCode", value = "目标孪生能力中心 code", paramType = "query", dataType = "Long")
    })
    @PostMapping("/batchCopyDigitalThread")
    public APIResponse<Object> batchCopyDigitalThread(@RequestParam("projectCode") Long projectCode,
                                         @RequestParam("codes") String codes,
                                         @RequestParam("targetProjectCode") Long targetProjectCode) {
        log.info("enter DigitalThreadController.batchCopyDigitalThread()");

        this.digitalThreadService.batchCopyDigitalThread(projectCode, codes, targetProjectCode);

        return APIResponse.success();
    }

    @ApiOperation(value = "导出数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "codes", value = "codes（逗号隔开）", paramType = "query", dataType = "String")
    })
    @PostMapping("/exportDigitalThread")
    public APIResponse<Object> exportDigitalThread(@RequestParam("projectCode") Long projectCode,
                                                   @RequestParam("codes") String codes,
                                                   HttpServletResponse response) {
        log.info("enter DigitalThreadController.exportDigitalThread()");

        this.digitalThreadService.exportDigitalThread(projectCode, codes, response);

        return APIResponse.success();
    }

    @ApiOperation(value = "导入数字线程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "projectCode", value = "孪生能力中心 code", paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "file", value = "文件", paramType = "query", dataType = "MultipartFile")
    })
    @PostMapping("/importDigitalThread")
    public APIResponse<Object> importDigitalThread(@RequestParam("projectCode") Long projectCode,
                                                   @RequestParam("file") MultipartFile file) {
        log.info("enter DigitalThreadController.importDigitalThread()");

        this.digitalThreadService.importDigitalThread(projectCode, file);

        return APIResponse.success();
    }

    @ApiOperation(value = "孪生体树")
    @PostMapping("/twinBodyTree")
    public APIResponse<Object> twinBodyTree(@RequestParam("projectCode") Long projectCode) {
        log.info("enter DigitalThreadController.twinBodyTree():projectCode:{}", projectCode);

        return APIResponse.success(this.digitalThreadService.twinBodyTree(projectCode));
    }

    @PostMapping("/test")
    public APIResponse<Object> test(@RequestParam("json") String json) throws JsonProcessingException {
        Set<Long> codes = new HashSet<>();
        codes.add(111L);
        Set<String> names = new HashSet<>();
        names.add("aaa");
        this.digitalThreadService.list(new LambdaQueryWrapper<DigitalThreadEntity>()
                        .and(a -> {
                            a.in(DigitalThreadEntity::getCode, codes)
                                    .eq(DigitalThreadEntity::getVersion, 1);
                        }).or(b -> {
                            b.in(DigitalThreadEntity::getName, names)
                                    .eq(DigitalThreadEntity::getVersion, 1);
                        }));
        return APIResponse.success();
    }

}
