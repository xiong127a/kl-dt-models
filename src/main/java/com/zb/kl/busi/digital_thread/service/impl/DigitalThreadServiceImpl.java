package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxl.sso.core.user.XxlSsoUser;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.digital_thread.entity.*;
import com.zb.kl.busi.digital_thread.enums.ExecutionTypeEnum;
import com.zb.kl.busi.digital_thread.enums.LineStateEnum;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadMapper;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadLogService;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadService;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadTaskRelationService;
import com.zb.kl.busi.digital_thread.service.ITaskService;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadInfoVo;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadVo;
import com.zb.kl.busi.digital_thread.vo.PropertyVo;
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

import java.util.*;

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

    private final IDigitalThreadTaskRelationService digitalThreadTaskRelationService;

    private final ObjectMapper objectMapper;

    @Override
    public PageInfo<DigitalThreadEntity> listDigitalThreadPage(Long projectCode, Long currentPage, Long pageSize, String searchContent) {
        log.info("enter DigitalThreadServiceImpl.listDigitalThreadPage() projectCode = {} currentPage = {} pageSize = {} searchContent = {}",
                projectCode, currentPage, pageSize, searchContent);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 根据 projectCode 获取项目并鉴权（目前没有项目 故跳过）

        QueryWrapper<DigitalThreadEntity> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(searchContent)) {
            queryWrapper.like("name", searchContent);
        }

        IPage<DigitalThreadEntity> page = new Page<>(currentPage, pageSize);
        IPage<DigitalThreadEntity> result = this.digitalThreadMapper.selectPage(page, queryWrapper);

        // todo 根据 codes 获取数字线程定时任务并填充定时任务上线状态（第一版无定时任务 故跳过）

        String globalParams;
        List<PropertyVo> globalParamList;
        Map<String, String> globalParamMap;
        for (DigitalThreadEntity entity : result.getRecords()) {
            if ((globalParams = entity.getGlobalParams()).length() < 3) {
                continue;
            }

            try {
                globalParamList = this.objectMapper.readValue(globalParams, new TypeReference<List<PropertyVo>>() {});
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

        return PageInfo.page(result);
    }

    @Override
    public DigitalThreadInfoVo getDigitalThread(Long projectCode, Long code) {
        log.info("enter DigitalThreadServiceImpl.getDigitalThread() projectCode = {} code = {}", projectCode, code);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 根据 projectCode 获取项目并鉴权（目前没有项目 故跳过）

        DigitalThreadEntity entity = this.checkDigitalThread(code);

        List<DigitalThreadTaskRelationEntity> relations = this.digitalThreadTaskRelationService.list(new QueryWrapper<DigitalThreadTaskRelationEntity>()
                .eq("digital_thread_code", entity.getCode())
                .eq("digital_thread_version", entity.getVersion()));

        Set<Long> taskCodes = new HashSet<>();
        for (DigitalThreadTaskRelationEntity relation : relations) {
            taskCodes.add(relation.getPreTaskCode());
            taskCodes.add(relation.getPostTaskCode());
        }

        List<TaskEntity> tasks = this.taskService.list(new QueryWrapper<TaskEntity>()
                .in("code", taskCodes));

        return DigitalThreadInfoVo.builder()
                .processDefinition(entity)
                .processTaskRelationList(relations)
                .taskDefinitionList(tasks)
                .build();
    }

    @Override
    public List<DigitalThreadVo> listDigitalThread(Long projectCode, String name) {
        log.info("enter DigitalThreadServiceImpl.listDigitalThread() projectCode = {} name = {}", projectCode, name);

        QueryWrapper<DigitalThreadEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("project_code", projectCode);

        if (StringUtils.hasText(name)) {
            queryWrapper.like("name", name);
        }

        List<DigitalThreadEntity> list = this.digitalThreadMapper.selectList(queryWrapper);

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
    public void addDigitalThread(Long projectCode, String name, String taskDefinitionJson, String relationJson, String locations,
                                 ExecutionTypeEnum executionType, Integer timeout, String globalParams, String otherParamsJson, String description) {
        log.info("enter DigitalThreadServiceImpl.addDigitalThread() projectCode = {} name = {} taskDefinitionJson = {} " +
                "relationJson = {} locations = {} executionType = {} timeout = {} globalParams = {} otherParamsJson = {} description = {}",
                projectCode, name, taskDefinitionJson, relationJson, locations, executionType, timeout, globalParams, otherParamsJson, description);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 根据 projectCode 获取项目并鉴权（目前没有项目 故跳过）

        DigitalThreadEntity digitalThread = this.getDigitalThreadByProjectCodeAndName(projectCode, name);
        if (!ObjectUtils.isEmpty(digitalThread)) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_NAME_EXIST, name);
        }

        List<TaskEntity> tasks = this.parseTaskDefinition(taskDefinitionJson);

        List<DigitalThreadTaskRelationEntity> relations = this.parseDigitalThreadTaskRelation(relationJson, tasks);

        DigitalThreadEntity entity = DigitalThreadEntity.builder()
                .projectCode(projectCode)
                .userId(user.getUserId())
                .username(user.getUsername())
                .code(CodeGenerateUtil.getInstance().genCode())
                .name(name)
                .executionType(executionType)
                .timeout(timeout)
                .locations(locations)
                .globalParams(globalParams)
                .description(description)
                .build();

        this.saveDigitalThread(entity, tasks, relations);

        // todo 发布创建数字线程事件（第一版无事件 故跳过）
    }

    @Override
    @Transactional
    public void deleteDigitalThread(Long projectCode, Long code) {
        log.info("enter DigitalThreadServiceImpl.deleteDigitalThread() projectCode = {} code = {}", projectCode, code);

        Long userId = UserInfoUtil.getUser().getUserId();

        // todo 根据项目 code 获取项目并鉴权（目前没有项目 故跳过）

        DigitalThreadEntity entity = this.checkDigitalThread(code);

        if (!userId.equals(entity.getUserId())) {
            throw new GlobalException(ResponseEnum.CURRENT_USER_NO_PERMISSIONS, userId);
        }

        this.checkDigitalThreadState(entity);

        // todo 根据 code 获取其对应定时任务 并检查定时任务是否上线 若未上线则删除（第一版无定时任务 故跳过）

        this.digitalThreadMapper.deleteById(entity.getId());

        this.digitalThreadLogService.remove(new QueryWrapper<DigitalThreadLogEntity>()
                .eq("code", code));

        Set<Long> taskCodes = this.digitalThreadTaskRelationService.deleteDigitalThreadTaskRelationByCodeAndVersion(code, entity.getVersion());

        this.taskService.deleteTaskByCodes(taskCodes);

        // todo 删除数字线程实例 删除任务实例
    }

    @Override
    public void updateDigitalThread(Long projectCode, Long code, String name, String taskDefinitionJson, String relationJson, String locations,
                                    ExecutionTypeEnum executionType, Integer timeout, String globalParams, String otherParamsJson, String description) {
        log.info("enter DigitalThreadServiceImpl.updateDigitalThread() projectCode = {} code = {} name = {} taskDefinitionJson = {} " +
                        "relationJson = {} locations = {} executionType = {} timeout = {} globalParams = {} otherParamsJson = {} description = {}",
                projectCode, code, name, taskDefinitionJson, relationJson, locations, executionType, timeout, globalParams, otherParamsJson, description);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 根据 projectCode 获取项目并鉴权（目前没有项目 故跳过）

        DigitalThreadEntity entity = this.checkDigitalThread(code);

        if (LineStateEnum.ON_LINE.equals(entity.getReleaseState())) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_IS_ALREADY_ONLINE, entity.getName());
        }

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
                .userId(entity.getUserId())
                .username(entity.getUsername())
                .code(code)
                .name(name)
                .executionType(executionType)
                .timeout(timeout)
                .locations(locations)
                .globalParams(globalParams)
                .description(description).build();

        this.updateDigitalThread(user.getUserId(), user.getUsername(), digitalThread, tasks, relations);

        // todo 发布更新数字线程事件（第一版无事件 故跳过）
    }

    @Override
    public void releaseDigitalThread(Long projectCode, Long code) {
        log.info("enter DigitalThreadServiceImpl.releaseDigitalThread() projectCode = {} code = {}", projectCode, code);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 项目权限校验

        DigitalThreadEntity entity = this.checkDigitalThread(code);

        if (LineStateEnum.ON_LINE.equals(entity.getReleaseState())) {
            return;
        }

        // todo 数字线程和任务节点定义存在性、状态、配置校验 数字线程构建 调用多芬工作流保存接口 即模型构建服务-数字线程构建接口

        entity.setReleaseState(LineStateEnum.ON_LINE);

        this.digitalThreadMapper.updateById(entity);
    }

    @Override
    public void revokeDigitalThread(Long projectCode, Long code) {
        log.info("enter DigitalThreadServiceImpl.revokeDigitalThread() projectCode = {} code = {}", projectCode, code);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 项目权限校验

        DigitalThreadEntity entity = this.checkDigitalThread(code);

        if (LineStateEnum.OFF_LINE.equals(entity.getReleaseState())) {
            return;
        }

        entity.setReleaseState(LineStateEnum.OFF_LINE);

        this.digitalThreadMapper.updateById(entity);

        // todo 撤销数字线程相关定时任务（第一版无定时任务 故跳过）
    }

    @Override
    public void onlineDigitalThread(Long projectCode, Long code) {
        log.info("enter DigitalThreadServiceImpl.onlineDigitalThread() projectCode = {} code = {}", projectCode, code);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 项目权限校验

        DigitalThreadEntity entity = this.checkDigitalThread(code);

        // todo 调用模型构建服务-数字线程上线接口

        // todo 更新数字线程运行状态为 运行中 并生成数字线程实例、任务实例
    }

    @Override
    public void offlineDigitalThread(Long projectCode, Long code) {

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 项目权限校验

        DigitalThreadEntity entity = this.checkDigitalThread(code);

        // todo 调用模型构建服务-数字线程下线接口（模型构建服务调用多芬自定义下线接口）

        // todo 更新数字线程运行状态为 下线 并删除数字线程实例和任务实例
    }

    /**
     * 更新数字线程
     * @param userId
     * @param username
     * @param entity
     * @param tasks
     * @param relations
     */
    private void updateDigitalThread(Long userId, String username, DigitalThreadEntity entity, List<TaskEntity> tasks, List<DigitalThreadTaskRelationEntity> relations) {

        this.saveOrUpdateDigitalThread(userId, username, entity);

        this.taskService.saveOrUpdateTaskBatch(entity.getUserId(), entity.getUsername(), entity.getProjectCode(), tasks);

        this.digitalThreadTaskRelationService.saveDigitalThreadTaskRelation(userId, username, entity, tasks, relations);
    }

    /**
     * 保存数字线程定义
     * @param entity
     * @param tasks
     * @param relations
     */
    private void saveDigitalThread(DigitalThreadEntity entity, List<TaskEntity> tasks, List<DigitalThreadTaskRelationEntity> relations) {

        this.saveOrUpdateDigitalThread(entity.getUserId(), entity.getUsername(), entity);

        this.taskService.saveOrUpdateTaskBatch(entity.getUserId(), entity.getUsername(), entity.getProjectCode(), tasks);

        this.digitalThreadTaskRelationService.saveDigitalThreadTaskRelation(entity.getUserId(), entity.getUsername(),
                entity, tasks, relations);
    }

    /**
     * 保存或更新数字线程
     * @param userId
     * @param username
     * @param entity
     */
    private void saveOrUpdateDigitalThread(Long userId, String username, DigitalThreadEntity entity) {
        DigitalThreadLogEntity lastLog = this.digitalThreadLogService.getDigitalThreadLastLogByCode(entity.getCode());
        int oldVersion = ObjectUtils.isEmpty(lastLog) ? 0 : lastLog.getVersion();
        entity.setOldVersion(oldVersion);
        entity.setVersion(oldVersion + 1);

        this.saveOrUpdate(entity);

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
        DigitalThreadEntity entity = this.digitalThreadMapper.selectOne(new QueryWrapper<DigitalThreadEntity>()
                .eq("code", code));

        if (ObjectUtils.isEmpty(entity)) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_DEFINITION_NOT_EXIST, code);
        }

        return entity;
    }

    /**
     * 校验数字线程状态
     * @param entity
     */
    private void checkDigitalThreadState(DigitalThreadEntity entity) {
        if (LineStateEnum.ON_LINE.equals(entity.getReleaseState())) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_IS_ALREADY_ONLINE, entity.getName());
        }

        // todo 校验是否有对应实例在运行 momo

        // todo 校验是否有其它数字线程在引用 momo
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

}
