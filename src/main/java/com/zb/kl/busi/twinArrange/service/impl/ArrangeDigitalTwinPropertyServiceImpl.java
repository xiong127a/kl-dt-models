package com.zb.kl.busi.twinArrange.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.aspectmodel.service.IAspectModelInformationService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinProperty;
import com.zb.kl.busi.twinArrange.mapper.ArrangeDigitalTwinPropertyMapper;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinPropertyService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinPropertyVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.util.UuidUtil;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
    private IAspectModelInformationService aspectModelInformationService;


    @Value("${app.http.builder-aspect-ids-url}")
    private String aspectByIdsUrl;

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
                property1.setUpdateUserId(UserInfoUtil.getUser().getUserId()+"");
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
    public void updatePropertyList(List<ArrangeDigitalTwinProperty> arrangeDigitalTwinProperty, String arrangeTwinId, String twinId, String abilityId) {
        if (CollectionUtils.isEmpty(arrangeDigitalTwinProperty) || StringUtils.isEmpty(arrangeTwinId)) {
            return;
        }
        deleteByArrangeTwinId(arrangeTwinId);
        LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper2 = new LambdaQueryWrapper<>();
        wrapper2.eq(ArrangeDigitalTwinProperty::getDtmmId, twinId);
        wrapper2.isNull(ArrangeDigitalTwinProperty::getAbilityId);
        List<ArrangeDigitalTwinProperty> list = this.list(wrapper2);

        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Map<String, String> nameMap = arrangeDigitalTwinProperty.stream()
                .collect(Collectors.toMap(ArrangeDigitalTwinProperty::getName, ArrangeDigitalTwinProperty::getDigitalSystemId, (id1, id2) -> id2));
        List<ArrangeDigitalTwinProperty> propertyList = list.stream()
                .filter(property -> nameMap.containsKey(property.getName()))
                .peek(property -> {
            property.setId(UuidUtil.getUuid());
            property.setArrangeTwinId(arrangeTwinId);

            //更新个人用户信息
            if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                property.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));

            }
            property.setUpdateTime(LocalDateTime.now());
            property.setDigitalSystemId(nameMap.get(property.getName()));
            property.setAbilityId(abilityId);
        }).collect(Collectors.toList());
        this.saveOrUpdateBatch(propertyList);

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
            if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                property.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
            }
        });
        this.saveBatch(arrangeDigitalTwinPropertyList);
    }

    @Override
    public APIResponse<List<ArrangeDigitalTwinProperty>> getArrangeDigitalTwinPropertyList(ArrangeDigitalTwinPropertyVo arrangeDigitalTwinProperty) {
        APIResponse<List<ArrangeDigitalTwinProperty>> response = new APIResponse<>();
        try {
            log.info("ArrangeDigitalTwinPropertyServiceImpl.getArrangeDigitalTwinPropertyList,孪生体编排属性表查询列表的请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinProperty));
            List<ArrangeDigitalTwinProperty> list;
            if (ObjectUtil.isNotEmpty(arrangeDigitalTwinProperty)) {
                Map<String, Object> map = objectMapper.convertValue(arrangeDigitalTwinProperty, new TypeReference<Map<String, Object>>() {
                });
//                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), Map.Entry::getValue));
//                list = this.listByMap(columnMap);
                LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(ArrangeDigitalTwinProperty::getDtmmId, arrangeDigitalTwinProperty.getDtmmId());
                wrapper.isNull(ArrangeDigitalTwinProperty::getAbilityId);
                list = this.list(wrapper);

                fillAspectName(list);

                response = APIResponse.success(list);
            }
            log.info("ArrangeDigitalTwinPropertyServiceImpl.getArrangeDigitalTwinPropertyList,孪生体编排属性表查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ArrangeDigitalTwinPropertyServiceImpl.getArrangeDigitalTwinPropertyList,孪生体编排属性表查询列表异常:", e);
        }
        return response;
    }

    private void fillAspectName(List<ArrangeDigitalTwinProperty> list) {
        List<String> aspectIdList = list.stream().map(ArrangeDigitalTwinProperty::getAspectId).collect(Collectors.toList());
        Map<String, String> aspectNameMap = queryAspectsByIds(String.join(",", aspectIdList));
        if (!CollectionUtils.isEmpty(aspectNameMap)) {
            list.forEach(property -> property.setAspectName(aspectNameMap.get(property.getAspectId())));
        }
    }

    private Map<String, String> queryAspectsByIds(String aspectIdList) {
        String result = new Httpclient(new HashMap<>()).get(aspectByIdsUrl + "?ids=" + aspectIdList);
        log.info("ArrangeDigitalTwinPropertyServiceImpl.queryAspectsByIds.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("查询数字模型列表失败");
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("查询数字模型列表失败" + result);
        }

        JSONArray list = jsonObject.getJSONArray("data");
        Map<String, String> map = new HashMap<>();
        list.forEach(json -> {
            JSONObject json1 = (JSONObject) json;
            map.put(json1.getString("id"), json1.getString("name"));
        });
        return map;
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
    public List<ArrangeDigitalTwinProperty> getTwinPropertyListByAbilityId(String dtmmId, String abilityId){
        if (StringUtils.isEmpty(dtmmId) || StringUtils.isEmpty(abilityId)) {
            return null;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinProperty::getDtmmId, dtmmId);
        wrapper.eq(ArrangeDigitalTwinProperty::getAbilityId, abilityId);
        List<ArrangeDigitalTwinProperty> list = this.list(wrapper);
        fillAspectName(list);
        return list;
    }
}