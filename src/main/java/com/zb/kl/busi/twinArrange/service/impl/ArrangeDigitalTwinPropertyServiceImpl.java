package com.zb.kl.busi.twinArrange.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinProperty;
import com.zb.kl.busi.twinArrange.mapper.ArrangeDigitalTwinPropertyMapper;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinPropertyService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.util.UuidUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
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

    @Override
    public void deleteByArrangeTwinId(String arrangeTwinId){
        if(StringUtils.isEmpty(arrangeTwinId)){
            return;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinProperty::getArrangeTwinId, arrangeTwinId);
        this.remove(wrapper);
    }

    @Override
    public void updatePropertyList(List<ArrangeDigitalTwinProperty> arrangeDigitalTwinProperty, String arrangeTwinId, String oldArrangeTwinId){
        if(CollectionUtils.isEmpty(arrangeDigitalTwinProperty) || StringUtils.isEmpty(arrangeTwinId)){
            return;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinProperty::getArrangeTwinId, arrangeTwinId);
        List<ArrangeDigitalTwinProperty> list = this.list(wrapper);
        if(CollectionUtils.isEmpty(list)){
            LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper2 = new LambdaQueryWrapper<>();
            wrapper2.eq(ArrangeDigitalTwinProperty::getArrangeTwinId, oldArrangeTwinId);
            list = this.list(wrapper2);
            if(CollectionUtils.isEmpty(list)){
                return;
            }
            list.forEach(property ->{
                property.setId(UuidUtil.getUuid());
                property.setArrangeTwinId(arrangeTwinId);

                // todo 更新个人用户信息
            });
        }
        Map<String, String> nameMap = arrangeDigitalTwinProperty.stream()
                .collect(Collectors.toMap(ArrangeDigitalTwinProperty::getName, ArrangeDigitalTwinProperty::getDigitalSystemId, (id1, id2)->id2));

        list.forEach( property -> property.setDigitalSystemId(nameMap.get(property.getName())));
        this.saveOrUpdateBatch(list);


    }


    @Override
    public void saveList(List<ArrangeDigitalTwinProperty> arrangeDigitalTwinPropertyList, String twinId){

        LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinProperty::getDtmmId, twinId);
        this.remove(wrapper);
        if(CollectionUtils.isEmpty(arrangeDigitalTwinPropertyList)){
            return;
        }
        this.saveBatch(arrangeDigitalTwinPropertyList);
    }

    @Override
    public APIResponse<List<ArrangeDigitalTwinProperty>> getArrangeDigitalTwinPropertyList(ArrangeDigitalTwinProperty arrangeDigitalTwinProperty){
        APIResponse<List<ArrangeDigitalTwinProperty>> response=new APIResponse<>();
        try{
            log.info("ArrangeDigitalTwinPropertyServiceImpl.getArrangeDigitalTwinPropertyList,孪生体编排属性表查询列表的请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinProperty));
            List<ArrangeDigitalTwinProperty> list;
            if(ObjectUtil.isNotEmpty(arrangeDigitalTwinProperty)){
                Map<String, Object> map = objectMapper.convertValue(arrangeDigitalTwinProperty, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);


                // TODO 将数字模型id修改成数字模型名称

                response=APIResponse.success(list);
            }
            log.info("ArrangeDigitalTwinPropertyServiceImpl.getArrangeDigitalTwinPropertyList,孪生体编排属性表查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ArrangeDigitalTwinPropertyServiceImpl.getArrangeDigitalTwinPropertyList,孪生体编排属性表查询列表异常:",e);
        }
        return response;
    }

    @Override
    public List<ArrangeDigitalTwinProperty> getArrangeDigitalTwinPropertyList(String arrangeTwinId){
        if(StringUtils.isNotEmpty(arrangeTwinId)){
            return null;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinProperty::getArrangeTwinId, arrangeTwinId);
        return this.list(wrapper);
    }
}