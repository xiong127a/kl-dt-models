package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.UUID;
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
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.entity.ModelProperty;
import com.zb.kl.busi.model.vo.ModelPropertyVo;
import com.zb.kl.busi.model.mapper.ModelPropertyMapper;
import com.zb.kl.busi.model.service.IModelPropertyService;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.excelOperate.ExcelOperateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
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
 * 模型属性（孪生体、数字模型等） 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-27 17:43:20
 */
@Slf4j
@Service
@Transactional
public class ModelPropertyServiceImpl extends ServiceImpl<ModelPropertyMapper, ModelProperty> implements IModelPropertyService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<ModelProperty>> getModelPropertyList(ModelProperty modelProperty){
        APIResponse<List<ModelProperty>> response=new APIResponse<>();
        try{
            log.info("ModelPropertyServiceImpl.getModelPropertyList,模型属性（孪生体、数字模型等）查询列表的请求参数为:{}",JSONObject.toJSONString(modelProperty));
            List<ModelProperty> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelProperty)){
                Map<String, Object> map = objectMapper.convertValue(modelProperty, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelPropertyServiceImpl.getModelPropertyList,模型属性（孪生体、数字模型等）查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelPropertyServiceImpl.getModelPropertyList,模型属性（孪生体、数字模型等）查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<IPage<ModelProperty>> getModelPropertyPageList(String search, OriginType originType, String aspectId, long current, long size){
        APIResponse<IPage<ModelProperty>> response=new APIResponse<>();
        try{
            log.info("ModelPropertyServiceImpl.getModelPropertyPageList,模型属性（孪生体、数字模型等）分页查询列表的请求参数为: search:{}，originType:{}，aspectId:{}，current:{}，size:{}", search, originType, aspectId, current, size);
            IPage<ModelProperty> page = null;
            LambdaQueryWrapper<ModelProperty> wrapper = new LambdaQueryWrapper<>();
            if (StrUtil.isNotEmpty(search)) {
                wrapper.like(ModelProperty::getName, search).or();
                wrapper.like(ModelProperty::getCode, search).or();
                wrapper.like(ModelProperty::getDescription, search);

            }
            if (originType != null) {
                wrapper.eq(ModelProperty::getOriginType, originType);
            }
            if (StrUtil.isNotEmpty(aspectId)) {
                wrapper.eq(ModelProperty::getAspectId, aspectId);
            }
            page = this.page(new Page<>(current, size), wrapper);
//            else {
//                page = this.page(new Page<>(current, size));
//            }
            response = APIResponse.success(page);
            log.info("ModelPropertyServiceImpl.getModelPropertyPageList,模型属性（孪生体、数字模型等）分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelPropertyServiceImpl.getModelPropertyPageList,模型属性（孪生体、数字模型等）分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<ModelProperty> getModelPropertyDetailById(String id) {
        APIResponse<ModelProperty> response = new APIResponse<>();
        try {
            log.info("ModelPropertyServiceImpl.getModelPropertyDetailById,模型属性（孪生体、数字模型等）的详情的请求参数id为:{}", id);
            ModelProperty modelProperty = new ModelProperty();
            if (StrUtil.isNotBlank(id)) {
                modelProperty=this.getById(id);
            }
            response = APIResponse.success(modelProperty);
            log.info("ModelPropertyServiceImpl.getModelPropertyDetailById,模型属性（孪生体、数字模型等）的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelPropertyServiceImpl.getModelPropertyDetailById,模型属性（孪生体、数字模型等）的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse<Object> saveOrUpdateModelProperty(ModelProperty modelProperty){
        APIResponse<Object> response=new APIResponse<>();
        try{
            log.info("ModelPropertyServiceImpl.saveOrUpdateModelProperty,模型属性（孪生体、数字模型等）新增或者修改的请求参数为:{}",JSONObject.toJSONString(modelProperty));
            if(StrUtil.isNotBlank(modelProperty.getId())){
                modelProperty.setUpdaterId("");
                modelProperty.setUpdateTime(LocalDateTime.now());
                boolean flag = this.saveOrUpdate(modelProperty);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                modelProperty.setId(IdUtil.simpleUUID());
                modelProperty.setOriginId(modelProperty.getModelId());
                modelProperty.setOriginType(OriginType.UserDef);
                modelProperty.setDeleted(false);
                modelProperty.setCreatorId("");
                modelProperty.setUpdaterId("");
                modelProperty.setCreateTime(LocalDateTime.now());
                modelProperty.setUpdateTime(LocalDateTime.now());
                boolean flag = this.saveOrUpdate(modelProperty);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("ModelPropertyServiceImpl.saveOrUpdateModelProperty,模型属性（孪生体、数字模型等）新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelPropertyServiceImpl.saveOrUpdateModelProperty,模型属性（孪生体、数字模型等）新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<Object> deleteModelProperty(String ids) {
        APIResponse<Object> response=new APIResponse<>();
        try{
            log.info("ModelPropertyServiceImpl.deleteModelProperty,模型属性（孪生体、数字模型等）删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("ModelPropertyServiceImpl.deleteModelProperty,模型属性（孪生体、数字模型等）删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelPropertyServiceImpl.deleteModelProperty,模型属性（孪生体、数字模型等）删除异常:",e);
        }
        return response;
    }

  
}