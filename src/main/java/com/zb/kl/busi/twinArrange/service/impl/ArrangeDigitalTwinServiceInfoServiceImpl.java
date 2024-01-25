package com.zb.kl.busi.twinArrange.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinServiceInfo;
import com.zb.kl.busi.twinArrange.mapper.ArrangeDigitalTwinServiceInfoMapper;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinServiceInfoService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinServiceInfoVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import com.zb.kl.util.UuidUtil;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
            List<ArrangeDigitalTwinServiceInfo> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(arrangeDigitalTwinServiceInfo)){
                Map<String, Object> map = objectMapper.convertValue(arrangeDigitalTwinServiceInfo, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);

                list.forEach(info -> info.setExtraInfoJson(JSONObject.parseObject(info.getExtraInfo())));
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
    public APIResponse<PageInfo<ArrangeDigitalTwinServiceInfo>> getArrangeDigitalTwinServiceInfoPageList(ArrangeDigitalTwinServiceInfoVo arrangeDigitalTwinServiceInfo){
        APIResponse<PageInfo<ArrangeDigitalTwinServiceInfo>> response=new APIResponse<>();
        try{
            log.info("ArrangeDigitalTwinServiceInfoServiceImpl.getArrangeDigitalTwinServiceInfoPageList,孪生体编排表分页查询列表的请求参数为:{}",JSONObject.toJSONString(arrangeDigitalTwinServiceInfo));
            if(ObjectUtil.isNotEmpty(arrangeDigitalTwinServiceInfo)){
                QueryWrapper<ArrangeDigitalTwinServiceInfo> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(arrangeDigitalTwinServiceInfo, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current=StrUtil.isNotBlank(current)?current: Constent.PAGE_NO;
                String size=GetDataByObjectUtill.getStringToObject(map,Constent.PAGE_SIZE_KEY);
                size=StrUtil.isNotBlank(size)?size:Constent.PAGE_SIZE;
                Long pageNo = Long.parseLong(current); //开始页
                Long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())&&!v.getKey().equals(Constent.PAGE_NO_KEY)&&!v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                for(Map.Entry<String,Object> mp:columnMap.entrySet()){
                    String key = mp.getKey();
                    Object value= mp.getValue();
                    if(ObjectUtil.isNotEmpty(value)){
                        qw.eq(key,value);
                    }
                }

                IPage<ArrangeDigitalTwinServiceInfo> page = new Page<>(pageNo, pageSize);
                IPage<ArrangeDigitalTwinServiceInfo> pageInfo = this.page(page, qw);
                PageInfo<ArrangeDigitalTwinServiceInfo> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("ArrangeDigitalTwinServiceInfoServiceImpl.getArrangeDigitalTwinServiceInfoPageList,孪生体编排表分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ArrangeDigitalTwinServiceInfoServiceImpl.getArrangeDigitalTwinServiceInfoPageList,孪生体编排表分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<String> saveOrUpdateArrangeDigitalTwinServiceInfo(ArrangeDigitalTwinServiceInfo arrangeDigitalTwinServiceInfo){
        APIResponse<String> response=new APIResponse<>();
        try{
            log.info("ArrangeDigitalTwinServiceInfoServiceImpl.saveOrUpdateArrangeDigitalTwinServiceInfo,孪生体编排表新增或者修改的请求参数为:{}",JSONObject.toJSONString(arrangeDigitalTwinServiceInfo));
            if(StrUtil.isNotBlank(arrangeDigitalTwinServiceInfo.getId())){
                boolean flag = this.saveOrUpdate(arrangeDigitalTwinServiceInfo);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(arrangeDigitalTwinServiceInfo);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("ArrangeDigitalTwinServiceInfoServiceImpl.saveOrUpdateArrangeDigitalTwinServiceInfo,孪生体编排表新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ArrangeDigitalTwinServiceInfoServiceImpl.saveOrUpdateArrangeDigitalTwinServiceInfo,孪生体编排表新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<String> deleteArrangeDigitalTwinServiceInfo(String ids) {
        APIResponse<String> response=new APIResponse<>();
        try{
            log.info("ArrangeDigitalTwinServiceInfoServiceImpl.deleteArrangeDigitalTwinServiceInfo,孪生体编排表删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("ArrangeDigitalTwinServiceInfoServiceImpl.deleteArrangeDigitalTwinServiceInfo,孪生体编排表删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ArrangeDigitalTwinServiceInfoServiceImpl.deleteArrangeDigitalTwinServiceInfo,孪生体编排表删除异常:",e);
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
            service.setExtraInfo(JSONObject.toJSONString(service.getExtraInfoJson()));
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

  
}