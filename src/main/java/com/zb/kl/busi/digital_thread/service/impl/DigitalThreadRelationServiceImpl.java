package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxl.sso.core.user.XxlSsoUser;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadTaskRelationEntity;
import com.zb.kl.busi.digital_thread.entity.TaskEntity;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadMapper;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadTaskRelationMapper;
import com.zb.kl.busi.digital_thread.mapper.TaskMapper;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadRelationService;
import com.zb.kl.busi.digital_thread.vo.DependentRelationVo;
import com.zb.kl.busi.digital_thread.vo.DependentTaskVo;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadRelationVo;
import com.zb.kl.common.IntegerEnum;
import com.zb.kl.common.StringEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author: guo hao
 * @date: 2024/1/23 15:48
 * @description: 数字线程关系 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DigitalThreadRelationServiceImpl implements IDigitalThreadRelationService {

    private final DigitalThreadMapper digitalThreadMapper;

    private final DigitalThreadTaskRelationMapper digitalThreadTaskRelationMapper;

    private final TaskMapper taskMapper;

    private final ObjectMapper objectMapper;

    @Override
    public List<DigitalThreadRelationVo> listDigitalThreadRelation(Long projectCode, String digitalThreadName) {
        log.info("enter DigitalThreadRelationServiceImpl.listDigitalThreadRelation() projectCode = {} digitalThreadName = {}",
                projectCode, digitalThreadName);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 项目权限校验（目前无项目 故跳过）

        return this.listDigitalThreadByProjectCode(projectCode);
    }

    @Override
    public Map<String, Object> getDigitalThreadRelation(Long projectCode) {
        log.info("enter DigitalThreadRelationServiceImpl.getDigitalThreadRelation() projectCode = {}", projectCode);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 项目权限校验（目前无项目 故跳过）

        List<DigitalThreadRelationVo> digitalThreads = this.listDigitalThreadByProjectCode(projectCode);
        if (CollectionUtils.isEmpty(digitalThreads)) {
            return Collections.emptyMap();
        }

        Set<Long> digitalThreadCodes = digitalThreads.stream().map(DigitalThreadRelationVo::getDigitalThreadCode).collect(Collectors.toSet());
        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationMapper.selectList(new LambdaQueryWrapper<DigitalThreadTaskRelationEntity>()
                .in(DigitalThreadTaskRelationEntity::getDigitalThreadCode, digitalThreadCodes));

        Set<Long> digitalThreadTaskCodes;
        Set<Long> taskCodes = new HashSet<>();
        Map<Long, Set<Long>> relationMap = new HashMap<>();
        for (DigitalThreadTaskRelationEntity relation : relations) {
            taskCodes.add(relation.getPostTaskCode());

            if (CollectionUtils.isEmpty(digitalThreadTaskCodes = relationMap.get(relation.getDigitalThreadCode()))) {
                digitalThreadTaskCodes = new HashSet<>();
            }

            digitalThreadTaskCodes.add(relation.getPostTaskCode());
            relationMap.put(relation.getDigitalThreadCode(), digitalThreadTaskCodes);
        }

        List<TaskEntity> tasks = this.taskMapper.selectList(new LambdaQueryWrapper<TaskEntity>()
                .in(TaskEntity::getCode, taskCodes));


        JsonNode taskParams, dependence, dependTaskList;
        List<DependentTaskVo> dependentTasks;
        Set<Long> taskDependenceCodes = null;
        Map<Long, Set<Long>> taskDependenceMap = new HashMap<>();
        for (TaskEntity task : tasks) {
            if (!StringUtils.hasText(task.getTaskParams()) || !StringEnum.TYPE_TYPE_DEPENDENT.getCode().equals(task.getTaskType())) {
                continue;
            }

            try {
                taskParams = this.objectMapper.readTree(task.getTaskParams());
            } catch (Exception e) {
                log.error("Failed to parse task-params!", e);
                continue;
            }

            if (ObjectUtils.isEmpty(dependence = taskParams.findValue(StringEnum.DEPENDENCE.getCode()))) {
                continue;
            }

            if (ObjectUtils.isEmpty(dependTaskList = dependence.findValue(StringEnum.DEPENDENCE_TASK_LIST.getCode()))) {
                continue;
            }

            if (CollectionUtils.isEmpty(dependentTasks = this.objectMapper
                    .convertValue(dependTaskList, new TypeReference<List<DependentTaskVo>>() {}))) {
                continue;
            }

            List<DependentTaskVo.DependentItem> dependItemList;
            for (DependentTaskVo dependentTask : dependentTasks) {
                if (CollectionUtils.isEmpty(dependItemList = dependentTask.getDependItemList())) {
                    continue;
                }

                if (CollectionUtils.isEmpty(taskDependenceCodes = taskDependenceMap.get(task.getCode()))) {
                    taskDependenceCodes = new HashSet<>();
                }

                taskDependenceCodes.addAll(dependItemList.stream()
                        .map(DependentTaskVo.DependentItem::getDefinitionCode).collect(Collectors.toSet()));
            }

            if (CollectionUtils.isEmpty(taskDependenceCodes)) {
                taskDependenceMap.put(task.getCode(), taskDependenceCodes);
            }
        }

        Long key;
        Set<Long> value;
        boolean hasRelation = false;
        List<DependentRelationVo> dependentRelations = new ArrayList<>();
        for (Map.Entry<Long, Set<Long>> entry : relationMap.entrySet()) {
            if (ObjectUtils.isEmpty(key = entry.getKey()) || CollectionUtils.isEmpty(value = entry.getValue())) {
                continue;
            }

            Set<Long> dependentDigitalThreadCodes;
            for (Long taskCode : value) {
                if (CollectionUtils.isEmpty(dependentDigitalThreadCodes = taskDependenceMap.get(taskCode))) {
                    continue;
                }

                DependentRelationVo vo;
                for (Long digitalThreadCode : dependentDigitalThreadCodes) {
                    if (key.equals(digitalThreadCode)) {
                        continue;
                    }

                    vo = DependentRelationVo.builder()
                            .sourceDigitalThreadCode(digitalThreadCode)
                            .targetDigitalThreadCode(key)
                            .build();
                    dependentRelations.add(vo);

                    hasRelation = true;
                }
            }

            if (!hasRelation) {
                dependentRelations.add(DependentRelationVo.builder()
                        .sourceDigitalThreadCode(0L)
                        .targetDigitalThreadCode(key)
                        .build());
            }

            hasRelation = false;
        }

        Map<String, Object> map = new HashMap<>();
        map.put(StringEnum.DIGITAL_THREAD_LIST.getCode(), digitalThreads);
        map.put(StringEnum.DIGITAL_THREAD_RELATION_LIST.getCode(), dependentRelations);

        return map;
    }

    /**
     * 根据项目 code 获取数字线程
     * @param projectCode
     * @return
     */
    private List<DigitalThreadRelationVo> listDigitalThreadByProjectCode(Long projectCode) {
        List<DigitalThreadEntity> digitalThreads = this.digitalThreadMapper.selectList(new LambdaQueryWrapper<DigitalThreadEntity>()
                .eq(DigitalThreadEntity::getProjectCode, projectCode));
        if (CollectionUtils.isEmpty(digitalThreads)) {
            return Collections.emptyList();
        }

        DigitalThreadRelationVo vo;
        List<DigitalThreadRelationVo> list = new ArrayList<>();
        for (DigitalThreadEntity digitalThread : digitalThreads) {
            vo = DigitalThreadRelationVo.builder()
                    .digitalThreadCode(digitalThread.getCode())
                    .digitalThreadName(digitalThread.getName())
                    .digitalThreadReleaseState(digitalThread.getReleaseState().getCode())
                    .build();

            list.add(vo);
        }

        return list;
    }
}
