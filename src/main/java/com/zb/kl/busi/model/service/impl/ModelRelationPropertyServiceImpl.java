package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.model.entity.ModelRelationProperty;
import com.zb.kl.busi.model.vo.ModelRelationPropertyVo;
import com.zb.kl.busi.model.mapper.ModelRelationPropertyMapper;
import com.zb.kl.busi.model.service.IModelRelationPropertyService;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.excelOperate.ExcelOperateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Date;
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
 * 关系（孪生体）属性 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:26:26
 */
@Slf4j
@Service
public class ModelRelationPropertyServiceImpl extends ServiceImpl<ModelRelationPropertyMapper, ModelRelationProperty> implements IModelRelationPropertyService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<ModelRelationProperty>> getModelRelationPropertyList(ModelRelationProperty modelRelationProperty){
        APIResponse<List<ModelRelationProperty>> response=new APIResponse<>();
        try{
            log.info("ModelRelationPropertyServiceImpl.getModelRelationPropertyList,关系（孪生体）属性查询列表的请求参数为:{}",JSONObject.toJSONString(modelRelationProperty));
            List<ModelRelationProperty> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelRelationProperty)){
                Map<String, Object> map = objectMapper.convertValue(modelRelationProperty, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelRelationPropertyServiceImpl.getModelRelationPropertyList,关系（孪生体）属性查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelRelationPropertyServiceImpl.getModelRelationPropertyList,关系（孪生体）属性查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<ModelRelationProperty>> getModelRelationPropertyPageList(ModelRelationPropertyVo modelRelationProperty){
        APIResponse<PageInfo<ModelRelationProperty>> response=new APIResponse<>();
        try{
            log.info("ModelRelationPropertyServiceImpl.getModelRelationPropertyPageList,关系（孪生体）属性分页查询列表的请求参数为:{}",JSONObject.toJSONString(modelRelationProperty));
            if(ObjectUtil.isNotEmpty(modelRelationProperty)){
                QueryWrapper<ModelRelationProperty> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(modelRelationProperty, new TypeReference<Map<String, Object>>() {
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

                IPage<ModelRelationProperty> page = new Page<>(pageNo, pageSize);
                IPage<ModelRelationProperty> pageInfo = this.page(page, qw);
                PageInfo<ModelRelationProperty> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("ModelRelationPropertyServiceImpl.getModelRelationPropertyPageList,关系（孪生体）属性分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelRelationPropertyServiceImpl.getModelRelationPropertyPageList,关系（孪生体）属性分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<ModelRelationProperty> getModelRelationPropertyDetailById(String id) {
        APIResponse<ModelRelationProperty> response = new APIResponse<>();
        try {
            log.info("ModelRelationPropertyServiceImpl.getModelRelationPropertyDetailById,关系（孪生体）属性的详情的请求参数id为:{}", id);
            ModelRelationProperty modelRelationProperty = new ModelRelationProperty();
            if (StrUtil.isNotBlank(id)) {
                modelRelationProperty=this.getById(id);
            }
            response = APIResponse.success(modelRelationProperty);
            log.info("ModelRelationPropertyServiceImpl.getModelRelationPropertyDetailById,关系（孪生体）属性的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ModelRelationPropertyServiceImpl.getModelRelationPropertyDetailById,关系（孪生体）属性的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateModelRelationProperty(ModelRelationProperty modelRelationProperty){
        APIResponse response=new APIResponse();
        try{
            log.info("ModelRelationPropertyServiceImpl.saveOrUpdateModelRelationProperty,关系（孪生体）属性新增或者修改的请求参数为:{}",JSONObject.toJSONString(modelRelationProperty));
            if(StrUtil.isNotBlank(modelRelationProperty.getId())){
                boolean flag = this.saveOrUpdate(modelRelationProperty);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(modelRelationProperty);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("ModelRelationPropertyServiceImpl.saveOrUpdateModelRelationProperty,关系（孪生体）属性新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelRelationPropertyServiceImpl.saveOrUpdateModelRelationProperty,关系（孪生体）属性新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteModelRelationProperty(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("ModelRelationPropertyServiceImpl.deleteModelRelationProperty,关系（孪生体）属性删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("ModelRelationPropertyServiceImpl.deleteModelRelationProperty,关系（孪生体）属性删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelRelationPropertyServiceImpl.deleteModelRelationProperty,关系（孪生体）属性删除异常:",e);
        }
        return response;
    }

    @Override
    public boolean deleteByRelationId(String relationId) {
        return false;
    }

    public List<ModelRelationProperty> listByRelationId(String relationId, boolean isAsc) {
        LambdaQueryWrapper<ModelRelationProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelRelationProperty::getRelationId, relationId);
        wrapper.orderBy(true, isAsc, ModelRelationProperty::getOrdinal);
        return this.list(wrapper);
    }
}