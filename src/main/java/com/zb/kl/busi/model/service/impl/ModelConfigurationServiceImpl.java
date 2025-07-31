package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.model.entity.*;
import com.zb.kl.busi.model.service.IModelConfigurationItemService;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.busi.model.vo.ModelConfigurationItemVo;
import com.zb.kl.busi.model.vo.ModelConfigurationVo;
import com.zb.kl.busi.model.mapper.ModelConfigurationMapper;
import com.zb.kl.busi.model.service.IModelConfigurationService;
import com.zb.kl.client.BuilderTwinningClient;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.ConfigurationTableDefinition;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.model.ConfigurationTableDataSet;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtmetadata.types.basictypes.BasicArray;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.util.PageUtils;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;

/**
 * <p>
 * 模型（孪生体模型）配置 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2025-03-23 16:51:07
 */
@Slf4j
@Service
@Transactional
public class ModelConfigurationServiceImpl extends ModelCommonServiceImpl<ModelConfigurationMapper, ModelConfiguration> implements IModelConfigurationService {

    @Autowired
    private  ObjectMapper objectMapper;
    @Resource
    private BuilderTwinningClient twinningClient;
    @Resource
    private IModelConfigurationItemService modelConfigurationItemService;
    @Resource
    private IModelInformationService informationService;
    @Resource
    private CommonInterface commonInterface;

    @Override
    public APIResponse<IPage<ModelConfigurationVo>> fullPageList(String modelId, String search, String sourceType, long current, long size) {
        log.info("ModelPropertyServiceImpl.getModelPropertyFullPageList, 属性（孪生体、数字模型等）查询构建后的完整分页列表的请求参数为:{},{},{},{},{}", modelId, search, sourceType, current, size);
        APIResponse<List<ModelConfigurationVo>> response = fullList(modelId, search, sourceType);
        return APIResponse.success(PageUtils.pageList(response.getData(), current, size));
    }

    @Override
    public APIResponse<List<ModelConfigurationVo>> fullList(String modelId, String search, String sourceType) {
        // 获取当前孪生体模型自定义配置
        LambdaQueryWrapper<ModelConfiguration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelConfiguration::getModelId, modelId);
        wrapper.orderByDesc(ModelBaseEntity::getCreateTime);
        List<ModelConfiguration> modelConfigurationList = this.list(wrapper);
        ModelInformation modelInformation = informationService.getById(modelId);
        List<ModelConfigurationVo> retList = new ArrayList<>();
        for (ModelConfiguration modelConfiguration : modelConfigurationList) {
            ModelConfigurationVo modelConfigurationVo = JSONObject.parseObject(JSONObject.toJSONString(modelConfiguration), ModelConfigurationVo.class);
            // 添加服务参数
            List<ModelConfigurationItem> itemList = modelConfigurationItemService.listByFid(modelConfigurationVo.getId());
            List<ModelConfigurationItemVo> itemVoList = new ArrayList<>();
            itemList.forEach(modelServiceParam -> itemVoList.add(JSONObject.parseObject(JSONObject.toJSONString(modelServiceParam), ModelConfigurationItemVo.class)));
            modelConfigurationVo.setItems(itemVoList);
            modelConfigurationVo.setSourceType(OriginType.UserDef.name());
            modelConfigurationVo.setSourceCode(modelInformation.getCode());
            retList.add(modelConfigurationVo);
        }
        TwinningDefinition definition = twinningClient.detail(modelId);
        if (definition != null) {
            List<ConfigurationTableDefinition> configurationTables = definition.getConfigurationTables();
            // 去掉当前孪生体模型自定义配置
            Map<String, ConfigurationTableDefinition> map = configurationTables.stream().collect(Collectors.toMap(ConfigurationTableDefinition::getCode, Function.identity(), (value1, value2) -> value1));
            modelConfigurationList.forEach(e -> map.remove(e.getCode()));
            // 组装新的VO
            List<ConfigurationTableDefinition> tempList = new ArrayList<>(map.values());
            for (ConfigurationTableDefinition configurationTableDefinition : tempList) {
                ModelConfigurationVo modelConfigurationVo = new ModelConfigurationVo();
                modelConfigurationVo.setId(configurationTableDefinition.getId());
                modelConfigurationVo.setName(configurationTableDefinition.getName());
                modelConfigurationVo.setCode(configurationTableDefinition.getCode());
                modelConfigurationVo.setDescription(configurationTableDefinition.getDescription());
                modelConfigurationVo.setMultiRow(configurationTableDefinition.getMultiRow());
                // 来源
                modelConfigurationVo.setSourceType(configurationTableDefinition.getSourceType());
                modelConfigurationVo.setSourceCode(configurationTableDefinition.getSourceCode());
                // 时间
                modelConfigurationVo.setCreateTime(configurationTableDefinition.getCreateTime());
                modelConfigurationVo.setUpdateTime(configurationTableDefinition.getUpdateTime());
                // 配置项
                List<ModelConfigurationItemVo> itemList = new ArrayList<>();
                for (FieldDefinition field : configurationTableDefinition.getItems()) {
                    ModelConfigurationItemVo itemVo = new ModelConfigurationItemVo();
                    itemVo.setId(field.getId());
                    itemVo.setName(field.getName());
                    itemVo.setCode(field.getCode());
                    itemVo.setDescription(field.getDescription());
                    itemVo.setDataType(field.getDataType());
                    itemVo.setOrdinal(field.getOrder());
                    itemVo.setExtraInfo(JSON.toJSONString(field.getExtraInfos()));
                    itemVo.setCreateTime(field.getCreateTime());
                    itemVo.setUpdateTime(field.getUpdateTime());
                    itemList.add(itemVo);
                }
                modelConfigurationVo.setItems(itemList);
                retList.add(modelConfigurationVo);
            }
        }
        // 搜索筛选
        retList = serviceFiltration(retList, search, sourceType);
        return APIResponse.success(retList);
    }

    private List<ModelConfigurationVo> serviceFiltration(List<ModelConfigurationVo> list, String search, String sourceType) {
        if (StrUtil.isNotEmpty(search)) {
            list = list.stream().filter(e -> (e.getName() != null && e.getName().contains(search)) || (e.getCode() != null && e.getCode().contains(search)) || (e.getDescription() != null && e.getDescription().contains(search))).toList();
        }
        if (StrUtil.isNotEmpty(sourceType)) {
            list = list.stream().filter(e -> e.getSourceType().equalsIgnoreCase(sourceType)).toList();
        }
        return list;
    }

    @Override
    public APIResponse<List<ModelConfiguration>> getModelConfigurationList(ModelConfiguration modelConfiguration){
        APIResponse<List<ModelConfiguration>> response=new APIResponse<>();
        try{
            log.info("ModelConfigurationServiceImpl.getModelConfigurationList,模型（孪生体模型）配置查询列表的请求参数为:{}",JSONObject.toJSONString(modelConfiguration));
            List<ModelConfiguration> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelConfiguration)){
                Map<String, Object> map = objectMapper.convertValue(modelConfiguration, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelConfigurationServiceImpl.getModelConfigurationList,模型（孪生体模型）配置查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelConfigurationServiceImpl.getModelConfigurationList,模型（孪生体模型）配置查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<ModelConfiguration>> getModelConfigurationPageList(ModelConfigurationVo modelConfiguration){
        APIResponse<PageInfo<ModelConfiguration>> response=new APIResponse<>();
        try{
            log.info("ModelConfigurationServiceImpl.getModelConfigurationPageList,模型（孪生体模型）配置分页查询列表的请求参数为:{}",JSONObject.toJSONString(modelConfiguration));
            if(ObjectUtil.isNotEmpty(modelConfiguration)){
                QueryWrapper<ModelConfiguration> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(modelConfiguration, new TypeReference<Map<String, Object>>() {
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

                IPage<ModelConfiguration> page = new Page<>(pageNo, pageSize);
                IPage<ModelConfiguration> pageInfo = this.page(page, qw);
                PageInfo<ModelConfiguration> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("ModelConfigurationServiceImpl.getModelConfigurationPageList,模型（孪生体模型）配置分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelConfigurationServiceImpl.getModelConfigurationPageList,模型（孪生体模型）配置分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<ModelConfigurationVo> getModelConfigurationDetailById(String id) {
        APIResponse<ModelConfigurationVo> response = new APIResponse<>();
        try {
            log.info("ModelConfigurationServiceImpl.getModelConfigurationDetailById,模型（孪生体模型）配置的详情的请求参数id为:{}", id);
            ModelConfigurationVo modelConfigurationVo = new ModelConfigurationVo();
            if (StrUtil.isNotBlank(id)) {
                ModelConfiguration modelConfiguration = this.getById(id);
                if (modelConfiguration != null) {
                    modelConfigurationVo = JSONObject.parseObject(JSONObject.toJSONString(modelConfiguration), ModelConfigurationVo.class);
                    LambdaQueryWrapper<ModelConfigurationItem> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(ModelConfigurationItem::getFid, id);
                    List<ModelConfigurationItem> list = modelConfigurationItemService.list(wrapper);
                    List<ModelConfigurationItemVo> listVo = JSONObject.parseArray(JSONArray.toJSONString(list), ModelConfigurationItemVo.class);
                    modelConfigurationVo.setItems(listVo);
                }
            }
            response = APIResponse.success(modelConfigurationVo);
            log.info("ModelConfigurationServiceImpl.getModelConfigurationDetailById,模型（孪生体模型）配置的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelConfigurationServiceImpl.getModelConfigurationDetailById,模型（孪生体模型）配置的详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(ResponseCode.FAILED.getCode(), "模型配置详情查询异常！");
        }
        return response;
    }


    @Override
    public APIResponse<Object> saveOrUpdateModelConfiguration(ModelConfigurationVo modelConfigurationVo) {
        APIResponse<Object> response = new APIResponse<>();
        try{
            log.info("ModelConfigurationServiceImpl.saveOrUpdateModelConfiguration,模型（孪生体模型）配置保存或更新的请求参数为:{}",JSONObject.toJSONString(modelConfigurationVo));
            APIResponse<Object> checkResponse = check(modelConfigurationVo);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), checkResponse.getCode())) {
                return checkResponse;
            }
            if(StrUtil.isNotBlank(modelConfigurationVo.getId())){
                modelConfigurationVo.setUpdaterId(commonInterface.getUserId());
                modelConfigurationVo.setUpdateTime(LocalDateTime.now());
            } else {
                modelConfigurationVo.setId(IdUtil.simpleUUID());
                modelConfigurationVo.setDeleted(false);
                modelConfigurationVo.setCreatorId(commonInterface.getUserId());
                modelConfigurationVo.setUpdaterId(commonInterface.getUserId());
                modelConfigurationVo.setCreateTime(LocalDateTime.now());
                modelConfigurationVo.setUpdateTime(LocalDateTime.now());
                modelConfigurationVo.setSourceType(OriginType.UserDef.name());
                ModelInformation modelInformation = informationService.getById(modelConfigurationVo.getModelId());
                if (modelInformation != null) {
                    modelConfigurationVo.setSourceCode(modelInformation.getCode());
                }
            }
            boolean flag = this.saveOrUpdate(modelConfigurationVo);
            if(flag){
                response=APIResponse.success(0,"成功!", modelConfigurationVo.getModelId());
            }else {
                response=APIResponse.failure(1,"失败!");
            }
            List<ModelConfigurationItemVo> itemVoList = modelConfigurationVo.getItems();
            LambdaQueryWrapper<ModelConfigurationItem> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelConfigurationItem::getFid, modelConfigurationVo.getId());
            modelConfigurationItemService.remove(wrapper);
            if(CollectionUtils.isNotEmpty(itemVoList)){
                itemVoList.forEach(itemVo ->{
                    if(StringUtils.isEmpty(itemVo.getId())){
                        itemVo.setId(IdUtil.simpleUUID());
                    }
                    itemVo.setFid(modelConfigurationVo.getId());
                });
                List<ModelConfigurationItem> infoList = new ArrayList<>();
                for (ModelConfigurationItemVo vo : itemVoList) {
                    ModelConfigurationItem info = (ModelConfigurationItem) vo;
                    info.setId(IdUtil.simpleUUID());
                    info.setFid(modelConfigurationVo.getId());
                    info.setUpdaterId(commonInterface.getUserId());
                    info.setCreatorId(commonInterface.getUserId());
                    info.setDeleted(false);
                    info.setCreateTime(LocalDateTime.now());
                    info.setUpdateTime(LocalDateTime.now());
                    infoList.add(info);
                }
                modelConfigurationItemService.saveBatch(infoList);
            }
            log.info("ModelConfigurationServiceImpl.saveOrUpdateModelConfiguration,模型（孪生体模型）配置保存或更新的响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelConfigurationServiceImpl.saveOrUpdateModelConfiguration,模型（孪生体模型）配置保存或更新的异常:{}", e.getMessage());
            response = APIResponse.failure(ResponseCode.FAILED.getCode(), "模型配置保存或更新异常!");
        }
        return response;
    }

    @Override
    public APIResponse<Object> deleteModelConfiguration(String ids) {
        APIResponse<Object> response;
        try{
            log.info("ModelConfigurationServiceImpl.deleteModelConfiguration,模型（孪生体模型）配置删除的请求参数为:{}",ids);
            response = super.deleteModelElement(ids);
            if (ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
                List<String> idList = StrUtil.split(ids, ",");
                for (String id : idList) {
                    modelConfigurationItemService.deleteByFid(id);
                }
            }
            log.info("ModelConfigurationServiceImpl.deleteModelConfiguration,模型（孪生体模型）配置删除的响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelConfigurationServiceImpl.deleteModelConfiguration,模型（孪生体模型）配置删除异常:{}", e.getMessage());
            throw new GlobalException("模型配置删除异常!");
        }
        return response;
    }

    @Override
    public APIResponse<Object> preview(String modelId, String confCode) {
        log.info("ModelConfigurationServiceImpl.preview, 模型（孪生体模型）配置的预览接口请求参数为:: modelId:{}, confCode:{}", modelId, confCode);
        if (StrUtil.isNotBlank(modelId)) {
            TwinningDefinition twinDef = twinningClient.detail(modelId);
            List<ConfigurationTableDefinition> configurationTables = twinDef.getConfigurationTables();
            List<ConfigurationTableDefinition> tmpConfigurationTables = new ArrayList<>();
            for (ConfigurationTableDefinition configurationTable : configurationTables) {
                if (configurationTable.getCode().equals(confCode)) {
                    tmpConfigurationTables.add(configurationTable);
                }
            }
            try {
                Object retObj = getConfigurationTableDefinition(tmpConfigurationTables);
                IBasicType returnObject = DataType.convertToPrimitive(retObj, DataType.ARRAY);
                if (returnObject != null) {
                    DataSet dataSet = createDataSetFromPrimitive("result", returnObject);
                    return APIResponse.success(dataSet.toJSONFormatMap());
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return APIResponse.failure();
    }

    private static DataSet createDataSetFromPrimitive(String fieldName, IBasicType value) {
        if (value.getDataType() == DataType.DATASET) {
            return (DataSet) value.getValue();
        }

        DataSchemaDefinition t = new DataSchemaDefinition();
        //TODO execute method and convert primitive value need name. Need carding optimization
//        t.addFieldDefinition(new FieldDefinition(fieldName, value.getDataType().name()));
        t.addFieldDefinition(new FieldDefinition(fieldName, fieldName, fieldName, value.getDataType().name()));

        DataSet table = new DataSet();
        table.setSchema(t);
        KVCollection values = new KVCollection();
        values.put(fieldName, value);
        table.addRow(values);

        return table;
    }

    private BasicArray<ConfigurationTableDataSet> getConfigurationTableDefinition(List<ConfigurationTableDefinition> definitions) throws Exception {
        if(definitions == null || definitions.isEmpty()){
            return null;
        }
        DataSchemaDefinition ds;
        List<ConfigurationTableDataSet> configs = new ArrayList<>();
        for(ConfigurationTableDefinition definition : definitions){
            ConfigurationTableDataSet config = new ConfigurationTableDataSet();
            config.setCode(definition.getCode()).setName(definition.getName()).setDescription(definition.getDescription())
                    .setHidden(definition.getHidden()).setMultiRow(definition.getMultiRow()).setOrder(definition.getOrder());
            // 添加Schema字段定义
            ds = new DataSchemaDefinition();
            for (FieldDefinition field : definition.getItems()) {
                ds.addFieldDefinition(field);
            }
            config.setSchema(ds);
            configs.add(config);
        }

        return BasicArray.convertFromObject(configs, DataType.DATASET, ConfigurationTableDataSet.class);
    }
}