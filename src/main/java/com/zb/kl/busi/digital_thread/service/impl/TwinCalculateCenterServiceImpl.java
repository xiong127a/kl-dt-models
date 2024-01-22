package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateAbilityRelationEntity;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateCenterEntity;
import com.zb.kl.busi.digital_thread.mapper.TwinCalculateCenterMapper;
import com.zb.kl.busi.digital_thread.service.ITwinCalculateAbilityRelationService;
import com.zb.kl.busi.digital_thread.service.ITwinCalculateCenterService;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.common.StringEnum;
import com.zb.kl.exception.GlobalException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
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

    private final ITwinCalculateAbilityRelationService twinCalculateAbilityRelationService;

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
    @Transactional
    public void addTwinCalculateCenter(TwinCalculateCenterEntity entity) {
        log.info("enter TwinCalculateCenter.addTwinCalculateCenter() entity = {}", entity);

        String name;
        Set<Long> twinAbilityIds = null;
        if (!StringUtils.hasText(name = entity.getName()) || CollectionUtils.isEmpty(twinAbilityIds = entity.getTwinAbilityIds())) {
            throw new GlobalException(ResponseEnum.DATA_INVALID, name + StringEnum.SIGN_2.getCode() +
                    StringUtils.collectionToDelimitedString(twinAbilityIds, StringEnum.SIGN_0.getCode()));
        }

        TwinCalculateCenterEntity twinCalculateCenter = this.twinCalculateCenterMapper.selectOne(new LambdaQueryWrapper<TwinCalculateCenterEntity>()
                .eq(TwinCalculateCenterEntity::getName, name));
        if (!ObjectUtils.isEmpty(twinCalculateCenter)) {
            throw new GlobalException(ResponseEnum.TWIN_CALCULATE_CENTER_NAME_EXIST, name);
        }

        this.twinCalculateCenterMapper.insert(entity);

        this.saveTwinCalculateAbilityRelation(entity.getId(), twinAbilityIds);
    }

    @Override
    @Transactional
    public void deleteTwinCalculateCenter(Long id) {
        log.info("enter TwinCalculateCenterServiceImpl.deleteTwinCalculateCenter() id = {}", id);

        this.checkTwinCalculateCenter(id);

        this.twinCalculateCenterMapper.deleteById(id);

        this.twinCalculateAbilityRelationService.remove(new LambdaQueryWrapper<TwinCalculateAbilityRelationEntity>()
                .eq(TwinCalculateAbilityRelationEntity::getCalculateCenterId, id));
    }

    @Override
    @Transactional
    public void updateTwinCalculateCenter(TwinCalculateCenterEntity entity) {
        log.info("enter TwinCalculateCenterServiceImpl.updateTwinCalculateCenter() entity = {}", entity);

        this.checkTwinCalculateCenter(entity.getId());

        this.twinCalculateCenterMapper.updateById(entity);

        Set<Long> twinAbilityIds;
        if (CollectionUtils.isEmpty(twinAbilityIds = entity.getTwinAbilityIds())) {
            this.twinCalculateAbilityRelationService.remove(new LambdaQueryWrapper<TwinCalculateAbilityRelationEntity>()
                    .eq(TwinCalculateAbilityRelationEntity::getCalculateCenterId, entity.getId()));
            return;
        }

        this.saveTwinCalculateAbilityRelation(entity.getId(), twinAbilityIds);
    }

    /**
     * 保存孪生计算中心能力关系
     * @param twinCalculateCenterId
     * @param twinAbilityIds
     */
    private void saveTwinCalculateAbilityRelation(Long twinCalculateCenterId, Set<Long> twinAbilityIds) {
        TwinCalculateAbilityRelationEntity relation;
        List<TwinCalculateAbilityRelationEntity> relations = new ArrayList<>();
        for (Long twinAbilityId : twinAbilityIds) {
            if (ObjectUtils.isEmpty(twinAbilityId)) {
                continue;
            }

            relation = TwinCalculateAbilityRelationEntity.builder()
                    .calculateCenterId(twinCalculateCenterId)
                    .abilityCenterId(twinAbilityId)
                    .build();

            relations.add(relation);
        }

        this.twinCalculateAbilityRelationService.saveBatch(relations);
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
