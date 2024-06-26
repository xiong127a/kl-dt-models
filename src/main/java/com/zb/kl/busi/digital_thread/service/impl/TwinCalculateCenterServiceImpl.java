package com.zb.kl.busi.digital_thread.service.impl;

import cn.hutool.core.util.ObjectUtil;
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
import com.zb.util.http.Httpclient;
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
    private String listAbilityCenterByCodes;

    @Value("${app.http.builder-ability-center-instance-statistics}")
    private String instanceStatisticsUrl;

    @Override
    public PageInfo<TwinCalculateCenterEntity> listTwinCalculateCenterPage(Long currentPage, Long pageSize, String searchContent) {
        log.info("enter TwinCalculateCenterServiceImpl.listTwinCalculateCenterPage() currentPage = {} pageSize = {} searchContent = {}",
                currentPage, pageSize, searchContent);

        LambdaQueryWrapper<TwinCalculateCenterEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(searchContent)) {
            wrapper.like(TwinCalculateCenterEntity::getName, searchContent);
        }

        wrapper.orderByDesc(TwinCalculateCenterEntity::getUpdateTime);

        IPage<TwinCalculateCenterEntity> page = new Page<>(currentPage, pageSize);
        IPage<TwinCalculateCenterEntity> result = this.twinCalculateCenterMapper.selectPage(page, wrapper);

        return PageInfo.page(result);
    }

    @Override
    public TwinCalculateCenterEntity getTwinCalculateCenter(Long id) {
        log.info("enter TwinCalculateCenterServiceImpl.getTwinCalculateCenter() id = {} ", id);

        TwinCalculateCenterEntity entity = this.checkTwinCalculateCenter(id);

        Set<String> abilityCenterCodes = this.listTwinAbilityCenterIdsByCalculateCenterId(id);
        if (CollectionUtils.isEmpty(abilityCenterCodes)) {
            return entity;
        }

        RestTemplate restTemplate;
        List<Map<String, String>> twinAbilityCenters;
        try {

            Set<Long> codes = this.objectMapper.convertValue(abilityCenterCodes, new TypeReference<Set<Long>>() {});

            restTemplate = this.restTemplateBuilder.build();

            APIResponse response = restTemplate.postForObject(this.listAbilityCenterByCodes, codes, APIResponse.class);
            if (ObjectUtils.isEmpty(response) || !response.getSuccess()) {
                throw new GlobalException(ResponseEnum.POST_BUILDER_LIST_ABILITY_CENTER_BY_IDS,
                        this.objectMapper.convertValue(abilityCenterCodes, new TypeReference<Set<Integer>>() {}));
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

        Set<String> abilityCenterCodes = this.listTwinAbilityCenterIdsByCalculateCenterId(id);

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
        Set<String> abilityCenterCodes = null;
        if (!StringUtils.hasText(name = entity.getName())) {
            throw new GlobalException(ResponseEnum.DATA_INVALID, name + StringEnum.SIGN_2.getCode() +
                    StringUtils.collectionToDelimitedString(abilityCenterCodes, StringEnum.SIGN_0.getCode()));
        }

        TwinCalculateCenterEntity twinCalculateCenter = this.twinCalculateCenterMapper.selectOne(new LambdaQueryWrapper<TwinCalculateCenterEntity>()
                .eq(TwinCalculateCenterEntity::getName, name));
        if (!ObjectUtils.isEmpty(twinCalculateCenter)) {
            throw new GlobalException(ResponseEnum.TWIN_CALCULATE_CENTER_NAME_EXIST, name);
        }

        this.twinCalculateCenterMapper.insert(entity);

        if (!CollectionUtils.isEmpty(abilityCenterCodes = entity.getTwinAbilityCenterCodes())) {
            this.saveTwinCalculateAbilityRelation(entity.getId(), abilityCenterCodes);
        }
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

        Set<String> abilityCenterCodes;
        if (CollectionUtils.isEmpty(abilityCenterCodes = entity.getTwinAbilityCenterCodes())) {
            this.twinCalculateAbilityRelationService.remove(new LambdaQueryWrapper<TwinCalculateAbilityRelationEntity>()
                    .eq(TwinCalculateAbilityRelationEntity::getCalculateCenterId, entity.getId()));
            return;
        }

        this.saveTwinCalculateAbilityRelation(entity.getId(), abilityCenterCodes);
    }

    @Override
    public Object instanceStatistics(Long id, String start, String end) {
        log.info("enter TwinCalculateCenterServiceImpl.instanceStatistics() id = {} start = {} end {}", id, start, end);

        if (ObjectUtils.isEmpty(id) || ObjectUtils.isEmpty(start) || ObjectUtils.isEmpty(end)) {
            throw new GlobalException("参数不能为空！");
        }

        this.checkTwinCalculateCenter(id);

        Set<String> abilityCenterCodes = this.listTwinAbilityCenterIdsByCalculateCenterId(id);

        Set<Long> codes = this.objectMapper.convertValue(abilityCenterCodes, new TypeReference<>() {});

        Map<String, Object> params = new HashMap<>();
        params.put("abilityCenterCodes", codes);
        params.put("start", start);
        params.put("end", end);

        Httpclient httpclient = new Httpclient();

        String result;
        try {
            result = httpclient.postForm(this.instanceStatisticsUrl, params);
            if (!org.springframework.util.StringUtils.hasText(result)) {
                throw new GlobalException(String.format("请求构建服务 %s 失败！", this.instanceStatisticsUrl));
            }

            APIResponse<Object> response = this.objectMapper.readValue(result, new TypeReference<>() {});
            if (ObjectUtil.isEmpty(response) || !response.getSuccess()) {
                throw new GlobalException(String.format("请求构建服务 %s 失败！", this.instanceStatisticsUrl));
            }

            return response.getData();
        } catch (Exception e) {
            throw new GlobalException(String.format("请求构建服务 %s 失败！", this.instanceStatisticsUrl), e);
        }
    }

    /**
     * 获取孪生计算中心对应能力中心 codes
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
     * @param abilityCenterCodes
     */
    private void saveTwinCalculateAbilityRelation(Long twinCalculateCenterId, Set<String> abilityCenterCodes) {
        TwinCalculateAbilityRelationEntity relation;
        List<TwinCalculateAbilityRelationEntity> relations = new ArrayList<>();
        for (String abilityCenterCode : abilityCenterCodes) {
            if (ObjectUtils.isEmpty(abilityCenterCode)) {
                continue;
            }

            relation = TwinCalculateAbilityRelationEntity.builder()
                    .calculateCenterId(twinCalculateCenterId)
                    .abilityCenterId(abilityCenterCode)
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
