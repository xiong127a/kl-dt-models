package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxl.sso.core.user.XxlSsoUser;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadInstanceEntity;
import com.zb.kl.busi.digital_thread.entity.TaskInstanceEntity;
import com.zb.kl.busi.digital_thread.enums.ExecutionStateEnum;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadInstanceMapper;
import com.zb.kl.busi.digital_thread.mapper.TaskInstanceMapper;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadInstanceService;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.common.StringEnum;
import com.zb.kl.exception.GlobalException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author: guo hao
 * @date: 2024/1/24 15:03
 * @description: 数字线程实例 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DigitalThreadInstanceServiceImpl extends ServiceImpl<DigitalThreadInstanceMapper, DigitalThreadInstanceEntity>
        implements IDigitalThreadInstanceService {

    private final DigitalThreadInstanceMapper digitalThreadInstanceMapper;

    private final TaskInstanceMapper taskInstanceMapper;

    @Override
    public PageInfo<DigitalThreadInstanceEntity> listDigitalThreadInstancePage(Long projectCode, Long currentPage, Long pageSize,
                                                                               Long digitalThreadCode, String name, String executorName,
                                                                               String host, ExecutionStateEnum state, String startTime, String endTime) {
        log.info("enter DigitalThreadInstanceServiceImpl.listDigitalThreadInstancePage() projectCode = {} currentPage = {} " +
                "pageSize = {} digitalThreadCode = {} name = {} executorName = {} host = {} state = {} startTime = {} endTime = {}",
                projectCode, currentPage, pageSize, digitalThreadCode, name, executorName, host, state, startTime, endTime);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 根据 projectCode 获取孪生能力中心并鉴权（目前没有孪生能力中心 故跳过）

        LambdaQueryWrapper<DigitalThreadInstanceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DigitalThreadInstanceEntity::getProjectCode, projectCode);

        if (!ObjectUtils.isEmpty(digitalThreadCode)) {
            wrapper.eq(DigitalThreadInstanceEntity::getDigitalThreadCode, digitalThreadCode);
        }

        if (StringUtils.hasText(name)) {
            wrapper.like(DigitalThreadInstanceEntity::getName, name);
        }

        if (StringUtils.hasText(executorName)) {
            wrapper.like(DigitalThreadInstanceEntity::getExecutorName, executorName);
        }

        if (StringUtils.hasText(host)) {
            wrapper.like(DigitalThreadInstanceEntity::getHost, host);
        }

        if (!ObjectUtils.isEmpty(state)) {
            wrapper.eq(DigitalThreadInstanceEntity::getState, state);
        }

        if (StringUtils.hasText(startTime) && StringUtils.hasText(endTime)) {
            wrapper.ge(DigitalThreadInstanceEntity::getStartTime, startTime)
                    .le(DigitalThreadInstanceEntity::getStartTime, endTime);
        }

        IPage<DigitalThreadInstanceEntity> page = new Page<>(currentPage, pageSize);
        IPage<DigitalThreadInstanceEntity> result = this.digitalThreadInstanceMapper.selectPage(page, wrapper);

        return PageInfo.page(result);
    }

    @Override
    @Transactional
    public void deleteDigitalThreadInstance(Long projectCode, Long id) {
        log.info("enter DigitalThreadInstance.deleteDigitalThreadInstance() projectCode = {} id = {}", projectCode, id);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 校验孪生中心权限（...）

        DigitalThreadInstanceEntity entity = this.checkDigitalThreadInstance(id);

        if (!entity.getState().isFinished()) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_INSTANCE_INCOMPLETE, entity.getName());
        }

        this.digitalThreadInstanceMapper.deleteById(id);

        this.taskInstanceMapper.delete(new LambdaQueryWrapper<TaskInstanceEntity>()
                .eq(TaskInstanceEntity::getDigitalThreadInstanceId, id));
    }

    @Override
    @Transactional
    public void batchDeleteDigitalThreadInstance(Long projectCode, String ids) {
        log.info("enter DigitalThreadInstance.batchDeleteDigitalThreadInstance() projectCode = {} ids = {}", projectCode, ids);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 校验孪生中心权限（...）

        String[] strings;
        if (!StringUtils.hasText(ids) || ObjectUtils.isEmpty(strings = ids.split(StringEnum.SIGN_0.getCode()))) {
            throw new GlobalException(ResponseEnum.DATA_INVALID, ids);
        }

        Set<Long> digitalThreadInstanceIds = Arrays.stream(strings).map(Long::parseLong).collect(Collectors.toSet());
        List<DigitalThreadInstanceEntity> instances = this.digitalThreadInstanceMapper.selectBatchIds(digitalThreadInstanceIds);
        for (DigitalThreadInstanceEntity instance : instances) {
            if (!instance.getState().isFinished()) {
                throw new GlobalException(ResponseEnum.DIGITAL_THREAD_INSTANCE_INCOMPLETE, instance.getName());
            }
        }

        this.digitalThreadInstanceMapper.deleteBatchIds(digitalThreadInstanceIds);

        this.taskInstanceMapper.delete(new LambdaQueryWrapper<TaskInstanceEntity>()
                .in(TaskInstanceEntity::getDigitalThreadInstanceId, digitalThreadInstanceIds));
    }

    /**
     * 校验数字线程实例
     * @param id
     * @return
     */
    private DigitalThreadInstanceEntity checkDigitalThreadInstance(Long id) {
        DigitalThreadInstanceEntity entity = this.digitalThreadInstanceMapper.selectById(id);
        if (ObjectUtils.isEmpty(entity)) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_INSTANCE_NOT_EXIST, id);
        }

        return entity;
    }
}
