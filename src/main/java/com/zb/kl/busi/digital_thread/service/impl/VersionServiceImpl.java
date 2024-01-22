package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadLogEntity;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadTaskRelationLogEntity;
import com.zb.kl.busi.digital_thread.entity.TaskLogEntity;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadLogMapper;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadTaskRelationLogMapper;
import com.zb.kl.busi.digital_thread.mapper.TaskLogMapper;
import com.zb.kl.busi.digital_thread.service.IVersionService;
import com.zb.kl.busi.digital_thread.vo.VersionVo;
import com.zb.kl.common.IntegerEnum;
import com.zb.kl.common.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/1/22 15:16
 * @description: 版本 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VersionServiceImpl implements IVersionService {

    private final DigitalThreadLogMapper digitalThreadLogMapper;

    private final TaskLogMapper taskLogMapper;

    private final DigitalThreadTaskRelationLogMapper digitalThreadTaskRelationLogMapper;

    @Override
    public PageInfo<VersionVo> listVersionPage(Long projectCode, Long code, Long currentPage, Long pageSize, int versionType) {
        log.info("enter VersionServiceImpl.listVersionPage() projectCode = {} code = {} currentPage = {} pageSize = {} versionType = {}",
                projectCode, code, currentPage, pageSize, versionType);

        if (IntegerEnum.VERSION_TYPE_0.getCode().equals(versionType)) {
            return PageInfo.page(this.listDigitalThreadVersionPage(code, currentPage, pageSize));
        } else if (IntegerEnum.VERSION_TYPE_1.getCode().equals(versionType)) {
            return PageInfo.page(this.listTaskVersionPage(code, currentPage, pageSize));
        } else {
            return PageInfo.page();
        }
    }

    @Override
    @Transactional
    public void deleteVersion(Long projectCode, Long code, int version, int versionType) {
        log.info("enter VersionServiceImpl.deleteVersion() projectCode = {} code = {} version = {} versionType = {}",
                projectCode, code, version, versionType);

        if (IntegerEnum.VERSION_TYPE_0.getCode().equals(versionType)) {
            this.deleteDigitalThreadVersion(code, version);
        } else if (IntegerEnum.VERSION_TYPE_1.getCode().equals(version)) {
            this.deleteTaskVersion(code, version);
        }
    }

    /**
     * 删除数字线程版本
     * @param code
     * @param version
     */
    private void deleteDigitalThreadVersion(Long code, Integer version) {
        this.digitalThreadLogMapper.delete(new LambdaQueryWrapper<DigitalThreadLogEntity>()
                .eq(DigitalThreadLogEntity::getCode, code)
                .eq(DigitalThreadLogEntity::getVersion, version));

        this.digitalThreadTaskRelationLogMapper.delete(new LambdaQueryWrapper<DigitalThreadTaskRelationLogEntity>()
                .eq(DigitalThreadTaskRelationLogEntity::getDigitalThreadCode, code)
                .eq(DigitalThreadTaskRelationLogEntity::getDigitalThreadVersion, version));
    }

    /**
     * 删除任务版本
     * @param code
     * @param version
     */
    private void deleteTaskVersion(Long code, Integer version) {
        this.taskLogMapper.delete(new LambdaQueryWrapper<TaskLogEntity>()
                .eq(TaskLogEntity::getCode, code)
                .eq(TaskLogEntity::getVersion, version));

        this.digitalThreadTaskRelationLogMapper.delete(new LambdaQueryWrapper<DigitalThreadTaskRelationLogEntity>()
                .and(pre -> {
                    pre.eq(DigitalThreadTaskRelationLogEntity::getPreTaskCode, code)
                    .eq(DigitalThreadTaskRelationLogEntity::getPreTaskVersion, version);
                })
                .or(post -> {
                    post.eq(DigitalThreadTaskRelationLogEntity::getPostTaskCode, code)
                        .eq(DigitalThreadTaskRelationLogEntity::getPostTaskVersion, version);
                }));
    }

    /**
     * 分页查询数字线程日志
     * @param code
     * @param currentPage
     * @param pageSize
     * @return
     */
    private IPage<VersionVo> listDigitalThreadVersionPage(Long code, Long currentPage, Long pageSize) {
        IPage<DigitalThreadLogEntity> page = new Page<>(currentPage, pageSize);
        IPage<DigitalThreadLogEntity> result = this.digitalThreadLogMapper.selectPage(page, new LambdaQueryWrapper<DigitalThreadLogEntity>()
                .eq(DigitalThreadLogEntity::getCode, code)
                .orderByDesc(DigitalThreadLogEntity::getCreateTime));

        VersionVo vo;
        List<VersionVo> versions = new ArrayList<>();
        for (DigitalThreadLogEntity entity : result.getRecords()) {
            vo = VersionVo.builder()
                    .code(entity.getCode())
                    .version(entity.getVersion())
                    .description(entity.getDescription())
                    .createTime(entity.getCreateTime())
                    .build();
            versions.add(vo);
        }

        IPage<VersionVo> versionPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        versionPage.setRecords(versions);

        return versionPage;
    }

    /**
     * 分页查询任务日志
     * @param code
     * @param currentPage
     * @param pageSize
     * @return
     */
    private IPage<VersionVo> listTaskVersionPage(Long code, Long currentPage, Long pageSize) {
        IPage<TaskLogEntity> page = new Page<>(currentPage, pageSize);
        IPage<TaskLogEntity> result = this.taskLogMapper.selectPage(page, new LambdaQueryWrapper<TaskLogEntity>()
                .eq(TaskLogEntity::getCode, code)
                .orderByDesc(TaskLogEntity::getCreateTime));

        VersionVo vo;
        List<VersionVo> versions = new ArrayList<>();
        for (TaskLogEntity entity : result.getRecords()) {
            vo = VersionVo.builder()
                    .code(entity.getCode())
                    .version(entity.getVersion())
                    .description(entity.getDescription())
                    .createTime(entity.getCreateTime())
                    .build();
            versions.add(vo);
        }

        IPage<VersionVo> versionPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        versionPage.setRecords(versions);

        return versionPage;
    }
}
