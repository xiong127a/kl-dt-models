package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxl.sso.core.user.XxlSsoUser;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadInstanceEntity;
import com.zb.kl.busi.digital_thread.enums.ExecutionStateEnum;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadInstanceMapper;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadInstanceService;
import com.zb.kl.common.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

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
                    .le(DigitalThreadInstanceEntity::getEndTime, endTime);
        }

        IPage<DigitalThreadInstanceEntity> page = new Page<>(currentPage, pageSize);
        IPage<DigitalThreadInstanceEntity> result = this.digitalThreadInstanceMapper.selectPage(page, wrapper);

        return PageInfo.page(result);
    }

    @Override
    public void deleteDigitalThreadInstance(Long id) {
        log.info("enter DigitalThreadInstance.deleteDigitalThreadInstance() id = {}", id);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 校验孪生中心权限（...）

        // todo 校验状态 成功、失败、停止、暂停、锁定？

        // todo 删除实例、删除任务实例、删除实例关系
    }
}
