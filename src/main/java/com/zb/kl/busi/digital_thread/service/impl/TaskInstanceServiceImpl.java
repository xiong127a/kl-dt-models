package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxl.sso.core.user.XxlSsoUser;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.digital_thread.entity.TaskInstanceEntity;
import com.zb.kl.busi.digital_thread.enums.ExecutionStateEnum;
import com.zb.kl.busi.digital_thread.mapper.TaskInstanceMapper;
import com.zb.kl.busi.digital_thread.service.ITaskInstanceService;
import com.zb.kl.common.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

/**
 * @author: guo hao
 * @date: 2024/1/24 17:32
 * @description: 任务实例 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaskInstanceServiceImpl extends ServiceImpl<TaskInstanceMapper, TaskInstanceEntity> implements ITaskInstanceService {

    private final TaskInstanceMapper taskInstanceMapper;

    @Override
    public PageInfo<TaskInstanceEntity> listTaskInstancePage(Long projectCode, Long currentPage, Long pageSize, Long digitalThreadInstanceId,
                                                             String digitalThreadInstanceName, Long taskCode, String name,
                                                             String executorName, String host, ExecutionStateEnum state,
                                                             String startTime, String endTime) {
        log.info("enter TaskInstanceServiceImpl.listTaskInstancePage() projectCode = {} currentPage = {} pageSize = {} " +
                "digitalThreadInstanceId = {} digitalThreadInstanceName = {} taskCode = {} name = {} executorName = {} " +
                        "host = {} state = {} startTime = {} endTime = {}", projectCode, currentPage, pageSize, digitalThreadInstanceId,
                digitalThreadInstanceName, taskCode, name, executorName, host, state, startTime, endTime);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 孪生能力中心权限校验...

        LambdaQueryWrapper<TaskInstanceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaskInstanceEntity::getProjectCode, projectCode);

        if (!ObjectUtils.isEmpty(digitalThreadInstanceId)) {
            wrapper.eq(TaskInstanceEntity::getDigitalThreadInstanceId, digitalThreadInstanceId);
        }

        if (StringUtils.hasText(digitalThreadInstanceName)) {
            wrapper.like(TaskInstanceEntity::getDigitalThreadInstanceName, digitalThreadInstanceName);
        }

        if (!ObjectUtils.isEmpty(taskCode)) {
            wrapper.eq(TaskInstanceEntity::getTaskCode, taskCode);
        }

        if (StringUtils.hasText(name)) {
            wrapper.like(TaskInstanceEntity::getName, name);
        }

        if (StringUtils.hasText(executorName)) {
            wrapper.like(TaskInstanceEntity::getExecutorName, executorName);
        }

        if (StringUtils.hasText(host)) {
            wrapper.like(TaskInstanceEntity::getHost, host);
        }

        if (!ObjectUtils.isEmpty(state)) {
            wrapper.eq(TaskInstanceEntity::getState, state);
        }

        if (StringUtils.hasText(startTime) && StringUtils.hasText(endTime)) {
            wrapper.ge(TaskInstanceEntity::getStartTime, startTime)
                    .le(TaskInstanceEntity::getStartTime, endTime);
        }

        IPage<TaskInstanceEntity> page = new Page<>(currentPage, pageSize);
        IPage<TaskInstanceEntity> result = this.taskInstanceMapper.selectPage(page, wrapper);

        return PageInfo.page(result);
    }
}
