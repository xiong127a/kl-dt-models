package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadTaskRelationEntity;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadTaskRelationLogEntity;
import com.zb.kl.busi.digital_thread.entity.TaskEntity;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadTaskRelationMapper;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadTaskRelationLogService;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadTaskRelationService;
import com.zb.kl.common.IntegerEnum;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.exception.GlobalException;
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
    public List<DigitalThreadTaskRelationEntity> listRelationByDigitalThreadCodes(Set<Long> digitalThreadCodes) {
        log.info("enter DigitalThreadTaskRelationServiceImpl.listRelationByDigitalThreadCodes() digitalThreadCodes = {}", digitalThreadCodes);

        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationMapper.selectList(new LambdaQueryWrapper<DigitalThreadTaskRelationEntity>()
                .in(DigitalThreadTaskRelationEntity::getDigitalThreadCode, digitalThreadCodes));
        if (CollectionUtils.isEmpty(relations)) {
            throw new GlobalException(ResponseEnum.TASK_DEFINITION_NOT_EXIST, digitalThreadCodes);
        }

        return relations;
    }

    @Override
    public List<DigitalThreadTaskRelationEntity> listRelationByTaskCodes(Set<Long> taskCodes) {
        log.info("enter DigitalThreadTaskRelationServiceImpl.listRelationByTaskCodes() taskCodes = {}", taskCodes);

        if (CollectionUtils.isEmpty(taskCodes)) {
            return Collections.emptyList();
        }

        return this.digitalThreadTaskRelationMapper.selectList(new LambdaQueryWrapper<DigitalThreadTaskRelationEntity>()
                .and(condition -> {
                    condition.in(DigitalThreadTaskRelationEntity::getPreTaskCode, taskCodes)
                            .or()
                            .in(DigitalThreadTaskRelationEntity::getPostTaskCode, taskCodes);
                }));
    }

    @Override
    @Transactional
    public void saveRelation(Long userId, String username, DigitalThreadEntity entity, List<TaskEntity> tasks,
                                              List<DigitalThreadTaskRelationEntity> relations) {
        log.info("enter DigitalThreadTaskRelationServiceImpl.saveRelation() userId = {} username = {} entity = {} tasks = {} relations = {}",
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

        if (entity.getOldVersion() > IntegerEnum.SIGN_0.getCode()) {
            this.digitalThreadTaskRelationMapper.delete(new LambdaQueryWrapper<DigitalThreadTaskRelationEntity>()
                    .eq(DigitalThreadTaskRelationEntity::getDigitalThreadCode, entity.getCode())
                    .eq(DigitalThreadTaskRelationEntity::getDigitalThreadVersion, entity.getOldVersion()));
        }

        this.saveBatch(relations);

        this.digitalThreadTaskRelationLogService.saveBatch(relationLogs);
    }

    @Override
    @Transactional
    public Set<Long> deleteRelationByCodeAndVersion(Long digitalThreadCode, Integer digitalThreadVersion) {
        log.info("enter DigitalThreadTaskRelationServiceImpl.deleteRelationByCodeAndVersion() digitalThreadCode = {} " +
                "digitalThreadVersion = {}", digitalThreadCode, digitalThreadVersion);

        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationMapper.selectList(new LambdaQueryWrapper<DigitalThreadTaskRelationEntity>()
                .eq(DigitalThreadTaskRelationEntity::getDigitalThreadCode, digitalThreadCode)
                .eq(DigitalThreadTaskRelationEntity::getDigitalThreadVersion, digitalThreadVersion));
        if (CollectionUtils.isEmpty(relations)) {
            return Collections.emptySet();
        }

        List<Long> ids = new ArrayList<>();
        Set<Long> taskCodes = new HashSet<>();
        for (DigitalThreadTaskRelationEntity relation : relations) {
            ids.add(relation.getId());
            if (relation.getPreTaskCode() > 0 ) {
                taskCodes.add(relation.getPreTaskCode());
            }
            taskCodes.add(relation.getPostTaskCode());
        }

        this.digitalThreadTaskRelationMapper.deleteBatchIds(ids);

        this.digitalThreadTaskRelationLogService.remove(new LambdaQueryWrapper<DigitalThreadTaskRelationLogEntity>()
                .eq(DigitalThreadTaskRelationEntity::getDigitalThreadCode, digitalThreadCode)
                .eq(DigitalThreadTaskRelationEntity::getDigitalThreadVersion, digitalThreadVersion));

        return taskCodes;
    }

    @Override
    public Set<Long> deleteBatchRelationByDigitalThreadCodeAndVersion(Map<Long, Integer> codeVersions) {
        log.info("enter DigitalThreadTaskRelationServiceImpl.deleteBatchRelationByDigitalThreadCodeAndVersion() codeVersions = {}",
                codeVersions);

        if (CollectionUtils.isEmpty(codeVersions)) {
            return Collections.emptySet();
        }

        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationMapper.selectList(new LambdaQueryWrapper<DigitalThreadTaskRelationEntity>()
                .eq(DigitalThreadTaskRelationEntity::getDigitalThreadCode, codeVersions.keySet()));
        if (CollectionUtils.isEmpty(relations)) {
            return Collections.emptySet();
        }

        List<Long> ids = new ArrayList<>();
        Set<Long> taskCodes = new HashSet<>();
        for (DigitalThreadTaskRelationEntity relation : relations) {
            ids.add(relation.getId());
            if (relation.getPreTaskCode() > 0 ) {
                taskCodes.add(relation.getPreTaskCode());
            }
            taskCodes.add(relation.getPreTaskCode());
        }

        this.digitalThreadTaskRelationMapper.deleteBatchIds(ids);

        this.digitalThreadTaskRelationLogService.remove(new LambdaQueryWrapper<DigitalThreadTaskRelationLogEntity>()
                .in(DigitalThreadTaskRelationLogEntity::getDigitalThreadCode, codeVersions.keySet())
                .in(DigitalThreadTaskRelationLogEntity::getDigitalThreadVersion, codeVersions.values()));

        return taskCodes;
    }

    @Override
    public void saveBatch(List<DigitalThreadTaskRelationEntity> relations, List<DigitalThreadTaskRelationLogEntity> relationLogs) {
        log.info("enter DigitalThreadTaskRelationServiceImpl.saveBatch() relations = {} relationLogs = {}", relations, relationLogs);

        if (!CollectionUtils.isEmpty(relations)) {
            this.saveBatch(relations);
        }

        if (!CollectionUtils.isEmpty(relationLogs)) {
            this.digitalThreadTaskRelationLogService.saveBatch(relationLogs);
        }
    }
}
