package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.model.entity.ModelPropertySupport;
import com.zb.kl.busi.model.vo.ModelPropertySupportVo;
import com.zb.kl.busi.model.mapper.ModelPropertySupportMapper;
import com.zb.kl.busi.model.service.IModelPropertySupportService;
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
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * 模型（孪生体、数字模型等）属性支撑表 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-20 15:44:16
 */
@Slf4j
@Service
@Transactional
public class ModelPropertySupportServiceImpl extends ServiceImpl<ModelPropertySupportMapper, ModelPropertySupport> implements IModelPropertySupportService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<ModelPropertySupport>> getModelPropertySupportList(ModelPropertySupport modelPropertySupport){
        APIResponse<List<ModelPropertySupport>> response=new APIResponse<>();
        try{
            log.info("ModelPropertySupportServiceImpl.getModelPropertySupportList,模型（孪生体、数字模型等）属性支撑表查询列表的请求参数为:{}",JSONObject.toJSONString(modelPropertySupport));
            List<ModelPropertySupport> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelPropertySupport)){
                Map<String, Object> map = objectMapper.convertValue(modelPropertySupport, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelPropertySupportServiceImpl.getModelPropertySupportList,模型（孪生体、数字模型等）属性支撑表查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelPropertySupportServiceImpl.getModelPropertySupportList,模型（孪生体、数字模型等）属性支撑表查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<ModelPropertySupport>> getModelPropertySupportPageList(ModelPropertySupportVo modelPropertySupport){
        APIResponse<PageInfo<ModelPropertySupport>> response=new APIResponse<>();
        try{
            log.info("ModelPropertySupportServiceImpl.getModelPropertySupportPageList,模型（孪生体、数字模型等）属性支撑表分页查询列表的请求参数为:{}",JSONObject.toJSONString(modelPropertySupport));
            if(ObjectUtil.isNotEmpty(modelPropertySupport)){
                QueryWrapper<ModelPropertySupport> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(modelPropertySupport, new TypeReference<Map<String, Object>>() {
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

                IPage<ModelPropertySupport> page = new Page<>(pageNo, pageSize);
                IPage<ModelPropertySupport> pageInfo = this.page(page, qw);
                PageInfo<ModelPropertySupport> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("ModelPropertySupportServiceImpl.getModelPropertySupportPageList,模型（孪生体、数字模型等）属性支撑表分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelPropertySupportServiceImpl.getModelPropertySupportPageList,模型（孪生体、数字模型等）属性支撑表分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<ModelPropertySupport> getModelPropertySupportDetailById(String id) {
        APIResponse<ModelPropertySupport> response = new APIResponse<>();
        try {
            log.info("ModelPropertySupportServiceImpl.getModelPropertySupportDetailById,模型（孪生体、数字模型等）属性支撑表的详情的请求参数id为:{}", id);
            ModelPropertySupport modelPropertySupport = new ModelPropertySupport();
            if (StrUtil.isNotBlank(id)) {
                modelPropertySupport=this.getById(id);
            }
            response = APIResponse.success(modelPropertySupport);
            log.info("ModelPropertySupportServiceImpl.getModelPropertySupportDetailById,模型（孪生体、数字模型等）属性支撑表的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ModelPropertySupportServiceImpl.getModelPropertySupportDetailById,模型（孪生体、数字模型等）属性支撑表的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }

    @Override
    public List<ModelPropertySupport> listByCondition(String propertyId, String abilityCode) {
        LambdaQueryWrapper<ModelPropertySupport> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotEmpty(propertyId)) {
            wrapper.eq(ModelPropertySupport::getPropertyId, propertyId);
        }
        if (StrUtil.isNotEmpty(abilityCode)) {
            wrapper.eq(ModelPropertySupport::getAbilityCode, abilityCode);
        }
        return this.list(wrapper);
    }

    @Override
    public APIResponse<Object> saveOrUpdateModelPropertySupport(ModelPropertySupport modelPropertySupport){
        APIResponse<Object> response=new APIResponse<>();
        try{
            log.info("ModelPropertySupportServiceImpl.saveOrUpdateModelPropertySupport,模型（孪生体、数字模型等）属性支撑表新增或者修改的请求参数为:{}",JSONObject.toJSONString(modelPropertySupport));
            if(StrUtil.isNotBlank(modelPropertySupport.getId())){
                boolean flag = this.saveOrUpdate(modelPropertySupport);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(modelPropertySupport);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("ModelPropertySupportServiceImpl.saveOrUpdateModelPropertySupport,模型（孪生体、数字模型等）属性支撑表新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelPropertySupportServiceImpl.saveOrUpdateModelPropertySupport,模型（孪生体、数字模型等）属性支撑表新增或者修改的异常:{}", e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse deleteModelPropertySupport(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("ModelPropertySupportServiceImpl.deleteModelPropertySupport,模型（孪生体、数字模型等）属性支撑表删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("ModelPropertySupportServiceImpl.deleteModelPropertySupport,模型（孪生体、数字模型等）属性支撑表删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelPropertySupportServiceImpl.deleteModelPropertySupport,模型（孪生体、数字模型等）属性支撑表删除异常:",e);
        }
        return response;
    }

  
}