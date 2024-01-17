package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxl.sso.core.user.XxlSsoUser;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.digital_thread.entity.*;
import com.zb.kl.busi.digital_thread.enums.ConditionTypeEnum;
import com.zb.kl.busi.digital_thread.enums.LineStateEnum;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadMapper;
import com.zb.kl.busi.digital_thread.mapper.TaskMapper;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadLogService;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadTaskRelationService;
import com.zb.kl.busi.digital_thread.service.ITaskLogService;
import com.zb.kl.busi.digital_thread.service.ITaskService;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.common.StringEnum;
import com.zb.kl.exception.GlobalException;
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

        // todo 根据 projectCode 获取项目并鉴权（目前没有项目 故跳过）

        QueryWrapper<TaskEntity> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(taskName)) {
            queryWrapper.like("name", taskName);
        }

        if (StringUtils.hasText(taskType)) {
            queryWrapper.like("task_type", taskType);
        }

        IPage<TaskEntity> page = new Page<>(currentPage, pageSize);
        IPage<TaskEntity> result = this.taskMapper.selectPage(page, queryWrapper);

        Set<Long> taskCodes = result.getRecords().stream().map(TaskEntity::getCode).collect(Collectors.toSet());
        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationService.listDigitalThreadTaskRelationByTaskCodes(taskCodes);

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

        // todo 根据项目 code 获取项目并鉴权（目前没有项目 故跳过）

        TaskEntity entity = this.checkTask(code);

        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationService
                .listDigitalThreadTaskRelationByTaskCodes(new HashSet<>(Collections.singletonList(code)));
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
    public void addTask(Long projectCode, Long digitalThreadCode, String upstreamCodes, String taskDefinitionJson) {
        log.info("enter TaskServiceImpl.addTask() projectCode = {} digitalThreadCode = {} upstreamCodes = {} taskDefinitionJson = {}",
                projectCode, digitalThreadCode, upstreamCodes, taskDefinitionJson);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 根据 projectCode 获取项目并鉴权（目前没有项目 故跳过）

        DigitalThreadEntity digitalThread = this.digitalThreadMapper.selectOne(new QueryWrapper<DigitalThreadEntity>()
                .eq("code", digitalThreadCode));
        if (ObjectUtils.isEmpty(digitalThread)) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_DEFINITION_NOT_EXIST, digitalThreadCode);
        }

        if (LineStateEnum.ON_LINE.equals(digitalThread.getReleaseState())) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_IS_ALREADY_ONLINE, digitalThread.getName());
        }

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

        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationService.list(new QueryWrapper<DigitalThreadTaskRelationEntity>()
                .eq("digital_thread_code", digitalThread.getCode())
                .eq("digital_thread_version", digitalThread.getVersion()));

        this.obtainDigitalThreadVersion(digitalThread);

        DigitalThreadTaskRelationEntity relation;
        String[] codes = upstreamCodes.split(StringEnum.SIGN_0.getCode());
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
            List<TaskEntity> upstreamTasks = this.taskMapper.selectList(new QueryWrapper<TaskEntity>()
                    .in("code", currentUpstreamCodes));
            Set<Long> upstreamTaskCodes = upstreamTasks.stream().map(TaskEntity::getCode).collect(Collectors.toSet());
            Set<Long> absentCodes = currentUpstreamCodes.stream().filter(code -> !upstreamTaskCodes.contains(code)).collect(Collectors.toSet());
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

        // todo 根据项目 code 获取项目并鉴权（目前没有项目 故跳过）

        TaskEntity entity = this.checkTask(code);

        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationService
                .listDigitalThreadTaskRelationByTaskCodes(new HashSet<>(Collections.singletonList(code)));

        if (this.isTaskOnline(relations)) {
            throw new GlobalException(ResponseEnum.TASK_IS_ALREADY_ONLINE, code);
        }

        if (this.hasDownstreamTasks(code, relations)) {
            throw new GlobalException(ResponseEnum.TASK_HAS_DOWNSTREAM_NODE, code);
        }

        this.taskMapper.deleteById(entity.getId());

        this.taskLogService.remove(new QueryWrapper<TaskLogEntity>()
                .eq("code", code));

        if (CollectionUtils.isEmpty(relations)) {
            return;
        }

        DigitalThreadEntity digitalThread = this.digitalThreadMapper.selectOne(new QueryWrapper<DigitalThreadEntity>()
                .eq("code", relations.get(0).getDigitalThreadCode()));
        if (ObjectUtils.isEmpty(digitalThread)) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_DEFINITION_NOT_EXIST, relations.get(0).getDigitalThreadCode());
        }

        this.obtainDigitalThreadVersion(digitalThread);

        this.updateDigitalThread(user.getUserId(), user.getUsername(), digitalThread);

        if (!this.hasUpstreamTasks(code, relations)) {
            return;
        }

        this.digitalThreadTaskRelationService.saveDigitalThreadTaskRelation(user.getUserId(), user.getUsername(), digitalThread,
                null, relations);
    }

    @Override
    @Transactional
    public void saveOrUpdateTaskBatch(Long userId, String username, Long projectCode, List<TaskEntity> tasks) {
        log.info("enter TaskServiceImpl.saveOrUpdateTaskBatch() userId = {} username = {} projectCode = {} tasks = {}",
                userId, username, projectCode, tasks);

        if (CollectionUtils.isEmpty(tasks)) {
            return;
        }

        XxlSsoUser user = UserInfoUtil.getUser();

        List<Long> codes = tasks.stream().map(TaskEntity::getCode).collect(Collectors.toList());
        Map<Long, TaskLogEntity> taskLastLogMap = this.listTaskLastLogByCodes(codes);

        TaskLogEntity taskLastLog, taskLogEntity;
        List<TaskLogEntity> taskLogs = new ArrayList<>(tasks.size());
        for (TaskEntity task : tasks) {
            if (ObjectUtils.isEmpty(taskLastLog = taskLastLogMap.get(task.getCode()))) {
                task.setVersion(1);
            } else {
                task.setVersion(taskLastLog.getVersion() + 1);
            }

            task.setProjectCode(projectCode);
            task.setUserId(userId);
            task.setUsername(username);

            taskLogEntity = new TaskLogEntity(task);
            taskLogEntity.setId(null);
            taskLogEntity.setOperator(user.getUserId());
            taskLogEntity.setModifyBy(user.getUsername());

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

        this.taskMapper.delete(new QueryWrapper<TaskEntity>()
                .in("code", codes));

        this.taskLogService.remove(new QueryWrapper<TaskLogEntity>()
                .in("code", codes));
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

        List<TaskEntity> tasks = this.taskMapper.selectList(new QueryWrapper<TaskEntity>()
                .in("code", codes));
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

        List<DigitalThreadEntity> digitalThreads = this.digitalThreadMapper.selectList(new QueryWrapper<DigitalThreadEntity>()
                .in("code", relationMap.values()));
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
     * 校验任务
     * @param code
     * @return
     */
    private TaskEntity checkTask(Long code) {
        TaskEntity entity = this.taskMapper.selectOne(new QueryWrapper<TaskEntity>()
                .eq("code", code));
        if (ObjectUtils.isEmpty(entity)) {
            throw new GlobalException(ResponseEnum.TASK_DEFINITION_NOT_EXIST, code);
        }

        return entity;
    }

    /**
     * 获取数字线程版本
     * @param entity
     */
    private void obtainDigitalThreadVersion(DigitalThreadEntity entity) {
        DigitalThreadLogEntity lastLog = this.digitalThreadLogService.getDigitalThreadLastLogByCode(entity.getCode());
        int oldVersion = ObjectUtils.isEmpty(lastLog) ? 0 : lastLog.getVersion();
        entity.setOldVersion(oldVersion);
        entity.setVersion(oldVersion + 1);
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
     * 判断当前任务是否已上线
     * @param relations
     * @return
     */
    private boolean isTaskOnline(List<DigitalThreadTaskRelationEntity> relations) {
        if (CollectionUtils.isEmpty(relations)) {
            return false;
        }

        Set<Long> digitalThreadCodes = relations.stream().map(DigitalThreadTaskRelationEntity::getDigitalThreadCode).collect(Collectors.toSet());
        List<DigitalThreadEntity> digitalThreads = this.digitalThreadMapper.selectList(new QueryWrapper<DigitalThreadEntity>()
                .in("code", digitalThreadCodes));
        for (DigitalThreadEntity digitalThread : digitalThreads) {
            if (LineStateEnum.ON_LINE.equals(digitalThread.getReleaseState())) {
                return true;
            }
        }

        return false;
    }

    /**
     * 保存任务
     * @param digitalThread
     * @param entity
     * @param relations
     */
    private void saveTask(DigitalThreadEntity digitalThread, TaskEntity entity, List<DigitalThreadTaskRelationEntity> relations) {

        this.updateDigitalThread(entity.getUserId(), entity.getUsername(), digitalThread);

        this.saveOrUpdateTask(entity);

        this.digitalThreadTaskRelationService.saveDigitalThreadTaskRelation(entity.getUserId(), entity.getUsername(),
                digitalThread, null, relations);
    }

    /**
     * 保存或修改任务
     * @param entity
     */
    private void saveOrUpdateTask(TaskEntity entity) {

        this.taskMapper.insert(entity);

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
