package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadTaskRelationEntity;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadTaskRelationLogEntity;
import com.zb.kl.busi.digital_thread.entity.TaskEntity;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadTaskRelationMapper;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadTaskRelationLogService;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadTaskRelationService;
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
 * @date: 2024/1/15 9:56
 * @description: 数字线程任务关系 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DigitalThreadTaskRelationServiceImpl extends ServiceImpl<DigitalThreadTaskRelationMapper, DigitalThreadTaskRelationEntity>
        implements IDigitalThreadTaskRelationService {

    private final DigitalThreadTaskRelationMapper digitalThreadTaskRelationMapper;

    private final IDigitalThreadTaskRelationLogService digitalThreadTaskRelationLogService;

    @Override
    public List<DigitalThreadTaskRelationEntity> listDigitalThreadTaskRelationByTaskCodes(Set<Long> taskCodes) {
        log.info("enter DigitalThreadTaskRelationServiceImpl.listDigitalThreadTaskRelationByTaskCodes() taskCodes = {}", taskCodes);

        if (CollectionUtils.isEmpty(taskCodes)) {
            return Collections.emptyList();
        }

        return this.digitalThreadTaskRelationMapper.selectList(new QueryWrapper<DigitalThreadTaskRelationEntity>()
                .and(condition -> {
                    condition.in("pre_task_code", taskCodes)
                            .or()
                            .in("post_task_code", taskCodes);
                }));
    }

    @Override
    @Transactional
    public void saveDigitalThreadTaskRelation(Long userId, String username, DigitalThreadEntity entity, List<TaskEntity> tasks,
                                              List<DigitalThreadTaskRelationEntity> relations) {
        log.info("enter DigitalThreadTaskRelationServiceImpl.saveDigitalThreadTaskRelation() userId = {} username = {} " +
                "entity = {} tasks = {} relations = {}",
                userId, username, entity, tasks, relations);

        if (CollectionUtils.isEmpty(relations)) {
            return;
        }

        Map<Long, TaskEntity> taskMap = null;
        if (!CollectionUtils.isEmpty(tasks)) {
            taskMap = tasks.stream().collect(Collectors.toMap(TaskEntity::getCode, Function.identity()));
        }

        TaskEntity preTask, postTask;
        DigitalThreadTaskRelationLogEntity relationLog;
        List<DigitalThreadTaskRelationLogEntity> relationLogs = new ArrayList<>(relations.size());
        for (DigitalThreadTaskRelationEntity relation : relations) {
            relation.setId(null);
            relation.setProjectCode(entity.getProjectCode());
            relation.setDigitalThreadCode(entity.getCode());
            relation.setDigitalThreadVersion(entity.getVersion());

            if (!CollectionUtils.isEmpty(taskMap)) {
                if (!ObjectUtils.isEmpty(preTask = taskMap.get(relation.getPreTaskCode()))) {
                    relation.setPreTaskVersion(preTask.getVersion());
                }

                if (!ObjectUtils.isEmpty(postTask = taskMap.get(relation.getPostTaskCode()))) {
                    relation.setPostTaskVersion(postTask.getVersion());
                }
            }

            relationLog = new DigitalThreadTaskRelationLogEntity(relation);
            relationLog.setOperator(userId);
            relationLog.setModifyBy(username);
            relationLogs.add(relationLog);
        }

        if (entity.getOldVersion() > 0) {
            this.digitalThreadTaskRelationMapper.delete(new QueryWrapper<DigitalThreadTaskRelationEntity>()
                    .eq("digital_thread_code", entity.getCode())
                    .eq("digital_thread_version", entity.getOldVersion()));
        }

        this.saveBatch(relations);

        this.digitalThreadTaskRelationLogService.saveBatch(relationLogs);
    }

    @Override
    @Transactional
    public Set<Long> deleteDigitalThreadTaskRelationByCodeAndVersion(Long digitalThreadCode, Integer digitalThreadVersion) {
        log.info("enter DigitalThreadTaskRelationServiceImpl.deleteDigitalThreadTaskRelationByCodeAndVersion() digitalThreadCode = {} " +
                "digitalThreadVersion = {}", digitalThreadCode, digitalThreadVersion);

        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationMapper.selectList(new QueryWrapper<DigitalThreadTaskRelationEntity>()
                .eq("digital_thread_code", digitalThreadCode)
                .eq("digital_thread_version", digitalThreadVersion));
        if (CollectionUtils.isEmpty(relations)) {
            return Collections.emptySet();
        }

        List<Long> ids = new ArrayList<>();
        Set<Long> taskCodes = new HashSet<>();
        for (DigitalThreadTaskRelationEntity relation : relations) {
            ids.add(relation.getId());
            taskCodes.add(relation.getPreTaskCode());
            taskCodes.add(relation.getPreTaskCode());
        }

        this.digitalThreadTaskRelationMapper.deleteBatchIds(ids);

        this.deleteDigitalThreadTaskRelationLog(digitalThreadCode, digitalThreadVersion);

        return taskCodes;
    }

    /**
     * 删除数字线程任务关系日志
     * @param digitalThreadCode
     * @param digitalThreadVersion
     */
    private void deleteDigitalThreadTaskRelationLog(Long digitalThreadCode, Integer digitalThreadVersion) {
        List<DigitalThreadTaskRelationLogEntity> relations = this.digitalThreadTaskRelationLogService.list(new QueryWrapper<DigitalThreadTaskRelationLogEntity>()
                .eq("digital_thread_code", digitalThreadCode)
                .eq("digital_thread_version", digitalThreadVersion));
        if (CollectionUtils.isEmpty(relations)) {
            return;
        }

        List<Long> ids = relations.stream().map(DigitalThreadTaskRelationLogEntity::getId).collect(Collectors.toList());
        this.digitalThreadTaskRelationLogService.removeBatchByIds(ids);
    }
}
