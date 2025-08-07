package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.aspectmodel.entity.AspectModelType;
import com.zb.kl.busi.aspectmodel.service.IAspectModelTypeService;
import com.zb.kl.busi.model.entity.ModelBaseEntity;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.entity.ModelProperty;
import com.zb.kl.busi.model.mapper.ModelPropertyMapper;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.busi.model.service.IModelPropertyService;
import com.zb.kl.busi.model.vo.ModelPropertyVo;
import com.zb.kl.busi.schema.dto.SchemaModelCmd;
import com.zb.kl.busi.schema.service.ISchemaModelInformationService;
import com.zb.kl.busi.table.service.ITableModelInformationService;
import com.zb.kl.busi.table.vo.TableModelInformationVo;
import com.zb.kl.client.BuilderTwinningClient;
import com.zb.kl.client.RelationClient;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.types.AspectType;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.util.PageUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.APIResponse;

import jakarta.annotation.Resource;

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
public class ModelPropertyServiceImpl extends ModelCommonServiceImpl<ModelPropertyMapper, ModelProperty> implements IModelPropertyService {

    @Resource
    private IModelInformationService informationService;
    @Resource
    private BuilderTwinningClient twinningClient;
    @Resource
    private CommonInterface commonInterface;
    @Resource
    private ISchemaModelInformationService schemaModelInformationService;
    @Resource
    private ITableModelInformationService tableModelInformationService;
    @Resource
    private IAspectModelTypeService aspectModelTypeService;
    @Resource
    private RelationClient relationClient;
    @Resource
    private IModelInformationService modelInformationService;

    @Value("${app.http.deleteDataTable}")
    private String deleteDataTable;

    @Override
    public List<ModelProperty> listByModelId(String modelId) {
        LambdaQueryWrapper<ModelProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelProperty::getModelId, modelId);
        return this.list(wrapper);
    }

    @Override
    public APIResponse<IPage<ModelPropertyVo>> getModelPropertyFullPageList(String modelId, String search, String sourceType, String aspectType, long current, long size) {
        log.info("ModelPropertyServiceImpl.getModelPropertyFullPageList, 属性（孪生体、数字模型等）查询构建后的完整分页列表的请求参数为:{},{},{},{},{},{}", modelId, search, sourceType, aspectType, current, size);
        APIResponse<List<ModelPropertyVo>> response = getModelPropertyFullList(modelId, search, sourceType, aspectType);
        return APIResponse.success(PageUtils.pageList(response.getData(), current, size));
    }

    public APIResponse<List<ModelPropertyVo>> getModelPropertyFullList(String modelId, String search, String sourceType, String aspectType) {
        // 获取当前孪生体模型自定义服务（及服务实现）
        LambdaQueryWrapper<ModelProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelProperty::getModelId, modelId);
        wrapper.orderByDesc(ModelBaseEntity::getCreateTime);
        List<ModelProperty> modelPropertyList = this.list(wrapper);
        List<ModelPropertyVo> retList = new ArrayList<>();
        for (ModelProperty modelProperty : modelPropertyList) {
            ModelPropertyVo modelPropertyVo = JSONObject.parseObject(JSONObject.toJSONString(modelProperty), ModelPropertyVo.class);
            retList.add(modelPropertyVo);
        }
        TwinningDefinition definition = twinningClient.detail(modelId);
        if (definition != null) {
            List<PropertyDefinition> properties = definition.getProperties();
            List<PropertyBindingDefinition> propertyBindings = definition.getPropertyBindings();
//            if (properties.size() != propertyBindings.size()) {
//                return APIResponse.failure(ResponseCode.FAILED.getCode(), "孪生体定义异常！属性和属性绑定大小不一致！code = " + definition.getCode());
//            }
            // 去掉当前孪生体模型自定义服务及服务实现
            Map<String, PropertyDefinition> propertyMap = properties.stream().collect(Collectors.toMap(PropertyDefinition::getCode, Function.identity(), (value1, value2) -> value1));
            Map<String, PropertyBindingDefinition> PropertyBindingMap = propertyBindings.stream().collect(Collectors.toMap(PropertyBindingDefinition::getCode, Function.identity(), (value1, value2) -> value1));
            modelPropertyList.forEach(e -> propertyMap.remove(e.getCode()));
            modelPropertyList.forEach(e -> PropertyBindingMap.remove(e.getCode()));
            // 组装新的VO
            List<PropertyDefinition> tempList = new ArrayList<>(propertyMap.values());
            for (PropertyDefinition propertyDefinition : tempList) {
                PropertyBindingDefinition propertyBindingDefinition = PropertyBindingMap.get(propertyDefinition.getCode());

                ModelPropertyVo modelPropertyVo = new ModelPropertyVo();
                if (OriginType.Extension.name().equals(propertyDefinition.getSourceType())) {
                    ModelProperty entity = this.getById(propertyDefinition.getId());
                    modelPropertyVo = JSONObject.parseObject(JSONObject.toJSONString(entity), ModelPropertyVo.class);
                    modelPropertyVo.setSourceType(propertyDefinition.getSourceType());
                } else {
                    modelPropertyVo.setId(propertyDefinition.getId());
                    modelPropertyVo.setName(propertyDefinition.getName());
                    modelPropertyVo.setCode(propertyDefinition.getCode());
                    modelPropertyVo.setDescription(propertyDefinition.getDescription());
                    // 数字模型
                    if (propertyBindingDefinition != null) {
                        modelPropertyVo.setAspectId(propertyBindingDefinition.getAspectId());
                    }
                    // 来源
                    modelPropertyVo.setSourceType(propertyDefinition.getSourceType());
                    modelPropertyVo.setSourceCode(propertyDefinition.getSourceCode());
                    // 时间
                    modelPropertyVo.setCreateTime(propertyDefinition.getCreateTime());
                    modelPropertyVo.setUpdateTime(propertyDefinition.getUpdateTime());
                }
                retList.add(modelPropertyVo);
            }
        }
        // 搜索筛选
        retList = serviceFiltration(retList, search, sourceType, aspectType);
        return APIResponse.success(retList);
    }

    private List<ModelPropertyVo> serviceFiltration(List<ModelPropertyVo> list, String search, String sourceType, String aspectType) {
        if (StrUtil.isNotEmpty(search)) {
            list = list.stream().filter(e -> (e.getName() != null && e.getName().contains(search)) || (e.getCode() != null && e.getCode().contains(search)) || (e.getDescription() != null && e.getDescription().contains(search))).toList();
        }
        if (StrUtil.isNotEmpty(sourceType)) {
            list = list.stream().filter(e -> e.getSourceType().equalsIgnoreCase(sourceType)).toList();
        }
        if (StrUtil.isNotEmpty(aspectType)) {
            list = list.stream().filter(e -> aspectType.equalsIgnoreCase(e.getAspectType())).toList();
        }
        return list;
    }

    @Override
    public APIResponse<List<ModelProperty>> getModelPropertyList(String modelId, String search, String sourceType, String aspectId){
        APIResponse<List<ModelProperty>> response=new APIResponse<>();
        try{
            log.info("ModelPropertyServiceImpl.getModelPropertyList,模型属性（孪生体、数字模型等）查询列表的请求参数为: modelId:{}，search:{}，sourceType:{}，aspectId:{}", modelId, search, sourceType, aspectId);
            LambdaQueryWrapper<ModelProperty> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelProperty::getModelId, modelId);
            if (StrUtil.isNotEmpty(search)) {
                wrapper.and( w -> {
                    w.like(ModelProperty::getName, search).or();
                    w.like(ModelProperty::getCode, search).or();
                    w.like(ModelProperty::getDescription, search);
                });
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
                wrapper.and( w -> {
                    w.like(ModelProperty::getName, search).or();
                    w.like(ModelProperty::getCode, search).or();
                    w.like(ModelProperty::getDescription, search);
                });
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
    public APIResponse<ModelPropertyVo> getModelPropertyDetailById(String id) {
        APIResponse<ModelPropertyVo> response = APIResponse.failure();
        try {
            log.info("ModelPropertyServiceImpl.getModelPropertyDetailById,模型属性（孪生体、数字模型等）的详情的请求参数id为:{}", id);
            ModelPropertyVo modelPropertyVo = new ModelPropertyVo();
            if (StrUtil.isNotBlank(id)) {
                ModelProperty modelProperty = this.getById(id);
                if (modelProperty != null) {
                    modelPropertyVo = JSONObject.parseObject(JSONObject.toJSONString(modelProperty), ModelPropertyVo.class);
                    if (AspectType.DATA_SCHEMA.getName().equals(modelPropertyVo.getAspectType())) {
                        if (StrUtil.isNotEmpty(modelPropertyVo.getAspectId())) {
                            APIResponse<SchemaModelCmd> schemaResponse = schemaModelInformationService.getSchemaModelInformationDetailById(modelPropertyVo.getAspectId());
                            if (ResponseCode.SUCCESS.getCode().equals(schemaResponse.getCode())) {
                                modelPropertyVo.setDataSchemaVo(schemaResponse.getData());
                            }
                        }
                    }
                    if (AspectType.DATA_TABLE.getName().equals(modelPropertyVo.getAspectType())) {
                        if (StrUtil.isNotEmpty(modelPropertyVo.getAspectId())) {
                            APIResponse<TableModelInformationVo> tableResponse = tableModelInformationService.getTableModelInformationDetailById(modelPropertyVo.getAspectId());
                            if (ResponseCode.SUCCESS.getCode().equals(tableResponse.getCode())) {
                                modelPropertyVo.setDataTableVo(tableResponse.getData());
                            }
                        }
                    }
                    // 兼容
                    modelPropertyVo.setAspectParentCategoryId(modelPropertyVo.getAspectType());
                    modelPropertyVo.setAspectCategoryId(modelPropertyVo.getCategoryId());
                }
            }
            response = APIResponse.success(modelPropertyVo);
            log.info("ModelPropertyServiceImpl.getModelPropertyDetailById,模型属性（孪生体、数字模型等）的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelPropertyServiceImpl.getModelPropertyDetailById,模型属性（孪生体、数字模型等）的详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse<Object> saveOrUpdateModelProperty(ModelPropertyVo modelPropertyVo){
        APIResponse<Object> response = APIResponse.failure();
        try{
            log.info("ModelPropertyServiceImpl.saveOrUpdateModelProperty,模型属性（孪生体、数字模型等）新增或者修改的请求参数为:{}", JSONObject.toJSONString(modelPropertyVo));
            // 兼容
            if (StrUtil.isNotEmpty(modelPropertyVo.getAspectParentCategoryId())) {
                modelPropertyVo.setAspectType(modelPropertyVo.getAspectParentCategoryId());
            }
            if (StrUtil.isNotEmpty(modelPropertyVo.getAspectCategoryId())) {
                modelPropertyVo.setCategoryId(modelPropertyVo.getAspectCategoryId());
            }
            if (ModelType.DataSchema.equals(modelPropertyVo.getModelType())) {
                modelPropertyVo.setAspectType(AspectType.DATA_SCHEMA.getName());
                modelPropertyVo.setModelType(ModelType.AspectModel);
            }
            // 必要属性校验
            APIResponse<Object> checkResponse = check(modelPropertyVo);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), checkResponse.getCode())) {
                return checkResponse;
            }
            if (AspectType.from(modelPropertyVo.getAspectType()) == null) {
                return APIResponse.failure(1, String.format("数字模型类型[aspectType][%s]值错误!", modelPropertyVo.getAspectType()));
            }
            if (StrUtil.isNotEmpty(modelPropertyVo.getId())) {
                // 当前是数字模型（Aspect）若上一次保存的是数据模型（DataSchema）则删除数据模型关联和DataSchema
                ModelProperty modelProperty = this.getById(modelPropertyVo.getId());
                if (modelProperty.isPersonal() && !(modelPropertyVo.isPersonal() && modelProperty.getAspectType().equals(modelPropertyVo.getAspectType()))) {
                    if (AspectType.DATA_SCHEMA.getName().equals(modelProperty.getAspectType())) {
                        // 注意：此处得先删除关系，才能删除数字模型

                        // 删除数据模型
                        APIResponse<Object> schemaModelResponse = schemaModelInformationService.deleteSchemaModelInformation(modelProperty.getAspectId());
                        if (!ResponseCode.SUCCESS.getCode().equals(schemaModelResponse.getCode())) {
                            return schemaModelResponse;
                        }
                    } else if (AspectType.DATA_TABLE.getName().equals(modelProperty.getAspectType())) {
                        // 删除数据表模型
                        APIResponse<Object> tableResp = tableModelInformationService.deleteTableModelInformation(modelProperty.getAspectId());
                        if (!ResponseCode.SUCCESS.getCode().equals(tableResp.getCode())) {
                            return tableResp;
                        }
                    }
                }
            }
            ModelInformation modelInformation = informationService.getById(modelPropertyVo.getModelId());
            if (modelPropertyVo.isPersonal()) {
                if (AspectType.DATA_SCHEMA.getName().equals(modelPropertyVo.getAspectType())) {
                    // DataSchema模型的code生成
                    SchemaModelCmd dataSchemaVo = modelPropertyVo.getDataSchemaVo();
                    dataSchemaVo.setName(generateModelName(modelPropertyVo.getName(), modelInformation.getName()));
                    dataSchemaVo.setCode(generateDataSchemaCode(modelPropertyVo.getCode(), modelInformation.getCode()));
                    dataSchemaVo.setDescription(modelPropertyVo.getDescription());
                    dataSchemaVo.setPersonal(true);
                    dataSchemaVo.setModelType(ModelType.AspectModel);
                    // 保存自定义模型（数据模型（DataSchema））
                    APIResponse<Object> schemaModelResponse = schemaModelInformationService.saveOrUpdateSchemaModelInformation(dataSchemaVo);
                    if (!ResponseCode.SUCCESS.getCode().equals(schemaModelResponse.getCode())) {
                        return schemaModelResponse;
                    }
                    modelPropertyVo.setCategoryId("");
                    String schemaId = (String) schemaModelResponse.getData();
                    // 发布
                    APIResponse<Object> releaseResp = schemaModelInformationService.release(schemaId);
                    if (!ResponseCode.SUCCESS.getCode().equals(releaseResp.getCode())) {
                        throw new GlobalException(releaseResp.getMsg());
                    }
                    modelPropertyVo.setAspectId(schemaId);
                } else if (AspectType.DATA_TABLE.getName().equals(modelPropertyVo.getAspectType())) {
                    // 数字模型增加数据表模型类型
                    TableModelInformationVo dataTableVo = modelPropertyVo.getDataTableVo();
                    dataTableVo.setName(generateModelName(modelPropertyVo.getName(), modelInformation.getName()));
                    dataTableVo.setCode(generateDataTableCode(modelPropertyVo.getCode(), modelInformation.getCode()));
                    dataTableVo.setDescription(modelPropertyVo.getDescription());
                    dataTableVo.setPersonal(true);
                    dataTableVo.setModelType(ModelType.AspectModel);
                    APIResponse<Object> tableResp = tableModelInformationService.saveOrUpdateTableModelInformation(dataTableVo);
                    if (!ResponseCode.SUCCESS.getCode().equals(tableResp.getCode())) {
                        return tableResp;
                    }
                    modelPropertyVo.setCategoryId("");
                    String tableModelId = (String) tableResp.getData();
                    APIResponse<Object> releaseResp = tableModelInformationService.release(tableModelId);
                    if (!ResponseCode.SUCCESS.getCode().equals(releaseResp.getCode())) {
                        throw new GlobalException(releaseResp.getMsg());
                    }
                    modelPropertyVo.setAspectId(tableModelId);
                }
            } else {
                if (StrUtil.isNotEmpty(modelPropertyVo.getCategoryId())) {
                    AspectModelType aspectModelType = aspectModelTypeService.getById(modelPropertyVo.getCategoryId());
                    modelPropertyVo.setAspectType(aspectModelType.getAspectModelType());
                }
            }
            // 孪生体模型属性保存
            if(StrUtil.isNotBlank(modelPropertyVo.getId())){
                modelPropertyVo.setUpdaterId(commonInterface.getUserId());
                modelPropertyVo.setUpdateTime(LocalDateTime.now());
                boolean flag = this.saveOrUpdate(modelPropertyVo);
                if(flag){
                    response= APIResponse.success(0,"更新成功!", modelPropertyVo.getModelId());
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                modelPropertyVo.setId(IdUtil.simpleUUID());
                if (modelInformation != null) {
                    modelPropertyVo.setSourceCode(modelInformation.getCode());
                }
                modelPropertyVo.setSourceType(OriginType.UserDef.name());
                modelPropertyVo.setDeleted(false);
                modelPropertyVo.setCreatorId(commonInterface.getUserId());
                modelPropertyVo.setUpdaterId(commonInterface.getUserId());
                modelPropertyVo.setCreateTime(LocalDateTime.now());
                modelPropertyVo.setUpdateTime(LocalDateTime.now());
            }
            boolean flag = this.saveOrUpdate(modelPropertyVo);
            if(flag){
                response= APIResponse.success(0,"保存成功!", modelPropertyVo.getModelId());
            }else {
                response=APIResponse.failure(1,"保存失败!");
            }
            log.info("ModelPropertyServiceImpl.saveOrUpdateModelProperty,模型属性（孪生体、数字模型等）新增或者修改的响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelPropertyServiceImpl.saveOrUpdateModelProperty,模型属性（孪生体、数字模型等）新增或者修改的异常:{}", e.getMessage());
            throw new GlobalException(e.getMessage());
        }
        return response;
    }

    private String generateModelName(String propertyName, String twinName) {
        return twinName + "__" + propertyName;
    }

    private String generateDataSchemaCode(String propertyCode, String twinCode) {
        return generateModelCode("DS_", propertyCode, twinCode);
    }

    private String generateDataTableCode(String propertyCode, String twinCode) {
        return generateModelCode("DTB_", propertyCode, twinCode);
    }

    private String generateModelCode(String prefix, String propertyCode, String twinCode) {
        return prefix + propertyCode + "_" + twinCode;
    }

    @Override
    public APIResponse<Object> check(ModelProperty modelProperty) {
        if (null == modelProperty.getModelType()) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，属性对应模型类型[modelType]缺失！");
        }
        if (StrUtil.isNotEmpty(modelProperty.getModelId())) {
            ModelInformation modelInformation = informationService.getById(modelProperty.getModelId());
            if (modelInformation == null) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]错误，对应模型不存在！");
            }
        }
        return super.check(modelProperty);
    }

    @Override
    public APIResponse<Object> deleteModelProperty(String ids) {
        APIResponse<Object> response = APIResponse.failure(1,"删除失败!");
        try{
            log.info("ModelPropertyServiceImpl.deleteModelProperty,模型属性（孪生体、数字模型等）删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                List<String> dataSchemaIdList = new ArrayList<>();
                List<String> dataTableIdList = new ArrayList<>();
                List<String> propCodeList = new ArrayList<>();
                HashSet<String> modelIdSet = new HashSet<>();
                Map<String, ModelProperty> tmpIdMap = new HashMap<>();
                for (String id : idList) {
                    ModelProperty modelProperty = this.getById(id);
                    if (modelProperty == null) {
                        return APIResponse.failure(1,"[参数错误] 参数(id:" + id + ")对应的属性不存在!");
                    }
                    tmpIdMap.put(id, modelProperty);
                }
                for (String id : tmpIdMap.keySet()) {
                    ModelProperty modelProperty = tmpIdMap.get(id);
                    modelIdSet.add(modelProperty.getModelId());
                    // 删除属性上绑定的私有数字模型（数据表模型、数据模型），公共模型不需要处理
                    if (modelProperty.isPersonal()) {
                        relationClient.delete(ModelType.AspectModel, modelProperty.getAspectId());
                        if (AspectType.DATA_SCHEMA.getName().equals(modelProperty.getAspectType())) {
                            // 删除数据模型（DataSchema）
                            if (StrUtil.isNotEmpty(modelProperty.getAspectId())) {
                                dataSchemaIdList.add(modelProperty.getAspectId());
                            }
                        } else if (AspectType.DATA_TABLE.getName().equals(modelProperty.getAspectType())) {
                            if (StrUtil.isNotEmpty(modelProperty.getAspectId())) {
                                dataTableIdList.add(modelProperty.getAspectId());
                                propCodeList.add(modelProperty.getCode());
                            }
                        }
                    }
                }
                if (modelIdSet.size() != 1) {
                    return APIResponse.failure(1,"删除失败！集合中包含不同模型的属性！");
                }
                if (!dataSchemaIdList.isEmpty()) {
                    APIResponse<Object> schemaModelResponse = schemaModelInformationService.deleteSchemaModelInformation(String.join(",", dataSchemaIdList));
                    if (!ResponseCode.SUCCESS.getCode().equals(schemaModelResponse.getCode())) {
                        return APIResponse.failure(1,"删除失败！关联的数据模型删除失败！");
                    }
                }
                if (!dataTableIdList.isEmpty()) {
                    APIResponse<Object> schemaModelResponse = tableModelInformationService.deleteTableModelInformation(String.join(",", dataTableIdList));
                    if (!ResponseCode.SUCCESS.getCode().equals(schemaModelResponse.getCode())) {
                        return APIResponse.failure(1,"删除失败！关联的数据表模型删除失败！");
                    }
                }
                if(!propCodeList.isEmpty()){
                    String propCodes = String.join(",", propCodeList);
                    String twinId = modelIdSet.iterator().next();
                    if(StrUtil.isNotEmpty(twinId)){
                        ModelInformation modelInfo = modelInformationService.getById(twinId);
                        if(modelInfo != null){
                            String url = deleteDataTable+"?twinCode="+modelInfo.getCode()+"&propCodes="+propCodes;
                            String res =  HttpUtil.get(url);
                            if(StrUtil.isNotEmpty(res)){
                                JSONObject jsonObject = JSON.parseObject(res);
                                if(jsonObject.getIntValue("code") != 100000){
                                    log.error("ModelPropertyServiceImpl.deleteModelProperty, deleteDataTable 删除异常:{}", jsonObject.toJSONString());
                                    throw new GlobalException(String.format("孪生体[%s]属性[%s]对应的数据表删除失败！", modelInfo.getCode(), propCodes));
                                }
                            }
                        }
                    }
                }
                boolean flag = this.removeByIds(tmpIdMap.keySet());
                if(flag){
                    response=APIResponse.success(0,"删除成功!", new ArrayList<>(modelIdSet).get(0));
                }
            }
            log.info("ModelPropertyServiceImpl.deleteModelProperty,模型属性（孪生体、数字模型等）删除的响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelPropertyServiceImpl.deleteModelProperty,模型属性（孪生体、数字模型等）删除异常:{}", e.getMessage());
            throw new GlobalException(e.getMessage());
        }
        return response;
    }

    @Override
    public boolean deleteByModelId(String modelId) {
        LambdaUpdateWrapper<ModelProperty> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ModelProperty::getModelId, modelId);
        List<ModelProperty> list = this.list(wrapper);
        List<String> idList = list.stream().map(ModelProperty::getId).toList();
        if (!idList.isEmpty()) {
            APIResponse<Object> response = deleteModelProperty(String.join(",", idList));
            return ResponseCode.SUCCESS.getCode().equals(response.getCode());
        }
        return false;
    }


}