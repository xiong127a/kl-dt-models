package com.zb.kl.busi.twinArrange.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinRelation;
import com.zb.kl.busi.twinArrange.mapper.ArrangeDigitalTwinRelationMapper;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinRelationService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.util.UuidUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 孪生体编排关系表 服务实现类
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:40:27
 */
@Slf4j
@Service
public class ArrangeDigitalTwinRelationServiceImpl extends ServiceImpl<ArrangeDigitalTwinRelationMapper, ArrangeDigitalTwinRelation> implements IArrangeDigitalTwinRelationService {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IArrangeDigitalTwinManageMenuService arrangeDigitalTwinManageMenuService;

    @Autowired
    private CommonInterface commonInterface;

    @Override
    public List<ArrangeDigitalTwinRelation> getTwinRelationListByTwinId(String twinId){
        if(StringUtils.isEmpty(twinId)){
            return null;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinRelation::getTwinId, twinId);
        List<ArrangeDigitalTwinRelation> arrangeDigitalTwinRelations = this.list(wrapper);
        setName(arrangeDigitalTwinRelations);
        return arrangeDigitalTwinRelations;
    }

    @Override
    public APIResponse<List<ArrangeDigitalTwinRelation>> getArrangeDigitalTwinRelationList(ArrangeDigitalTwinRelation arrangeDigitalTwinRelation) {
        APIResponse<List<ArrangeDigitalTwinRelation>> response = new APIResponse<>();
        try {
            log.info("ArrangeDigitalTwinRelationServiceImpl.getArrangeDigitalTwinRelationList,孪生体编排关系表查询列表的请求参数为:{}", JSON.toJSONString(arrangeDigitalTwinRelation));
            if (ObjectUtil.isNotEmpty(arrangeDigitalTwinRelation)) {
                Map<String, Object> map = objectMapper.convertValue(arrangeDigitalTwinRelation, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), Map.Entry::getValue));
                List<ArrangeDigitalTwinRelation> arrangeDigitalTwinRelations = this.listByMap(columnMap);
                if (!CollectionUtils.isEmpty(arrangeDigitalTwinRelations)) {
                    arrangeDigitalTwinRelations.stream().filter(v -> ObjectUtil.isNotEmpty(v.getAbilityId())).collect(Collectors.toList());
                }

                setName(arrangeDigitalTwinRelations);

                response = APIResponse.success(arrangeDigitalTwinRelations);
            }
            log.info("ArrangeDigitalTwinRelationServiceImpl.getArrangeDigitalTwinRelationList,孪生体编排关系表查询列表的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ArrangeDigitalTwinRelationServiceImpl.getArrangeDigitalTwinRelationList,孪生体编排表查询列表异常:", e);
        }
        return response;
    }

    private void setName(List<ArrangeDigitalTwinRelation> arrangeDigitalTwinRelations){
        if(CollectionUtils.isEmpty(arrangeDigitalTwinRelations)){
            return;
        }
        List<String> twinIdList = arrangeDigitalTwinRelations.stream().map(ArrangeDigitalTwinRelation::getTwinRelationId).collect(Collectors.toList());
        twinIdList.addAll(arrangeDigitalTwinRelations.stream().map(ArrangeDigitalTwinRelation::getTwinId).collect(Collectors.toSet()));
        twinIdList.add(arrangeDigitalTwinRelations.get(0).getTwinId());
        List<ArrangeDigitalTwinManageMenu> arrangeTwinList = arrangeDigitalTwinManageMenuService.findArrangeTwinList(twinIdList);
        Map<String, String> twinMap = arrangeTwinList.stream()
                .collect(Collectors.toMap(ArrangeDigitalTwinManageMenu::getTwinId, ArrangeDigitalTwinManageMenu::getCode, (name1, name2) -> name2));
        arrangeDigitalTwinRelations.forEach(relation->{
            relation.setTwinName(twinMap.get(relation.getTwinId()));
            relation.setTwinRelationName(twinMap.get(relation.getTwinRelationId()));
        });
    }

    @Override
    public void saveList(List<ArrangeDigitalTwinRelation> list, String twinId){
        LambdaQueryWrapper<ArrangeDigitalTwinRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinRelation::getTwinId, twinId);
        this.remove(wrapper);

        if(CollectionUtils.isEmpty(list)){
            return;
        }
        this.saveBatch(list);
    }

    @Transactional(rollbackFor = {GlobalException.class})
    @Override
    public void updateList(List<ArrangeDigitalTwinRelation> list, String arrangeTwinId, String twinId, String abilityId) {
        LambdaQueryWrapper<ArrangeDigitalTwinRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinRelation::getTwinId, twinId);
        wrapper.eq(ArrangeDigitalTwinRelation::getAbilityId, abilityId);
        this.remove(wrapper);

        if (CollectionUtils.isEmpty(list)) {
            LambdaQueryWrapper<ArrangeDigitalTwinRelation> qw = new LambdaQueryWrapper<>();
            qw.eq(ArrangeDigitalTwinRelation::getTwinId, twinId);
            qw.isNull(ArrangeDigitalTwinRelation::getAbilityId);
            list = this.list(qw);
        }
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        list.forEach(relation -> {
            relation.setId(UuidUtil.getUuid());
            //更新个人用户信息
            relation.setUpdateUserId(commonInterface.getUserId());
            relation.setUpdateTime(LocalDateTime.now());
            relation.setAbilityId(abilityId);
            relation.setArrangeTwinId(arrangeTwinId);
        });

        boolean b = this.saveBatch(list);
        if (!b) {
            throw new GlobalException(1, "同步或更新孪生体库-孪生体编排关系表批量保存失败");
        }
    }

    @Override
    public void deleteByTwinIdAbilityId(String arrangeTwinId) {
        LambdaQueryWrapper<ArrangeDigitalTwinRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinRelation::getArrangeTwinId, arrangeTwinId);
        this.remove(wrapper);
    }

}