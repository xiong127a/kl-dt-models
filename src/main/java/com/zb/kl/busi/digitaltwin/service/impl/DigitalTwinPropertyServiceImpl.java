package com.zb.kl.busi.digitaltwin.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinProperty2;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinPropertyVo;
import com.zb.kl.busi.digitaltwin.mapper.DigitalTwinProperty2Mapper;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinPropertyService;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;

/**
 * <p>
 * 孪生体属性和孪生体关系的表 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:34:35
 */
@Slf4j
@Service
public class DigitalTwinPropertyServiceImpl extends ServiceImpl<DigitalTwinProperty2Mapper, DigitalTwinProperty2> implements IDigitalTwinPropertyService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<DigitalTwinProperty2>> getDigitalTwinPropertyList(DigitalTwinProperty2 digitalTwinProperty){
        APIResponse<List<DigitalTwinProperty2>> response=new APIResponse<>();
        try{
            log.info("DigitalTwinPropertyServiceImpl.getDigitalTwinPropertyList,孪生体属性和孪生体关系的表查询列表的请求参数为:{}",JSONObject.toJSONString(digitalTwinProperty));
            List<DigitalTwinProperty2> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(digitalTwinProperty)){
                Map<String, Object> map = objectMapper.convertValue(digitalTwinProperty, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("DigitalTwinPropertyServiceImpl.getDigitalTwinPropertyList,孪生体属性和孪生体关系的表查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinPropertyServiceImpl.getDigitalTwinPropertyList,孪生体属性和孪生体关系的表查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<DigitalTwinProperty2>> getDigitalTwinPropertyPageList(DigitalTwinPropertyVo digitalTwinProperty){
        APIResponse<PageInfo<DigitalTwinProperty2>> response=new APIResponse<>();
        try{
            log.info("DigitalTwinPropertyServiceImpl.getDigitalTwinPropertyPageList,孪生体属性和孪生体关系的表分页查询列表的请求参数为:{}",JSONObject.toJSONString(digitalTwinProperty));
            if(ObjectUtil.isNotEmpty(digitalTwinProperty)){
                QueryWrapper<DigitalTwinProperty2> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(digitalTwinProperty, new TypeReference<Map<String, Object>>() {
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

                IPage<DigitalTwinProperty2> page = new Page<>(pageNo, pageSize);
                IPage<DigitalTwinProperty2> pageInfo = this.page(page, qw);
                PageInfo<DigitalTwinProperty2> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("DigitalTwinPropertyServiceImpl.getDigitalTwinPropertyPageList,孪生体属性和孪生体关系的表分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinPropertyServiceImpl.getDigitalTwinPropertyPageList,孪生体属性和孪生体关系的表分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse saveOrUpdateDigitalTwinProperty(DigitalTwinProperty2 digitalTwinProperty){
        APIResponse response=new APIResponse();
        try{
            log.info("DigitalTwinPropertyServiceImpl.saveOrUpdateDigitalTwinProperty,孪生体属性和孪生体关系的表新增或者修改的请求参数为:{}",JSONObject.toJSONString(digitalTwinProperty));
            if(StrUtil.isNotBlank(digitalTwinProperty.getId())){
                boolean flag = this.saveOrUpdate(digitalTwinProperty);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(digitalTwinProperty);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("DigitalTwinPropertyServiceImpl.saveOrUpdateDigitalTwinProperty,孪生体属性和孪生体关系的表新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinPropertyServiceImpl.saveOrUpdateDigitalTwinProperty,孪生体属性和孪生体关系的表新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteDigitalTwinProperty(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("DigitalTwinPropertyServiceImpl.deleteDigitalTwinProperty,孪生体属性和孪生体关系的表删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("DigitalTwinPropertyServiceImpl.deleteDigitalTwinProperty,孪生体属性和孪生体关系的表删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinPropertyServiceImpl.deleteDigitalTwinProperty,孪生体属性和孪生体关系的表删除异常:",e);
        }
        return response;
    }

  
}