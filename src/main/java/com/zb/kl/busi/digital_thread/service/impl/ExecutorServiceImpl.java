package com.zb.kl.busi.digital_thread.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.norinrd.interfaces.dto.UserDto;
import com.xxl.sso.core.user.XxlSsoUser;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.digital_thread.entity.*;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadService;
import com.zb.kl.busi.digital_thread.vo.*;
import com.zb.kl.busi.digitaltwin.dto.DigitalTwinDefine;
import com.zb.kl.busi.digitaltwin.dto.DigitalTwinParameters;
import com.zb.kl.common.*;
import com.zb.kl.common.enums.*;
import com.zb.kl.kldtcommons.enums.*;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadInstanceMapper;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadMapper;
import com.zb.kl.busi.digital_thread.mapper.TaskMapper;
import com.zb.kl.busi.digital_thread.service.IExecutorService;
import com.zb.kl.busi.digital_thread.service.ITaskInstanceService;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.enums.ComplementDependentMode;
import com.zb.kl.kldtcommons.enums.ExecutionOrder;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
import com.zb.kl.kldtcommons.utils.RedisUtil;
import com.zb.kl.util.CommonUtil;
import com.zb.kl.util.DateTimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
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

    private final DigitalThreadMapper digitalThreadMapper;

    private final DigitalThreadInstanceMapper digitalThreadInstanceMapper;

    private final TaskMapper taskMapper;

    private final IDigitalThreadService digitalThreadService;

    private final ITaskInstanceService taskInstanceService;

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

        XxlSsoUser user = new XxlSsoUser();
        user.setUserId(573L);
        user.setUsername("guohao");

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
                    .userId(user.getUserId())
                    .username(user.getUsername())
                    .projectCode(entity.getProjectCode())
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
    private void initTwinService(DigitalThreadEntity digitalThreadEntity) {
        try {
            //项目code
            Long projectCode = digitalThreadEntity.getProjectCode();
            //数字线程code
            Long digitalThreadCode = digitalThreadEntity.getCode();

            //工作流信息：包括工作流定义、任务间关系、各任务节点信息
            DigitalThreadInfoVo digitalThread = this.digitalThreadService.getDigitalThread(projectCode, digitalThreadCode);

            //任务节点
            List<TaskEntity> tasksList = digitalThread.getTasks();
            for (TaskEntity taskEntity : tasksList) {
                //孪生体类型节点时启动孪生体服务
                if ("DIGITALTWIN".equalsIgnoreCase(taskEntity.getTaskType())){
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

                    //String url = "http://" + hostIP + ":" + klDtEnginePort + "/demo/digitalTwin/create";
                    try {
                        //http调用
                        /*String url = "http://192.168.6.104:7667/kunlun/digitalTwin/create";
                        Map requestMap = new HashMap();
                        requestMap.put("flowId", digitalThreadEntity.getId());
                        String resultStr = HttpUtil.post(url, JSON.toJSONString(requestMap));
                        log.info("初始化孪生体服务完成,出参={}", resultStr);*/

                        /**
                         * 网关调用
                         * 入参={"twinId":"da1d10eadf5948fd9cabb8d0340c4210_12771259453344","method":"kunlun/digitalTwin/create","requestType":"POST","port":"7667","processCode":1174294953024,"params":"{\"twinId\":\"da1d10eadf5948fd9cabb8d0340c4210_12771259453344\",\"center\":12771259453344,\"abilityId\":12771259453344,\"flowId\":1174294953024}","flowId":1174294953024}
                         * 结果={"msg":"请求成功！","code":0,"data":"{\"code\":100000,\"message\":\"Digital twin enabled completed !\"}","success":true,"failed":false}
                         */
                        String url = gatewayURL + "/gateway/invoke";
                        Map requestMap = new HashMap();
                        requestMap.put("flowId", digitalThreadCode);
                        requestMap.put("processCode", digitalThreadCode);
                        requestMap.put("center", projectCode);
                        requestMap.put("twinId", twinId);
                        requestMap.put("method", "kunlun/digitalTwin/create");
                        requestMap.put("port", "7667");
                        requestMap.put("requestType", "POST");
                        Map methodParam = new HashMap();
                        methodParam.put("flowId", digitalThreadEntity.getId());
                        methodParam.put("processCode", digitalThreadCode);
                        methodParam.put("twinId", twinId);
                        methodParam.put("abilityId", projectCode);
                        methodParam.put("center", projectCode);
                        requestMap.put("params", JSON.toJSONString(methodParam));
                        log.info("初始化孪生体服务开始,url={},入参={}", url, JSON.toJSONString(requestMap));
                        String resultStr = HttpUtil.post(url, JSON.toJSONString(requestMap));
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
            for (TaskEntity taskEntity : tasksList) {
                //孪生体类型节点时启动孪生体服务
                if ("DIGITALTWIN".equalsIgnoreCase(taskEntity.getTaskType())){
                    String taskParams = taskEntity.getTaskParams();
                    //孪生体节点参数
                    DigitalTwinParameters dtParameters = JSON.parseObject(taskParams, DigitalTwinParameters.class);
                    //孪生体节点参数
                    DigitalTwinDefine dtDefine = dtParameters.getDtDefine();
                    //孪生体信息
                    TwinningDefinition twinningDefinition = dtDefine.getTwin();
                    //孪生体id
                    String twinId = twinningDefinition.getId();

                    //String url = "http://" + hostIP + ":" + klDtEnginePort + "/demo/digitalTwin/create";
                    try {
                        //http调用
                        /*String url = "http://192.168.6.104:7667/kunlun/digitalTwin/create";
                        Map requestMap = new HashMap();
                        requestMap.put("flowId", digitalThreadEntity.getId());
                        String resultStr = HttpUtil.post(url, JSON.toJSONString(requestMap));
                        log.info("初始化孪生体服务完成,出参={}", resultStr);*/

                        //网关调用
                        String url = gatewayURL + "/gateway/invoke";
                        Map requestMap = new HashMap();
                        requestMap.put("flowId", digitalThreadEntity.getId());
                        requestMap.put("processCode", digitalThreadEntity.getCode());
                        requestMap.put("twinId", twinId);
                        requestMap.put("abilityId", projectCode);
                        requestMap.put("method", "kunlun/digitalTwin/updateStatus");
                        requestMap.put("port", "7667");
                        requestMap.put("requestType", "POST");
                        Map methodParam = new HashMap();
                        methodParam.put("flowId", digitalThreadEntity.getId());
                        methodParam.put("processCode", digitalThreadEntity.getCode());
                        methodParam.put("twinId", twinId);
                        //孪生体状态:1-可用;2-不可用
                        methodParam.put("status", status);
                        requestMap.put("params", JSON.toJSONString(methodParam));
                        log.info("更新孪生体服务状态开始,url={},入参={}", url, JSON.toJSONString(requestMap));
                        String resultStr = HttpUtil.post(url, JSON.toJSONString(requestMap));
                        log.info("更新孪生体服务状态完成,出参={}", JSON.toJSONString(resultStr));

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
                .userId(user.getUserId())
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
    public void onlineDigitalThread(Long projectCode, Long digitalThreadCode, Integer digitalThreadVersion, FailureStrategyEnum failureStrategy,
                                    String scheduleTime, Integer testFlag, NoticeStrategyEnum noticeStrategy, String startNodeList,
                                    Integer expectedParallelismNumber, String startParams, Integer timeout,  RunningTypeEnum runningType,
                                    DependentTypeEnum dependentType, PriorityEnum instancePriority, String workerGroup, Integer warningGroupId,
                                    String tenantCode, Long environmentCode, Integer dryRun, ExecutionOrder executionOrder, RunModeEnum runModeEnum,
                                    ComplementDependentMode complementDependentMode, boolean allLevelDependent) {
        log.info("enter DigitalThreadServiceImpl.onlineDigitalThread() projectCode = {} digitalThreadCode = {} failureStrategy = {} " +
                        "noticeStrategy = {} runningType = {} dependentType = {} instancePriority = {} workerGroup = {} tenantCode = {} " +
                        "environmentCode = {} testFlag = {} dryRun = {}", projectCode, digitalThreadCode, failureStrategy, noticeStrategy,
                runningType, dependentType, instancePriority, workerGroup, tenantCode, environmentCode, testFlag, dryRun);

        XxlSsoUser user = new XxlSsoUser();
        user.setUserId(573L);
        user.setUsername("guohao");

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
                    .userId(user.getUserId())
                    .username(user.getUsername())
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
                throw new GlobalException(ResponseEnum.DIGITAL_THREAD_RELEASE_FAILURE, digitalThread.getName());
            }
        } catch (GlobalException e) {
            throw e;
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_RELEASE_FAILURE, digitalThread.getName(), e);
        }

        digitalThread.setRunningState(RunningStateEnum.RUNNING);

        //2.调慧康接口初始化孪生体服务
        this.initTwinService(digitalThread);

        this.digitalThreadMapper.updateById(digitalThread);

       /* digitalThreadInstance = DigitalThreadInstanceEntity.builder()
                .projectCode(digitalThread.getProjectCode())
                .name(this.generateName(digitalThread.getName(), digitalThread.getVersion()))
                .executorId(user.getUserId())
                .executorName(user.getUsername())
                .digitalThreadCode(digitalThread.getCode())
                .digitalThreadVersion(digitalThread.getVersion())
                .runningType(runningType)
                .startTime(new Date())
                .failureStrategy(failureStrategy)
                .noticeStrategy(noticeStrategy)
                .instancePriority(instancePriority)
                .dependentType(dependentType)
                .workerGroup(workerGroup)
                .tenantCode(tenantCode)
                .environmentCode(environmentCode)
                .testFlag(testFlag)
                .dryRun(dryRun)
                .build();

        // todo 补充 host、state 等信息

        // todo 生成任务实例

        this.digitalThreadMapper.updateById(digitalThread);

        this.digitalThreadInstanceMapper.insert(digitalThreadInstance);

        // todo 从数字孪生网关配置表获取任务 taskCodes 及其 host、state、执行路径、日志路径 等信息

        Set<Long> taskCodes = new HashSet<>();

        List<TaskEntity> tasks = this.taskMapper.selectList(new LambdaQueryWrapper<TaskEntity>()
                .in(TaskEntity::getCode, taskCodes));

        TaskInstanceEntity taskInstance;
        List<TaskInstanceEntity> taskInstances = new ArrayList<>();
        for (TaskEntity task : tasks) {
            taskInstance = TaskInstanceEntity.builder()
                    .projectCode(projectCode)
                    .executorId(user.getUserId())
                    .executorName(user.getUsername())
                    .name(task.getName())
                    .workerGroup(workerGroup)
                    .environmentCode(environmentCode)
                    .testFlag(testFlag)
                    .dryRun(dryRun)
                    .digitalThreadInstanceId(digitalThreadInstance.getId())
                    .digitalThreadInstanceName(digitalThreadInstance.getName())
                    .taskCode(task.getCode())
                    .taskVersion(task.getVersion())
                    .taskType(task.getTaskType())
                    .taskExecuteType(task.getTaskExecuteType())
                    .retryTimes(task.getFailRetryTimes())
                    .build();

            taskInstances.add(taskInstance);
        }

        this.taskInstanceService.saveBatch(taskInstances);*/
    }

    @Override
    @Transactional
    public void offlineDigitalThread(Long projectCode, Long digitalThreadCode) {
        log.info("enter DigitalThreadServiceImpl.onlineDigitalThread() projectCode = {} digitalThreadCode = {}", projectCode, digitalThreadCode);

        XxlSsoUser user = UserInfoUtil.getUser();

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

        Long userId = null;
        String username = "";
        if(ObjectUtil.isNotEmpty(UserInfoUtil.getUser())){
            userId = UserInfoUtil.getUser().getUserId();
            username = UserInfoUtil.getUser().getUsername();
        }

        DigitalThreadEntity digitalThread = this.checkDigitalThread(processDefinitionCode);

        // 启动多分
        RestTemplate restTemplate;
        try {
            restTemplate = this.restTemplateBuilder.build();

            DigitalThreadStartRequest request = DigitalThreadStartRequest.builder()
                    .userId(userId)
                    .username(username)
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
            for (TaskEntity taskEntity : tasksList) {
                //孪生体类型节点时启动孪生体服务
                if ("DIGITALTWIN".equalsIgnoreCase(taskEntity.getTaskType())){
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

                    try {
                        /*requestMap.put("flowId", digitalThreadEntity.getId());
                        requestMap.put("twinId", twinId);
                        String url = "http://192.168.6.104:7667/kunlun/digitalTwin/destroy";
                        String resultStr = HttpUtil.post(url, JSON.toJSONString(requestMap));
                        log.info("销毁孪生体服务出参={}", resultStr);*/


                        //网关调用
                        String url = gatewayURL + "/gateway/invoke";
                        Map requestMap = new HashMap();
                        requestMap.put("flowId", digitalThreadEntity.getId());
                        requestMap.put("twinId", twinId);
                        requestMap.put("processCode", digitalThreadEntity.getCode());
                        requestMap.put("abilityId", digitalThreadEntity.getProjectCode());
                        requestMap.put("method", "kunlun/digitalTwin/destroyDigitalTwin");
                        requestMap.put("port", "7667");
                        requestMap.put("requestType", "POST");
                        Map methodParam = new HashMap();
                        methodParam.put("flowId", digitalThreadEntity.getId());
                        methodParam.put("processCode", digitalThreadEntity.getCode());
                        methodParam.put("twinId", twinId);

                        requestMap.put("params", JSON.toJSONString(methodParam));
                        log.info("销毁孪生体服务开始,url={},入参={}", url, JSON.toJSONString(requestMap));
                        String resultStr = HttpUtil.post(url, JSON.toJSONString(requestMap));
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
     * 查找任务节点是孪生体的，启动孪生体服务
     * @param digitalThread
     */
    /*private void initTwinService(DigitalThreadInfoVo digitalThread) {
        DigitalThreadEntity digitalThreadEntity = digitalThread.getDigitalThread();
        //任务节点
        List<TaskEntity> tasksList = digitalThread.getTasks();
        for (TaskEntity taskEntity : tasksList) {
            //孪生体类型节点时启动孪生体服务
            if ("DIGITALTWIN".equalsIgnoreCase(taskEntity.getTaskType())){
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

                //本机IP
                //String hostIP = CommonUtil.IP_ADDRESS;

                //String url = "http://" + hostIP + ":" + klDtEnginePort + "/demo/digitalTwin/create";
                try {
                    //http调用
                    //String url = "http://192.168.6.104:7667/kunlun/digitalTwin/create";
                    *//*Map requestMap = new HashMap();
                    requestMap.put("flowId", digitalThreadEntity.getId());
                    String resultStr = HttpUtil.post(url, JSON.toJSONString(requestMap));
                    log.info("初始化孪生体服务完成,出参={}", resultStr);*//*

                    //网关调用
                    String url = gatewayURL + "/gateway/invoke";
                    Map requestMap = new HashMap();
                    //requestMap.put("flowId", digitalThreadEntity.getId());
                    requestMap.put("flowId", digitalThreadEntity.getId());
                    //requestMap.put("twinId", 1001);
                    requestMap.put("twinId", twinId);
                    requestMap.put("method", "kunlun/digitalTwin/create");
                    requestMap.put("port", "7667");
                    requestMap.put("requestType", "POST");
                    Map methodParam = new HashMap();
                    methodParam.put("flowId", digitalThreadEntity.getId());
                    methodParam.put("twinId", twinId);
                    requestMap.put("params", JSON.toJSONString(methodParam));
                    log.info("初始化孪生体服务开始,url={},入参={}", url, JSON.toJSONString(requestMap));
                    String resultStr = HttpUtil.post(url, JSON.toJSONString(requestMap));
                    log.info("初始化孪生体服务完成,出参={}", JSON.toJSONString(resultStr));

                    //TODO 将初始化后的孪生体服务IP放入redis中,放在初始化孪生体服务成功后
                    //redisUtil.hashPut(Const.DT_CLUSTER + digitalThreadCode, twinId, serverIP);
                } catch (Exception e) {
                    log.error("初始化孪生体服务异常,e={}", e);
                }
            }
        }

    }*/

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

}
