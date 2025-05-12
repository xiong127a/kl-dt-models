package com.zb.kl.busi.twinArrange.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinProperty;
import com.zb.kl.busi.twinArrange.mapper.ArrangeDigitalTwinPropertyMapper;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinPropertyService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinPropertyVo;
import com.zb.kl.client.BuilderAspectsClient;
import com.zb.kl.common.APIResponse;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.util.UuidUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.net.UnknownHostException;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 孪生体编排属性表 服务实现类
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:40:46
 */
@Slf4j
@Service
public class ArrangeDigitalTwinPropertyServiceImpl extends ServiceImpl<ArrangeDigitalTwinPropertyMapper, ArrangeDigitalTwinProperty> implements IArrangeDigitalTwinPropertyService {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CommonInterface commonInterface;

    @Autowired
    private BuilderAspectsClient builderAspectsClient;
    @Resource
    private IArrangeDigitalTwinManageMenuService arrangeDigitalTwinManageMenuService;


    @Override
    public void batchSaveTwinProperty(List<ArrangeDigitalTwinManageMenu> twinManageMenuList, String arrangeTwinId) {
        LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinProperty::getArrangeTwinId, arrangeTwinId);
        List<ArrangeDigitalTwinProperty> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }

        List<ArrangeDigitalTwinProperty> twinPropertyList = new ArrayList<>();
        List<String> arrangeTwinIdList = twinManageMenuList.stream().map(ArrangeDigitalTwinManageMenu::getId).collect(Collectors.toList());
        //先移除原来的
        LambdaQueryWrapper<ArrangeDigitalTwinProperty> removeWrapper = new LambdaQueryWrapper<>();
        removeWrapper.in(ArrangeDigitalTwinProperty::getArrangeTwinId, arrangeTwinIdList);
        this.remove(removeWrapper);

        twinManageMenuList.forEach(twin -> {
            List<ArrangeDigitalTwinProperty> propertyList = list.stream().map(property -> {
                ArrangeDigitalTwinProperty property1 = BeanUtil.copyProperties(property, ArrangeDigitalTwinProperty.class);
                property1.setAbilityId(twin.getAbilityId());
                property1.setArrangeTwinId(twin.getId());
                property1.setId(UuidUtil.getUuid());
                property1.setUpdateTime(LocalDateTime.now());
                property1.setUpdateUserId(commonInterface.getUserId());
                return property1;
            }).collect(Collectors.toList());
            twinPropertyList.addAll(propertyList);
        });

        this.saveBatch(twinPropertyList);
    }

    @Override
    public void deleteByArrangeTwinIdList(List<String> arrangeTwinIdList) {
        if (CollectionUtils.isEmpty(arrangeTwinIdList)) {
            return;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ArrangeDigitalTwinProperty::getArrangeTwinId, arrangeTwinIdList);
        this.remove(wrapper);
    }

    @Override
    public void deleteByArrangeTwinId(String arrangeTwinId) {
        if (StringUtils.isEmpty(arrangeTwinId)) {
            return;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinProperty::getArrangeTwinId, arrangeTwinId);
        this.remove(wrapper);
    }


    @Override
    public void saveList(List<ArrangeDigitalTwinProperty> arrangeDigitalTwinPropertyList, String arrangeTwinId) {

        LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinProperty::getArrangeTwinId, arrangeTwinId);
        this.remove(wrapper);
        if (CollectionUtils.isEmpty(arrangeDigitalTwinPropertyList)) {
            return;
        }
        arrangeDigitalTwinPropertyList.forEach(property -> {
            property.setArrangeTwinId(arrangeTwinId);
            property.setId(UuidUtil.getUuid());
            property.setUpdateTime(LocalDateTime.now());
            property.setUpdateUserId(commonInterface.getUserId());

        });
        this.saveBatch(arrangeDigitalTwinPropertyList);
    }

    @Override
    public APIResponse<List<ArrangeDigitalTwinProperty>> getArrangeDigitalTwinPropertyList(ArrangeDigitalTwinPropertyVo arrangeDigitalTwinProperty) {
        APIResponse<List<ArrangeDigitalTwinProperty>> response = new APIResponse<>();
        try {
            log.info("ArrangeDigitalTwinPropertyServiceImpl.getArrangeDigitalTwinPropertyList,孪生体编排属性表查询列表的请求参数为:{}", JSON.toJSONString(arrangeDigitalTwinProperty));
            List<ArrangeDigitalTwinProperty> list;
            if (ObjectUtil.isNotEmpty(arrangeDigitalTwinProperty)) {
                Map<String, Object> map = objectMapper.convertValue(arrangeDigitalTwinProperty, new TypeReference<Map<String, Object>>() {
                });
//                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), Map.Entry::getValue));
//                list = this.listByMap(columnMap);
                list = getArrangeDigitalTwinProperties(arrangeDigitalTwinProperty.getDtmmId());

                fillAspectName(list);

                response = APIResponse.success(list);
            }
            log.info("ArrangeDigitalTwinPropertyServiceImpl.getArrangeDigitalTwinPropertyList,孪生体编排属性表查询列表的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ArrangeDigitalTwinPropertyServiceImpl.getArrangeDigitalTwinPropertyList,孪生体编排属性表查询列表异常:", e);
        }
        return response;
    }

    /**
     * 根据孪生体id查询孪生体继承链属性信息
     * @param dtmmId 孪生体id
     * @return 属性信息
     */
    public List<ArrangeDigitalTwinProperty> getArrangeDigitalTwinProperties(String dtmmId) {
        List<ArrangeDigitalTwinProperty> list;
        List<String> twinIds = getInheritanceChainTwinIds(dtmmId);
        LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ArrangeDigitalTwinProperty::getDtmmId, twinIds);
        wrapper.isNull(ArrangeDigitalTwinProperty::getAbilityId);
        wrapper.orderByDesc(ArrangeDigitalTwinProperty::getCreateTime);
        list = this.list(wrapper);
        return list;
    }

    /**
     * 孪生体继承链
     * @param twinId 孪生体id
     * @return
     */
    private List<String> getInheritanceChainTwinIds(String twinId) {
        List<ArrangeDigitalTwinManageMenu> arrangeDigitalTwinManageMenuList = arrangeDigitalTwinManageMenuService.twinInheritanceChain(twinId);
        return arrangeDigitalTwinManageMenuList.stream().map(ArrangeDigitalTwinManageMenu::getTwinId).collect(Collectors.toList());
    }

    private void fillAspectName(List<ArrangeDigitalTwinProperty> list) {
        List<String> aspectIdList = list.stream().map(ArrangeDigitalTwinProperty::getAspectId).distinct().collect(Collectors.toList());
        JSONArray aspectList = builderAspectsClient.queryAspectsByIds(String.join(",", aspectIdList));

        Map<String, String> aspectNameMap = new HashMap<>();
        aspectList.forEach(json -> {
            JSONObject json1 = (JSONObject) json;
            aspectNameMap.put(json1.getString("id"), json1.getString("name"));
        });
        if (!CollectionUtils.isEmpty(aspectNameMap)) {
            list.forEach(property -> property.setAspectName(aspectNameMap.get(property.getAspectId())));
        }
    }


    @Override
    public List<ArrangeDigitalTwinProperty> getArrangeDigitalTwinPropertyList(String arrangeTwinId) {
        if (StringUtils.isEmpty(arrangeTwinId)) {
            return null;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinProperty::getArrangeTwinId, arrangeTwinId);
        return this.list(wrapper);
    }

    @Override
    public List<ArrangeDigitalTwinProperty> getTwinPropertyListByAbilityId(String dtmmId, String abilityId) {
        if (StringUtils.isEmpty(dtmmId) || StringUtils.isEmpty(abilityId)) {
            return null;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinProperty::getDtmmId, dtmmId);
        wrapper.eq(ArrangeDigitalTwinProperty::getAbilityId, abilityId);
        List<ArrangeDigitalTwinProperty> list = this.list(wrapper);


        LambdaQueryWrapper<ArrangeDigitalTwinProperty> twinWrapper = new LambdaQueryWrapper<>();
        twinWrapper.eq(ArrangeDigitalTwinProperty::getDtmmId, dtmmId);
        twinWrapper.isNull(ArrangeDigitalTwinProperty::getAbilityId);
        List<ArrangeDigitalTwinProperty> propertyList = this.list(twinWrapper);
        Set<String> propertySet = propertyList.stream().map(property -> property.getTwinPropertyId() + "_" + property.getAspectId()).collect(Collectors.toSet());
        List<ArrangeDigitalTwinProperty> resultList = list.stream().filter(property -> propertySet.contains(property.getTwinPropertyId() + "_" + property.getAspectId())).collect(Collectors.toList());

        fillAspectName(resultList);

        return resultList;
    }

    @Override
    public void updatePropertyList(List<ArrangeDigitalTwinProperty> arrangeDigitalTwinProperty, String arrangeTwinId,
                                   String twinId, String abilityId) {
        deleteByArrangeTwinId(arrangeTwinId);
        if (CollectionUtils.isEmpty(arrangeDigitalTwinProperty) || StringUtils.isEmpty(arrangeTwinId)) {
            return;
        }

//        LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper2 = new LambdaQueryWrapper<>();
//        wrapper2.eq(ArrangeDigitalTwinProperty::getDtmmId, twinId);
//        wrapper2.isNull(ArrangeDigitalTwinProperty::getAbilityId);
//        List<ArrangeDigitalTwinProperty> list = this.list(wrapper2);

        List<ArrangeDigitalTwinProperty> list = getArrangeDigitalTwinProperties(twinId);

        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Map<String, String> nameMap = arrangeDigitalTwinProperty.stream()
                .collect(Collectors.toMap(ArrangeDigitalTwinProperty::getName, ArrangeDigitalTwinProperty::getDigitalSystemId,
                        (id1, id2) -> id2));
        List<ArrangeDigitalTwinProperty> propertyList = list.stream()
                .filter(property -> nameMap.containsKey(property.getName()))
                .peek(property -> {
                    property.setId(UuidUtil.getUuid());
                    property.setArrangeTwinId(arrangeTwinId);

                    //更新个人用户信息
                    property.setUpdateUserId(commonInterface.getUserId());

                    property.setUpdateTime(LocalDateTime.now());
                    property.setDigitalSystemId(nameMap.get(property.getName()));
                    property.setAbilityId(abilityId);
                }).collect(Collectors.toList());
        this.saveOrUpdateBatch(propertyList);

    }

    @Transactional(rollbackFor = {GlobalException.class})
    @Override
    public void crudList(List<ArrangeDigitalTwinProperty> list, String twinId, String abilityId) {
        //Delete property relation first. Avoid delete all property.
        this.remove(Wrappers.lambdaQuery(ArrangeDigitalTwinProperty.class)
                .eq(ArrangeDigitalTwinProperty::getDtmmId, twinId)
                .eq(ArrangeDigitalTwinProperty::getAbilityId, abilityId));

        LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinProperty::getDtmmId, twinId);
        wrapper.eq(ArrangeDigitalTwinProperty::getAbilityId, abilityId);
        List<ArrangeDigitalTwinProperty> propertyList = this.list(wrapper);

        if (CollectionUtils.isEmpty(list)) {
            return;
        }

        List<ArrangeDigitalTwinProperty> saveOrUpdateList = new ArrayList<>();
        Map<String, ArrangeDigitalTwinProperty> propertyMap = propertyList.stream().collect(Collectors.toMap(ArrangeDigitalTwinProperty::getTwinPropertyId, property -> property));
        for (ArrangeDigitalTwinProperty twinProperty : list) {
            if (propertyMap.containsKey(twinProperty.getTwinPropertyId())) {
                ArrangeDigitalTwinProperty property = propertyMap.get(twinProperty.getTwinPropertyId());
                String digitalSystemId = property.getDigitalSystemId();
                String id = property.getId();
                BeanUtil.copyProperties(twinProperty, property);
                property.setId(id);
                property.setUpdateUserId(commonInterface.getUserId());
                property.setUpdateTime(LocalDateTime.now());
                property.setDigitalSystemId(digitalSystemId);
                property.setAbilityId(abilityId);
                property.setArrangeTwinId(twinId + "_" + abilityId);
                saveOrUpdateList.add(property);
            } else {
                twinProperty.setId(UuidUtil.getUuid());
                //twinProperty.setCreateUserId(commonInterface.getUserId());
                twinProperty.setUpdateUserId(commonInterface.getUserId());
                twinProperty.setCreateTime(LocalDateTime.now());
                twinProperty.setUpdateTime(LocalDateTime.now());
                twinProperty.setAbilityId(abilityId);
                twinProperty.setArrangeTwinId(twinId + "_" + abilityId);
                saveOrUpdateList.add(twinProperty);
            }
        }

        boolean b = this.saveOrUpdateBatch(saveOrUpdateList);
        if (!b) {
            throw new GlobalException(1, "同步孪生体库-更新或保存孪生体属性失败");
        }

        if (list.size() < propertyList.size()) {
            List<ArrangeDigitalTwinProperty> delList = new ArrayList<>();
            for (ArrangeDigitalTwinProperty property : propertyList) {
                if (list.stream().noneMatch(twinProperty -> twinProperty.getTwinPropertyId().equals(property.getTwinPropertyId()))) {
                    delList.add(property);
                }
            }

            if (!CollectionUtils.isEmpty(delList)) {
                boolean boo = this.removeBatchByIds(delList);
                if (!boo) {
                    throw new GlobalException(1, "同步孪生体库-删除孪生体属性失败");
                }
            }
        }
    }


    public static void main(String args[]) throws UnknownHostException, ParseException {
        List<String> delList = new ArrayList<>();

        List<String> list = new ArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");
//        list.add("d");
        List<String> propertyList = new ArrayList<>();
        propertyList.add("a");
        propertyList.add("b");
        propertyList.add("c");
        propertyList.add("d");

        for (String property : propertyList) {
            if (list.stream().noneMatch(a -> a.equals(property))) {
                delList.add(property);
            }
        }

        System.out.println(delList);
    }
}
