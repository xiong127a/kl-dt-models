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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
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
            List<ArrangeDigitalTwinProperty> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(arrangeDigitalTwinProperty)){
                Map<String, Object> map = objectMapper.convertValue(arrangeDigitalTwinProperty, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ArrangeDigitalTwinPropertyServiceImpl.getArrangeDigitalTwinPropertyList,孪生体编排属性表查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ArrangeDigitalTwinPropertyServiceImpl.getArrangeDigitalTwinPropertyList,孪生体编排属性表查询列表异常:",e);
        }
        return response;
    }
}