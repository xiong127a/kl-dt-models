package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadDefinitionEntity;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadDefinitionMapper;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadDefinitionService;
import com.zb.kl.common.PageInfo;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.util.CodeGenerateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * @author: guo hao
 * @date: 2024/1/10 11:26
 * @description: 数字线程定义 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DigitalThreadDefinitionServiceImpl extends ServiceImpl<DigitalThreadDefinitionMapper, DigitalThreadDefinitionEntity>
        implements IDigitalThreadDefinitionService {

    private final DigitalThreadDefinitionMapper digitalThreadDefinitionMapper;

    @Override
    public PageInfo<DigitalThreadDefinitionEntity> listPage(long currentPage, long pageSize, String searchContent) {
        log.info("enter DigitalThreadDefinitionServiceImpl.listPage()");

        QueryWrapper<DigitalThreadDefinitionEntity> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(searchContent)) {
            queryWrapper.like("name", searchContent);
        }

        IPage<DigitalThreadDefinitionEntity> page = new Page<>(currentPage, pageSize);
        IPage<DigitalThreadDefinitionEntity> result = this.digitalThreadDefinitionMapper.selectPage(page, queryWrapper);

        return PageInfo.page(result);
    }

    @Override
    public void add(Long projectCode, String name) {
        log.info("enter DigitalThreadDefinitionServiceImpl.add()");

        DigitalThreadDefinitionEntity entity = DigitalThreadDefinitionEntity.builder()
                .projectCode(projectCode)
                .name(name)
                .code(CodeGenerateUtil.getInstance().genCode())
                .build();

        try {
            this.digitalThreadDefinitionMapper.insert(entity);
        } catch (Exception e) {
            throw new GlobalException("Exception in creating digital-thread!", e);
        }
    }

}
