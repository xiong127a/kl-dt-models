package com.zb.kl.busi.digital_thread.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.norinrd.interfaces.dto.UserDto;
import com.zb.kl.busi.digital_thread.dto.DigitalThreadEntityDTO;
import com.zb.kl.busi.digital_thread.dto.DigitalThreadGlobalParamDTO;
import com.zb.kl.busi.digital_thread.entity.*;
import com.zb.kl.busi.digital_thread.mapper.TwinCalculateAbilityRelationMapper;
import com.zb.kl.busi.digital_thread.service.*;
import com.zb.kl.busi.digitaltwin.dto.DigitalTwinDefine;
import com.zb.kl.busi.digitaltwin.dto.DigitalTwinParameters;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.kldtcommons.enums.ExecutionTypeEnum;
import com.zb.kl.kldtcommons.enums.LineStateEnum;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadInstanceMapper;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadMapper;
import com.zb.kl.busi.digital_thread.vo.*;
import com.zb.kl.common.*;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.utils.RedisUtil;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.util.CodeGenerateUtil;
import com.zb.kl.util.DateTimeUtil;
import com.zb.kl.util.UserUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author: guo hao
 * @date: 2024/1/10 11:26
 * @description: 数字线程 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DigitalThreadServiceImpl extends ServiceImpl<DigitalThreadMapper, DigitalThreadEntity> implements IDigitalThreadService {

    private static final String DIGITAL_TWIN = "DIGITALTWIN";
    private static final String ABILITY_CODE = "abilityCode";
    private static final String PROCESS_CODE = "processCode";
    private static final String TWIN_ID = "twinId";

    private final DigitalThreadMapper digitalThreadMapper;

    private final DigitalThreadInstanceMapper digitalThreadInstanceMapper;

    private final TwinCalculateAbilityRelationMapper twinCalculateAbilityRelationMapper;

    private final IDigitalThreadLogService digitalThreadLogService;

    private final ITaskService taskService;

    private final IDigitalThreadTaskRelationService digitalThreadTaskRelationService;

    private final ObjectMapper objectMapper;

    private final RestTemplateBuilder restTemplateBuilder;

    @Resource
    private CommonInterface commonInterface;
    @Value("${app.http.builder-twin-body-tree-url}")
    private String twinBodyTreeUrl;
    @Value("${app.http.builder-release-digital-thread-url}")
    private String releaseDigitalThreadUrl;
    @Value("${app.http.builder-revoke-digital-thread-url}")
    private String revokeDigitalThreadUrl;
    //网关服务器IP
    @Value("${app.http.gatewayURL}")
    private String gatewayURL;
    private static final String GATEWAY_INVOKE_URL = "/gateway/invoke";
    @Value("${app.http.builder-get-entities-by-codes-url}")
    private String getEntitiesByCodesUrl;

    @Override
    public PageInfo<DigitalThreadEntity> listDigitalThreadPage(Long projectCode, Long currentPage, Long pageSize, String digitalThreadName, String belongEntityCode) {
        log.info("enter DigitalThreadServiceImpl.listDigitalThreadPage() projectCode = {} currentPage = {} pageSize = {} digitalThreadName = {} belongEntityCode = {}",
                projectCode, currentPage, pageSize, digitalThreadName, belongEntityCode);

        /*LambdaQueryWrapper<DigitalThreadEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(digitalThreadName)) {
            wrapper.like(DigitalThreadEntity::getName, digitalThreadName);
        }
        if (StringUtils.hasText(entityCode)) {
            wrapper.like(DigitalThreadEntity::getEntityCode, entityCode);
        }
        wrapper.eq(DigitalThreadEntity::getProjectCode, projectCode);
        wrapper.orderByDesc(DigitalThreadEntity::getCreateTime);
        IPage<DigitalThreadEntity> page = new Page<>(currentPage, pageSize);
        IPage<DigitalThreadEntity> result = this.digitalThreadMapper.selectPage(page, wrapper);*/

        DigitalThreadEntity queryParam = new DigitalThreadEntity();
        if (projectCode != null) {
            queryParam.setProjectCode(projectCode);
        }
        if (StringUtils.hasText(digitalThreadName)) {
            queryParam.setName(digitalThreadName);
        }
        if (StringUtils.hasText(belongEntityCode)) {
            queryParam.setBelongEntityCode(belongEntityCode);
        }
        IPage<DigitalThreadEntity> page = new Page<>(currentPage, pageSize);
        //查询数字线程分页列表
        IPage<DigitalThreadEntity> result = this.digitalThreadMapper.getDigitalThreadPageList(page, queryParam);

        // todo 根据 codes 获取数字线程定时任务并填充定时任务上线状态（第一版无定时任务 故跳过）

        String globalParams;
        List<PropertyVo> globalParamList;
        Map<String, String> globalParamMap;
        for (DigitalThreadEntity entity : result.getRecords()) {
            if ((globalParams = entity.getGlobalParams()).length() < 3) {
                continue;
            }

            try {
                globalParamList = this.objectMapper.readValue(globalParams, new TypeReference<List<PropertyVo>>() {
                });
            } catch (JsonProcessingException e) {
                log.error(ResponseEnum.PARSE_ERROR.getZhMsg(), e);
                continue;
            }

            globalParamMap = new HashMap<>();
            for (PropertyVo vo : globalParamList) {
                if (!StringUtils.hasText(vo.getProp()) || !StringUtils.hasText(vo.getValue())) {
                    continue;
                }
                globalParamMap.put(vo.getProp(), vo.getValue());
            }

            entity.setGlobalParamList(globalParamList);
            entity.setGlobalParamMap(globalParamMap);
        }

        /******************************通过实体cpde查询实体名称-START**************************************/
        try {
            // 提取所有记录的 belongEntityCode
            List<String> belongEntityCodes = result.getRecords().stream()
                    .map(DigitalThreadEntity::getBelongEntityCode)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            // 调用另一个接口查询对应名称
            Map<String, String> entityNameMap = getEntityNames(belongEntityCodes);
            // 将查询到的名称设置回每个记录
            for (DigitalThreadEntity entity : result.getRecords()) {
                String belongEntityCodeValue = entity.getBelongEntityCode();
                if (belongEntityCodeValue != null && entityNameMap.containsKey(belongEntityCodeValue)) {
                    entity.setBelongEntityName(entityNameMap.get(belongEntityCodeValue));
                }
            }
        } catch (Exception e) {
            log.error("通过实体cpde查询实体名称异常,e={}", e);
        }
        /******************************通过实体cpde查询实体名称-END**************************************/

        return PageInfo.page(result);
    }

    /**
     * 获取数字线程列表，不分页
     *
     * @param projectCode
     * @param digitalThreadName
     * @param belongEntityCode
     * @return
     */
    @Override
    public List<DigitalThreadEntity> getDigitalThreadList(Long projectCode, String digitalThreadName, String belongEntityCode) {
        LambdaQueryWrapper<DigitalThreadEntity> wrapper = new LambdaQueryWrapper<>();
        if (projectCode != null){
            wrapper.eq(DigitalThreadEntity::getProjectCode, projectCode);
        }
        if (StrUtil.isNotEmpty(digitalThreadName)){
            wrapper.eq(DigitalThreadEntity::getName, digitalThreadName);
        }
        if (StrUtil.isNotEmpty(belongEntityCode)){
            wrapper.eq(DigitalThreadEntity::getBelongEntityCode, belongEntityCode);
        }
        List<DigitalThreadEntity> digitalThreadEntityList = this.digitalThreadMapper.selectList(wrapper);
        return digitalThreadEntityList;
    }

    @Override
    public DigitalThreadInfoVo getDigitalThread(Long projectCode, Long code) {
        log.info("enter DigitalThreadServiceImpl.getDigitalThread() projectCode = {} code = {}", projectCode, code);

        // todo 根据 projectCode 获取孪生能力中心并鉴权（目前没有孪生能力中心 故跳过）

        DigitalThreadEntity entity = this.checkDigitalThread(code);
        //任务节点之间关系
        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationService.list(new LambdaQueryWrapper<DigitalThreadTaskRelationEntity>()
                .eq(DigitalThreadTaskRelationEntity::getDigitalThreadCode, entity.getCode())
                .eq(DigitalThreadTaskRelationEntity::getDigitalThreadVersion, entity.getVersion()));

        Set<Long> taskCodes = new HashSet<>();
        for (DigitalThreadTaskRelationEntity relation : relations) {
            if (relation.getPreTaskCode() > 0) {
                taskCodes.add(relation.getPreTaskCode());
            }
            taskCodes.add(relation.getPostTaskCode());
        }

        //任务节点定义
        List<TaskEntity> tasks = this.taskService.list(new LambdaQueryWrapper<TaskEntity>()
                .in(TaskEntity::getCode, taskCodes));

        return DigitalThreadInfoVo.builder()
                .digitalThread(entity)
                .relations(relations)
                .tasks(tasks)
                .build();
    }

    @Override
    public List<DigitalThreadVo> listDigitalThread(Long calculateCenterId, Long abilityCenterId, String name) {
        log.info("enter DigitalThreadServiceImpl.listDigitalThread() calculateCenterId = {} abilityCenterId = {} name = {}",
                calculateCenterId, abilityCenterId, name);

        LambdaQueryWrapper<DigitalThreadEntity> wrapper = new LambdaQueryWrapper<>();

        if (!ObjectUtils.isEmpty(calculateCenterId)) {
            List<TwinCalculateAbilityRelationEntity> relations = this.twinCalculateAbilityRelationMapper
                    .selectList(new LambdaQueryWrapper<TwinCalculateAbilityRelationEntity>()
                    .eq(TwinCalculateAbilityRelationEntity::getCalculateCenterId, calculateCenterId));

            Set<String> abilityCenterIds = relations.stream().map(TwinCalculateAbilityRelationEntity::getAbilityCenterId).collect(Collectors.toSet());

            Set<Long> ids = this.objectMapper.convertValue(abilityCenterIds, new TypeReference<Set<Long>>() {});
            if (!CollectionUtils.isEmpty(ids)) {
                wrapper.in(DefinitionEntity::getProjectCode, ids);
            }
        }

        if (!ObjectUtils.isEmpty(abilityCenterId)) {
            wrapper.eq(DigitalThreadEntity::getProjectCode, abilityCenterId);
        }

        if (StringUtils.hasText(name)) {
            wrapper.like(DigitalThreadEntity::getName, name);
        }

        List<DigitalThreadEntity> list = this.digitalThreadMapper.selectList(wrapper);

        DigitalThreadVo vo;
        List<DigitalThreadVo> digitalThreads = new ArrayList<>();
        for (DigitalThreadEntity entity : list) {
            if (entity.getProjectCode() == 0 || entity.getCode() == 0 || !StringUtils.hasText(entity.getName())) {
                continue;
            }

            vo = DigitalThreadVo.builder()
                    .id(entity.getId())
                    .projectCode(entity.getProjectCode())
                    .code(entity.getCode())
                    .name(entity.getName())
                    .build();

            digitalThreads.add(vo);
        }

        return digitalThreads;
    }

    @Override
    @Transactional
    public APIResponse addDigitalThread(Long projectCode, String name, String belongEntityId, String belongEntityCode, String taskDefinitionJson, String relationJson, String locations,
                                        ExecutionTypeEnum executionType, Integer timeout, String globalParams, String otherParamsJson, String description) {
        APIResponse response = new APIResponse();
        log.info("enter DigitalThreadServiceImpl.addDigitalThread() projectCode = {} name = {} belongEntityId = {} belongEntityCode = {} taskDefinitionJson = {} " +
                "relationJson = {} locations = {} executionType = {} timeout = {} globalParams = {} otherParamsJson = {} description = {}",
                projectCode, name, belongEntityId, belongEntityCode, taskDefinitionJson, relationJson, locations, executionType, timeout, globalParams, otherParamsJson, description);

        try {
            UserDto user = UserUtil.getUser();
            DigitalThreadEntity digitalThread = this.getDigitalThreadByProjectCodeAndName(projectCode, name);
            if (!ObjectUtils.isEmpty(digitalThread)) {
                throw new GlobalException(ResponseEnum.DIGITAL_THREAD_NAME_EXIST, name);
            }

            //生成任务节点定义
            List<TaskEntity> tasks = this.parseTaskDefinition(taskDefinitionJson);

            //解析孪生体之间关系
            List<DigitalThreadTaskRelationEntity> relations = this.parseDigitalThreadTaskRelation(relationJson, tasks);
            //数字线程code
            Long digitalThreadCode = CodeGenerateUtil.getInstance().genCode();
            DigitalThreadEntity entity = DigitalThreadEntity.builder()
                    .projectCode(projectCode)
                    .userId(Long.valueOf(user.getUserId()))
                    .username(user.getNickName())
                    .code(digitalThreadCode)
                    .name(name)
                    .belongEntityId(belongEntityId)
                    .belongEntityCode(belongEntityCode)
                    .executionType(executionType)
                    .timeout(timeout)
                    .locations(locations)
                    .globalParams(globalParams)
                    .description(description)
                    .build();

            APIResponse saveDigitalThreadResult = this.saveDigitalThread(entity, tasks, relations);
            if (Objects.equals(saveDigitalThreadResult.getCode(), ResponseCode.SUCCESS.getCode())){
                /**
                 * 保存后到DS创建数字线程
                 */
                this.releaseDigitalThread(projectCode, digitalThreadCode);
            }else{
                return APIResponse.failure(-1, saveDigitalThreadResult.getMsg());
            }
        } catch (Exception e) {
            log.error("创建数字线程异常,e={}", e);
            return APIResponse.failure(-1, e.getMessage());
        }
        return APIResponse.success();
    }

    /**
     * 发布：
     * 调刘成接口构建孪生体
     * @param projectCode
     * @param digitalThreadCode
     */
    public APIResponse releaseDigitalThread(Long projectCode, Long digitalThreadCode) {
        log.info("enter DigitalThreadServiceImpl.releaseDigitalThread() projectCode = {} digitalThreadCode = {}", projectCode, digitalThreadCode);

        UserDto user = UserUtil.getUser();

        DigitalThreadInfoVo digitalThread = getDigitalThread(projectCode, digitalThreadCode);

        DigitalThreadEntity entity = digitalThread.getDigitalThread();

        if (LineStateEnum.ON_LINE.equals(entity.getReleaseState())) {
            return APIResponse.success();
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
        }  catch (Exception e) {
            log.error("调用builder发布数字线程异常,url={},e={}", releaseDigitalThreadUrl, e);
            //throw new GlobalException(ResponseEnum.DIGITAL_THREAD_RELEASE_FAILURE, entity.getName(), e);
            return APIResponse.failure(-1, "调用builder发布数字线程异常,原因=" + e.getMessage());
        }

        entity.setReleaseState(LineStateEnum.ON_LINE);

        this.digitalThreadMapper.updateById(entity);
        return APIResponse.success();
    }

    @Override
    @Transactional
    public void deleteDigitalThread(Long projectCode, Long code) {
        log.info("enter DigitalThreadServiceImpl.deleteDigitalThread() projectCode = {} code = {}", projectCode, code);

        // todo 根据孪生能力中心 code 获取孪生能力中心并鉴权（目前没有孪生能力中心 故跳过）

        DigitalThreadEntity entity = this.checkDigitalThread(code);

        this.checkDigitalThreadState(entity, true);

        //撤销数字线程
        this.revokeDigitalThread(projectCode, code);

        // todo 根据 code 获取其对应定时任务 并检查定时任务是否上线 若未上线则删除（第一版无定时任务 故跳过）

        this.digitalThreadMapper.deleteById(entity.getId());

        this.digitalThreadLogService.remove(new LambdaQueryWrapper<DigitalThreadLogEntity>()
                .eq(DigitalThreadLogEntity::getCode, code));

        Set<Long> taskCodes = this.digitalThreadTaskRelationService.deleteRelationByCodeAndVersion(code, entity.getVersion());

        this.taskService.deleteTaskByCodes(taskCodes);

        // todo 删除数字线程实例 删除任务实例
    }

    /**
     * 撤销数字线程，即删除DS的数字线程
     * @param projectCode
     * @param digitalThreadCode
     */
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
     * 查找任务节点是孪生体的，销毁孪生体服务
     * @param digitalThreadEntity
     */
    private void destroyTwinService(DigitalThreadEntity digitalThreadEntity) {

        try {
            //工作流信息：包括工作流定义、任务间关系、各任务节点信息
            DigitalThreadInfoVo digitalThreadInfoVo = this.getDigitalThread(digitalThreadEntity.getProjectCode(), digitalThreadEntity.getCode());

            //任务节点
            List<TaskEntity> tasksList = digitalThreadInfoVo.getTasks();
            // 创建一个HashSet用于存储已处理的twinCode
            Set<String> processedTwinCodes = new HashSet<>();
            for (TaskEntity taskEntity : tasksList) {
                //孪生体类型节点时启动孪生体服务
                if (DIGITAL_TWIN.equalsIgnoreCase(taskEntity.getTaskType())){
                    String taskParams = taskEntity.getTaskParams();
                    log.info("节点参数taskParams={}", com.alibaba.fastjson.JSON.toJSON(taskParams));
                    //孪生体节点参数
                    DigitalTwinParameters dtParameters = com.alibaba.fastjson.JSON.parseObject(taskParams, DigitalTwinParameters.class);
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
                        requestParamDto.setParams(com.alibaba.fastjson.JSON.toJSONString(methodParam));
                        log.info("销毁孪生体服务开始,url={},入参={}", url, com.alibaba.fastjson.JSON.toJSON(requestParamDto));
                        String resultStr = HttpUtil.post(url, com.alibaba.fastjson.JSON.toJSONString(requestParamDto));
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

    @Override
    @Transactional
    public void batchDeleteDigitalThread(Long projectCode, String codes) {
        log.info("enter DigitalThreadServiceImpl.batchDeleteDigitalThread() projectCode = {} codes = {}", projectCode, codes);

        // todo 根据孪生能力中心 code 获取孪生能力中心并鉴权（目前没有孪生能力中心 故跳过）

        String[] strings;
        if (ObjectUtils.isEmpty(strings = codes.split(StringEnum.SIGN_0.getCode()))) {
            throw new GlobalException(ResponseEnum.DATA_INVALID, codes);
        }

        Set<Long> digitalThreadCodes = Arrays.stream(strings).map(Long::parseLong).collect(Collectors.toSet());
        List<DigitalThreadEntity> digitalThreads = this.listDigitalThreadByCodes(digitalThreadCodes);

        Set<Long> deleteCodes = new HashSet<>();
        Map<Long, Integer> codeVersions = new HashMap<>();
        for (DigitalThreadEntity digitalThread : digitalThreads) {

            if (!this.checkDigitalThreadState(digitalThread, false)) {
                log.error(ResponseEnum.DIGITAL_THREAD_IS_ALREADY_ONLINE.getZhMsg());
                continue;
            }

            deleteCodes.add(digitalThread.getCode());
            codeVersions.put(digitalThread.getCode(), digitalThread.getVersion());
        }

        this.digitalThreadMapper.delete(new LambdaQueryWrapper<DigitalThreadEntity>()
                .in(DigitalThreadEntity::getCode, deleteCodes));

        this.digitalThreadLogService.remove(new LambdaQueryWrapper<DigitalThreadLogEntity>()
                .in(DigitalThreadLogEntity::getCode, deleteCodes));

        Set<Long> taskCodes = this.digitalThreadTaskRelationService.deleteBatchRelationByDigitalThreadCodeAndVersion(codeVersions);

        this.taskService.deleteTaskByCodes(taskCodes);

        // todo 删除数字线程实例 删除任务实例
    }

    @Override
    @Transactional
    public void updateDigitalThread(Long projectCode, String belongEntityId, String belongEntityCode, Long code, String name, String taskDefinitionJson, String relationJson, String locations,
                                    ExecutionTypeEnum executionType, Integer timeout, String globalParams, String otherParamsJson, String description) {
        log.info("enter DigitalThreadServiceImpl.updateDigitalThread() projectCode = {} belongEntityId={} belongEntityCode = {} code = {} name = {} taskDefinitionJson = {} " +
                        "relationJson = {} locations = {} executionType = {} timeout = {} globalParams = {} otherParamsJson = {} description = {}",
                projectCode, belongEntityId, belongEntityCode, code, name, taskDefinitionJson, relationJson, locations, executionType, timeout, globalParams, otherParamsJson, description);

        UserDto user = UserUtil.getUser();

        // todo 根据 projectCode 获取孪生能力中心并鉴权（目前没有孪生能力中心 故跳过）

        DigitalThreadEntity entity = this.checkDigitalThread(code);

        /*if (LineStateEnum.ON_LINE.equals(entity.getReleaseState())) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_IS_ALREADY_ONLINE, entity.getName());
        }*/

        if (!entity.getName().equals(name)) {
            DigitalThreadEntity historyEntity = this.getDigitalThreadByProjectCodeAndName(projectCode, name);
            if (!ObjectUtils.isEmpty(historyEntity)) {
                throw new GlobalException(ResponseEnum.DIGITAL_THREAD_NAME_EXIST, name);
            }
        }

        List<TaskEntity> tasks = this.parseTaskDefinition(taskDefinitionJson);

        List<DigitalThreadTaskRelationEntity> relations = this.parseDigitalThreadTaskRelation(relationJson, tasks);

        DigitalThreadEntity digitalThread = DigitalThreadEntity.builder()
                .id(entity.getId())
                .projectCode(entity.getProjectCode())
                .belongEntityId(belongEntityId)
                .belongEntityCode(belongEntityCode)
                .userId(entity.getUserId())
                .username(entity.getUsername())
                .code(code)
                .name(name)
                .executionType(executionType)
                .timeout(timeout)
                .locations(locations)
                .globalParams(globalParams)
                .description(description).build();
        //更新model里的数字线程，不更新DS
        this.updateDigitalThread(Long.valueOf(user.getUserId()), user.getNickName(), digitalThread, tasks, relations);
        //先撤销DS里的数字线程，再发布，因为现在改成保存即发布了，没有发布操作了，更新时需要将DS里的数字线程先撤销(删除)，再发布（新增）
        //撤销数字线程，即删除DS里的数字线程
        this.revokeDigitalThread(projectCode, code);
        //发布数字线程，即在DS里新增数字线程
        this.releaseDigitalThread(projectCode, code);
    }

    @Override
    @Transactional
    public void batchCopyDigitalThread(Long projectCode, String codes, Long targetProjectCode) {
        log.info("enter DigitalThreadServiceImpl.batchCopyDigitalThread() projectCode = {} codes = {} targetProjectCode = {}",
                projectCode, codes, targetProjectCode);

        UserDto user = UserUtil.getUser();

        // todo 校验当前孪生能力中心、目标孪生能力中心权限（目前无孪生能力中心 故跳过）

        String[] strings;
        if (ObjectUtils.isEmpty(strings = codes.split(StringEnum.SIGN_0.getCode()))) {
            throw new GlobalException(ResponseEnum.DATA_INVALID, codes);
        }

        Set<Long> digitalThreadCodes = Arrays.stream(strings).map(Long::parseLong).collect(Collectors.toSet());
        List<DigitalThreadEntity> digitalThreads = this.listDigitalThreadByCodes(digitalThreadCodes);

        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationService.listRelationByDigitalThreadCodes(digitalThreadCodes);

        Set<Long> taskCodes = new HashSet<>();
        List<DigitalThreadTaskRelationEntity> digitalThreadTaskRelations;
        Map<Long, List<DigitalThreadTaskRelationEntity>> relationMap = new HashMap<>();
        for (DigitalThreadTaskRelationEntity relation : relations) {
            if (relation.getPreTaskCode() > IntegerEnum.SIGN_0.getCode()) {
                taskCodes.add(relation.getPreTaskCode());
            }
            taskCodes.add(relation.getPostTaskCode());

            if (CollectionUtils.isEmpty(digitalThreadTaskRelations = relationMap.get(relation.getDigitalThreadCode()))) {
                digitalThreadTaskRelations = new ArrayList<>();
            }

            digitalThreadTaskRelations.add(relation);
            relationMap.put(relation.getDigitalThreadCode(), digitalThreadTaskRelations);
        }

        List<TaskEntity> tasks = this.taskService.list(new LambdaQueryWrapper<TaskEntity>()
                .in(TaskEntity::getCode, taskCodes));
        if (CollectionUtils.isEmpty(tasks)) {
            throw new GlobalException(ResponseEnum.DATA_INVALID, taskCodes);
        }

        Map<Long, TaskEntity> taskMap = tasks.stream()
                .collect(Collectors.toMap(TaskEntity::getCode, Function.identity(), (oldValue, newValue) -> oldValue));

        Set<Long> digitalThreadTaskCodes;
        List<TaskEntity> digitalThreadTasks;
        Map<Long, List<TaskEntity>> digitalThreadTaskMap = new HashMap<>();
        for (Map.Entry<Long, List<DigitalThreadTaskRelationEntity>> entry : relationMap.entrySet()) {
            if (CollectionUtils.isEmpty(digitalThreadTasks = digitalThreadTaskMap.get(entry.getKey()))) {
                digitalThreadTasks = new ArrayList<>();
            }

            digitalThreadTaskCodes = new HashSet<>();

            TaskEntity task;
            for (DigitalThreadTaskRelationEntity relation : entry.getValue()) {
                if (ObjectUtils.isEmpty(task = taskMap.get(relation.getPostTaskCode()))
                        || digitalThreadTaskCodes.contains(relation.getPostTaskCode())) {
                    continue;
                }
                digitalThreadTasks.add(task);
                digitalThreadTaskCodes.add(relation.getPostTaskCode());
            }

            digitalThreadTaskMap.put(entry.getKey(), digitalThreadTasks);
        }

        DigitalThreadData data = new DigitalThreadData();
        for (DigitalThreadEntity digitalThread : digitalThreads) {
            this.buildDigitalThreadData(targetProjectCode, Long.valueOf(user.getUserId()), user.getNickName(), digitalThread,
                    digitalThreadTaskMap.get(digitalThread.getCode()), relationMap.get(digitalThread.getCode()), data,
                    StringEnum.COPY.getCode());
        }

        this.saveBatch(data);
    }

    @Override
    public void exportDigitalThread(Long projectCode, String codes, HttpServletResponse response) {
        log.info("enter DigitalThreadServiceImpl.exportDigitalThread() projectCode = {} codes = {}", projectCode, codes);

        // todo 校验当前孪生能力中心、目标孪生能力中心权限（目前无孪生能力中心 故跳过）

        String[] strings;
        if (ObjectUtils.isEmpty(strings = codes.split(StringEnum.SIGN_0.getCode()))) {
            throw new GlobalException(ResponseEnum.DATA_INVALID, codes);
        }

        Set<Long> digitalThreadCodes = Arrays.stream(strings).map(Long::parseLong).collect(Collectors.toSet());
        List<DigitalThreadEntity> digitalThreads = this.listDigitalThreadByCodes(digitalThreadCodes);

        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationService.listRelationByDigitalThreadCodes(digitalThreadCodes);

        Set<Long> taskCodes = new HashSet<>();
        Set<Long> digitalThreadTaskCodes;
        List<DigitalThreadTaskRelationEntity> digitalThreadTaskRelations;
        Map<Long, Set<Long>> taskCodeMap = new HashMap<>();
        Map<Long, List<DigitalThreadTaskRelationEntity>> relationMap = new HashMap<>();
        for (DigitalThreadTaskRelationEntity relation : relations) {
            if (CollectionUtils.isEmpty(digitalThreadTaskCodes = taskCodeMap.get(relation.getDigitalThreadCode()))) {
                digitalThreadTaskCodes = new HashSet<>();
            }

            if (relation.getPreTaskCode() > IntegerEnum.SIGN_0.getCode()) {
                digitalThreadTaskCodes.add(relation.getPreTaskCode());
                taskCodes.add(relation.getPreTaskCode());
            }

            digitalThreadTaskCodes.add(relation.getPostTaskCode());
            taskCodes.add(relation.getPostTaskCode());

            taskCodeMap.put(relation.getDigitalThreadCode(), digitalThreadTaskCodes);

            if (CollectionUtils.isEmpty(digitalThreadTaskRelations = relationMap.get(relation.getDigitalThreadCode()))) {
                digitalThreadTaskRelations = new ArrayList<>();
            }

            digitalThreadTaskRelations.add(relation);
            relationMap.put(relation.getDigitalThreadCode(), digitalThreadTaskRelations);
        }

        List<TaskEntity> tasks = this.taskService.list(new LambdaQueryWrapper<TaskEntity>()
                .in(TaskEntity::getCode, taskCodes));
        if (CollectionUtils.isEmpty(tasks)) {
            throw new GlobalException(ResponseEnum.DATA_INVALID);
        }

        Map<Long, TaskEntity> taskMap = tasks.stream().collect(Collectors.toMap(TaskEntity::getCode, Function.identity()));

        DigitalThreadInfoVo vo;
        List<TaskEntity> digitalThreadTasks = new ArrayList<>();
        List<DigitalThreadInfoVo> digitalThreadInfos = new ArrayList<>();
        for (DigitalThreadEntity digitalThread : digitalThreads) {
            if (CollectionUtils.isEmpty(taskCodeMap.get(digitalThread.getCode()))) {
                continue;
            }

            TaskEntity task;
            for (Long taskCode : taskCodeMap.get(digitalThread.getCode())) {
                if (ObjectUtils.isEmpty(task = taskMap.get(taskCode))) {
                    continue;
                }
                digitalThreadTasks.add(task);
            }

            vo = DigitalThreadInfoVo.builder()
                    .digitalThread(digitalThread)
                    .tasks(digitalThreadTasks)
                    .relations(relationMap.get(digitalThread.getCode()))
                    .build();

            digitalThreadInfos.add(vo);

        }

         // 提取所有记录的 belongEntityCode
        List<String> belongEntityCodes = digitalThreads.stream()
                .map(DigitalThreadEntity::getBelongEntityCode)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        // 调用另一个接口查询对应名称
        Map<String, String> entityNameMap = getEntityNames(belongEntityCodes);

        // 将查询到的名称设置回每个记录
        for (DigitalThreadEntity entity : digitalThreads) {
            String belongEntityCodeValue = entity.getBelongEntityCode();
            if (belongEntityCodeValue != null && entityNameMap.containsKey(belongEntityCodeValue)) {
                entity.setBelongEntityName(entityNameMap.get(belongEntityCodeValue));
            }
        }

        this.downloadDigitalThread(digitalThreadInfos, response);
    }

    // 假设有一个方法 getEntityNames 来查询实体名称
    private Map<String, String> getEntityNames(List<String> belongEntityCodes) {
        Map<String, String> entityNameMap = new HashMap<>();
        String resultStr = null;
        try {
            resultStr = HttpUtil.post(getEntitiesByCodesUrl, JSON.toJSONString(belongEntityCodes));
            log.info("调用builder查询实体名称结束,url={},入参={},结果={}", getEntitiesByCodesUrl, JSON.toJSON(belongEntityCodes), JSON.toJSON(resultStr));
        } catch (Exception e) {
            log.error("调用builder查询实体名称异常,url={},入参={},e={}", getEntitiesByCodesUrl, JSON.toJSON(belongEntityCodes), e);
        }
        if(StrUtil.isNotEmpty(resultStr)) {
            JSONObject jsonObject = JSON.parseObject(resultStr);
            if (jsonObject != null && jsonObject.containsKey("code") && jsonObject.get("code").equals(0)) {
                JSONArray twinEntityArray = jsonObject.getJSONArray("data");
                List<DigitalTwinEntity> digitalTwinEntityList = twinEntityArray.toJavaList(DigitalTwinEntity.class);
                //将实体编码、名称组成map供取名称用
                for (DigitalTwinEntity digitalTwinEntity : digitalTwinEntityList) {
                    entityNameMap.put(digitalTwinEntity.getEntityCode(), digitalTwinEntity.getEntityName());
                }
            }
        }
        return entityNameMap;
    }

    @Override
    public void importDigitalThread(Long projectCode, MultipartFile file) {
        log.info("enter DigitalThreadServiceImpl.importDigitalThread() projectCode = {}", projectCode);

        UserDto user = UserUtil.getUser();

        // todo 根据孪生能力中心 code 校验权限（当前无孪生能力中心 故跳过）

        String json;
        if (!StringUtils.hasText(json = this.fileToString(file))) {
            throw new GlobalException(ResponseEnum.DATA_INVALID, json);
        }

        List<DigitalThreadInfoVo> digitalThreadInfos;
        try {
            digitalThreadInfos = this.objectMapper.readValue(json, new TypeReference<List<DigitalThreadInfoVo>>() {});
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.PARSE_ERROR, json);
        }

        DigitalThreadData data = new DigitalThreadData();
        for (DigitalThreadInfoVo digitalThread : digitalThreadInfos) {
            this.buildDigitalThreadData(projectCode, Long.valueOf(user.getUserId()), user.getNickName(), digitalThread.getDigitalThread(),
                    digitalThread.getTasks(), digitalThread.getRelations(), data, StringEnum.IMPORT.getCode());
        }

        this.saveBatch(data);
    }

    @Override
    public Object twinBodyTree(Long projectCode) {
        log.info("enter DigitalThreadServiceImpl.twinBodyTree(),projectCode:{}", projectCode);

        APIResponse response;

        try {

            response = this.restTemplateBuilder.build().getForObject(this.twinBodyTreeUrl+"?center="+projectCode, APIResponse.class);

            if (ObjectUtils.isEmpty(response) || response.getFailed()) {
                log.error("Failed to post twin-body-tree-url {}, projectCode:{}!", this.twinBodyTreeUrl, projectCode);
                return null;
            }

            return response.getData();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Failed to post twin-body-tree-url {}!", this.twinBodyTreeUrl);
            return null;
        }
    }

    /**
     * 数字线程列表,不分页,按前端要求格式化后的
     *
     * @param projectCode
     * @param digitalThreadName
     * @param belongEntityCode
     * @return
     */
    @Override
    public List<DigitalThreadEntityDTO> getDigitalThreadListV2(Long projectCode, String digitalThreadName, String belongEntityCode) {
        List<DigitalThreadEntityDTO> resultList = new ArrayList<>();
        LambdaQueryWrapper<DigitalThreadEntity> wrapper = new LambdaQueryWrapper<>();
        if (projectCode != null){
            wrapper.eq(DigitalThreadEntity::getProjectCode, projectCode);
        }
        if (StrUtil.isNotEmpty(digitalThreadName)){
            wrapper.eq(DigitalThreadEntity::getName, digitalThreadName);
        }
        if (StrUtil.isNotEmpty(belongEntityCode)){
            wrapper.eq(DigitalThreadEntity::getBelongEntityCode, belongEntityCode);
        }
        List<DigitalThreadEntity> digitalThreadEntityList = this.digitalThreadMapper.selectList(wrapper);
        for (DigitalThreadEntity digitalThreadEntity : digitalThreadEntityList) {
            DigitalThreadEntityDTO digitalThreadEntityDTO = new DigitalThreadEntityDTO();
            BeanUtils.copyProperties(digitalThreadEntity, digitalThreadEntityDTO);
            String globalParams = digitalThreadEntity.getGlobalParams();
            List<PropertyVo> globalParamList = JSON.parseArray(globalParams, PropertyVo.class);

            List<DigitalThreadGlobalParamDTO> globalParamDTOList = new ArrayList<>();
            if (CollUtil.isNotEmpty(globalParamList)){
                for (PropertyVo propertyVo : globalParamList) {
                    DigitalThreadGlobalParamDTO digitalThreadGlobalParamDTO = new DigitalThreadGlobalParamDTO();
                    digitalThreadGlobalParamDTO.setName(propertyVo.getProp());
                    digitalThreadGlobalParamDTO.setDataType(propertyVo.getType());
                    Map<String, Object> extraInfosMap = new HashMap<>();
                    extraInfosMap.put("defaultValue", propertyVo.getValue());
                    digitalThreadGlobalParamDTO.setExtraInfos(extraInfosMap);
                    globalParamDTOList.add(digitalThreadGlobalParamDTO);
                    digitalThreadEntityDTO.setGlobalParams(globalParamDTOList);
                }
            }
            resultList.add(digitalThreadEntityDTO);
        }
        return resultList;
    }

    /**
     * 批量保存
     * @param data
     */
    private void saveBatch(DigitalThreadData data) {
        if (!CollectionUtils.isEmpty(data.getDigitalThreads())) {
            this.saveBatch(data.getDigitalThreads());
        }

        if (!CollectionUtils.isEmpty(data.getDigitalThreadLogs())) {
            this.digitalThreadLogService.saveBatch(data.getDigitalThreadLogs());
        }

        this.taskService.saveBatch(data.getTasks(), data.getTaskLogs());

        this.digitalThreadTaskRelationService.saveBatch(data.getRelations(), data.getRelationLogs());
    }

    /**
     * 构建数字线程数据
     * @param projectCode
     * @param userId
     * @param username
     * @param digitalThread
     * @param tasks
     * @param relations
     * @param data
     * @param suffix
     */
    private void buildDigitalThreadData(Long projectCode, Long userId, String username, DigitalThreadEntity digitalThread,
                                        List<TaskEntity> tasks, List<DigitalThreadTaskRelationEntity> relations,
                                        DigitalThreadData data, String suffix) {
        Long newTaskCode;
        TaskLogEntity taskLog;
        List<TaskEntity> addTasks = data.getTasks();
        List<TaskLogEntity> addTaskLogs = data.getTaskLogs();
        Map<Long, Long> taskCodeMap = new HashMap<>(tasks.size());
        for (TaskEntity task : tasks) {
            newTaskCode = CodeGenerateUtil.getInstance().genCode();
            taskCodeMap.put(task.getCode(), newTaskCode);

            task.setId(null);
            task.setProjectCode(projectCode);
            task.setCode(newTaskCode);
            task.setVersion(IntegerEnum.SIGN_1.getCode());
            task.setCreateTime(null);
            task.setUpdateTime(null);
            addTasks.add(task);

            taskLog = new TaskLogEntity(task);
            taskLog.setOperator(userId);
            taskLog.setModifyBy(username);
            addTaskLogs.add(taskLog);
        }

        data.setTasks(addTasks);
        data.setTaskLogs(addTaskLogs);

        digitalThread.setId(null);
        digitalThread.setProjectCode(projectCode);
        digitalThread.setCode(CodeGenerateUtil.getInstance().genCode());
        digitalThread.setUserId(userId);
        digitalThread.setUsername(username);
        digitalThread.setName(this.generateName(digitalThread.getName(), suffix));
        digitalThread.setVersion(IntegerEnum.SIGN_1.getCode());
        digitalThread.setReleaseState(LineStateEnum.OFF_LINE);
        digitalThread.setCreateTime(null);
        digitalThread.setUpdateTime(null);

        List<TaskLocationVo> taskLocations;
        if (StringUtils.hasText(digitalThread.getLocations())) {
            try {
                taskLocations = this.objectMapper.readValue(digitalThread.getLocations(), new TypeReference<List<TaskLocationVo>>() {});

                for (TaskLocationVo location : taskLocations) {
                    location.setTaskCode(taskCodeMap.get(location.getTaskCode()));
                }

                digitalThread.setLocations(this.objectMapper.writeValueAsString(taskLocations));
            } catch (Exception e) {
                log.error(ResponseEnum.PARSE_ERROR.getZhMsg());
                return;
            }
        }

        data.getDigitalThreads().add(digitalThread);

        DigitalThreadLogEntity digitalThreadLog = new DigitalThreadLogEntity(digitalThread);
        digitalThreadLog.setOperator(userId);
        digitalThreadLog.setModifyBy(username);
        data.getDigitalThreadLogs().add(digitalThreadLog);

        DigitalThreadTaskRelationLogEntity relationLog;
        List<DigitalThreadTaskRelationEntity> digitalThreadTaskRelations = data.getRelations();
        List<DigitalThreadTaskRelationLogEntity> digitalThreadTaskRelationLogs = data.getRelationLogs();
        for (DigitalThreadTaskRelationEntity relation : relations) {
            relation.setId(null);
            relation.setProjectCode(projectCode);
            relation.setDigitalThreadCode(digitalThread.getCode());
            relation.setDigitalThreadVersion(digitalThread.getVersion());
            relation.setCreateTime(null);
            relation.setUpdateTime(null);

            if (relation.getPreTaskCode() > 0) {
                relation.setPreTaskCode(taskCodeMap.get(relation.getPreTaskCode()));
                relation.setPreTaskVersion(IntegerEnum.SIGN_1.getCode());
            }

            relation.setPostTaskCode(taskCodeMap.get(relation.getPostTaskCode()));
            relation.setPostTaskVersion(IntegerEnum.SIGN_1.getCode());

            digitalThreadTaskRelations.add(relation);

            relationLog = new DigitalThreadTaskRelationLogEntity(relation);
            relationLog.setOperator(userId);
            relationLog.setModifyBy(username);
            digitalThreadTaskRelationLogs.add(relationLog);
        }

        data.setRelations(digitalThreadTaskRelations);
        data.setRelationLogs(digitalThreadTaskRelationLogs);

        // todo 复制定时任务（第一版无定时任务 故跳过）
    }

    /**
     * 更新数字线程
     * @param userId
     * @param username
     * @param entity
     * @param tasks
     * @param relations
     */
    private void updateDigitalThread(Long userId, String username, DigitalThreadEntity entity, List<TaskEntity> tasks,
                                     List<DigitalThreadTaskRelationEntity> relations) {

        this.saveOrUpdateDigitalThread(userId, username, entity);

        this.taskService.saveOrUpdateTaskBatch(entity.getUserId(), entity.getUsername(), entity.getProjectCode(), tasks);

        this.digitalThreadTaskRelationService.saveRelation(userId, username, entity, tasks, relations);
    }

    /**
     * 保存数字线程定义
     * @param entity
     * @param tasks
     * @param relations
     */
    private APIResponse saveDigitalThread(DigitalThreadEntity entity, List<TaskEntity> tasks, List<DigitalThreadTaskRelationEntity> relations) {
        try {
            this.saveOrUpdateDigitalThread(entity.getUserId(), entity.getUsername(), entity);

            this.taskService.saveOrUpdateTaskBatch(entity.getUserId(), entity.getUsername(), entity.getProjectCode(), tasks);

            this.digitalThreadTaskRelationService.saveRelation(entity.getUserId(), entity.getUsername(), entity, tasks, relations);
        } catch (Exception e) {
            return APIResponse.failure(-1, e.getMessage());
        }
        return APIResponse.success();
    }

    /**
     * 保存或更新数字线程
     * @param userId
     * @param username
     * @param entity
     */
    private void saveOrUpdateDigitalThread(Long userId, String username, DigitalThreadEntity entity) {
        //1.保存工作流
        DigitalThreadLogEntity lastLog = this.digitalThreadLogService.getDigitalThreadLastLogByCode(entity.getCode());
        int oldVersion = ObjectUtils.isEmpty(lastLog) ? IntegerEnum.SIGN_0.getCode() : lastLog.getVersion();
        entity.setOldVersion(oldVersion);
        entity.setVersion(oldVersion + IntegerEnum.SIGN_1.getCode());

        if (!ObjectUtils.isEmpty(entity.getId())) {
            entity.setUpdateUserId(userId);
            entity.setUpdateUsername(username);
        }

        this.saveOrUpdate(entity);

        //2.保存工作流日志
        DigitalThreadLogEntity digitalThreadLog = new DigitalThreadLogEntity(entity);
        digitalThreadLog.setId(null);
        digitalThreadLog.setOperator(userId);
        digitalThreadLog.setModifyBy(username);

        this.digitalThreadLogService.save(digitalThreadLog);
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
     * 校验数字线程状态
     * @param entity
     * @param isThrowException
     * @return
     */
    private boolean checkDigitalThreadState(DigitalThreadEntity entity, boolean isThrowException) {
        /*if (LineStateEnum.ON_LINE.equals(entity.getReleaseState())) {
            if (isThrowException) {
                throw new GlobalException(ResponseEnum.DIGITAL_THREAD_IS_ALREADY_ONLINE, entity.getName());
            } else {
                return false;
            }
        }*/

        List<DigitalThreadInstanceEntity> digitalThreadInstances = this.digitalThreadInstanceMapper
                .selectList(new LambdaQueryWrapper<DigitalThreadInstanceEntity>()
                .eq(DigitalThreadInstanceEntity::getDigitalThreadCode, entity.getCode())
                .in(DigitalThreadInstanceEntity::getState, Constent.INCOMPLETE_STATE));
        if (!CollectionUtils.isEmpty(digitalThreadInstances) && isThrowException) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_IS_RUNNING, entity.getName());
        }

        // todo 校验是否有其它数字线程在引用 momo

        return true;
    }

    /**
     * 解析数字线程任务关系信息
     * @param digitalThreadTaskRelationJson
     * @param tasks
     * @return
     */
    private List<DigitalThreadTaskRelationEntity> parseDigitalThreadTaskRelation(String digitalThreadTaskRelationJson, List<TaskEntity> tasks) {
        try {
            List<DigitalThreadTaskRelationEntity> digitalThreadTaskRelations = this.objectMapper.readValue(digitalThreadTaskRelationJson,
                    new TypeReference<List<DigitalThreadTaskRelationEntity>>() {});
            if (CollectionUtils.isEmpty(digitalThreadTaskRelations)) {
                throw new GlobalException(ResponseEnum.DATA_INVALID);
            }

            boolean hasHeadNode = false;
            Long preTaskCode, postTaskCode;
            Set<Long> headRelation;
            Set<Long> relationTaskCodes = new HashSet<>();
            for (DigitalThreadTaskRelationEntity relation : digitalThreadTaskRelations) {
                if (ObjectUtils.isEmpty(postTaskCode = relation.getPostTaskCode()) || postTaskCode <= 0) {
                    throw new GlobalException(ResponseEnum.DATA_INVALID, digitalThreadTaskRelationJson);
                }

                relationTaskCodes.add(postTaskCode);

                if (!ObjectUtils.isEmpty(preTaskCode = relation.getPreTaskCode()) && preTaskCode > 0) {
                    relationTaskCodes.add(preTaskCode);
                    continue;
                }

                hasHeadNode = true;

                headRelation = new HashSet<>();
                //下面检查任务节点是否存在环的方法有问题，不要用了
                //this.checkAcyclic(postTaskCode, headRelation, digitalThreadTaskRelations);
            }

            Set<Long> taskCodes = tasks.stream().map(TaskEntity::getCode).collect(Collectors.toSet());

            if (!hasHeadNode) {
                throw new GlobalException(ResponseEnum.DATA_INVALID, digitalThreadTaskRelationJson);
            }

            if (taskCodes.size() != relationTaskCodes.size() || !taskCodes.containsAll(relationTaskCodes)) {
                throw new GlobalException(ResponseEnum.DATA_INVALID, digitalThreadTaskRelationJson);
            }

            return digitalThreadTaskRelations;
        } catch (GlobalException e) {
            throw e;
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.REQUEST_PARAMETER_INVALID, e, digitalThreadTaskRelationJson);
        }
    }

    /**
     * 解析任务定义信息
     * @param taskDefinitionJson
     * @return
     */
    private List<TaskEntity> parseTaskDefinition(String taskDefinitionJson) {
        try {
            List<TaskEntity> tasks = this.objectMapper.readValue(taskDefinitionJson, new TypeReference<List<TaskEntity>>() {});
            if (CollectionUtils.isEmpty(tasks)) {
                throw new GlobalException(ResponseEnum.DATA_INVALID);
            }

            for (TaskEntity task : tasks) {
                // todo 校验任务参数 momo
            }

            return tasks;
        } catch (GlobalException e) {
            throw e;
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.REQUEST_PARAMETER_INVALID, e, taskDefinitionJson);
        }
    }

    /**
     * 校验 DAG
     * @param preTaskCode
     * @param currentPath
     * @param relations
     */
    private void checkAcyclic(Long preTaskCode, Set<Long> currentPath, List<DigitalThreadTaskRelationEntity> relations) {
        if (CollectionUtils.isEmpty(relations)) {
            return;
        }

        Long postTaskCode;
        for (DigitalThreadTaskRelationEntity relation : relations) {
            if (ObjectUtils.isEmpty(postTaskCode = relation.getPostTaskCode()) || postTaskCode <= 0) {
                continue;
            }

            if (!preTaskCode.equals(relation.getPreTaskCode())) {
                continue;
            }

            if (currentPath.contains(postTaskCode)) {
                throw new GlobalException(ResponseEnum.DIGITAL_THREAD_NODE_HAS_LOOP);
            }

            currentPath.add(postTaskCode);

            this.checkAcyclic(postTaskCode, currentPath, relations);
        }
    }

    /**
     * 根据数字线程 codes 获取数字线程
     * @param digitalThreadCodes
     * @return
     */
    private List<DigitalThreadEntity> listDigitalThreadByCodes(Set<Long> digitalThreadCodes) {
        List<DigitalThreadEntity> digitalThreads = this.digitalThreadMapper.selectList(new LambdaQueryWrapper<DigitalThreadEntity>()
                .in(DigitalThreadEntity::getCode, digitalThreadCodes));
        if (CollectionUtils.isEmpty(digitalThreads)) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_DEFINITION_NOT_EXIST, digitalThreadCodes);
        }

        return digitalThreads;
    }

    /**
     * 根据孪生能力中心 code 和名称获取数字线程
     * @param projectCode
     * @param name
     * @return
     */
    private DigitalThreadEntity getDigitalThreadByProjectCodeAndName(Long projectCode, String name) {
        return this.digitalThreadMapper.selectOne(new LambdaQueryWrapper<DigitalThreadEntity>()
                .eq(DigitalThreadEntity::getProjectCode, projectCode)
                .eq(DigitalThreadEntity::getName, name));
    }

    /**
     * 自动生成名称
     * @param originalName
     * @param suffix
     * @return
     */
    private String generateName(String originalName, String suffix) {
        StringBuilder name = new StringBuilder();
        if (originalName.contains(StringEnum.SIGN_3.getCode())) {
            name.append(originalName.split(StringEnum.SIGN_3.getCode())[0]);
        } else {
            name.append(originalName);
        }

        return name.append(StringEnum.SIGN_3.getCode())
                .append(suffix)
                .append(StringEnum.SIGN_3.getCode())
                .append(DateTimeUtil.generateTimestamp(null, DateTimeUtil.FORMATTER_1)).toString();
    }

    /**
     * 下载数字线程文件
     * @param list
     * @param response
     */
    private void downloadDigitalThread(List<DigitalThreadInfoVo> list, HttpServletResponse response) {

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        try (
                ServletOutputStream out = response.getOutputStream();
                BufferedOutputStream buff = new BufferedOutputStream(out);
            ) {
                buff.write(this.objectMapper.writeValueAsString(list).getBytes(StandardCharsets.UTF_8));
                buff.flush();
        } catch (IOException e) {
            throw new GlobalException(ResponseEnum.DOWNLOAD_ERROR);
        }
    }

    /**
     * 文件转 string
     * @param file
     * @return
     */
    private String fileToString(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            return IOUtils.toString(inputStream, StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("Failed to read file!", e);
            return null;
        }
    }

}
