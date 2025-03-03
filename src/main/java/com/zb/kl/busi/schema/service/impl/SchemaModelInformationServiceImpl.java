package com.zb.kl.busi.schema.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import com.norinrd.interfaces.api.CommonInterface;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.aspectmodel.entity.*;
import com.zb.kl.busi.aspectmodel.service.IAspectModelTypeService;
import com.zb.kl.busi.schema.dto.SchemaModelCmd;
import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import com.zb.kl.busi.schema.mapper.SchemaModelInformationMapper;
import com.zb.kl.busi.schema.service.ISchemaModelInformationService;
import com.zb.kl.busi.schema.service.ISchemaModelPropertyService;
import com.zb.kl.busi.schema.vo.SchemaModelInformationVo;
import com.zb.kl.busi.table.entity.TableModelInformation;
import com.zb.kl.busi.table.entity.TableModelProperty;
import com.zb.kl.busi.table.entity.TableModelService;
import com.zb.kl.busi.table.entity.TableModelServiceParam;
import com.zb.kl.busi.table.vo.TableModelInformationVo;
import com.zb.kl.client.BuilderAspectsClient;
import com.zb.kl.common.*;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.collections.ExtraInfoCollection;
import com.zb.kl.kldtmetadata.types.constants.ExtraInfos;
import com.zb.kl.util.Const;
import com.zb.kl.util.HttpUtil;
import com.zb.kl.util.UuidUtil;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 自定义模型列表 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:22:05
 */
@Slf4j
@Service
@Transactional
public class SchemaModelInformationServiceImpl extends ServiceImpl<SchemaModelInformationMapper, SchemaModelInformation> implements ISchemaModelInformationService {

    @Autowired
    private ObjectMapper objectMapper;
    @Resource
    private ISchemaModelPropertyService propertyService;
    @Resource
    private HttpUtil httpUtil;

    @Resource
    private Constants constants;
    @Resource
    private BuilderAspectsClient aspectsClient;
    @Resource
    private CommonInterface commonInterface;
    @Resource
    private IAspectModelTypeService aspectModelTypeService;

    @Override
    public APIResponse<List<SchemaModelInformation>> getSchemaModelInformationList(SchemaModelInformation schemaModelInformation) {
        APIResponse<List<SchemaModelInformation>> response = new APIResponse<>();
        try {
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationList,自定义模型列表查询列表的请求参数为:{}", JSONObject.toJSONString(schemaModelInformation));
            List<SchemaModelInformation> list = new ArrayList<>();
            if (ObjectUtil.isNotEmpty(schemaModelInformation)) {
                Map<String, Object> map = objectMapper.convertValue(schemaModelInformation, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response = APIResponse.success(list);
            }
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationList,自定义模型列表查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("SchemaModelInformationServiceImpl.getSchemaModelInformationList,自定义模型列表查询列表异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<SchemaModelInformation>> getSchemaModelInformationPageList(SchemaModelInformationVo schemaModelInformation) {
        APIResponse<PageInfo<SchemaModelInformation>> response = new APIResponse<>();
        try {
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationPageList,自定义模型列表分页查询列表的请求参数为:{}", JSONObject.toJSONString(schemaModelInformation));
            if (ObjectUtil.isNotEmpty(schemaModelInformation)) {
                QueryWrapper<SchemaModelInformation> qw = new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(schemaModelInformation, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current = StrUtil.isNotBlank(current) ? current : Constent.PAGE_NO;
                String size = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_SIZE_KEY);
                size = StrUtil.isNotBlank(size) ? size : Constent.PAGE_SIZE;
                Long pageNo = Long.parseLong(current); //开始页
                Long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue()) && !v.getKey().equals(Constent.PAGE_NO_KEY) && !v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                String search = null;
                for(Map.Entry<String,Object> mp:columnMap.entrySet()){
                    String key = mp.getKey();
                    Object value= mp.getValue();
                    if(ObjectUtil.isNotEmpty(value)){
                        if ("name".equals(key) || "code".equals(key)) {
                            if ("name".equals(key)) {
                                search = String.valueOf(value);
                            }
                        } else {
                            qw.eq(key,value);
                        }
                    }
                }
                if (StrUtil.isNotEmpty(search)) {
                    String finalSearch = search;
                    qw.and(w -> {
                        w.like("name", finalSearch).or();
                        w.like("code", finalSearch);
                    });
                }
                qw.eq("personal", false);
                qw.orderByDesc("create_time");
                IPage<SchemaModelInformation> page = new Page<>(pageNo, pageSize);
                IPage<SchemaModelInformation> pageInfo = this.page(page, qw);
                PageInfo<SchemaModelInformation> result = PageInfo.page(pageInfo);
                response = APIResponse.success(result);
            }
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationPageList,自定义模型列表分页查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("SchemaModelInformationServiceImpl.getSchemaModelInformationPageList,自定义模型列表分页查询列表的异常:{}", e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<SchemaModelCmd> getSchemaModelInformationDetailById(String id) {
        APIResponse<SchemaModelCmd> response = new APIResponse<>();
        try {
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationDetailById,自定义模型列表的详情的请求参数id为:{}", id);
            SchemaModelCmd schemaModelInformationVo = new SchemaModelCmd();
            if (StrUtil.isNotBlank(id)) {
                SchemaModelInformation schemaModelInformation = this.getById(id);
                schemaModelInformationVo = JSONObject.parseObject(JSONObject.toJSONString(schemaModelInformation), SchemaModelCmd.class);
                LambdaQueryWrapper<SchemaModelProperty> propWrapper = new LambdaQueryWrapper<>();
                propWrapper.eq(SchemaModelProperty::getModelId, schemaModelInformationVo.getId());
                List<SchemaModelProperty> list = propertyService.list(propWrapper);
                schemaModelInformationVo.setPropertyList(list);
                // 添加分类名称 用于回显
                if (StrUtil.isNotEmpty(schemaModelInformationVo.getCategoryId())) {
                    AspectModelType aspectModelType = aspectModelTypeService.getById(schemaModelInformationVo.getCategoryId());
                    schemaModelInformationVo.setCategoryName(aspectModelType.getName());
                }
            }
            response = APIResponse.success(schemaModelInformationVo);
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationDetailById,自定义模型列表的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("SchemaModelInformationServiceImpl.getSchemaModelInformationDetailById,自定义模型列表的详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<Object> release(String id) {
        log.info("SchemaModelInformationServiceImpl.release:数据模型(DataSchema)发布:id:{}", id);
        if (StrUtil.isEmpty(id)) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "发布的模型id不能为空！");
        }
        BaseModelDefinition definition = this.definitionGen(id);
        if (definition == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), String.format("发布失败！该模型id[%s]对应的数据模型(DataSchema)源数据不存在！", id));
        }
        String modelJson = JSON.toJSONString(definition, SerializerFeature.DisableCircularReferenceDetect);
        log.info("SchemaModelInformationServiceImpl.release:数据模型(DataSchema)完整定义发布:modelJson:{}", modelJson);
        APIResponse<Object> releaseResp = aspectsClient.release(modelJson);
        log.info("SchemaModelInformationServiceImpl.release:数据模型(DataSchema)发布结果:{}", JSON.toJSONString(releaseResp));
        return releaseResp;
    }

    public JSONObject definitionGenOriginalByCode(String code) {
        LambdaQueryWrapper<SchemaModelInformation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SchemaModelInformation::getCode, code);
        SchemaModelInformation m = this.getOne(wrapper);
        return m == null ? null : definitionGenOriginal(m.getId());
    }

    public JSONObject definitionGenOriginal(String id) {
        // ---孪生体模型发布---
        log.info("SchemaModelInformationServiceImpl.definitionOriginal:数据模型定义:id:{}", id);
        JSONObject modelObj = new JSONObject();
        // 孪生体模型基础信息
        SchemaModelInformation modelInformation = this.getById(id);
        if (modelInformation == null) {
            return null;
        }
        // 模型基础信息
        modelObj.put("base", modelInformation);

        // 孪生体模型属性、孪生体模型属性绑定
        List<SchemaModelProperty> propertyList = propertyService.listByModelId(modelInformation.getId());
        modelObj.put("properties", propertyList);
        // 分类
        if (StrUtil.isNotEmpty(modelInformation.getCategoryId())) {
            AspectModelType aspectModelType = aspectModelTypeService.getById(modelInformation.getCategoryId());
            modelObj.put("category", aspectModelType);
        }
        return modelObj;
    }

    /**
     * 自定义的原始模型定义的解析方法
     * @param modelContent 自定义的原始模型定义
     * @return 模型
     */
    public SchemaModelInformation definitionGenOriginalResolve(String modelContent) {
        // ---解析自定义的原始模型定义---
        log.info("SchemaModelInformationServiceImpl.definitionGenOriginalResolve:数据模型内容::modelContent::{}", modelContent);
        JSONObject customDefinitionObj = JSON.parseObject(modelContent);
        JSONObject baseObj = customDefinitionObj.getJSONObject("base");
        SchemaModelInformation tempModelInformation = baseObj.toJavaObject(SchemaModelInformation.class);
        JSONObject originalDefObj = this.definitionGenOriginalByCode(tempModelInformation.getCode());
        if (originalDefObj == null) {
            // 若当前模型存在分类，则保存并关联分类
            JSONObject categoryObj = customDefinitionObj.getJSONObject("category");
            AspectModelType realAspectModelType = null;
            AspectModelType tempAspectModelType = null;
            if (categoryObj != null) {
                tempAspectModelType = categoryObj.toJavaObject(AspectModelType.class);
                LambdaQueryWrapper<AspectModelType> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(AspectModelType::getName, tempAspectModelType.getName());
                wrapper.eq(AspectModelType::getAspectModelType, tempAspectModelType.getAspectModelType());
                List<AspectModelType> aspectModelTypeList = aspectModelTypeService.list(wrapper);
                if (!aspectModelTypeList.isEmpty()) {
                    realAspectModelType = aspectModelTypeList.get(0);
                } else {
                    tempAspectModelType.setCreateTime(LocalDateTime.now());
                    tempAspectModelType.setUpdateTime(LocalDateTime.now());
                    tempAspectModelType.setCreateUserId(commonInterface.getUserId());
                    tempAspectModelType.setUpdateUserId(commonInterface.getUserId());
                    aspectModelTypeService.save(tempAspectModelType);
                }
            }

            // 保存模型主体
            String tempModelId = IdUtil.simpleUUID();
            tempModelInformation.setCreateTime(LocalDateTime.now());
            tempModelInformation.setUpdateTime(LocalDateTime.now());
            tempModelInformation.setId(tempModelId);
            tempModelInformation.setCreatorId(commonInterface.getUserId());
            tempModelInformation.setUpdaterId(commonInterface.getUserId());
            if (categoryObj != null) {
                tempModelInformation.setCategoryId(realAspectModelType != null ? realAspectModelType.getId() : tempAspectModelType.getId());
            }
            this.save(tempModelInformation);
            // 保存模型属性
            JSONArray propertiesArr = customDefinitionObj.getJSONArray("properties");
            List<SchemaModelProperty> tempModelProperty = propertiesArr.toJavaList(SchemaModelProperty.class);
            tempModelProperty.forEach(e -> {
                e.setModelId(tempModelId);
                e.setCreateTime(LocalDateTime.now());
                e.setUpdateTime(LocalDateTime.now());
                e.setCreatorId(commonInterface.getUserId());
                e.setUpdaterId(commonInterface.getUserId());
                propertyService.save(e);
            });
        }
        return tempModelInformation;
    }

    @Override
    public BaseModelDefinition definitionGen(String id) {
        log.info("SchemaModelInformationServiceImpl.definitionGen::数据模型(DataSchema)定义:id:{}", id);
        AspectDefinition definition = new AspectDefinition();
        // 数据表模型基础信息
        SchemaModelInformation modelInformation = this.getById(id);
        if (modelInformation == null) {
            return null;
        }
        definition.setId(modelInformation.getId());
        definition.setName(modelInformation.getName());
        definition.setCode(modelInformation.getCode());
        definition.setDescription(modelInformation.getDescription());
        definition.setModelType(ModelType.AspectModel);
        definition.setOriginType(OriginType.UserDef);
        definition.setCreateTime(modelInformation.getCreateTime());
        definition.setUpdateTime(modelInformation.getUpdateTime());
        definition.setCategory(AspectType.DATA_SCHEMA.getName());
        // 数据表模型属性、孪生体模型属性绑定
        List<PropertyDefinition> propertyDefinitionList = new ArrayList<>();
        List<SchemaModelProperty> propertyList = propertyService.listByModelId(modelInformation.getId());
        for (SchemaModelProperty modelProperty : propertyList) {
            PropertyDefinition propertyDefinition = new PropertyDefinition();
            propertyDefinition.setId(modelProperty.getId());
            propertyDefinition.setName(modelProperty.getName());
            propertyDefinition.setCode(modelProperty.getCode());
            propertyDefinition.setDescription(modelProperty.getDescription());
            propertyDefinition.setCreateTime(modelProperty.getCreateTime());
            propertyDefinition.setUpdateTime(modelProperty.getUpdateTime());
            propertyDefinition.setDataType(modelProperty.getDataType());
            propertyDefinition.setSourceType(OriginType.UserDef.name());
            propertyDefinition.setSourceCode(definition.getCode());
            if (StrUtil.isNotEmpty(modelProperty.getExtraInfo())) {
                JSONObject extraObj = JSON.parseObject(modelProperty.getExtraInfo());
                Boolean isLogged = extraObj.getBoolean(ExtraInfos.EXTRA_INFO_ISLOGGED);
                if (isLogged != null) {
                    propertyDefinition.setIsLogged(isLogged);
                }
                Boolean isPersistent = extraObj.getBoolean(ExtraInfos.EXTRA_INFO_ISPERSISTENT);
                if (isPersistent != null) {
                    propertyDefinition.setIsPersistent(isPersistent);
                }
                propertyDefinition.setExtraInfos(new TreeMap<>(extraObj));
            }
            propertyDefinition.setOrder(modelProperty.getOrdinal());
            propertyDefinitionList.add(propertyDefinition);
        }
        definition.setProperties(propertyDefinitionList);
        return definition;
    }

    @Override
    public APIResponse<Object> saveOrUpdateSchemaModelInformation(SchemaModelCmd modelInformationVo) {
        APIResponse<Object> response = APIResponse.failure();
        try {
            log.info("SchemaModelInformationServiceImpl.saveOrUpdateSchemaModelInformation, 数据模型（DataSchema）新增或修改的请求参数为:{}", JSONObject.toJSONString(modelInformationVo));
            APIResponse<Object> checkResponse = checkModelInformation(modelInformationVo);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), checkResponse.getCode())) {
                return checkResponse;
            }
            // 模型属性保存
            if(StrUtil.isNotBlank(modelInformationVo.getId())){
                modelInformationVo.setUpdaterId(commonInterface.getUserId());
                modelInformationVo.setUpdateTime(LocalDateTime.now());
            }else {
                modelInformationVo.setId(IdUtil.simpleUUID());
//                modelInformationVo.setDeleted(false);
                modelInformationVo.setCreatorId(commonInterface.getUserId());
                modelInformationVo.setUpdaterId(commonInterface.getUserId());
                modelInformationVo.setCreateTime(LocalDateTime.now());
                modelInformationVo.setUpdateTime(LocalDateTime.now());
            }
            boolean flag = this.saveOrUpdate(modelInformationVo);
            if(flag){
                response= APIResponse.success(0,"成功!", modelInformationVo.getId());
                if (CollectionUtil.isNotEmpty(modelInformationVo.getPropertyList())) {
                    for (SchemaModelProperty property : modelInformationVo.getPropertyList()) {
                        property.setModelId(modelInformationVo.getId());
                        property.setId(null);
                    }
                    // 先删除上一次的属性
                    propertyService.deleteByModelId(modelInformationVo.getId());
                    APIResponse<Object> propResponse = propertyService.saveOrUpdateSchemaModelPropertyList(modelInformationVo.getPropertyList());
                    if (!Objects.equals(ResponseCode.SUCCESS.getCode(), propResponse.getCode())) {
                        throw new GlobalException("数据模型(DataSchema)属性列表保存失败！");
                    }
                }
            }else {
                response=APIResponse.failure(1,"失败!");
            }
            log.info("SchemaModelInformationServiceImpl.saveOrUpdateSchemaModelInformation, 数据模型（DataSchema）新增或修改的响应结果为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("SchemaModelInformationServiceImpl.saveOrUpdateSchemaModelInformation, 数据模型（DataSchema）新增或修改的异常:{}", e.getMessage());
            throw new GlobalException(e.getMessage());
        }
        return response;
    }

    private APIResponse<Object> checkModelInformation(SchemaModelCmd modelInformationVo) {
        // 检查code是否填写
        if (StrUtil.isEmpty(modelInformationVo.getCode())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]缺失！");
        }
        if (StrUtil.isEmpty(modelInformationVo.getId())) {
            // 检查code是否重复
            LambdaQueryWrapper<SchemaModelInformation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SchemaModelInformation::getCode, modelInformationVo.getCode());
            List<SchemaModelInformation> list = this.list(wrapper);
            if (!list.isEmpty()){
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code:" + modelInformationVo.getCode() + "]已存在！");
            }
            // 检查名称是否重复
            LambdaQueryWrapper<SchemaModelInformation> nameWrapper = new LambdaQueryWrapper<>();
            nameWrapper.eq(SchemaModelInformation::getName, modelInformationVo.getName());
            List<SchemaModelInformation> nameList = this.list(nameWrapper);
            if (StrUtil.isEmpty(modelInformationVo.getId()) && !nameList.isEmpty()) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，名称[name:" + modelInformationVo.getName() + "]已存在！");
            }
        } else {
            LambdaQueryWrapper<SchemaModelInformation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SchemaModelInformation::getId, modelInformationVo.getId());
            List<SchemaModelInformation> list = this.list(wrapper);
            if (list.isEmpty()) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，该模型[id:" + modelInformationVo.getId() + "]不存在！");
            }
            // 检查code是否重复
            LambdaQueryWrapper<SchemaModelInformation> codeWrapper = new LambdaQueryWrapper<>();
            codeWrapper.eq(SchemaModelInformation::getCode, modelInformationVo.getCode());
            List<SchemaModelInformation> codeList = this.list(codeWrapper);
            if (codeList.size() > 1){
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code:" + modelInformationVo.getCode() + "]已存在！");
            }
            // 检查名称是否重复
            LambdaQueryWrapper<SchemaModelInformation> nameWrapper = new LambdaQueryWrapper<>();
            nameWrapper.eq(SchemaModelInformation::getName, modelInformationVo.getName());
            List<SchemaModelInformation> nameList = this.list(nameWrapper);
            if (nameList.size() > 1) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，名称[name:" + modelInformationVo.getName() + "]已存在！");
            }
        }
        return APIResponse.success();
    }

    @Deprecated
//    @Override
    public APIResponse<Object> saveOrUpdateSchemaModelInformation2(SchemaModelCmd cmd) {
        APIResponse<Object> response = APIResponse.failure();
        try {
            log.info("SchemaModelInformationServiceImpl.saveOrUpdateSchemaModelInformation,自定义模型列表新增或者修改的请求参数为:{}", JSONObject.toJSONString(cmd));
            if (cmd == null) {
                response = APIResponse.failure(ResponseCode.FAILED.getCode(), "DataSchema类型[dataSchema]不能为空！");
                throw new NullPointerException("DataSchema is null.");
            }
            SchemaModelInformation schemaModelInformation = null;
            schemaModelInformation = (SchemaModelInformation) cmd;
            if (!ModelType.DataSchema.equals(cmd.getModelType())) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "请传入正确的模型类型！");
            }
            if (ObjectUtil.isNotEmpty(schemaModelInformation)) {
                String modelId = schemaModelInformation.getId();
                if (StrUtil.isNotBlank(modelId)) {
                    String code = schemaModelInformation.getCode();
                    LambdaQueryWrapper<SchemaModelInformation> qw = new LambdaQueryWrapper<>();
                    qw.eq(SchemaModelInformation::getCode, code);
                    //判断编码是否重复
                    List<SchemaModelInformation> list = this.list(qw);
                    if (CollectionUtils.isEmpty(list)) {
                        response = APIResponse.failure(1, "数据模型唯一id[" + modelId + "]数据不存在!");
                    } else if (list.size() > 1) {
                        response = APIResponse.failure(1, "数据模型编码code[" + code + "]已经存在,请重新输入!!");
                    } else {
//                        schemaModelInformation.setId(IdUtil.simpleUUID());
                        schemaModelInformation.setUpdateTime(LocalDateTime.now());
                        if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                            schemaModelInformation.setUpdaterId(commonInterface.getUserId());
                        }

                        boolean flag = this.saveOrUpdate(schemaModelInformation);
                        if (flag) {
                            //操作属性的新增和修改
                            operateProperty2(cmd.getPropertyList(), modelId);
                            response = APIResponse.success(0, "更新成功!", schemaModelInformation.getId());
//                            //保存时同步更新模型状态
//                            APIResponse<Object> releaseResponse = modelPublishOperate(modelId);
//                            if (!ResponseCode.SUCCESS.getCode().equals(releaseResponse.getCode())) {
//                                throw new GlobalException(releaseResponse.getMsg());
//                            }
                        } else {
                            response = APIResponse.failure(1, "更新失败!");
                        }
                    }
                } else {
                    String code = schemaModelInformation.getCode();
                    LambdaQueryWrapper<SchemaModelInformation> qw = new LambdaQueryWrapper<>();
                    qw.eq(SchemaModelInformation::getCode, code);
                    //判断编码是否重复
                    List<SchemaModelInformation> list = this.list(qw);
                    if (!CollectionUtils.isEmpty(list)) {
                        response = APIResponse.failure(1, "数据模型编码[" + code + "]已经存在,请重新输入!");
                    } else {
                        modelId = IdUtil.simpleUUID();
                        schemaModelInformation.setId(modelId);
                        schemaModelInformation.setCreateTime(LocalDateTime.now());
                        schemaModelInformation.setUpdateTime(LocalDateTime.now());
                        if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                            schemaModelInformation.setCreatorId(commonInterface.getUserId());
                            schemaModelInformation.setUpdaterId(commonInterface.getUserId());
                        }
                        boolean flag = this.saveOrUpdate(schemaModelInformation);
                        if (flag) {
                            //操作属性的新增和修改
                            operateProperty2(cmd.getPropertyList(), modelId);
                            response = APIResponse.success(0, "新增成功!", schemaModelInformation.getId());
//                            //保存时同步更新模型状态
//                            APIResponse<Object> releaseResponse = modelPublishOperate(modelId);
//                            if (!ResponseCode.SUCCESS.getCode().equals(releaseResponse.getCode())) {
//                                throw new GlobalException(releaseResponse.getMsg());
//                            }
                        } else {
                            response = APIResponse.failure(1, "新增失败!");
                        }
                    }
                }
                log.info("SchemaModelInformationServiceImpl.saveOrUpdateSchemaModelInformation,自定义模型列表新增或者修改的响应参数为:{}", JSONObject.toJSONString(response));
            }
        } catch (Exception e) {
            log.error("SchemaModelInformationServiceImpl.saveOrUpdateSchemaModelInformation,自定义模型列表新增或者修改的异常:{}", e.getMessage());
            throw new GlobalException(e.getMessage());
        }
        return response;
    }

    @Deprecated
    public APIResponse<Object> operateProperty2(List<SchemaModelProperty> propertyList, String schemaId) {
        APIResponse<Object> response = new APIResponse<>();
        // 删除旧的数据模型属性项
        LambdaQueryWrapper<SchemaModelProperty> propWrapper = new LambdaQueryWrapper<>();
        propWrapper.eq(SchemaModelProperty::getModelId, schemaId);
        propertyService.remove(propWrapper);
        if(CollectionUtils.isNotEmpty(propertyList)){
            propertyList.forEach(prop ->{
                if(StringUtils.isEmpty(prop.getId())){
                    prop.setId(UuidUtil.getUuid());
                    prop.setCreateTime(LocalDateTime.now());
                    prop.setUpdateTime(LocalDateTime.now());
                    prop.setCreatorId(commonInterface.getUserId());
                    prop.setUpdaterId(commonInterface.getUserId());
                } else {
                    prop.setUpdateTime(LocalDateTime.now());
                    prop.setUpdaterId(commonInterface.getUserId());
                }
                prop.setModelId(schemaId);
            });
            boolean flag = propertyService.saveBatch(propertyList);
            if (flag) {
                response = APIResponse.success(0, "保存成功!", schemaId);
            } else {
                response = APIResponse.failure(1, "保存失败!");
            }
        }
        return response;
    }

    /**
     * 操作属性的新增和修改
     *
     * @param propertyList 模型属性
     * @param modelId 模型id
     */
    public APIResponse operateProperty(List<SchemaModelProperty> propertyList, String modelId) {
        APIResponse response = new APIResponse();
        //保存或者更新属性的信息
        if (!CollectionUtils.isEmpty(propertyList)) {
            List<SchemaModelProperty> list = propertyList.stream().map(schemaModelProperty -> {
                SchemaModelProperty amp = new SchemaModelProperty();
                String id = schemaModelProperty.getId();
                if (CharSequenceUtil.isNotBlank(id)) {
                    schemaModelProperty.setUpdateTime(LocalDateTime.now());
                    if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                        schemaModelProperty.setUpdaterId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                    }
                } else {
                    id = IdUtil.simpleUUID();
                    schemaModelProperty.setId(id);
                    schemaModelProperty.setModelId(modelId);
                    LocalDateTime localDateTime = LocalDateTime.now();
                    schemaModelProperty.setCreateTime(localDateTime);
                    schemaModelProperty.setUpdateTime(localDateTime);
                    if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                        schemaModelProperty.setCreatorId(commonInterface.getUserId());
                        schemaModelProperty.setUpdaterId(commonInterface.getUserId());
                    }
                }
                BeanUtils.copyProperties(schemaModelProperty, amp);
                return amp;
            }).collect(Collectors.toList());
            LambdaQueryWrapper<SchemaModelProperty> propertyWrapper = new LambdaQueryWrapper<>();
            propertyWrapper.eq(SchemaModelProperty::getModelId, modelId);
            List<SchemaModelProperty> oldPropertyList = propertyService.list(propertyWrapper);
            if (!org.springframework.util.CollectionUtils.isEmpty(list)) {
                List<String> oldPropIdList = oldPropertyList.stream().map(SchemaModelProperty::getId).toList();
                if (!oldPropIdList.isEmpty()) {
                    List<String> idList = list.stream().map(SchemaModelProperty::getId).toList();
                    List<String> collectIdList = oldPropIdList.stream().filter(e -> !idList.contains(e)).toList();
                    propertyService.removeBatchByIds(collectIdList);
                }
                boolean b = propertyService.saveOrUpdateBatch(list);
                if (b) {
                    response = APIResponse.success(0, "保存成功!", modelId);
                } else {
                    response = APIResponse.failure(1, "保存失败!");
                }
            }
        }

        return response;
    }

    @Override
    public APIResponse<Object> deleteSchemaModelInformation(String ids) {
        APIResponse<Object> response = new APIResponse<>();
        try {
            log.info("SchemaModelInformationServiceImpl.deleteSchemaModelInformation,自定义模型列表删除的请求参数为:{}", ids);
            if (StrUtil.isNotBlank(ids)) {
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if (flag) {
                    List<String> pIds = CharSequenceUtil.split(ids, ",");
                    LambdaUpdateWrapper<SchemaModelProperty> qw = new LambdaUpdateWrapper<>();
                    qw.in(SchemaModelProperty::getModelId, pIds);
                    propertyService.remove(qw); //批量删除属性信息
                    response = APIResponse.success(0, "删除成功!");
                    for (String dataSchemaId : idList) {
                        APIResponse<Object> deleteResponse = aspectsClient.delete(dataSchemaId);
                        if (!ResponseCode.SUCCESS.getCode().equals(deleteResponse.getCode())) {
                            throw new GlobalException(deleteResponse.getMsg());
                        }
                    }
                } else {
                    response = APIResponse.failure(1, "删除失败!");

                }
            }
            log.info("SchemaModelInformationServiceImpl.deleteSchemaModelInformation,自定义模型列表删除的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("SchemaModelInformationServiceImpl.deleteSchemaModelInformation,自定义模型列表删除异常:{}", e.getMessage());
            throw new GlobalException(e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<AspectDefinition> definitionDetailById(String id) {
        APIResponse<AspectDefinition> response = APIResponse.failure();
        try {
            AspectDefinition definition = aspectsClient.detail(id);
            response = APIResponse.success(definition);
        } catch (Exception e) {
            throw new GlobalException(ResponseCode.FAILED.getCode(), e.getMessage());
        }
        return response;
    }

    public APIResponse<Object> modelPublishOperate(String ids) {
        APIResponse<Object> response = APIResponse.failure();
        try {
            log.info("SchemaModelInformationServiceImpl.modelPublishOperate,自定义模型列表发布或者撤回的请求参数ids为:{}", ids);
            if (CharSequenceUtil.isNotBlank(ids)) {
                List<AspectDefinition> definitionList = new ArrayList<>();
                List<String> idList = CharSequenceUtil.split(ids, ",");

                for (String id : idList) {
                    AspectDefinition definition = new DataSchemaDefinition();
                    //组合元数据的模型定义对象
                    definition = modelCombination(id);
                    if (ObjectUtil.isNotEmpty(definition)) {
                        definitionList.add(definition);
                    }
                }
                //调用模型定义的接口
                if (!CollectionUtils.isEmpty(definitionList)) {
                    AspectDefinition v = definitionList.get(0);
                    //TODO 调用模型定义的接口 新接口开发中。。。
                    response = aspectsClient.release(JSON.toJSONString(v));
                    if (!ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
                        throw new GlobalException(response.getMsg());
                    }
                    log.info("SchemaModelInformationServiceImpl.modelPublishOperate,调用模型定义接口成功!!");
                    response = APIResponse.success();
                }
            }
            log.info("SchemaModelInformationServiceImpl.modelPublishOperate,自定义模型列表发布或者撤回的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            throw new GlobalException(e.getMessage());
        }
        return response;
    }


    /**
     * 模型组合
     *
     * @param id 模型定义的主键id
     * @return
     */
    public AspectDefinition modelCombination(String id) {
        AspectDefinition definition = new AspectDefinition();
        if (CharSequenceUtil.isNotBlank(id)) {
            /*自定义模型基本信息*/
            getModelInformation(id, definition);
            /*自定义模型属性信息*/
            getModelProperty(id, definition);
        }

        return definition;
    }

    /**
     * 自定义模型基本信息
     */
    private void getModelInformation(String id, AspectDefinition definition) {
        SchemaModelInformation information = this.getById(id);  //获取模型定义的基本信息

        if (ObjectUtil.isNotEmpty(information)) {
            definition.setId(id);
            definition.setCode(information.getCode()); // 编码
            definition.setName(information.getName());
            definition.setDescription(information.getDescription());
            definition.setModelType(ModelType.AspectModel);
            definition.setCategory(AspectType.DATA_SCHEMA.getName());
            definition.setOriginType(OriginType.UserDef);

        }
    }

    /**
     * 自定义模型属性
     */
    private void getModelProperty(String id, AspectDefinition definition) {
        LambdaQueryWrapper<SchemaModelProperty> qw = new LambdaQueryWrapper<>();
        qw.eq(SchemaModelProperty::getModelId, id);
        qw.orderByAsc(SchemaModelProperty::getOrdinal);
        List<SchemaModelProperty> list = propertyService.list(qw);   //获取属性定义的列表
        //属性定义列表
        if (!CollectionUtils.isEmpty(list)) {
            List<PropertyDefinition> fieldDefinitions = list.stream().filter(ObjectUtil::isNotEmpty).map(v -> {
                PropertyDefinition pro = new PropertyDefinition();
                String dataType = v.getDataType();
                pro.setCode(v.getCode());
                pro.setName(v.getName());
                pro.setDescription(v.getDescription());
                pro.setDataType(dataType);
                pro.setOrder(v.getOrdinal());
                pro.setIsLocalOnly(false);
                boolean isLogged = Const.ENABLED.equals(v.getStoreHistoricalData());
                pro.setIsLogged(isLogged);
                boolean isPersistent = Const.ENABLED.equals(v.getPersistence());
                pro.setIsPersistent(isPersistent);
                pro.setIsReadOnly(false);
                pro.setIsPrivate(false);

                //拓展信息的对象 去掉长度解析
                Map<String, Object> extraInfoMap = Maps.newHashMap();
                Object dataLength;
                if (null != (dataLength = (v.getDataLength())) && CharSequenceUtil.isNumeric(Convert.toStr(dataLength))) {
                    extraInfoMap.put("maxLength",Integer.parseInt(Convert.toStr(dataLength)));
                }
                if (StrUtil.isNotEmpty(v.getExtraInfo())) {
                    JSONObject extraInfoObj = JSONObject.parseObject(v.getExtraInfo());
                    if (DataType.ENUM.friendlyName().equals(v.getDataType()) || DataType.ENUM_ARRAY.friendlyName().equals(v.getDataType())) {
                        String enumOptions = extraInfoObj.getString(ExtraInfos.EXTRA_INFO_ENUMOPTIONS);
                        if (StrUtil.isNotEmpty(enumOptions)) {
                            extraInfoMap.put(ExtraInfos.EXTRA_INFO_ENUMOPTIONS, enumOptions);
                        }
                    }
                }

                pro.setExtraInfos(extraInfoMap);
                pro.setExtraInfoCollection(new ExtraInfoCollection());
                return pro;
            }).collect(Collectors.toList());

            definition.setProperties(fieldDefinitions); //设置属性定义列表
        }
    }

    /**
     * 调用模型定义的接口
     *
     * @param dataSchemaDefinition 模型定义的对象
     */
    private boolean invokeModelInterface(DataSchemaDefinition dataSchemaDefinition) {
        boolean modelFlag = false;
        try {
            log.info("最终提供给模型定义的json:{}", objectMapper.writeValueAsString(dataSchemaDefinition));
            Map<String, Object> param = this.objectMapper.convertValue(dataSchemaDefinition, Map.class);
            // 调用模型定义的接口
            String result = httpUtil.httpclient().postJSON(constants.modelDefinetionUrl, param);
            if (CharSequenceUtil.isNotBlank(result)) {
                JSONObject responseJson = JSON.parseObject(result);

                String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg"); //调用响应消息
                String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code"); //调用响应码
                if (ObjectUtil.isEmpty(responseJson) || !invokeResCode.equals("0")) {
                    modelFlag = false;
                    log.error("调用接口失败!返回标识为:{},响应码为:{},错误原因为:{}", modelFlag, invokeResCode, invokeResMsg);
                } else {
                    modelFlag = true;
                    log.info("调用模型定义的接口成功!返回标识为:{},响应码为:{},原因为:{}", modelFlag, invokeResCode, invokeResMsg);
                }
            }
        } catch (Exception e) {
            modelFlag = false;
            log.error("调用模型定义的接口失败，失败原因为:{}", e);
        }
        return modelFlag;
    }

}