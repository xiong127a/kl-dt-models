package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.digital_thread.entity.TaskEntity;
import com.zb.kl.busi.digital_thread.entity.TaskLogEntity;
import com.zb.kl.busi.digital_thread.mapper.TaskMapper;
import com.zb.kl.busi.digital_thread.service.ITaskLogService;
import com.zb.kl.busi.digital_thread.service.ITaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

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

    private final TaskMapper taskMapper;

    private final ITaskLogService taskLogService;

    @Override
    @Transactional
    public void saveOrUpdateTaskBatch(Long userId, Long projectCode, List<TaskEntity> tasks) {
        log.info("enter TaskServiceImpl.saveOrUpdateTaskBatch() userId = {} projectCode = {} tasks = {}", projectCode, userId, tasks);

        if (CollectionUtils.isEmpty(tasks)) {
            return;
        }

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

            taskLogEntity = new TaskLogEntity(task);
            taskLogEntity.setId(null);
            taskLogEntity.setOperator(userId);

            taskLogs.add(taskLogEntity);
        }

        saveOrUpdateBatch(tasks);

        this.taskLogService.saveBatch(taskLogs);
    }

    @Override
    public void deleteTask(Long projectCode, Long code) {
        log.info("enter TaskServiceImpl.deleteTask() projectCode = {} code = {}", projectCode, code);

        // todo 根据项目 code 和数字线程 code 获取任务列表

        // todo 根据项目 code 获取项目并鉴权

        // todo 校验任务是否已上线、是否有对应实例在运行、是否存在下游节点

        // todo 删除任务定义、任务定义日志

        // todo 校验是否存在上游节点 若存在则调整图、更新数字线程任务关系、更新数字线程任务关系日志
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
