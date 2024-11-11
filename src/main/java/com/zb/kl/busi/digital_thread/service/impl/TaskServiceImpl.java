package com.zb.kl.busi.digital_thread.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxl.sso.core.user.XxlSsoUser;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.digital_thread.entity.*;
import com.zb.kl.busi.digitaltwin.dto.DigitalTwinDefine;
import com.zb.kl.busi.digitaltwin.dto.DigitalTwinParameters;
import com.zb.kl.kldtcommons.enums.ConditionTypeEnum;
import com.zb.kl.kldtcommons.enums.FlagEnum;
import com.zb.kl.kldtcommons.enums.LineStateEnum;
import com.zb.kl.kldtcommons.enums.TaskExecuteTypeEnum;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadMapper;
import com.zb.kl.busi.digital_thread.mapper.TaskMapper;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadLogService;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadTaskRelationService;
import com.zb.kl.busi.digital_thread.service.ITaskLogService;
import com.zb.kl.busi.digital_thread.service.ITaskService;
import com.zb.kl.common.IntegerEnum;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.common.StringEnum;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.util.CodeGenerateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author: guo hao
 * @date: 2024/1/11 15:48
 * @description: 任务 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl extends ServiceImpl<TaskMapper, TaskEntity> implements ITaskService {

    private final DigitalThreadMapper digitalThreadMapper;

    private final IDigitalThreadLogService digitalThreadLogService;

    private final TaskMapper taskMapper;

    private final ITaskLogService taskLogService;

    private final IDigitalThreadTaskRelationService digitalThreadTaskRelationService;

    private final ObjectMapper objectMapper;

    @Override
    public PageInfo<TaskEntity> listTaskPage(Long projectCode, Long currentPage, Long pageSize, String taskName, String taskType) {
        log.info("enter TaskServiceImpl.listTaskPage() projectCode = {} currentPage = {} pageSize = {} taskName = {} taskType = {}",
                projectCode, currentPage, pageSize, taskName, taskType);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 根据 projectCode 获取孪生能力中心并鉴权（目前没有孪生能力中心 故跳过）

        LambdaQueryWrapper<TaskEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(taskName)) {
            wrapper.like(TaskEntity::getName, taskName);
        }

        if (StringUtils.hasText(taskType)) {
            wrapper.like(TaskEntity::getTaskType, taskType);
        }

        wrapper.orderByDesc(TaskEntity::getUpdateTime);

        IPage<TaskEntity> page = new Page<>(currentPage, pageSize);
        IPage<TaskEntity> result = this.taskMapper.selectPage(page, wrapper);

        Set<Long> taskCodes = result.getRecords().stream().map(TaskEntity::getCode).collect(Collectors.toSet());
        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationService.listRelationByTaskCodes(taskCodes);

        Map<Long, DigitalThreadEntity> digitalThreadMap = this.getDigitalThreadByRelations(relations);

        Map<Long, Map<Long, String>> upstreamTaskMap = this.getUpstreamTaskByRelations(taskCodes, relations);

        Map<Long, String> upstreamTasks;
        DigitalThreadEntity digitalThread;
        for (TaskEntity entity : result.getRecords()) {
            if (!ObjectUtils.isEmpty(digitalThread = digitalThreadMap.get(entity.getCode()))) {
                entity.setProcessDefinitionCode(digitalThread.getCode());
                entity.setProcessDefinitionName(digitalThread.getName());
                entity.setProcessDefinitionVersion(digitalThread.getVersion());
                entity.setProcessReleaseState(digitalThread.getReleaseState());
            }

            if (!CollectionUtils.isEmpty(upstreamTasks = upstreamTaskMap.get(entity.getCode()))) {
                entity.setUpstreamTaskMap(upstreamTasks);
            }
        }

        return PageInfo.page(result);
    }

    @Override
    public TaskEntity getTask(Long projectCode, Long code) {
        log.info("enter TaskServiceImpl.getTask() projectCode = {} code = {}", projectCode, code);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 根据孪生能力中心 code 获取孪生能力中心并鉴权（目前没有孪生能力中心 故跳过）

        TaskEntity entity = this.checkTask(code);

        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationService
                .listRelationByTaskCodes(new HashSet<>(Collections.singletonList(code)));
        if (CollectionUtils.isEmpty(relations)) {
            return entity;
        }

        List<DigitalThreadTaskRelationEntity> upstreamRelations = new ArrayList<>();
        for (DigitalThreadTaskRelationEntity relation : relations) {
            if (relation.getPreTaskCode() == 0 || !code.equals(relation.getPostTaskCode())) {
                continue;
            }

            upstreamRelations.add(relation);
        }

        entity.setProcessTaskRelationList(upstreamRelations);

        return entity;
    }

    @Override
    @Transactional
    public void addTask(Long projectCode, Long digitalThreadCode, String upstreamTaskCodes, String taskDefinitionJson) {
        log.info("enter TaskServiceImpl.addTask() projectCode = {} digitalThreadCode = {} upstreamTaskCodes = {} taskDefinitionJson = {}",
                projectCode, digitalThreadCode, upstreamTaskCodes, taskDefinitionJson);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 根据 projectCode 获取孪生能力中心并鉴权（目前没有孪生能力中心 故跳过）

        DigitalThreadEntity digitalThread = this.checkDigitalThread(digitalThreadCode, true);

        TaskEntity entity;
        try {
            entity = this.objectMapper.readValue(taskDefinitionJson, new TypeReference<TaskEntity>() {});
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.PARSE_ERROR);
        }

        // todo 校验任务参数 momo

        entity.setProjectCode(projectCode);
        entity.setUserId(user.getUserId());
        entity.setUsername(user.getUsername());
        entity.setVersion(1);

        this.obtainDigitalThreadVersion(digitalThread);

        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationService.list(new LambdaQueryWrapper<DigitalThreadTaskRelationEntity>()
                .eq(DigitalThreadTaskRelationEntity::getDigitalThreadCode, digitalThread.getCode())
                .eq(DigitalThreadTaskRelationEntity::getDigitalThreadVersion, digitalThread.getOldVersion()));

        DigitalThreadTaskRelationEntity relation;
        String[] codes = upstreamTaskCodes.split(StringEnum.SIGN_0.getCode());
        if (ObjectUtils.isEmpty(codes)) {
            relation = DigitalThreadTaskRelationEntity.builder()
                    .postTaskCode(entity.getCode())
                    .postTaskVersion(entity.getVersion())
                    .conditionType(ConditionTypeEnum.NONE)
                    .conditionParams(StringEnum.SIGN_1.getCode())
                    .build();
            relations.add(relation);
        } else {
            Set<Long> currentUpstreamCodes = Arrays.stream(codes).map(Long::parseLong).collect(Collectors.toSet());
            List<TaskEntity> upstreamTasks = this.taskMapper.selectList(new LambdaQueryWrapper<TaskEntity>()
                    .in(TaskEntity::getCode, currentUpstreamCodes));
            Set<Long> upstreamCodes = upstreamTasks.stream().map(TaskEntity::getCode).collect(Collectors.toSet());
            Set<Long> absentCodes = currentUpstreamCodes.stream().filter(code -> !upstreamCodes.contains(code)).collect(Collectors.toSet());
            if (!CollectionUtils.isEmpty(absentCodes)) {
                String taskCodes = StringUtils.collectionToDelimitedString(absentCodes, StringEnum.SIGN_0.getCode());
                throw new GlobalException(ResponseEnum.TASK_DEFINITION_NOT_EXIST, taskCodes);
            }

            for (TaskEntity upstreamTask : upstreamTasks) {
                relation = DigitalThreadTaskRelationEntity.builder()
                        .preTaskCode(upstreamTask.getCode())
                        .preTaskVersion(upstreamTask.getVersion())
                        .postTaskCode(entity.getCode())
                        .postTaskVersion(entity.getVersion())
                        .conditionType(ConditionTypeEnum.NONE)
                        .conditionParams(StringEnum.SIGN_1.getCode())
                        .build();
                relations.add(relation);
            }
        }

        this.saveTask(digitalThread, entity, relations);
    }

    @Override
    @Transactional
    public void deleteTask(Long projectCode, Long code) {
        log.info("enter TaskServiceImpl.deleteTask() projectCode = {} code = {}", projectCode, code);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 根据孪生能力中心 code 获取孪生能力中心并鉴权（目前没有孪生能力中心 故跳过）

        TaskEntity entity = this.checkTask(code);

        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationService
                .listRelationByTaskCodes(new HashSet<>(Collections.singletonList(code)));

        DigitalThreadEntity digitalThread = this.checkDigitalThread(relations.get(0).getDigitalThreadCode(), true);

        if (this.hasDownstreamTasks(code, relations)) {
            throw new GlobalException(ResponseEnum.TASK_HAS_DOWNSTREAM_NODE, code);
        }

        this.taskMapper.deleteById(entity.getId());

        this.taskLogService.remove(new LambdaQueryWrapper<TaskLogEntity>()
                .eq(TaskLogEntity::getCode, code));

        this.obtainDigitalThreadVersion(digitalThread);

        this.updateDigitalThread(user.getUserId(), user.getUsername(), digitalThread);

        if (!this.hasUpstreamTasks(code, relations)) {
            return;
        }

        List<DigitalThreadTaskRelationEntity> allRelations = this.removeDigitalThreadTaskRelation(digitalThread, code);

        this.digitalThreadTaskRelationService.saveRelation(user.getUserId(), user.getUsername(), digitalThread, null, allRelations);
    }

    @Override
    @Transactional
    public void updateTask(Long projectCode, Long code, String taskDefinitionJson, String upstreamTaskCodes) {
        log.info("enter TaskServiceImpl.updateTask() projectCode = {} code = {} taskDefinitionJson = {} upstreamTaskCodes = {}",
                projectCode, code, taskDefinitionJson, upstreamTaskCodes);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 根据孪生能力中心 code 获取孪生能力中心并鉴权（目前没有孪生能力中心 故跳过）

        TaskEntity entity = this.checkTask(code);

        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationService
                .listRelationByTaskCodes(new HashSet<>(Collections.singletonList(code)));

        DigitalThreadEntity digitalThread = this.checkDigitalThread(relations.get(0).getDigitalThreadCode(), false);
        if (LineStateEnum.ON_LINE.equals(digitalThread.getReleaseState()) && FlagEnum.YES.equals(entity.getFlag())) {
            if (!TaskExecuteTypeEnum.STREAM.equals(entity.getTaskExecuteType())) {
                throw new GlobalException(ResponseEnum.NOT_SUPPORT_UPDATE_TASK_DEFINITION, entity.getName());
            }
        }

        TaskEntity task;
        try {
            task = this.objectMapper.readValue(taskDefinitionJson, new TypeReference<TaskEntity>() {});
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.PARSE_ERROR);
        }

        // todo 校验任务参数 momo

        Map<Long, TaskLogEntity> taskLogMap = this.listTaskLastLogByCodes(Collections.singletonList(code));

        task.setId(entity.getId());
        task.setProjectCode(entity.getProjectCode());
        task.setUserId(entity.getUserId());
        task.setUsername(entity.getUsername());
        task.setVersion(taskLogMap.get(code).getVersion() + IntegerEnum.SIGN_1.getCode());

        this.obtainDigitalThreadVersion(digitalThread);

        List<DigitalThreadTaskRelationEntity> allRelations = this.removeDigitalThreadTaskRelation(digitalThread, code);

        List<TaskEntity> upstreamTasks = null;
        Set<Long> codes = Arrays.stream(upstreamTaskCodes.split(StringEnum.SIGN_0.getCode()))
                .map(Long::parseLong).collect(Collectors.toSet());
        if (!ObjectUtils.isEmpty(codes)) {

            upstreamTasks = this.taskMapper.selectList(new LambdaQueryWrapper<TaskEntity>()
                    .in(TaskEntity::getCode, codes));
            if (CollectionUtils.isEmpty(upstreamTasks)) {
                throw new GlobalException(ResponseEnum.TASK_DEFINITION_NOT_EXIST,
                        StringUtils.collectionToDelimitedString(codes, StringEnum.SIGN_0.getCode()));
            }

            DigitalThreadTaskRelationEntity relation;
            for (Long taskCode : codes) {
                for (TaskEntity upstreamTask : upstreamTasks) {
                    if (!taskCode.equals(upstreamTask.getCode())) {
                        continue;
                    }

                    relation = DigitalThreadTaskRelationEntity.builder()
                            .projectCode(digitalThread.getProjectCode())
                            .digitalThreadCode(digitalThread.getCode())
                            .digitalThreadVersion(digitalThread.getVersion())
                            .preTaskCode(upstreamTask.getCode())
                            .preTaskVersion(upstreamTask.getVersion())
                            .postTaskCode(task.getCode())
                            .postTaskVersion(task.getVersion())
                            .conditionParams(StringEnum.SIGN_1.getCode())
                            .build();

                    allRelations.add(relation);
                }
            }
        }

        this.updateTask(user.getUserId(), user.getUsername(), digitalThread, task, upstreamTasks, allRelations);
    }

    @Override
    @Transactional
    public void saveOrUpdateTaskBatch(Long userId, String username, Long projectCode, List<TaskEntity> tasks) {
        log.info("enter TaskServiceImpl.saveOrUpdateTaskBatch() userId = {} username = {} projectCode = {} tasks = {}",
                userId, username, projectCode, tasks);

        if (CollectionUtils.isEmpty(tasks)) {
            return;
        }

        List<Long> codes = tasks.stream().map(TaskEntity::getCode).collect(Collectors.toList());
        Map<Long, TaskLogEntity> taskLastLogMap = this.listTaskLastLogByCodes(codes);

        TaskLogEntity taskLastLog, taskLogEntity;
        List<TaskLogEntity> taskLogs = new ArrayList<>(tasks.size());
        for (TaskEntity task : tasks) {
            if (ObjectUtils.isEmpty(taskLastLog = taskLastLogMap.get(task.getCode()))) {
                task.setVersion(IntegerEnum.SIGN_1.getCode());
            } else {
                task.setVersion(taskLastLog.getVersion() + IntegerEnum.SIGN_1.getCode());
            }

            //孪生体节点时解析twinId记录到任务定义表task_definition
            if ("DIGITALTWIN".equalsIgnoreCase(task.getTaskType())){
                String taskParams = task.getTaskParams();
                log.info("孪生体节点参数taskParams={}", JSON.toJSON(taskParams));
                //孪生体节点参数
                DigitalTwinParameters dtParameters = JSON.parseObject(taskParams, DigitalTwinParameters.class);
                //孪生体节点参数
                DigitalTwinDefine dtDefine = dtParameters.getDtDefine();
                //孪生体信息
                TwinningDefinition twinningDefinition = dtDefine.getTwin();
                //孪生体id
                String twinId = twinningDefinition.getId();
                task.setTwinBodyId(twinId);
            }else if ("ENTITY".equalsIgnoreCase(task.getTaskType())){
                //实体类型
                String taskParams = task.getTaskParams();
                log.info("实体节点参数taskParams={}", JSON.toJSON(taskParams));
                //孪生体节点参数
                DigitalTwinParameters dtParameters = JSON.parseObject(taskParams, DigitalTwinParameters.class);
                //孪生体节点参数
                DigitalTwinDefine dtDefine = dtParameters.getDtDefine();
                //孪生体信息
                TwinningDefinition twinningDefinition = dtDefine.getTwin();
                //孪生体id
                String twinId = twinningDefinition.getId();
                task.setTwinBodyId(twinId);
                task.setEntityCode(dtParameters.getEntityCode());
            }else if ("DIGITALSYSTEM".equalsIgnoreCase(task.getTaskType())){
                //数据源
                String taskParams = task.getTaskParams();
                log.info("实体节点参数taskParams={}", JSON.toJSON(taskParams));
                //孪生体节点参数
                DigitalTwinParameters dtParameters = JSON.parseObject(taskParams, DigitalTwinParameters.class);
                /*//孪生体节点参数
                DigitalTwinDefine dtDefine = dtParameters.getDtDefine();
                //孪生体信息
                TwinningDefinition twinningDefinition = dtDefine.getTwin();
                //孪生体id
                String twinId = twinningDefinition.getId();
                task.setTwinBodyId(twinId);*/
                task.setDigitalSystemId(dtParameters.getDigitalSystemId());
            }

            task.setProjectCode(projectCode);
            task.setUserId(userId);
            task.setUsername(username);

            if (!ObjectUtils.isEmpty(task.getId())) {
                task.setUpdateUserId(userId);
                task.setUpdateUsername(username);
            }

            //可用状态：1-可用，注：此处若是false则工作流运行时不会生成任务实例
            task.setFlag(FlagEnum.YES);
            //生成任务节点日志记录task_definition_log
            taskLogEntity = new TaskLogEntity(task);
            taskLogEntity.setId(null);

            taskLogs.add(taskLogEntity);
        }

        this.saveOrUpdateBatch(tasks);

        this.taskLogService.saveBatch(taskLogs);
    }

    @Override
    @Transactional
    public void deleteTaskByCodes(Set<Long> codes) {
        log.info("enter TaskServiceImpl.deleteTaskByCodes() codes = {}", codes);

        if (CollectionUtils.isEmpty(codes)) {
            return;
        }

        this.taskMapper.delete(new LambdaQueryWrapper<TaskEntity>()
                .in(TaskEntity::getCode, codes));

        this.taskLogService.remove(new LambdaQueryWrapper<TaskLogEntity>()
                .in(TaskLogEntity::getCode, codes));
    }

    @Override
    public void saveBatch(List<TaskEntity> tasks, List<TaskLogEntity> taskLogs) {
        log.info("enter TaskServiceImpl.saveBatch() tasks = {} taskLogs = {}", tasks, taskLogs);

        if (!CollectionUtils.isEmpty(tasks)) {
            this.saveBatch(tasks);
        }

        if (!CollectionUtils.isEmpty(taskLogs)) {
            this.taskLogService.saveBatch(taskLogs);
        }
    }

    @Override
    public List<Long> generateCodes(Integer number) {
        log.info("enter TaskServiceImpl.generateCodes() number = {}", number);

        if (number < 1 || number > 100) {
            throw new GlobalException(ResponseEnum.REQUEST_PARAMETER_INVALID, number);
        }

        List<Long> list = new ArrayList<>();
        for (int i = 0; i < number; i++) {
            list.add(CodeGenerateUtil.getInstance().genCode());
        }

        return list;
    }

    /**
     * 根据数字线程任务关系获取上游任务
     * @param taskCodes
     * @param relations
     * @return
     */
    private Map<Long, Map<Long, String>> getUpstreamTaskByRelations(Set<Long> taskCodes, List<DigitalThreadTaskRelationEntity> relations) {
        if (CollectionUtils.isEmpty(relations)) {
            return Collections.emptyMap();
        }

        Set<Long> codes = null;
        Set<Long> upstreamTaskCodes = null;
        Map<Long, Set<Long>> upstreamNodeMap = new HashMap<>();
        for (Long taskCode : taskCodes) {
            for (DigitalThreadTaskRelationEntity relation : relations) {
                if (relation.getPreTaskCode() == 0 || !taskCode.equals(relation.getPostTaskCode())) {
                    continue;
                }

                if (CollectionUtils.isEmpty(upstreamTaskCodes = upstreamNodeMap.get(taskCode))) {
                    upstreamTaskCodes = new HashSet<>();
                }

                upstreamTaskCodes.add(relation.getPreTaskCode());

                if (CollectionUtils.isEmpty(codes)) {
                    codes = new HashSet<>();
                }

                codes.add(relation.getPreTaskCode());
            }

            if (!CollectionUtils.isEmpty(upstreamTaskCodes)) {
                upstreamNodeMap.put(taskCode, upstreamTaskCodes);
            }
        }

        if (CollectionUtils.isEmpty(codes)) {
            return Collections.emptyMap();
        }

        List<TaskEntity> tasks = this.taskMapper.selectList(new LambdaQueryWrapper<TaskEntity>()
                .in(TaskEntity::getCode, codes));
        if (CollectionUtils.isEmpty(tasks)) {
            return Collections.emptyMap();
        }

        Map<Long, TaskEntity> taskMap = tasks.stream().collect(Collectors.toMap(TaskEntity::getCode, Function.identity()));

        TaskEntity entity;
        Map<Long, String> upstreamTaskMap = null;
        Map<Long, Map<Long, String>> map = new HashMap<>();
        for (Map.Entry<Long, Set<Long>> entry : upstreamNodeMap.entrySet()) {
            for (Long upstreamTaskCode : entry.getValue()) {
                if (ObjectUtils.isEmpty(entity = taskMap.get(upstreamTaskCode))) {
                    continue;
                }

                if (CollectionUtils.isEmpty(upstreamTaskMap = map.get(entry.getKey()))) {
                    upstreamTaskMap = new HashMap<>();
                }

                upstreamTaskMap.put(entity.getCode(), entity.getName());
            }

            if (!CollectionUtils.isEmpty(upstreamTaskMap)) {
                map.put(entry.getKey(), upstreamTaskMap);
            }
        }

        return map;
    }

    /**
     * 根据数字线程任务关系获取数字线程定义
     * @param relations
     * @return
     */
    private Map<Long, DigitalThreadEntity> getDigitalThreadByRelations(List<DigitalThreadTaskRelationEntity> relations) {
        if (CollectionUtils.isEmpty(relations)) {
            return Collections.emptyMap();
        }

        Map<Long, Long> relationMap = relations.stream()
                .collect(Collectors.toMap(DigitalThreadTaskRelationEntity::getPostTaskCode, DigitalThreadTaskRelationEntity::getDigitalThreadCode));

        List<DigitalThreadEntity> digitalThreads = this.digitalThreadMapper.selectList(new LambdaQueryWrapper<DigitalThreadEntity>()
                .in(DigitalThreadEntity::getCode, relationMap.values()));
        if (CollectionUtils.isEmpty(digitalThreads)) {
            return Collections.emptyMap();
        }

        Map<Long, DigitalThreadEntity> digitalThreadMap = digitalThreads.stream()
                .collect(Collectors.toMap(DefinitionEntity::getCode, Function.identity()));

        Long key, value;
        DigitalThreadEntity entity;
        Map<Long, DigitalThreadEntity> map = new HashMap<>();
        for (Map.Entry<Long, Long> entry : relationMap.entrySet()) {
            if (ObjectUtils.isEmpty(key = entry.getKey()) || ObjectUtils.isEmpty(value = entry.getValue())) {
                continue;
            }

            if (ObjectUtils.isEmpty(entity = digitalThreadMap.get(value))) {
                continue;
            }

            map.put(key, entity);
        }

        return map;
    }

    /**
     * 移除数字线程任务关系
     * @param digitalThread
     * @param taskCode
     * @return
     */
    private List<DigitalThreadTaskRelationEntity> removeDigitalThreadTaskRelation(DigitalThreadEntity digitalThread, Long taskCode) {
        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationService.list(new LambdaQueryWrapper<DigitalThreadTaskRelationEntity>()
                .eq(DigitalThreadTaskRelationEntity::getDigitalThreadCode, digitalThread.getCode())
                .eq(DigitalThreadTaskRelationEntity::getDigitalThreadVersion, digitalThread.getOldVersion()));

        relations.removeIf(item -> taskCode.equals(item.getPostTaskCode()));

        return relations;
    }

    /**
     * 获取数字线程版本
     * @param entity
     */
    private void obtainDigitalThreadVersion(DigitalThreadEntity entity) {
        DigitalThreadLogEntity lastLog = this.digitalThreadLogService.getDigitalThreadLastLogByCode(entity.getCode());
        int oldVersion = ObjectUtils.isEmpty(lastLog) ? IntegerEnum.SIGN_0.getCode() : lastLog.getVersion();
        entity.setOldVersion(oldVersion);
        entity.setVersion(oldVersion + IntegerEnum.SIGN_1.getCode());
    }

    /**
     * 判断当前任务是否存在上游任务节点
     * @param taskCode
     * @param relations
     * @return
     */
    private boolean hasUpstreamTasks(Long taskCode, List<DigitalThreadTaskRelationEntity> relations) {
        if (CollectionUtils.isEmpty(relations)) {
            return false;
        }

        for (DigitalThreadTaskRelationEntity relation : relations) {
            if (relation.getPreTaskCode() != 0 && taskCode.equals(relation.getPostTaskCode())) {
                return true;
            }
        }

        return false;
    }

    /**
     * 判断当前任务是否存在下游任务节点
     * @param taskCode
     * @param relations
     * @return
     */
    private boolean hasDownstreamTasks(Long taskCode, List<DigitalThreadTaskRelationEntity> relations) {
        if (CollectionUtils.isEmpty(relations)) {
            return false;
        }

        for (DigitalThreadTaskRelationEntity relation : relations) {
            if (taskCode.equals(relation.getPreTaskCode())) {
                return true;
            }
        }

        return false;
    }

    /**
     * 校验数字线程
     * @param digitalThreadCode
     * @param isOnline
     * @return
     */
    private DigitalThreadEntity checkDigitalThread(Long digitalThreadCode, boolean isOnline) {
        DigitalThreadEntity entity = this.digitalThreadMapper.selectOne(new LambdaQueryWrapper<DigitalThreadEntity>()
                .eq(DigitalThreadEntity::getCode, digitalThreadCode));
        if (ObjectUtils.isEmpty(entity)) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_DEFINITION_NOT_EXIST, digitalThreadCode);
        }

        if (isOnline) {
            if (LineStateEnum.ON_LINE.equals(entity.getReleaseState())) {
                throw new GlobalException(ResponseEnum.DIGITAL_THREAD_IS_ALREADY_ONLINE, entity.getName());
            }
        }

        return entity;
    }

    /**
     * 校验任务
     * @param code
     * @return
     */
    private TaskEntity checkTask(Long code) {
        TaskEntity entity = this.taskMapper.selectOne(new LambdaQueryWrapper<TaskEntity>()
                .eq(TaskEntity::getCode, code));
        if (ObjectUtils.isEmpty(entity)) {
            throw new GlobalException(ResponseEnum.TASK_DEFINITION_NOT_EXIST, code);
        }

        return entity;
    }

    /**
     * 更新任务
     * @param userId
     * @param username
     * @param digitalThread
     * @param task
     * @param tasks
     * @param relations
     */
    private void updateTask(Long userId, String username, DigitalThreadEntity digitalThread, TaskEntity task,
                            List<TaskEntity> tasks, List<DigitalThreadTaskRelationEntity> relations) {

        this.updateDigitalThread(userId, username, digitalThread);

        this.saveOrUpdate(task);

        if (!CollectionUtils.isEmpty(tasks)) {
            tasks.add(task);
        }

        this.digitalThreadTaskRelationService.saveRelation(userId, username, digitalThread, tasks, relations);
    }

    /**
     * 保存任务
     * @param digitalThread
     * @param task
     * @param relations
     */
    private void saveTask(DigitalThreadEntity digitalThread, TaskEntity task, List<DigitalThreadTaskRelationEntity> relations) {

        this.updateDigitalThread(task.getUserId(), task.getUsername(), digitalThread);

        this.saveOrUpdateTask(task);

        this.digitalThreadTaskRelationService.saveRelation(task.getUserId(), task.getUsername(), digitalThread, null, relations);
    }

    /**
     * 保存或修改任务
     * @param entity
     */
    private void saveOrUpdateTask(TaskEntity entity) {

        this.saveOrUpdate(entity);

        TaskLogEntity taskLog = new TaskLogEntity(entity);
        taskLog.setId(null);
        taskLog.setOperator(entity.getUserId());
        taskLog.setModifyBy(entity.getUsername());

        this.taskLogService.save(taskLog);
    }

    /**
     * 更新数字线程
     * @param userId
     * @param username
     * @param entity
     */
    private void updateDigitalThread(Long userId, String username, DigitalThreadEntity entity) {
        this.digitalThreadMapper.updateById(entity);

        DigitalThreadLogEntity digitalThreadLog = new DigitalThreadLogEntity(entity);
        digitalThreadLog.setId(null);
        digitalThreadLog.setOperator(userId);
        digitalThreadLog.setModifyBy(username);

        this.digitalThreadLogService.save(digitalThreadLog);
    }

    /**
     * 根据 codes 获取任务定义最终日志
     * @param codes
     * @return
     */
    private Map<Long, TaskLogEntity> listTaskLastLogByCodes(List<Long> codes) {
        List<TaskLogEntity> logs = this.taskLogService.list(new QueryWrapper<TaskLogEntity>()
                .select("code, max(version) as version")
                .in("code", codes)
                .groupBy("code"));
        if (CollectionUtils.isEmpty(logs)) {
            return Collections.emptyMap();
        }

        return logs.stream().collect(Collectors.toMap(TaskLogEntity::getCode, Function.identity()));
    }
}
