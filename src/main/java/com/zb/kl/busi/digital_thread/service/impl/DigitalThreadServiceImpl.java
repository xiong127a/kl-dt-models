package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import com.zb.kl.busi.digital_thread.enums.ExecutionTypeEnum;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadMapper;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadService;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadInfoVo;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.util.CodeGenerateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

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
    public void addDigitalThread(Long projectCode, String name, String taskDefinitionJson, String taskRelationJson, String locations,
                                 ExecutionTypeEnum executionType, Integer timeout, String globalParams, String otherParamsJson, String description) {
        log.info("enter DigitalThreadServiceImpl.addDigitalThread()");

        // todo 根据 projectCode 获取项目并鉴权 目前没有项目 故跳过

        DigitalThreadEntity digitalThread = this.getDigitalThreadByProjectCodeAndName(projectCode, name);
        if (!ObjectUtils.isEmpty(digitalThread)) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_NAME_EXIST, name);
        }

        // todo 生成任务定义日志

        // todo 生成数字线程任务关系日志

        // todo 构建数字线程对象

        // todo 持久化数字线程、任务、关系、任务日志、关系日志

        // todo 发布创建数字线程事件

        DigitalThreadEntity entity = DigitalThreadEntity.builder()
                .projectCode(projectCode)
                .name(name)
                .code(CodeGenerateUtil.getInstance().genCode())
                .build();

        try {
            this.digitalThreadMapper.insert(entity);
        } catch (Exception e) {
            throw new GlobalException("Exception in creating digital-thread!", e);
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
