package com.zb.kl.busi.digital_thread.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.norinrd.interfaces.dto.UserDto;
import com.zb.kl.busi.digital_thread.dto.DigitalThreadStartDTO;
import com.zb.kl.busi.digital_thread.entity.*;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadService;
import com.zb.kl.busi.digital_thread.vo.*;
import com.zb.kl.busi.digitaltwin.dto.DigitalTwinDefine;
import com.zb.kl.busi.digitaltwin.dto.DigitalTwinParameters;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinServiceService;
import com.zb.kl.common.*;
import com.zb.kl.common.enums.*;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.kldtcommons.enums.*;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadInstanceMapper;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadMapper;
import com.zb.kl.busi.digital_thread.mapper.TaskMapper;
import com.zb.kl.busi.digital_thread.service.IExecutorService;
import com.zb.kl.busi.digital_thread.service.ITaskInstanceService;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.enums.ComplementDependentMode;
import com.zb.kl.kldtcommons.enums.ExecutionOrder;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtcommons.utils.RedisUtil;
import com.zb.kl.util.DateTimeUtil;
import com.zb.kl.util.UserUtil;
import com.zb.util.http.Httpclient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.Resource;
import java.util.*;

/**
 * @author: guo hao
 * @date: 2024/1/25 17:01
 * @description: 执行器 service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExecutorServiceImpl implements IExecutorService {

    private static final String DIGITAL_TWIN = "DIGITALTWIN";

    private static final String GATEWAY_INVOKE_URL = "/gateway/invoke";

    private static final String INIT_TWIN_SERVICE_BY_TWIN_CODE_URL = "/gateway/initTwinServiceByTwinCode";

    private static final String ABILITY_CODE = "abilityCode";

    private static final String PROCESS_CODE = "processCode";

    private static final String TWIN_ID = "twinId";

    private final DigitalThreadMapper digitalThreadMapper;

    private final DigitalThreadInstanceMapper digitalThreadInstanceMapper;

    private final TaskMapper taskMapper;

    private final IDigitalThreadService digitalThreadService;

    private final ITaskInstanceService taskInstanceService;

    private final IDigitalTwinServiceService iDigitalTwinServiceService;

    private final RestTemplateBuilder restTemplateBuilder;

    private final ObjectMapper objectMapper;

    @Resource
    private CommonInterface commonInterface;

    @Value("${app.http.builder-release-digital-thread-url}")
    private String releaseDigitalThreadUrl;
    @Value("${app.http.builder-revoke-digital-thread-url}")
    private String revokeDigitalThreadUrl;
    @Value("${app.http.builder-online-digital-thread-url}")
    private String onlineDigitalThreadUrl;
    @Value("${app.http.dolphin-start-process-url}")
    private String startDigitalThreadUrl;
    @Value("${app.http.builder-offline-digital-thread-url}")
    private String offlineDigitalThreadUrl;
    @Value("${app.http.builder-init-twin-service-by-twin-code-url}")
    private String initTwinServiceUrl;

    //网关服务器IP
    @Value("${app.http.gatewayURL}")
    private String gatewayURL;
    //执行引擎服务端口号
    @Value("${app.port.kl-dt-engine}")
    private String klDtEnginePort;
    @Value("${app.dolphin.token}")
    private String dolphinToken;

    /**
     * 发布：
     * 调刘成接口构建孪生体
     * @param projectCode
     * @param digitalThreadCode
     */
    @Override
    public void releaseDigitalThread(Long projectCode, Long digitalThreadCode) {
        log.info("enter DigitalThreadServiceImpl.releaseDigitalThread() projectCode = {} digitalThreadCode = {}", projectCode, digitalThreadCode);

        UserDto user = UserUtil.getUser();

        DigitalThreadInfoVo digitalThread = this.digitalThreadService.getDigitalThread(projectCode, digitalThreadCode);

        DigitalThreadEntity entity = digitalThread.getDigitalThread();

        if (LineStateEnum.ON_LINE.equals(entity.getReleaseState())) {
            return;
        }

        RestTemplate restTemplate;
        try {
            restTemplate = this.restTemplateBuilder.build();

            String relationJson;
            String taskDefinitionJson;
            try {
                relationJson = this.objectMapper.writeValueAsString(digitalThread.getRelations());
                taskDefinitionJson = this.objectMapper.writeValueAsString(digitalThread.getTasks());
            } catch (Exception e) {
                log.error("Failed to serialize digital-thread-task-relation or tasks!", e);
                throw new GlobalException(ResponseEnum.DATA_INVALID, e, entity.getName());
            }

            //1.调刘成接口构建孪生体
            DigitalThreadDefinitionRequest request = DigitalThreadDefinitionRequest.builder()
                    .userId(Long.valueOf(user.getUserId()))
                    .username(user.getNickName())
                    .projectCode(entity.getProjectCode())
                    .belongEntityCode(entity.getBelongEntityCode())
                    .digitalThreadCode(entity.getCode())
                    .digitalThreadVersion(entity.getVersion())
                    .timeout(entity.getTimeout())
                    .name(entity.getName())
                    .taskDefinitionJson(taskDefinitionJson)
                    .relationJson(relationJson)
                    .locations(entity.getLocations())
                    .executionType(entity.getExecutionType())
                    .globalParams(entity.getGlobalParams())
                    .description(entity.getDescription())
                    .build();
            APIResponse response = restTemplate.postForObject(this.releaseDigitalThreadUrl, request, APIResponse.class);
            if (ObjectUtils.isEmpty(response) || response.getFailed()) {
                throw new GlobalException(ResponseEnum.DIGITAL_THREAD_RELEASE_FAILURE, entity.getName());
            }
        } catch (GlobalException e) {
            log.error("构建孪生体接口异常,url={},e={}", releaseDigitalThreadUrl, e);
            throw e;
        } catch (Exception e) {
            log.error("构建孪生体接口异常,url={},e={}", releaseDigitalThreadUrl, e);
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_RELEASE_FAILURE, entity.getName(), e);
        }

        entity.setReleaseState(LineStateEnum.ON_LINE);

        this.digitalThreadMapper.updateById(entity);
    }

    /**
     * 初始化孪生体服务：查找任务节点是孪生体的，创建孪生体服务
     * @param digitalThreadEntity
     */
    private Response<Object> initTwinService(DigitalThreadEntity digitalThreadEntity) {
        try {
            //项目code
            Long projectCode = digitalThreadEntity.getProjectCode();
            //数字线程code
            Long digitalThreadCode = digitalThreadEntity.getCode();

            //工作流信息：包括工作流定义、任务间关系、各任务节点信息
            DigitalThreadInfoVo digitalThread = this.digitalThreadService.getDigitalThread(projectCode, digitalThreadCode);

            //任务节点
            List<TaskEntity> tasksList = digitalThread.getTasks();
            // 创建一个HashSet用于存储已处理的twinCode
            Set<String> processedTwinCodes = new HashSet<>();
            for (TaskEntity taskEntity : tasksList) {
                //孪生体类型节点时启动孪生体服务
                if (DIGITAL_TWIN.equalsIgnoreCase(taskEntity.getTaskType())){
                    String taskParams = taskEntity.getTaskParams();
                    log.info("节点参数taskParams={}", JSON.toJSON(taskParams));
                    //孪生体节点参数
                    DigitalTwinParameters dtParameters = JSON.parseObject(taskParams, DigitalTwinParameters.class);
                    //孪生体节点参数
                    DigitalTwinDefine dtDefine = dtParameters.getDtDefine();
                    //孪生体信息
                    TwinningDefinition twinningDefinition = dtDefine.getTwin();
                    //孪生体id
                    String twinId = twinningDefinition.getId();
                    //孪生体编码
                    //String twinName = twinningDefinition.getName();
                    String twinCode = twinningDefinition.getCode();
                    /**
                     * 此处判断一个孪生体是否在同一个数字线程中编排过多次，编排过多次时只创建一次，不用重复创建
                     */
                    // 检查twinCode是否已经被初始化过，初始化过就进行下一个节点
                    if (processedTwinCodes.contains(twinCode)) {
                        continue;
                    }
                    processedTwinCodes.add(twinCode);


                    try {
                        /**
                         * 网关调用
                         * 入参={"twinId":"da1d10eadf5948fd9cabb8d0340c4210_12771259453344","method":"kunlun/digitalTwin/create","requestType":"POST","port":"7667","processCode":1174294953024,"params":"{\"twinId\":\"da1d10eadf5948fd9cabb8d0340c4210_12771259453344\",\"center\":12771259453344,\"abilityId\":12771259453344,\"flowId\":1174294953024}","flowId":1174294953024}
                         * 结果={"msg":"请求成功！","code":0,"data":"{\"code\":100000,\"message\":\"Digital twin enabled completed !\"}","success":true,"failed":false}
                         */
                        String url = gatewayURL + GATEWAY_INVOKE_URL;
                        RequestParamDto requestParamDto = RequestParamDto.builder()
                                .abilityCode(digitalThreadEntity.getProjectCode())
                                .processCode(digitalThreadCode)
                                .twinId(twinId)
                                .twinCode(twinCode)
                                .port("7667")
                                .method("kunlun/digitalTwin/create")
                                .requestType("POST")
                                .build();

                        Map methodParam = new HashMap();
                        methodParam.put(ABILITY_CODE, projectCode);
                        methodParam.put(PROCESS_CODE, digitalThreadCode);
                        methodParam.put(TWIN_ID, twinId);
                        requestParamDto.setParams(JSON.toJSONString(methodParam));
                        log.info("初始化孪生体服务开始,url={},入参={}", url, JSON.toJSON(requestParamDto));
                        String resultStr = HttpUtil.post(url, JSON.toJSONString(requestParamDto));
                        if (CharSequenceUtil.isNotEmpty(resultStr)) {
                            APIResponse apiResponse = JSON.parseObject(resultStr, APIResponse.class);
                            if (apiResponse.getCode() != 0) {
                                return Response.failure("调用网关服务失败,失败原因：" + apiResponse.getMsg());
                            }else{
                                Response engineResult = JSON.parseObject(apiResponse.getData().toString(), Response.class);
                                if (engineResult.getCode() != Response.COMMON_SUCCESS){
                                    return Response.failure("调用执行引擎初始化孪生体失败,失败原因：" + engineResult.getMessage());
                                }
                            }
                        }
                        log.info("初始化孪生体服务完成,出参={}", resultStr);

                    } catch (Exception e) {
                        log.error("初始化孪生体服务异常,e={}", e);
                    }
                }
            }
        } catch (Exception e) {
            log.error("initTwinService异常,e={}", e);
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_RELEASE_FAILURE, digitalThreadEntity.getName(), e);
        }
        return Response.success("初始化孪生体服务成功！");
    }

    /**
     * 使用twinCode初始化孪生体服务-通过网关
     * @param twinCode
     * @return
     */
    public Response<Object> initTwinServiceByTwinCode(String twinCode) {
        try {
            /**
             * 网关调用
             * 入参={"method":"kunlun/digitalTwin/create","requestType":"POST","port":"7667","twinCode":"1174294953024","params":"{\"twinCode\":1174294953024}"}
             * 结果={"msg":"请求成功！","code":0,"data":"{\"code\":100000,\"message\":\"Digital twin enabled completed !\"}","success":true,"failed":false}
             */
            String url = gatewayURL + INIT_TWIN_SERVICE_BY_TWIN_CODE_URL;
            RequestParamDto requestParamDto = RequestParamDto.builder()
                    .twinCode(twinCode)
                    .port("7667")
                    .method("kunlun/digitalTwin/create")
                    .requestType("POST")
                    .build();
            Map methodParam = new HashMap();
            methodParam.put("twinCode", twinCode);
            requestParamDto.setParams(JSON.toJSONString(methodParam));
            log.info("初始化孪生体服务开始,url={},入参={}", url, JSON.toJSON(requestParamDto));
            String resultStr = HttpUtil.post(url, JSON.toJSONString(requestParamDto));
            if (CharSequenceUtil.isNotEmpty(resultStr)) {
                APIResponse apiResponse = JSON.parseObject(resultStr, APIResponse.class);
                if (apiResponse.getCode() != 0) {
                    return Response.failure("调用网关服务失败,失败原因：" + apiResponse.getMsg());
                }else{
                    Response engineResult = JSON.parseObject(apiResponse.getData().toString(), Response.class);
                    if (engineResult.getCode() != Response.COMMON_SUCCESS){
                        return Response.failure("调用执行引擎初始化孪生体失败,失败原因：" + engineResult.getMessage());
                    }
                }
            }
            log.info("初始化孪生体服务完成,出参={}", resultStr);
        } catch (Exception e) {
            log.error("初始化孪生体服务异常,e={}", e);
        }
        return Response.success("初始化孪生体服务成功！");
    }

    /**
     * 使用twinCode初始化孪生体服务-不通过网关,通过builder调engine
     * @param twinCode
     * @return
     */
    @Override
    public Response<Object> initTwinServiceByTwinCodeV2(String twinCode) {
        Response<Object> response = null;
        String result = null;
        String url = null;
        try {
            url = initTwinServiceUrl + "/" + twinCode;
            result = httpclient().get(url);
            log.info("initTwinServiceByTwinCodeV2调用builder-url={},result={}", url, result);
            response = Response.failure(ResponseCode.FAILED.getCode(), "调用构建服务初始化孪生体服务失败！");
            try {
                if (StringUtils.isNotEmpty(result)) {
                    response = JSON.parseObject(result, Response.class);
                }
            } catch (Exception e) {
                log.error(response.getMessage() + e.getMessage());
                throw new GlobalException(e.getMessage());
            }
        } catch (Exception e) {
            log.info("initTwinServiceByTwinCodeV2调用builder异常-url={},result={},e={}", url, result, e);
        }
        return response;
    }

    /**
     * 销毁孪生体服务
     * @param twinCode
     * @return
     */
    public Response<Object> destroyTwinServiceByTwinCode(String twinCode) {
        try {
            /**
             * 网关调用
             * 入参={"method":"kunlun/digitalTwin/create","requestType":"POST","port":"7667","twinCode":"1174294953024","params":"{\"twinCode\":1174294953024}"}
             * 结果={"msg":"请求成功！","code":0,"data":"{\"code\":100000,\"message\":\"Digital twin enabled completed !\"}","success":true,"failed":false}
             */
            String url = gatewayURL + INIT_TWIN_SERVICE_BY_TWIN_CODE_URL;
            RequestParamDto requestParamDto = RequestParamDto.builder()
                    .twinCode(twinCode)
                    .port("7667")
                    .method("kunlun/digitalTwin/destroy")
                    .requestType("POST")
                    .build();
            Map methodParam = new HashMap();
            methodParam.put("twinCode", twinCode);
            requestParamDto.setParams(JSON.toJSONString(methodParam));
            log.info("销毁孪生体服务开始,url={},入参={}", url, JSON.toJSON(requestParamDto));
            String resultStr = HttpUtil.post(url, JSON.toJSONString(requestParamDto));
            if (CharSequenceUtil.isNotEmpty(resultStr)) {
                APIResponse apiResponse = JSON.parseObject(resultStr, APIResponse.class);
                if (apiResponse.getCode() != 0) {
                    return Response.failure("调用网关服务失败,失败原因：" + apiResponse.getMsg());
                }else{
                    Response engineResult = JSON.parseObject(apiResponse.getData().toString(), Response.class);
                    if (engineResult.getCode() != Response.COMMON_SUCCESS){
                        return Response.failure("调用执行引擎销毁孪生体失败,失败原因：" + engineResult.getMessage());
                    }
                }
            }
            log.info("销毁孪生体服务完成,出参={}", resultStr);
        } catch (Exception e) {
            log.error("销毁孪生体服务异常,e={}", e);
            return Response.failure("调用执行引擎销毁孪生体异常失败!");
        }
        return Response.success("销毁孪生体服务成功！");
    }

    /**
     * 通过数字线程code执行数字线程
     *
     * @param request
     * @return
     */
    @Override
    public APIResponse<Object> startDigitalThreadByCode(DigitalThreadStartDTO request) {
        return this.startProcessInstance(request.getAbilityCode(), request.getDigitalThreadCode(), null, CommandType.START_PROCESS, FailureStrategy.CONTINUE,
                "", TaskDependType.TASK_POST, WarningType.NONE, null, RunMode.RUN_MODE_SERIAL, Priority.MEDIUM, "default", "default", null, null, JSON.toJSONString(request.getStartParams()),
                null, 0, 0, ComplementDependentMode.OFF_MODE, 1, false, ExecutionOrder.DESC_ORDER
                );
    }

    /**
     * 更新孪生体服务状态
     * 1-可用;2-不可用
     * @param digitalThreadEntity
     */
    private void updateTwinServiceStatus(DigitalThreadEntity digitalThreadEntity, String status) {
        try {
            //项目code
            Long projectCode = digitalThreadEntity.getProjectCode();
            //数字线程code
            Long digitalThreadCode = digitalThreadEntity.getCode();

            //工作流信息：包括工作流定义、任务间关系、各任务节点信息
            DigitalThreadInfoVo digitalThread = this.digitalThreadService.getDigitalThread(projectCode, digitalThreadCode);

            //任务节点
            List<TaskEntity> tasksList = digitalThread.getTasks();
            // 创建一个HashSet用于存储已处理的twinCode
            Set<String> processedTwinCodes = new HashSet<>();
            for (TaskEntity taskEntity : tasksList) {
                //孪生体类型节点时启动孪生体服务
                if (DIGITAL_TWIN.equalsIgnoreCase(taskEntity.getTaskType())){
                    String taskParams = taskEntity.getTaskParams();
                    //孪生体节点参数
                    DigitalTwinParameters dtParameters = JSON.parseObject(taskParams, DigitalTwinParameters.class);
                    //孪生体节点参数
                    DigitalTwinDefine dtDefine = dtParameters.getDtDefine();
                    //孪生体信息
                    TwinningDefinition twinningDefinition = dtDefine.getTwin();
                    //孪生体id
                    String twinId = twinningDefinition.getId();
                    //String twinName = twinningDefinition.getName();
                    String twinCode = twinningDefinition.getCode();
                    /**
                     * 此处判断一个孪生体是否在同一个数字线程中编排过多次，编排过多次时只创建一次，不用重复创建
                     */
                    // 检查twinCode是否已经被初始化过，初始化过就进行下一个节点
                    if (processedTwinCodes.contains(twinCode)) {
                        continue;
                    }
                    processedTwinCodes.add(twinCode);

                    try {
                        //网关调用
                        String url = gatewayURL + GATEWAY_INVOKE_URL;
                        RequestParamDto requestParamDto = RequestParamDto.builder()
                                .abilityCode(digitalThreadEntity.getProjectCode())
                                .processCode(digitalThreadCode)
                                .twinId(twinId)
                                .port("7667")
                                .method("kunlun/digitalTwin/updateStatus")
                                .requestType("POST")
                                .build();

                        Map methodParam = new HashMap();
                        methodParam.put(ABILITY_CODE, digitalThreadEntity.getProjectCode());
                        methodParam.put(PROCESS_CODE, digitalThreadEntity.getCode());
                        methodParam.put(TWIN_ID, twinId);
                        methodParam.put("twinCode", twinCode);
                        //孪生体状态:1-可用;2-不可用
                        methodParam.put("status", status);
                        requestParamDto.setParams(JSON.toJSONString(methodParam));
                        log.info("更新孪生体服务状态开始,url={},入参={}", url, JSON.toJSON(requestParamDto));
                        String resultStr = HttpUtil.post(url, JSON.toJSONString(requestParamDto));
                        log.info("更新孪生体服务状态完成,出参={}", resultStr);

                    } catch (Exception e) {
                        log.error("更新孪生体服务状态异常,e={}", e);
                    }
                }
            }
        } catch (Exception e) {
            log.error("updateTwinServiceStatus异常,e={}", e);
        }
    }

    /**
     * 撤销数字线程
     * @param projectCode
     * @param digitalThreadCode
     */
    @Override
    public void revokeDigitalThread(Long projectCode, Long digitalThreadCode) {
        log.info("enter DigitalThreadServiceImpl.revokeDigitalThread() projectCode = {} digitalThreadCode = {}", projectCode, digitalThreadCode);

//        XxlSsoUser user = UserInfoUtil.getUser();
        UserDto user = commonInterface.getUser();

        // todo 孪生能力中心权限校验

        DigitalThreadEntity entity = this.checkDigitalThread(digitalThreadCode);

        if (LineStateEnum.OFF_LINE.equals(entity.getReleaseState())) {
            return;
        }

        // 调用构建模块撤销数字线程
        RestTemplate restTemplate = this.restTemplateBuilder.build();
        DigitalThreadRequest request = DigitalThreadRequest.builder()
                .userId(Long.valueOf(user.getUserId()))
                .username(user.getUserName())
                .projectCode(entity.getProjectCode())
                .digitalThreadCode(entity.getCode())
                .digitalThreadVersion(entity.getVersion())
                .timeout(entity.getTimeout())
                .build();
        APIResponse response = restTemplate.postForObject(this.revokeDigitalThreadUrl, request, APIResponse.class);
        if (ObjectUtils.isEmpty(response) || response.getFailed()) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_RELEASE_FAILURE, entity.getName());
        }

        entity.setReleaseState(LineStateEnum.OFF_LINE);

        this.digitalThreadMapper.updateById(entity);
        //调用慧康销毁孪生体服务
        this.destroyTwinService(entity);
    }

    /**
     * 上线数字线程
     * @param projectCode
     * @param digitalThreadCode
     * @param digitalThreadVersion
     * @param failureStrategy
     * @param scheduleTime
     * @param testFlag
     * @param noticeStrategy
     * @param startNodeList
     * @param expectedParallelismNumber
     * @param startParams
     * @param timeout
     * @param runningType
     * @param dependentType
     * @param instancePriority
     * @param workerGroup
     * @param warningGroupId
     * @param tenantCode
     * @param environmentCode
     * @param dryRun
     * @param executionOrder
     * @param runModeEnum
     * @param complementDependentMode
     * @param allLevelDependent
     */
    @Override
    @Transactional
    public APIResponse onlineDigitalThread(Long projectCode, Long digitalThreadCode, Integer digitalThreadVersion, FailureStrategyEnum failureStrategy,
                                    String scheduleTime, Integer testFlag, NoticeStrategyEnum noticeStrategy, String startNodeList,
                                    Integer expectedParallelismNumber, String startParams, Integer timeout,  RunningTypeEnum runningType,
                                    DependentTypeEnum dependentType, PriorityEnum instancePriority, String workerGroup, Integer warningGroupId,
                                    String tenantCode, Long environmentCode, Integer dryRun, ExecutionOrder executionOrder, RunModeEnum runModeEnum,
                                    ComplementDependentMode complementDependentMode, boolean allLevelDependent) {
        log.info("enter DigitalThreadServiceImpl.onlineDigitalThread() projectCode = {} digitalThreadCode = {} failureStrategy = {} " +
                        "noticeStrategy = {} runningType = {} dependentType = {} instancePriority = {} workerGroup = {} tenantCode = {} " +
                        "environmentCode = {} testFlag = {} dryRun = {}", projectCode, digitalThreadCode, failureStrategy, noticeStrategy,
                runningType, dependentType, instancePriority, workerGroup, tenantCode, environmentCode, testFlag, dryRun);

        UserDto user = UserUtil.getUser();

        // todo 孪生能力中心权限校验

        DigitalThreadEntity digitalThread = this.checkDigitalThread(digitalThreadCode);

        DigitalThreadInstanceEntity digitalThreadInstance;
        if (!ObjectUtils.isEmpty(digitalThreadInstance = this.checkDigitalThreadInstance(digitalThreadCode, digitalThread.getVersion(),
                false))) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_INSTANCE_IS_ALREADY_EXIST, digitalThreadInstance.getName());
        }

        // fixed by wangxy: 数字线程上线时需要同步状态至Dolphin流程定义列表
        RestTemplate restTemplate;
        try {
            restTemplate = this.restTemplateBuilder.build();

            DigitalThreadOnlineRequest request = DigitalThreadOnlineRequest.builder()
                    .userId(Long.valueOf(user.getUserId()))
                    .username(user.getNickName())
                    .projectCode(projectCode)
                    .digitalThreadCode(digitalThreadCode)
                    .digitalThreadVersion(digitalThreadVersion)
                    .timeout(timeout)
                    .failureStrategy(failureStrategy)
                    .scheduleTime(scheduleTime)
                    .testFlag(testFlag)
                    .noticeStrategy(noticeStrategy)
                    .startNodeList(startNodeList)
                    .expectedParallelismNumber(expectedParallelismNumber)
                    .startParams(startParams)
                    .runningType(runningType)
                    .dependentType(dependentType)
                    .instancePriority(instancePriority)
                    .workerGroup(workerGroup)
                    .warningGroupId(warningGroupId)
                    .tenantCode(tenantCode)
                    .environmentCode(environmentCode)
                    .dryRun(dryRun)
                    .executionOrder(executionOrder)
                    .runModeEnum(runModeEnum)
                    .complementDependentMode(complementDependentMode)
                    .allLevelDependent(allLevelDependent)
                    .build();

            APIResponse response = restTemplate.postForObject(this.onlineDigitalThreadUrl, request, APIResponse.class);
            if (ObjectUtils.isEmpty(response) || response.getFailed()) {
                //throw new GlobalException(ResponseEnum.DIGITAL_THREAD_RELEASE_FAILURE, digitalThread.getName());
                return APIResponse.failure(-1, "上线数字线程失败,DS返回："+ response.getMsg()+ "，DS中不存在该线程,请先编辑下数字线程再上线");
            }
        } catch (GlobalException e) {
            throw e;
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_RELEASE_FAILURE, digitalThread.getName(), e);
        }

        digitalThread.setRunningState(RunningStateEnum.RUNNING);

        //2.调慧康接口初始化孪生体服务
        /*Response initTwinServiceResponse = this.initTwinService(digitalThread);
        if (initTwinServiceResponse.getCode() != Response.COMMON_SUCCESS){
            return APIResponse.failure(-1, "调用执行引擎初始化孪生体服务失败,原因：" + initTwinServiceResponse.getMessage());
        }*/

        this.digitalThreadMapper.updateById(digitalThread);

        return APIResponse.success();
    }

    @Override
    @Transactional
    public void offlineDigitalThread(Long projectCode, Long digitalThreadCode) {
        log.info("enter DigitalThreadServiceImpl.onlineDigitalThread() projectCode = {} digitalThreadCode = {}", projectCode, digitalThreadCode);

        // todo 孪生能力中心权限校验

        DigitalThreadEntity digitalThread = this.checkDigitalThread(digitalThreadCode);

        /*DigitalThreadInstanceEntity digitalThreadInstance = this.checkDigitalThreadInstance(digitalThread.getCode(),
                digitalThread.getVersion(), true);*/

        RestTemplate restTemplate;
        try {
            restTemplate = this.restTemplateBuilder.build();

            DigitalThreadRequest request = DigitalThreadRequest.builder()
                    .projectCode(projectCode)
                    .digitalThreadCode(digitalThreadCode)
                    .build();

            APIResponse response = restTemplate.postForObject(this.offlineDigitalThreadUrl, request, APIResponse.class);
            if (ObjectUtils.isEmpty(response) || !response.getSuccess()) {
                throw new GlobalException(ResponseEnum.DIGITAL_THREAD_OFFLINE_FAILURE, digitalThread.getName());
            }

        } catch (GlobalException e) {
            throw e;
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_OFFLINE_FAILURE, digitalThread.getName());
        }

        //更新孪生体服务状态为不可用
        this.updateTwinServiceStatus(digitalThread, Constent.TWIN_STATUS_N);

        digitalThread.setRunningState(RunningStateEnum.OFFLINE);

        this.digitalThreadMapper.updateById(digitalThread);

        /*this.digitalThreadInstanceMapper.deleteById(digitalThreadInstance);

        this.taskInstanceService.remove(new LambdaQueryWrapper<TaskInstanceEntity>()
                .eq(TaskInstanceEntity::getDigitalThreadInstanceId, digitalThreadInstance.getId()));*/
    }

    /**
     * 执行数字线程
     *
     * @param projectCode
     * @param processDefinitionCode
     * @param scheduleTime
     * @param execType
     * @param failureStrategy
     * @param startNodeList
     * @param taskDependType
     * @param warningType
     * @param warningGroupId
     * @param runMode
     * @param processInstancePriority
     * @param workerGroup
     * @param tenantCode
     * @param environmentCode
     * @param timeout
     * @param expectedParallelismNumber
     * @param dryRun
     * @param testFlag
     * @param complementDependentMode
     * @param version
     * @param allLevelDependent
     * @param executionOrder
     */
    @Override
    public APIResponse startProcessInstance(long projectCode, long processDefinitionCode, String scheduleTime, CommandType execType, FailureStrategy failureStrategy,
                                            String startNodeList, TaskDependType taskDependType, WarningType warningType, Integer warningGroupId, RunMode runMode,
                                            Priority processInstancePriority, String workerGroup, String tenantCode, Long environmentCode, Integer timeout,String startParams,
                                            Integer expectedParallelismNumber, int dryRun, int testFlag, ComplementDependentMode complementDependentMode,
                                            Integer version, boolean allLevelDependent, ExecutionOrder executionOrder) {

        UserDto user = UserUtil.getUser();

        DigitalThreadEntity digitalThread = this.checkDigitalThread(processDefinitionCode);

        // 启动多分
        RestTemplate restTemplate;
        try {
            restTemplate = this.restTemplateBuilder.build();

            DigitalThreadStartRequest request = DigitalThreadStartRequest.builder()
                    .userId(Long.valueOf(user.getUserId()))
                    .username(user.getNickName())
                    .projectCode(projectCode)
                    .digitalThreadCode(processDefinitionCode)
                    .timeout(timeout)
                    .scheduleTime(scheduleTime)
                    .failureStrategy(failureStrategy)
                    .startNodeList(startNodeList)
                    .taskDependType(taskDependType)
                    .warningType(warningType)
                    .warningGroupId(warningGroupId)
                    .runMode(runMode)
                    .processInstancePriority(processInstancePriority)
                    .workerGroup(workerGroup)
                    .tenantCode(tenantCode)
                    .environmentCode(environmentCode)
                    .timeout(timeout)
                    .startParams(startParams)
                    .expectedParallelismNumber(expectedParallelismNumber)
                    .dryRun(dryRun)
                    .testFlag(testFlag)
                    .complementDependentMode(complementDependentMode)
                    .version(version)
                    .allLevelDependent(allLevelDependent)
                    .executionOrder(executionOrder)
                    .build();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add(Constants.DOLPHIN_TOKEN, this.dolphinToken);
            String body = this.objectMapper.writeValueAsString(request);
            HttpEntity<String> requestEntity = new HttpEntity<>(body, headers);

            APIResponse response = restTemplate.postForObject(this.startDigitalThreadUrl, requestEntity, APIResponse.class);
            if (ObjectUtils.isEmpty(response) || response.getFailed()) {
                log.info("启动数据线程失败,错误信息={}", response.getMsg());
                //throw new GlobalException(ResponseEnum.DIGITAL_THREAD_START_FAILURE, digitalThread.getName());
                return APIResponse.failure(response.getCode(), response.getMsg());
            }
        } catch (Exception e) {
            log.error("调用DS执行接口异常,e={}", e);
            //throw new GlobalException(ResponseEnum.DIGITAL_THREAD_START_FAILURE, digitalThread.getName(), e);
            return APIResponse.failure(-1, e.getMessage());
        }

        return APIResponse.success("执行数字线程成功！");
    }

    /**
     * 查找任务节点是孪生体的，销毁孪生体服务
     * @param digitalThreadEntity
     */
    private void destroyTwinService(DigitalThreadEntity digitalThreadEntity) {

        try {
            //工作流信息：包括工作流定义、任务间关系、各任务节点信息
            DigitalThreadInfoVo digitalThreadInfoVo = this.digitalThreadService.getDigitalThread(digitalThreadEntity.getProjectCode(), digitalThreadEntity.getCode());

            //任务节点
            List<TaskEntity> tasksList = digitalThreadInfoVo.getTasks();
            // 创建一个HashSet用于存储已处理的twinCode
            Set<String> processedTwinCodes = new HashSet<>();
            for (TaskEntity taskEntity : tasksList) {
                //孪生体类型节点时启动孪生体服务
                if (DIGITAL_TWIN.equalsIgnoreCase(taskEntity.getTaskType())){
                    String taskParams = taskEntity.getTaskParams();
                    log.info("节点参数taskParams={}", JSON.toJSON(taskParams));
                    //孪生体节点参数
                    DigitalTwinParameters dtParameters = JSON.parseObject(taskParams, DigitalTwinParameters.class);
                    //孪生体节点参数
                    DigitalTwinDefine dtDefine = dtParameters.getDtDefine();
                    //孪生体信息
                    TwinningDefinition twinningDefinition = dtDefine.getTwin();
                    //孪生体id
                    String twinId = twinningDefinition.getId();
                    //孪生体code
                    String twinCode = twinningDefinition.getCode();

                    /**
                     * 此处判断一个孪生体是否在同一个数字线程中编排过多次，编排过多次时只创建一次，不用重复创建
                     */
                    // 检查twinCode是否已经被初始化过，初始化过就进行下一个节点
                    if (processedTwinCodes.contains(twinCode)) {
                        continue;
                    }
                    processedTwinCodes.add(twinCode);

                    try {
                        //网关调用
                        String url = gatewayURL + GATEWAY_INVOKE_URL;
                        RequestParamDto requestParamDto = RequestParamDto.builder()
                                .abilityCode(digitalThreadEntity.getProjectCode())
                                .processCode(digitalThreadEntity.getCode())
                                .twinId(twinId)
                                .port("7667")
                                .method("kunlun/digitalTwin/destroyDigitalTwin")
                                .requestType("POST")
                                .build();

                        //服务参数
                        Map methodParam = new HashMap();
                        methodParam.put(ABILITY_CODE, digitalThreadEntity.getProjectCode());
                        methodParam.put(PROCESS_CODE, digitalThreadEntity.getCode());
                        methodParam.put(TWIN_ID, twinId);
                        methodParam.put("twinCode", twinCode);
                        requestParamDto.setParams(JSON.toJSONString(methodParam));
                        log.info("销毁孪生体服务开始,url={},入参={}", url, JSON.toJSON(requestParamDto));
                        String resultStr = HttpUtil.post(url, JSON.toJSONString(requestParamDto));
                        log.info("销毁孪生体服务完成,出参={}", resultStr);
                    } catch (Exception e) {
                        log.error("销毁孪生体服务异常,e={}", e);
                    }

                    //删除网关中执行引擎和孪生体服务绑定关系
                    RedisUtil.hashDelete(Constants.DT_CLUSTER  + digitalThreadEntity.getCode(), twinId);
                }
            }
        } catch (Exception e) {
            log.error("销毁孪生体服务异常,e={}", e);
        }

    }

    /**
     * 校验数字线程实例
     * @param digitalThreadCode
     * @param digitalThreadVersion
     * @param isThrowException
     * @return
     */
    private DigitalThreadInstanceEntity checkDigitalThreadInstance(Long digitalThreadCode, Integer digitalThreadVersion,
                                                                   boolean isThrowException) {
        DigitalThreadInstanceEntity entity = this.digitalThreadInstanceMapper.selectOne(new LambdaQueryWrapper<DigitalThreadInstanceEntity>()
                .eq(DigitalThreadInstanceEntity::getDigitalThreadCode, digitalThreadCode)
                .eq(DigitalThreadInstanceEntity::getDigitalThreadVersion, digitalThreadVersion));

        if (ObjectUtils.isEmpty(entity) && isThrowException) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_INSTANCE_NOT_EXIST, digitalThreadCode +
                    StringEnum.SIGN_2.getCode() + digitalThreadVersion);
        }

        return entity;
    }

    /**
     * 校验数字线程
     * @param code
     * @return
     */
    private DigitalThreadEntity checkDigitalThread(Long code) {
        DigitalThreadEntity entity = this.digitalThreadMapper.selectOne(new LambdaQueryWrapper<DigitalThreadEntity>()
                .eq(DigitalThreadEntity::getCode, code));

        if (ObjectUtils.isEmpty(entity)) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_DEFINITION_NOT_EXIST, code);
        }

        return entity;
    }

    /**
     * 自动生成名称
     * @param originalName
     * @param version
     * @return
     */
    private String generateName(String originalName, Integer version) {
        return originalName + StringEnum.SIGN_3.getCode() +
                version +
                StringEnum.SIGN_3.getCode() +
                DateTimeUtil.generateTimestamp(null, DateTimeUtil.FORMATTER_1);
    }

    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }

}

