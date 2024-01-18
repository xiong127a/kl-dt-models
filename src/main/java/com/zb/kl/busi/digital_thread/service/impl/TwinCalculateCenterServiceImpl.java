package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateCenterEntity;
import com.zb.kl.busi.digital_thread.mapper.TwinCalculateCenterMapper;
import com.zb.kl.busi.digital_thread.service.ITwinCalculateCenterService;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.exception.GlobalException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.Set;

/**
 * @author: guo hao
 * @date: 2024/1/18 17:42
 * @description: 孪生计算中心 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TwinCalculateCenterServiceImpl extends ServiceImpl<TwinCalculateCenterMapper, TwinCalculateCenterEntity>
        implements ITwinCalculateCenterService {

    private final TwinCalculateCenterMapper twinCalculateCenterMapper;

    @Override
    public PageInfo<TwinCalculateCenterEntity> listTwinCalculateCenterPage(Long currentPage, Long pageSize, String searchContent) {
        log.info("enter TwinCalculateCenterServiceImpl.listTwinCalculateCenterPage() currentPage = {} pageSize = {} searchContent = {}",
                currentPage, pageSize, searchContent);

        IPage<TwinCalculateCenterEntity> page = new Page<>(currentPage, pageSize);

        return PageInfo.page(page);
    }

    @Override
    public TwinCalculateCenterEntity getTwinCalculateCenter(Long id) {
        log.info("enter TwinCalculateCenterServiceImpl.getTwinCalculateCenter() id = {} ", id);

        TwinCalculateCenterEntity entity = this.checkTwinCalculateCenter(id);

        // todo 填充孪生能力中心列表

        return entity;
    }

    @Override
    public void addTwinCalculateCenter(String name, Long userId, String description, Set<Long> twinAbilityIds) {

    }

    @Override
    public void deleteTwinCalculateCenter(Long id) {

    }

    @Override
    public void updateTwinCalculateCenter(Long id, String name, Long userId, String description, Set<Long> twinAbilityIds) {

    }

    /**
     * 校验孪生计算中心
     * @param id
     * @return
     */
    private TwinCalculateCenterEntity checkTwinCalculateCenter(Long id) {
        TwinCalculateCenterEntity entity = this.twinCalculateCenterMapper.selectById(id);
        if (ObjectUtils.isEmpty(entity)) {
            throw new GlobalException(ResponseEnum.DATA_DOES_NOT_EXIST);
        }

        return entity;
    }
}
