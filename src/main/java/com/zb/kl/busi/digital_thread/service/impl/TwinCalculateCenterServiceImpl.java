package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.abilityCenter.service.IAbilityCenterService;
import com.zb.kl.busi.abilityCenter.vo.AbilityCenterVo;
import com.zb.kl.busi.abilityCenter.vo.QueryAbilityCenterVo;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateAbilityRelationEntity;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateCenterEntity;
import com.zb.kl.busi.digital_thread.mapper.TwinCalculateCenterMapper;
import com.zb.kl.busi.digital_thread.service.ITwinCalculateAbilityRelationService;
import com.zb.kl.busi.digital_thread.service.ITwinCalculateCenterService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.common.StringEnum;
import com.zb.kl.exception.GlobalException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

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

    private final IAbilityCenterService abilityCenterService;

    private final RestTemplateBuilder restTemplateBuilder;

    private final ObjectMapper objectMapper;

    @Value("${app.http.builder-list-ability-center-by-ids-url}")
    private String listAbilityCenterByIds;

    @Override
    public PageInfo<TwinCalculateCenterEntity> listTwinCalculateCenterPage(Long currentPage, Long pageSize, String searchContent) {
        log.info("enter TwinCalculateCenterServiceImpl.listTwinCalculateCenterPage() currentPage = {} pageSize = {} searchContent = {}",
                currentPage, pageSize, searchContent);

        LambdaQueryWrapper<TwinCalculateCenterEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(searchContent)) {
            wrapper.like(TwinCalculateCenterEntity::getName, searchContent);
        }

        IPage<TwinCalculateCenterEntity> page = new Page<>(currentPage, pageSize);
        IPage<TwinCalculateCenterEntity> result = this.twinCalculateCenterMapper.selectPage(page, wrapper);

        List<TwinCalculateCenterEntity> list;
        if (CollectionUtils.isEmpty(list = result.getRecords())) {
            return PageInfo.page(result);
        }

        Set<Long> calculateCenterIds = list.stream().map(TwinCalculateCenterEntity::getId).collect(Collectors.toSet());
        List<TwinCalculateAbilityRelationEntity> relations = this.twinCalculateAbilityRelationService
                .list(new LambdaQueryWrapper<TwinCalculateAbilityRelationEntity>()
                .in(TwinCalculateAbilityRelationEntity::getCalculateCenterId, calculateCenterIds));

        Set<String> abilityCenterIds;
        for (TwinCalculateCenterEntity calculateCenter : list) {
            abilityCenterIds = new HashSet<>();
            for (TwinCalculateAbilityRelationEntity relation : relations) {
                if (calculateCenter.getId().equals(relation.getCalculateCenterId())) {
                    abilityCenterIds.add(relation.getAbilityCenterId());
                }
            }
            calculateCenter.setTwinAbilityCenterIds(abilityCenterIds);
        }

        result.setRecords(list);

        return PageInfo.page(result);
    }

    @Override
    public TwinCalculateCenterEntity getTwinCalculateCenter(Long id) {
        log.info("enter TwinCalculateCenterServiceImpl.getTwinCalculateCenter() id = {} ", id);

        TwinCalculateCenterEntity entity = this.checkTwinCalculateCenter(id);

        Set<String> abilityCenterIds = this.listTwinAbilityCenterIdsByCalculateCenterId(id);
        if (CollectionUtils.isEmpty(abilityCenterIds)) {
            return entity;
        }

        RestTemplate restTemplate;
        List<Map<String, String>> twinAbilityCenters;
        try {

            restTemplate = this.restTemplateBuilder.build();

            APIResponse response = restTemplate.postForObject(this.listAbilityCenterByIds, abilityCenterIds, APIResponse.class);
            if (ObjectUtils.isEmpty(response) || !response.getSuccess()) {
                throw new GlobalException(ResponseEnum.POST_BUILDER_LIST_ABILITY_CENTER_BY_IDS,
                        this.objectMapper.convertValue(abilityCenterIds, new TypeReference<Set<Integer>>() {}));
            }

            twinAbilityCenters = this.objectMapper.convertValue(response.getData(),
                    new TypeReference<List<Map<String, String>>>() {});

        } catch (Exception e) {
            throw new GlobalException(e);
        }

        entity.setTwinAbilityCenters(twinAbilityCenters);

        return entity;
    }

    @Override
    public PageInfo<AbilityCenterVo> listTwinAbilityCenterPage(Long currentPage, Long pageSize, Long id, String searchContent) {
        log.info("enter TwinCalculateCenterServiceImpl.listTwinAbilityCenterPage() currentPage = {} pageSize = {} id = {} " +
                        "searchContent = {}", currentPage, pageSize, id, searchContent);

        this.checkTwinCalculateCenter(id);

        Set<String> abilityCenterIds = this.listTwinAbilityCenterIdsByCalculateCenterId(id);

        QueryAbilityCenterVo vo = new QueryAbilityCenterVo();
        vo.setPageNo(currentPage);
        vo.setPageSize(pageSize);
        vo.setProjectName(searchContent);

        return this.abilityCenterService.findAbilityCenterPage(vo);
    }

    @Override
    public PageInfo<Object> listTwinServicePage(Long currentPage, Long pageSize, Long id, String searchContent) {
        log.info("enter TwinCalculateCenterServiceImpl.listTwinServicePage() currentPage = {} pageSize = {} id = {} " +
                        "searchContent = {}", currentPage, pageSize, id, searchContent);

        // todo post LiuCheng·Wei api

        return null;
    }

    @Override
    @Transactional
    public void addTwinCalculateCenter(TwinCalculateCenterEntity entity) {
        log.info("enter TwinCalculateCenter.addTwinCalculateCenter() entity = {}", entity);

        String name;
        Set<String> twinAbilityIds = null;
        if (!StringUtils.hasText(name = entity.getName()) || CollectionUtils.isEmpty(twinAbilityIds = entity.getTwinAbilityCenterIds())) {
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

        Set<String> twinAbilityIds;
        if (CollectionUtils.isEmpty(twinAbilityIds = entity.getTwinAbilityCenterIds())) {
            this.twinCalculateAbilityRelationService.remove(new LambdaQueryWrapper<TwinCalculateAbilityRelationEntity>()
                    .eq(TwinCalculateAbilityRelationEntity::getCalculateCenterId, entity.getId()));
            return;
        }

        this.saveTwinCalculateAbilityRelation(entity.getId(), twinAbilityIds);
    }

    /**
     * 获取孪生计算中心对应能力中心 ids
     * @param twinCalculateCenterId
     * @return
     */
    private Set<String> listTwinAbilityCenterIdsByCalculateCenterId(Long twinCalculateCenterId) {
        List<TwinCalculateAbilityRelationEntity> relations = this.twinCalculateAbilityRelationService
                .list(new LambdaQueryWrapper<TwinCalculateAbilityRelationEntity>()
                        .eq(TwinCalculateAbilityRelationEntity::getCalculateCenterId, twinCalculateCenterId));

        return relations.stream()
                .map(TwinCalculateAbilityRelationEntity::getAbilityCenterId).collect(Collectors.toSet());
    }

    /**
     * 保存孪生计算中心能力关系
     * @param twinCalculateCenterId
     * @param twinAbilityIds
     */
    private void saveTwinCalculateAbilityRelation(Long twinCalculateCenterId, Set<String> twinAbilityIds) {
        TwinCalculateAbilityRelationEntity relation;
        List<TwinCalculateAbilityRelationEntity> relations = new ArrayList<>();
        for (String twinAbilityId : twinAbilityIds) {
            if (ObjectUtils.isEmpty(twinAbilityId)) {
                continue;
            }

            relation = TwinCalculateAbilityRelationEntity.builder()
                    .calculateCenterId(twinCalculateCenterId)
                    .abilityCenterId(twinAbilityId)
                    .build();

            relations.add(relation);
        }

        this.twinCalculateAbilityRelationService.remove(new LambdaQueryWrapper<TwinCalculateAbilityRelationEntity>()
                .eq(TwinCalculateAbilityRelationEntity::getCalculateCenterId, twinCalculateCenterId));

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
