package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xxl.sso.core.user.XxlSsoUser;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadInstanceEntity;
import com.zb.kl.busi.digital_thread.enums.*;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadInstanceMapper;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadMapper;
import com.zb.kl.busi.digital_thread.service.IExecutorService;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.common.StringEnum;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.util.DateTimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.Date;

/**
 * @author: guo hao
 * @date: 2024/1/25 17:01
 * @description: 执行器 service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExecutorServiceImpl implements IExecutorService {

    private final DigitalThreadMapper digitalThreadMapper;

    private final DigitalThreadInstanceMapper digitalThreadInstanceMapper;

    @Override
    public void releaseDigitalThread(Long projectCode, Long digitalThreadCode) {
        log.info("enter DigitalThreadServiceImpl.releaseDigitalThread() projectCode = {} digitalThreadCode = {}", projectCode, digitalThreadCode);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 孪生能力中心权限校验

        DigitalThreadEntity entity = this.checkDigitalThread(digitalThreadCode);

        if (LineStateEnum.ON_LINE.equals(entity.getReleaseState())) {
            return;
        }

        // todo 数字线程和任务节点定义存在性、状态、配置校验 数字线程构建 调用多芬工作流保存接口 即模型构建服务-数字线程构建接口

        entity.setReleaseState(LineStateEnum.ON_LINE);

        this.digitalThreadMapper.updateById(entity);
    }

    @Override
    public void revokeDigitalThread(Long projectCode, Long digitalThreadCode) {
        log.info("enter DigitalThreadServiceImpl.revokeDigitalThread() projectCode = {} digitalThreadCode = {}", projectCode, digitalThreadCode);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 孪生能力中心权限校验

        DigitalThreadEntity entity = this.checkDigitalThread(digitalThreadCode);

        if (LineStateEnum.OFF_LINE.equals(entity.getReleaseState())) {
            return;
        }

        entity.setReleaseState(LineStateEnum.OFF_LINE);

        this.digitalThreadMapper.updateById(entity);

        // todo 撤销数字线程相关定时任务（第一版无定时任务 故跳过）
    }

    @Override
    @Transactional
    public void onlineDigitalThread(Long projectCode, Long digitalThreadCode, FailureStrategyEnum failureStrategy, NoticeStrategyEnum noticeStrategy,
                                    RunningTypeEnum runningType, DependentTypeEnum dependentType, PriorityEnum instancePriority, String workerGroup,
                                    String tenantCode, Long environmentCode, Integer testFlag, Integer dryRun) {
        log.info("enter DigitalThreadServiceImpl.onlineDigitalThread() projectCode = {} digitalThreadCode = {} failureStrategy = {} " +
                        "noticeStrategy = {} runningType = {} dependentType = {} instancePriority = {} workerGroup = {} tenantCode = {} " +
                        "environmentCode = {} testFlag = {} dryRun = {}", projectCode, digitalThreadCode, failureStrategy, noticeStrategy,
                runningType, dependentType, instancePriority, workerGroup, tenantCode, environmentCode, testFlag, dryRun);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 孪生能力中心权限校验

        DigitalThreadEntity digitalThread = this.checkDigitalThread(digitalThreadCode);

        // todo 调用模型构建服务-数字线程上线接口

        digitalThread.setRunningState(RunningStateEnum.RUNNING);

        DigitalThreadInstanceEntity digitalThreadInstance = DigitalThreadInstanceEntity.builder()
                .projectCode(digitalThread.getProjectCode())
                .name(this.generateName(digitalThread.getName(), digitalThread.getVersion()))
                .executorId(user.getUserId())
                .executorName(user.getUsername())
                .digitalThreadCode(digitalThread.getCode())
                .digitalThreadVersion(digitalThread.getVersion())
                .runningType(runningType)
                .startTime(new Date())
                .failureStrategy(failureStrategy)
                .noticeStrategy(noticeStrategy)
                .instancePriority(instancePriority)
                .dependentType(dependentType)
                .workerGroup(workerGroup)
                .tenantCode(tenantCode)
                .environmentCode(environmentCode)
                .testFlag(testFlag)
                .dryRun(dryRun)
                .build();

        // todo 补充 host、state 等信息

        // todo 生成任务实例

        this.digitalThreadMapper.updateById(digitalThread);

        this.digitalThreadInstanceMapper.insert(digitalThreadInstance);
    }

    @Override
    public void offlineDigitalThread(Long projectCode, Long digitalThreadCode) {
        log.info("enter DigitalThreadServiceImpl.onlineDigitalThread() projectCode = {} digitalThreadCode = {}", projectCode, digitalThreadCode);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 孪生能力中心权限校验

        DigitalThreadEntity entity = this.checkDigitalThread(digitalThreadCode);

        // todo 调用模型构建服务-数字线程下线接口（模型构建服务调用多芬自定义下线接口）

        // todo 更新数字线程运行状态为 下线 并删除数字线程实例和任务实例
    }

    /**
     * 校验数字线程
     * @param code
     * @return
     */
    private DigitalThreadEntity checkDigitalThread(Long code) {
        DigitalThreadEntity entity = this.digitalThreadMapper.selectOne(new LambdaQueryWrapper<DigitalThreadEntity>()
                .eq(DigitalThreadEntity::getCode, code));

        if (ObjectUtils.isEmpty(entity)) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_DEFINITION_NOT_EXIST, code);
        }

        return entity;
    }

    /**
     * 自动生成名称
     * @param originalName
     * @param version
     * @return
     */
    private String generateName(String originalName, Integer version) {
        return originalName + StringEnum.SIGN_3.getCode() +
                version +
                StringEnum.SIGN_3.getCode() +
                DateTimeUtil.generateTimestamp(null, DateTimeUtil.FORMATTER_1);
    }

}
