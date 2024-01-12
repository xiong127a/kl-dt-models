package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.digital_thread.entity.TaskEntity;
import com.zb.kl.busi.digital_thread.entity.TaskLogEntity;
import com.zb.kl.busi.digital_thread.mapper.TaskLogMapper;
import com.zb.kl.busi.digital_thread.mapper.TaskMapper;
import com.zb.kl.busi.digital_thread.service.ITaskLogService;
import com.zb.kl.busi.digital_thread.service.ITaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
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

    private final TaskLogMapper taskLogMapper;

    private final ITaskLogService taskLogService;

    @Override
    public void saveOrUpdateTaskBatch(Long projectCode, Long userId, List<TaskEntity> tasks) {
        log.info("enter TaskServiceImpl.saveOrUpdateTaskBatch() projectCode = {} userId = {} tasks = {}", projectCode, userId, tasks);

        if (CollectionUtils.isEmpty(tasks)) {
            return;
        }

        List<Long> codes = tasks.stream().map(TaskEntity::getCode).collect(Collectors.toList());
        Map<Long, TaskLogEntity> taskLogMap = this.listTaskLogByCodes(codes);

        TaskLogEntity taskLog, taskLogEntity;
        List<TaskLogEntity> saveTaskLogs = new ArrayList<>();
        for (TaskEntity task : tasks) {
            if (ObjectUtils.isEmpty(taskLog = taskLogMap.get(task.getCode()))) {
                task.setVersion(1);
            } else {
                task.setVersion(taskLog.getVersion() + 1);
                task.setProjectCode(projectCode);
                task.setUserId(userId);
            }
            taskLogEntity = new TaskLogEntity(task);
            taskLogEntity.setOperator(userId);
            saveTaskLogs.add(taskLogEntity);
        }

        saveOrUpdateBatch(tasks);

        this.taskLogService.saveBatch(saveTaskLogs);
    }

    /**
     * 根据 codes 获取任务定义日志
     * @param codes
     * @return
     */
    private Map<Long, TaskLogEntity> listTaskLogByCodes(List<Long> codes) {
        List<TaskLogEntity> logs = this.taskLogMapper.selectList(new QueryWrapper<TaskLogEntity>()
                .select("max(version)")
                .in("code", codes));
        if (CollectionUtils.isEmpty(logs)) {
            return Collections.emptyMap();
        }

        return logs.stream().collect(Collectors.toMap(TaskLogEntity::getCode, Function.identity()));
    }
}
