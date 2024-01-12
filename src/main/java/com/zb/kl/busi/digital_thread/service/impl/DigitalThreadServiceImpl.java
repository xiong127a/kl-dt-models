package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.digital_thread.entity.*;
import com.zb.kl.busi.digital_thread.enums.ExecutionTypeEnum;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadMapper;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadLogService;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadService;
import com.zb.kl.busi.digital_thread.service.ITaskService;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadInfoVo;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.util.CodeGenerateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/1/10 11:26
 * @description: 数字线程 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DigitalThreadServiceImpl extends ServiceImpl<DigitalThreadMapper, DigitalThreadEntity>
        implements IDigitalThreadService {

    private final DigitalThreadMapper digitalThreadMapper;

    private final IDigitalThreadLogService digitalThreadLogService;

    private final ITaskService taskService;

    private final ObjectMapper objectMapper;

    @Override
    public PageInfo<DigitalThreadEntity> listDigitalThreadPage(Long projectCode, Long currentPage, Long pageSize, String searchContent) {
        log.info("enter DigitalThreadServiceImpl.listDigitalThreadPage()");

        QueryWrapper<DigitalThreadEntity> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(searchContent)) {
            queryWrapper.like("name", searchContent);
        }

        IPage<DigitalThreadEntity> page = new Page<>(currentPage, pageSize);
        IPage<DigitalThreadEntity> result = this.digitalThreadMapper.selectPage(page, queryWrapper);

        return PageInfo.page(result);
    }

    @Override
    public DigitalThreadInfoVo getDigitalThread(Long projectCode, Long digitalThreadId) {
        log.info("enter DigitalThreadServiceImpl.getDigitalThread()");

        return null;
    }

    @Override
    @Transactional
    public void addDigitalThread(Long projectCode, String name, String taskDefinitionJson, String relationJson, String locations,
                                 ExecutionTypeEnum executionType, Integer timeout, String globalParams, String otherParamsJson, String description) {
        log.info("enter DigitalThreadServiceImpl.addDigitalThread()");

        Long userId = UserInfoUtil.getUser().getUserId();

        // todo 根据 projectCode 获取项目并鉴权（目前没有项目 故跳过）

        DigitalThreadEntity digitalThread = this.getDigitalThreadByProjectCodeAndName(projectCode, name);
        if (!ObjectUtils.isEmpty(digitalThread)) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_NAME_EXIST, name);
        }

        List<TaskEntity> tasks = this.parseTaskDefinition(taskDefinitionJson);

        List<DigitalThreadTaskRelationEntity> relations = this.parseDigitalThreadTaskRelation(relationJson, tasks);

        DigitalThreadEntity entity = DigitalThreadEntity.builder()
                .projectCode(projectCode)
                .userId(userId)
                .code(CodeGenerateUtil.getInstance().genCode())
                .name(name)
                .executionType(executionType)
                .timeout(timeout)
                .locations(locations)
                .globalParams(globalParams)
                .description(description)
                .build();

        this.persistentDigitalThread(entity, tasks, relations);

        // todo 发布创建数字线程事件（第一版无事件 故跳过）
    }

    /**
     * 持久化数字线程定义
     * @param entity
     * @param tasks
     * @param relations
     */
    private void persistentDigitalThread(DigitalThreadEntity entity, List<TaskEntity> tasks, List<DigitalThreadTaskRelationEntity> relations) {

        this.saveOrUpdateDigitalThread(entity);

        this.taskService.saveOrUpdateTaskBatch(entity.getProjectCode(), entity.getUserId(), tasks);

        // todo 保存数字线程任务关系
        this.saveDigitalThreadTaskRelation(relations);
    }

    /**
     * 保存数字线程任务关系
     */
    private void saveDigitalThreadTaskRelation(List<DigitalThreadTaskRelationEntity> relations) {}

    /**
     * 保存或更新数字线程
     * @param entity
     */
    private void saveOrUpdateDigitalThread(DigitalThreadEntity entity) {
        DigitalThreadLogEntity digitalThreadLog = new DigitalThreadLogEntity(entity);

        Integer currentVersion = this.digitalThreadLogService.getMaxVersionByCode(entity.getCode());
        int version = ObjectUtils.isEmpty(currentVersion) ? 1 : currentVersion + 1;
        digitalThreadLog.setVersion(version);
        digitalThreadLog.setOperator(entity.getUserId());

        this.digitalThreadLogService.save(digitalThreadLog);

        saveOrUpdate(digitalThreadLog);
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

            // todo 构建任务节点关系 即节点先后顺序关系 momo

            // todo 校验任务节点是否存在 momo

            // todo 校验任务节点间是否存在环（有向无环图） momo

            // todo 校验任务节点关系是否正常 即图中必须有一个头节点 momo

            return digitalThreadTaskRelations;
        } catch (GlobalException e) {
            throw e;
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.REQUEST_PARAMETER_INVALID, e);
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
            throw new GlobalException(ResponseEnum.REQUEST_PARAMETER_INVALID, e);
        }
    }

    /**
     * 根据项目 code 和名称获取数字线程
     * @param projectCode
     * @param name
     * @return
     */
    private DigitalThreadEntity getDigitalThreadByProjectCodeAndName(Long projectCode, String name) {
        return this.digitalThreadMapper.selectOne(new QueryWrapper<DigitalThreadEntity>()
                .eq("project_code", projectCode)
                .eq("name", name));
    }

    /**
     * 根据 code 获取数字线程最新日志
     * @param code
     * @return
     */
    private DigitalThreadLogEntity getDigitalThreadLastLogByCode(Long code) {
        return this.digitalThreadLogService.getOne(new QueryWrapper<DigitalThreadLogEntity>()
                .select("max(version)")
                .eq("code", code));
    }

}
