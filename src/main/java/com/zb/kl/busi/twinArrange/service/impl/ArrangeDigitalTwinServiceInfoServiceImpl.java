package com.zb.kl.busi.twinArrange.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinServiceInfo;
import com.zb.kl.busi.twinArrange.mapper.ArrangeDigitalTwinServiceInfoMapper;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinServiceInfoService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.util.UuidUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 孪生体编排服务详情表 服务实现类
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:41:04
 */
@Slf4j
@Service
public class ArrangeDigitalTwinServiceInfoServiceImpl extends ServiceImpl<ArrangeDigitalTwinServiceInfoMapper, ArrangeDigitalTwinServiceInfo> implements IArrangeDigitalTwinServiceInfoService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<ArrangeDigitalTwinServiceInfo>> getArrangeDigitalTwinServiceInfoList(ArrangeDigitalTwinServiceInfo arrangeDigitalTwinServiceInfo){
        APIResponse<List<ArrangeDigitalTwinServiceInfo>> response=new APIResponse<>();
        try{
            log.info("ArrangeDigitalTwinServiceInfoServiceImpl.getArrangeDigitalTwinServiceInfoList,孪生体编排表查询列表的请求参数为:{}",JSONObject.toJSONString(arrangeDigitalTwinServiceInfo));
            List<ArrangeDigitalTwinServiceInfo> list;
            if(ObjectUtil.isNotEmpty(arrangeDigitalTwinServiceInfo)){
                Map<String, Object> map = objectMapper.convertValue(arrangeDigitalTwinServiceInfo, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), Map.Entry::getValue));
                list = this.listByMap(columnMap);

                list.forEach(info -> {
                    JSONObject jsonObject = JSONObject.parseObject(info.getExtraInfo());
                    info.setRequest(jsonObject.getBoolean("request"));
                    info.setDefaultValue(jsonObject.getString("defaultValue"));
                });
                response=APIResponse.success(list);
            }
            log.info("ArrangeDigitalTwinServiceInfoServiceImpl.getArrangeDigitalTwinServiceInfoList,孪生体编排表查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ArrangeDigitalTwinServiceInfoServiceImpl.getArrangeDigitalTwinServiceInfoList,孪生体编排表查询列表异常:",e);
        }
        return response;
    }

    @Override
    public void saveOrUpdateArrangeDigitalTwinServiceInfoList(List<ArrangeDigitalTwinServiceInfo> list, String serviceId){
        LambdaQueryWrapper<ArrangeDigitalTwinServiceInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinServiceInfo::getServiceId, serviceId);
        this.remove(wrapper);
        if(CollectionUtils.isEmpty(list)){
            return;
        }
        list.forEach(service ->{
            if(StringUtils.isEmpty(service.getId())){
                service.setId(UuidUtil.getUuid());
            }
            service.setServiceId(serviceId);
            Map<String, Object> map = new HashMap<>();
            map.put("default", service.getDefaultValue());
            map.put("request", service.getRequest());
            service.setExtraInfo(JSONObject.toJSONString(map));
        });
        this.saveBatch(list);
    }

    @Override
    public void deleteByServiceIds(List<String> serviceIds){
        if(CollectionUtils.isEmpty(serviceIds)){
            return;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinServiceInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ArrangeDigitalTwinServiceInfo::getServiceId, serviceIds);
        this.remove(wrapper);
    }

    @Override
    public Map<String,List<ArrangeDigitalTwinServiceInfo>> getServiceInfoByServiceIds(List<String> serviceIds){
        if(CollectionUtils.isEmpty(serviceIds)){
            return null;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinServiceInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ArrangeDigitalTwinServiceInfo::getServiceId, serviceIds);
        return this.list(wrapper).stream().collect(Collectors.groupingBy(ArrangeDigitalTwinServiceInfo::getServiceId));
    }

    @Override
    public void batchSaveTwinServiceInfo(Map<String, List<ArrangeDigitalTwinService>> newServiceMap){
        if(Objects.isNull(newServiceMap) || CollectionUtils.isEmpty(newServiceMap.keySet())){
            return;
        }
        List<String> serviceId = new ArrayList<>(newServiceMap.keySet());

        LambdaQueryWrapper<ArrangeDigitalTwinServiceInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ArrangeDigitalTwinServiceInfo::getServiceId, serviceId);
        List<ArrangeDigitalTwinServiceInfo> list = this.list(wrapper);
        if(CollectionUtils.isEmpty(list)){
            return;
        }

        List<ArrangeDigitalTwinServiceInfo> infoList = new ArrayList<>();
        list.forEach(info -> {
            List<ArrangeDigitalTwinService> serviceList = newServiceMap.get(info.getServiceId());
            if(CollectionUtils.isNotEmpty(serviceList)){
                serviceList.forEach(service -> {
                    ArrangeDigitalTwinServiceInfo serviceInfo = BeanUtil.copyProperties(info, ArrangeDigitalTwinServiceInfo.class);
                    serviceInfo.setAbilityId(service.getAbilityId());
                    serviceInfo.setServiceId(service.getId());
                    serviceInfo.setId(UuidUtil.getUuid());
                    infoList.add(serviceInfo);
                });
            }
        });

        if(CollectionUtils.isEmpty(infoList)){
            return;
        }

        this.saveBatch(infoList);

    }

  
}