package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.entity.ModelProperty;
import com.zb.kl.busi.model.mapper.ModelPropertyMapper;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.busi.model.service.IModelPropertyService;
import com.zb.kl.kldtmetadata.types.OriginType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.APIResponse;

import javax.annotation.Resource;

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

    @Resource
    private IModelInformationService modelInformationService;

    public List<ModelProperty> listByModelId(String modelId) {
        LambdaQueryWrapper<ModelProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelProperty::getModelId, modelId);
        return this.list(wrapper);
    }
    @Override
    public APIResponse<List<ModelProperty>> getModelPropertyList(String modelId, String search, String sourceType, String aspectId){
        APIResponse<List<ModelProperty>> response=new APIResponse<>();
        try{
            log.info("ModelPropertyServiceImpl.getModelPropertyList,模型属性（孪生体、数字模型等）查询列表的请求参数为: modelId:{}，search:{}，sourceType:{}，aspectId:{}", modelId, search, sourceType, aspectId);
            LambdaQueryWrapper<ModelProperty> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelProperty::getModelId, modelId);
            if (StrUtil.isNotEmpty(search)) {
                wrapper.like(ModelProperty::getName, search).or();
                wrapper.like(ModelProperty::getCode, search).or();
                wrapper.like(ModelProperty::getDescription, search);
            }
            if (sourceType != null) {
                wrapper.eq(ModelProperty::getSourceType, sourceType);
            }
            if (StrUtil.isNotEmpty(aspectId)) {
                wrapper.eq(ModelProperty::getAspectId, aspectId);
            }
            response = APIResponse.success(this.list(wrapper));
            log.info("ModelPropertyServiceImpl.getModelPropertyList,模型属性（孪生体、数字模型等）查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelPropertyServiceImpl.getModelPropertyList,模型属性（孪生体、数字模型等）查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<IPage<ModelProperty>> getModelPropertyPageList(String modelId, String search, String sourceType, String aspectId, long current, long size){
        APIResponse<IPage<ModelProperty>> response=new APIResponse<>();
        try{
            log.info("ModelPropertyServiceImpl.getModelPropertyPageList,模型属性（孪生体、数字模型等）分页查询列表的请求参数为: modelId:{}，search:{}，sourceType:{}，aspectId:{}，current:{}，size:{}", modelId, search, sourceType, aspectId, current, size);
            IPage<ModelProperty> page = null;
            LambdaQueryWrapper<ModelProperty> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelProperty::getModelId, modelId);
            if (StrUtil.isNotEmpty(search)) {
                wrapper.like(ModelProperty::getName, search).or();
                wrapper.like(ModelProperty::getCode, search).or();
                wrapper.like(ModelProperty::getDescription, search);

            }
            if (sourceType != null) {
                wrapper.eq(ModelProperty::getSourceType, sourceType);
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
                ModelInformation modelInformation = modelInformationService.getById(modelProperty.getModelId());
                if (modelInformation != null) {
                    modelProperty.setSourceCode(modelInformation.getCode());
                }
                modelProperty.setSourceType(OriginType.UserDef.name());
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