package com.zb.kl.busi.digitaltwin.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinRelation;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinRelationVo;
import com.zb.kl.busi.digitaltwin.mapper.DigitalTwinRelationMapper;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinRelationService;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;

/**
 * <p>
 * 孪生体关系的表 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:35:15
 */
@Slf4j
@Service
public class DigitalTwinRelationServiceImpl extends ServiceImpl<DigitalTwinRelationMapper, DigitalTwinRelation> implements IDigitalTwinRelationService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<DigitalTwinRelation>> getDigitalTwinRelationList(DigitalTwinRelation digitalTwinRelation){
        APIResponse<List<DigitalTwinRelation>> response=new APIResponse<>();
        try{
            log.info("DigitalTwinRelationServiceImpl.getDigitalTwinRelationList,孪生体关系的表查询列表的请求参数为:{}",JSONObject.toJSONString(digitalTwinRelation));
            List<DigitalTwinRelation> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(digitalTwinRelation)){
                Map<String, Object> map = objectMapper.convertValue(digitalTwinRelation, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("DigitalTwinRelationServiceImpl.getDigitalTwinRelationList,孪生体关系的表查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinRelationServiceImpl.getDigitalTwinRelationList,孪生体关系的表查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<DigitalTwinRelation>> getDigitalTwinRelationPageList(DigitalTwinRelationVo digitalTwinRelation){
        APIResponse<PageInfo<DigitalTwinRelation>> response=new APIResponse<>();
        try{
            log.info("DigitalTwinRelationServiceImpl.getDigitalTwinRelationPageList,孪生体关系的表分页查询列表的请求参数为:{}",JSONObject.toJSONString(digitalTwinRelation));
            if(ObjectUtil.isNotEmpty(digitalTwinRelation)){
                QueryWrapper<DigitalTwinRelation> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(digitalTwinRelation, new TypeReference<Map<String, Object>>() {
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

                IPage<DigitalTwinRelation> page = new Page<>(pageNo, pageSize);
                IPage<DigitalTwinRelation> pageInfo = this.page(page, qw);
                PageInfo<DigitalTwinRelation> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("DigitalTwinRelationServiceImpl.getDigitalTwinRelationPageList,孪生体关系的表分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinRelationServiceImpl.getDigitalTwinRelationPageList,孪生体关系的表分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse saveOrUpdateDigitalTwinRelation(DigitalTwinRelation digitalTwinRelation){
        APIResponse response=new APIResponse();
        try{
            log.info("DigitalTwinRelationServiceImpl.saveOrUpdateDigitalTwinRelation,孪生体关系的表新增或者修改的请求参数为:{}",JSONObject.toJSONString(digitalTwinRelation));
            if(StrUtil.isNotBlank(digitalTwinRelation.getId())){
                boolean flag = this.saveOrUpdate(digitalTwinRelation);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(digitalTwinRelation);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("DigitalTwinRelationServiceImpl.saveOrUpdateDigitalTwinRelation,孪生体关系的表新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinRelationServiceImpl.saveOrUpdateDigitalTwinRelation,孪生体关系的表新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteDigitalTwinRelation(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("DigitalTwinRelationServiceImpl.deleteDigitalTwinRelation,孪生体关系的表删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("DigitalTwinRelationServiceImpl.deleteDigitalTwinRelation,孪生体关系的表删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinRelationServiceImpl.deleteDigitalTwinRelation,孪生体关系的表删除异常:",e);
        }
        return response;
    }

  
}