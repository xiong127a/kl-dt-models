package com.zb.kl.busi.llm.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.aspectmodel.entity.AspectModelType;
import com.zb.kl.busi.aspectmodel.service.IAspectModelTypeService;
import com.zb.kl.busi.llm.entity.LlmModelInformation;
import com.zb.kl.busi.llm.entity.LlmModelProperty;
import com.zb.kl.busi.llm.entity.LlmModelService;
import com.zb.kl.busi.llm.entity.LlmModelServiceParam;
import com.zb.kl.busi.llm.service.ILlmModelPropertyService;
import com.zb.kl.busi.llm.service.ILlmModelServiceParamService;
import com.zb.kl.busi.llm.service.ILlmModelServiceService;
import com.zb.kl.busi.llm.vo.LlmModelInformationVo;
import com.zb.kl.busi.llm.mapper.LlmModelInformationMapper;
import com.zb.kl.busi.llm.service.ILlmModelInformationService;
import com.zb.kl.busi.model.entity.ModelCommonEntity;
import com.zb.kl.busi.table.entity.TableModelInformation;
import com.zb.kl.busi.table.entity.TableModelProperty;
import com.zb.kl.busi.table.entity.TableModelService;
import com.zb.kl.busi.table.entity.TableModelServiceParam;
import com.zb.kl.busi.table.service.ITableModelPropertyService;
import com.zb.kl.busi.table.service.ITableModelServiceParamService;
import com.zb.kl.busi.table.service.ITableModelServiceService;
import com.zb.kl.busi.table.vo.TableModelInformationVo;
import com.zb.kl.client.BuilderAspectsClient;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.constants.ExtraInfos;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.excelOperate.ExcelOperateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;

/**
 * <p>
 * LLM数字模型主体 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:43:59
 */
@Slf4j
@Service
@Transactional
public class LlmModelInformationServiceImpl extends ServiceImpl<LlmModelInformationMapper, LlmModelInformation> implements ILlmModelInformationService {

    @Autowired
    private ObjectMapper objectMapper;
    @Resource
    private CommonInterface commonInterface;
    @Resource
    private ILlmModelPropertyService propertyService;
    @Resource
    private ILlmModelServiceService serviceService;
    @Resource
    private ILlmModelServiceParamService serviceParamService;
    @Resource
    private IAspectModelTypeService aspectModelTypeService;
    @Resource
    private BuilderAspectsClient aspectsClient;

    @Override
    public APIResponse<List<LlmModelInformation>> getList(LlmModelInformation llmModelInformation){
        APIResponse<List<LlmModelInformation>> response=new APIResponse<>();
        try{
            log.info("LlmModelInformationServiceImpl.getList,列表接口请求参数为:{}",JSONObject.toJSONString(llmModelInformation));
            List<LlmModelInformation> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(llmModelInformation)){
                Map<String, Object> map = objectMapper.convertValue(llmModelInformation, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("LlmModelInformationServiceImpl.getList,列表接口响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("LlmModelInformationServiceImpl.getList,列表接口异常:",e);
            throw new GlobalException("列表查询失败！");
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<LlmModelInformation>> getPage(LlmModelInformationVo llmModelInformation){
        APIResponse<PageInfo<LlmModelInformation>> response=new APIResponse<>();
        try{
            log.info("LlmModelInformationServiceImpl.getPage,列表（分页）接口请求参数为:{}",JSONObject.toJSONString(llmModelInformation));
            if(ObjectUtil.isNotEmpty(llmModelInformation)){
                QueryWrapper<LlmModelInformation> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(llmModelInformation, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current=StrUtil.isNotBlank(current)?current: Constent.PAGE_NO;
                String size=GetDataByObjectUtill.getStringToObject(map,Constent.PAGE_SIZE_KEY);
                size=StrUtil.isNotBlank(size)?size:Constent.PAGE_SIZE;
                Long pageNo = Long.parseLong(current); //开始页
                Long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())&&!v.getKey().equals(Constent.PAGE_NO_KEY)&&!v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
//                for(Map.Entry<String,Object> mp:columnMap.entrySet()){
//                    String key = mp.getKey();
//                    Object value= mp.getValue();
//                    if(ObjectUtil.isNotEmpty(value)){
//                        qw.eq(key,value);
//                    }
//                }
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

                IPage<LlmModelInformation> page = new Page<>(pageNo, pageSize);
                IPage<LlmModelInformation> pageInfo = this.page(page, qw);
                PageInfo<LlmModelInformation> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("LlmModelInformationServiceImpl.getPage,列表（分页）接口响应结果为:{}", JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("LlmModelInformationServiceImpl.getPage,列表（分页）接口异常:{}", e.getMessage());
            throw new GlobalException("列表（分页）查询失败！");
        }
        return response;
    }

    @Override
    public APIResponse<LlmModelInformationVo> getDetailById(String id) {
        APIResponse<LlmModelInformationVo> response = new APIResponse<>();
        try {
            log.info("LlmModelInformationServiceImpl.getDetailById,详情（id）接口请求参数id为:{}", id);
            LlmModelInformationVo modelVo = null;
            if (StrUtil.isNotBlank(id)) {
                LlmModelInformation model = this.getById(id);
                if (model != null) {
                    modelVo = JSONObject.parseObject(JSON.toJSONString(model), LlmModelInformationVo.class);
                    List<LlmModelProperty> propertyList = propertyService.listByModelId(id);
                    modelVo.setPropertyList(propertyList);
                    // 添加分类名称 用于回显
                    if (StrUtil.isNotEmpty(modelVo.getCategoryId())) {
                        AspectModelType aspectModelType = aspectModelTypeService.getById(model.getCategoryId());
                        modelVo.setCategoryName(aspectModelType.getName());
                    }
                }
            }
            response = APIResponse.success(modelVo);
            log.info("LlmModelInformationServiceImpl.getDetailById,详情（id）接口响应结果为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("LlmModelInformationServiceImpl.getDetailById,详情（id）接口异常, 异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<Object> saveOrUpdate2(LlmModelInformationVo modelInformationVo){
        APIResponse<Object> response = APIResponse.failure();
        try{
            log.info("LlmModelInformationServiceImpl.saveOrUpdate2, 模型（LLM）保存或更新接口的请求参数为:{}",JSONObject.toJSONString(modelInformationVo));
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
                modelInformationVo.setDeleted(false);
                modelInformationVo.setCreatorId(commonInterface.getUserId());
                modelInformationVo.setUpdaterId(commonInterface.getUserId());
                modelInformationVo.setCreateTime(LocalDateTime.now());
                modelInformationVo.setUpdateTime(LocalDateTime.now());
                modelInformationVo.setModelType(ModelType.AspectModel.name());
                modelInformationVo.setAspectType(AspectType.LLM.getName());
            }
            boolean flag = this.saveOrUpdate(modelInformationVo);
            if(flag){
                response = APIResponse.success(0,"成功!", modelInformationVo.getId());
                if (CollectionUtil.isNotEmpty(modelInformationVo.getPropertyList())) {
                    for (LlmModelProperty property : modelInformationVo.getPropertyList()) {
                        property.setModelId(modelInformationVo.getId());
                        property.setId(null);
                    }
                    // 先删除上一次的属性
                    propertyService.deleteByModelId(modelInformationVo.getId());
                    APIResponse<Object> propResponse = propertyService.saveOrUpdateProperties(modelInformationVo.getPropertyList());
                    if (!Objects.equals(ResponseCode.SUCCESS.getCode(), propResponse.getCode())) {
                        throw new GlobalException("数据表模型(DataTable)属性列表保存失败！");
                    }
                }
            }else {
                response=APIResponse.failure(1,"失败!");
            }
            log.info("LlmModelInformationServiceImpl.saveOrUpdate2, 模型（LLM）保存或更新接口的响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("LlmModelInformationServiceImpl.saveOrUpdate2, 模型（LLM）保存或更新接口的异常:{}", e.getMessage());
            throw new GlobalException("模型（LLM）保存或更新失败！");
        }
        return response;
    }

    @Override
    public APIResponse<Object> deleteByIds(String ids) {
        APIResponse<Object> response = APIResponse.failure(1,"删除失败!");
        try{
            log.info("LlmModelInformationServiceImpl.deleteByIds, 模型（LLM）删除请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                // 需要删除属性、服务，且需调用构建服务删除孪生体
                for (String modelId : idList) {
                    if (StrUtil.isNotEmpty(modelId)) {
                        LlmModelInformation modelInformation = this.getById(modelId);
                        if (modelInformation == null) {
                            throw new GlobalException("当前模型id[" + modelId + "]不存在对应的LLM模型！请检查！");
                        }
                        // 删除模型属性
                        propertyService.deleteByModelId(modelId);
                        // 删除模型服务
                        serviceService.deleteByModelId(modelId);
                    }
                }

                // 调用构建服务删除
                for (String id : idList) {
                    APIResponse<Object> deleteResp = aspectsClient.delete(id);
                    if (!ResponseCode.SUCCESS.getCode().equals(deleteResp.getCode())) {
                        throw new GlobalException(deleteResp.getMsg());
                    }
                }
                // 删除模型基本信息
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response = APIResponse.success(0,"删除成功!", idList);
                }
            }
            log.info("LlmModelInformationServiceImpl.deleteByIds, 模型（LLM）删除响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("LlmModelInformationServiceImpl.deleteByIds, 模型（LLM）删除异常:{}", e.getMessage());
            throw new GlobalException(" 模型（LLM）删除失败！");
        }
        return response;
    }

    private APIResponse<Object> checkModelInformation(LlmModelInformationVo modelInformationVo) {
        // 检查code是否填写
        if (StrUtil.isEmpty(modelInformationVo.getCode())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]缺失！");
        }
        if (StrUtil.isEmpty(modelInformationVo.getId())) {
            // 检查code是否重复
            LambdaQueryWrapper<LlmModelInformation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(LlmModelInformation::getCode, modelInformationVo.getCode());
            List<LlmModelInformation> list = this.list(wrapper);
            if (!list.isEmpty()){
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code:" + modelInformationVo.getCode() + "]已存在！");
            }
            // 检查名称是否重复
            LambdaQueryWrapper<LlmModelInformation> nameWrapper = new LambdaQueryWrapper<>();
            nameWrapper.eq(LlmModelInformation::getName, modelInformationVo.getName());
            List<LlmModelInformation> nameList = this.list(nameWrapper);
            if (StrUtil.isEmpty(modelInformationVo.getId()) && !nameList.isEmpty()) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，名称[name:" + modelInformationVo.getName() + "]已存在！");
            }
        } else {
            LambdaQueryWrapper<LlmModelInformation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(LlmModelInformation::getId, modelInformationVo.getId());
            List<LlmModelInformation> list = this.list(wrapper);
            if (list.isEmpty()) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，该孪生体[id:" + modelInformationVo.getId() + "]不存在！");
            }
            // 检查code是否重复
            LambdaQueryWrapper<LlmModelInformation> codeWrapper = new LambdaQueryWrapper<>();
            codeWrapper.eq(LlmModelInformation::getCode, modelInformationVo.getCode());
            List<LlmModelInformation> codeList = this.list(codeWrapper);
            if (codeList.size() > 1){
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code:" + modelInformationVo.getCode() + "]已存在！");
            }
            // 检查名称是否重复
            LambdaQueryWrapper<LlmModelInformation> nameWrapper = new LambdaQueryWrapper<>();
            nameWrapper.eq(LlmModelInformation::getName, modelInformationVo.getName());
            List<LlmModelInformation> nameList = this.list(nameWrapper);
            if (nameList.size() > 1) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，名称[name:" + modelInformationVo.getName() + "]已存在！");
            }
        }
        return APIResponse.success();
    }

    @Override
    public APIResponse<BaseModelDefinition> definitionDetailById(String id) {
        APIResponse<BaseModelDefinition> response = new APIResponse<>();
        try {
            log.info("LlmModelInformationServiceImpl.definitionDetailById, 模型（LLM）的构建定义详情的请求参数id为:{}", id);
            AspectDefinition definition = aspectsClient.detail(id);
            response = APIResponse.success(definition);
            log.info("LlmModelInformationServiceImpl.definitionDetailById, 模型（LLM）的构建定义详情的请求结果为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("LlmModelInformationServiceImpl.definitionDetailById, 模型（LLM）的构建定义详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, "获取模型定义详情失败！");
        }
        return response;
    }

    @Override
    public APIResponse<BaseModelDefinition> definitionDetailByCode(String code) {
        APIResponse<BaseModelDefinition> response = new APIResponse<>();
        try {
            log.info("LlmModelInformationServiceImpl.definitionDetailByCode, 模型（LLM）的构建定义详情的请求参数code为:{}", code);
            AspectDefinition detail = aspectsClient.detailByCode(code);
            response = APIResponse.success(detail);
            log.info("LlmModelInformationServiceImpl.definitionDetailByCode, 模型（LLM）的构建定义详情的请求结果为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("LlmModelInformationServiceImpl.definitionDetailByCode, 模型（LLM）的构建定义详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, "获取模型定义详情失败！");
        }
        return response;
    }

    @Override
    public APIResponse<Object> release(String id) {
        log.info("LlmModelInformationServiceImpl.release:LLM模型发布:id:{}", id);
        if (StrUtil.isEmpty(id)) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "发布的模型id不能为空！");
        }
        BaseModelDefinition definition = this.definitionGen(id);
        if (definition == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), String.format("发布失败！该模型id[%s]对应的LLM模型源数据不存在！", id));
        }
        String modelJson = JSON.toJSONString(definition, SerializerFeature.DisableCircularReferenceDetect);
        log.info("LlmModelInformationServiceImpl.release:LLM模型完整定义发布:modelJson:{}", modelJson);
        APIResponse<Object> releaseResp = aspectsClient.release(modelJson);
        log.info("LlmModelInformationServiceImpl.release:LLM模型发布结果:{}", JSON.toJSONString(releaseResp));
        return releaseResp;
    }

    @Override
    public JSONObject definitionGenOriginalByCode(String code) {
        LambdaQueryWrapper<LlmModelInformation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LlmModelInformation::getCode, code);
        LlmModelInformation m = this.getOne(wrapper);
        return m == null ? null : definitionGenOriginal(m.getId());
    }

    @Override
    public JSONObject definitionGenOriginal(String id) {
        // ---LLM模型---
        log.info("LlmModelInformationServiceImpl.definitionOriginal:LLM模型自定义定义:id:{}", id);
        JSONObject modelObj = new JSONObject();
        // LLM模型基础信息
        LlmModelInformation modelInformation = this.getById(id);
        if (modelInformation == null) {
            return null;
        }
        // 模型基础信息
        modelObj.put("base", modelInformation);

        // 孪生体模型属性、孪生体模型属性绑定
        List<LlmModelProperty> propertyList = propertyService.listByModelId(modelInformation.getId());
        modelObj.put("properties", propertyList);

        // 孪生体模型服务、孪生体模型服务实现
        List<LlmModelService> modelServiceList = serviceService.listByModelId(modelInformation.getId());
        JSONArray serviceArr = new JSONArray();
        for (LlmModelService modelService : modelServiceList) {
            // 服务
            JSONObject serviceObj = new JSONObject();
            serviceObj.put("base", modelService);
            // 参数
            List<LlmModelServiceParam> modelServiceInfoList = serviceParamService.listByServiceId(modelService.getId());
            serviceObj.put("params", modelServiceInfoList);
            serviceArr.add(serviceObj);
        }
        modelObj.put("services", serviceArr);
        return modelObj;
    }

    @Override
    public LlmModelInformation definitionGenOriginalResolve(String modelContent) {
        // ---解析自定义的原始模型定义---
        log.info("LlmModelInformationServiceImpl.definitionGenOriginalResolve:LLM模型内容::modelContent::{}", modelContent);
        JSONObject customDefinitionObj = JSON.parseObject(modelContent);
        JSONObject baseObj = customDefinitionObj.getJSONObject("base");
        LlmModelInformation tempModelInformation = baseObj.toJavaObject(LlmModelInformation.class);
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
            List<LlmModelProperty> tempModelProperty = propertiesArr.toJavaList(LlmModelProperty.class);
            tempModelProperty.forEach(e -> {
                e.setModelId(tempModelId);
                e.setCreateTime(LocalDateTime.now());
                e.setUpdateTime(LocalDateTime.now());
                e.setCreatorId(commonInterface.getUserId());
                e.setUpdaterId(commonInterface.getUserId());
                propertyService.save(e);
            });
            // 保存模型服务
            JSONArray servicesArr = customDefinitionObj.getJSONArray("services");
            for (int i = 0; i < servicesArr.size(); i++) {
                JSONObject eleObj = servicesArr.getJSONObject(i);
                // 服务
                JSONObject serviceObj = eleObj.getJSONObject("base");
                LlmModelService tempModelService = serviceObj.toJavaObject(LlmModelService.class);
                String tempServiceId = IdUtil.simpleUUID();
                tempModelService.setId(tempServiceId);
                tempModelService.setModelId(tempModelId);
                tempModelService.setCreatorId(commonInterface.getUserId());
                tempModelService.setUpdaterId(commonInterface.getUserId());
                serviceService.save(tempModelService);
                // 参数
                JSONArray serviceParamsArr = eleObj.getJSONArray("params");
                List<LlmModelServiceParam> tempModelServiceParamList = serviceParamsArr.toJavaList(LlmModelServiceParam.class);
                tempModelServiceParamList.forEach(e -> {
                    e.setId(IdUtil.simpleUUID());
                    e.setCreateTime(LocalDateTime.now());
                    e.setUpdateTime(LocalDateTime.now());
                    e.setServiceId(tempServiceId);
                    e.setCreatorId(commonInterface.getUserId());
                    e.setUpdaterId(commonInterface.getUserId());
                    serviceParamService.save(e);
                });
            }
        }
        return tempModelInformation;
    }

    @Override
    public BaseModelDefinition definitionGen(String id) {
        log.info("LlmModelInformationServiceImpl.definitionGen::数据表模型定义:id:{}", id);
        AspectDefinition definition = new AspectDefinition();
        // 数据表模型基础信息
        LlmModelInformation modelInformation = this.getById(id);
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
        definition.setCategory(AspectType.LLM.getName());
        LLMType llmType;
        try {
            llmType = LLMType.valueOf(modelInformation.getLlmType());
        } catch (Exception e) {
            return null;
        }
        definition.setLlmType(llmType);
        // 模型属性
        List<PropertyDefinition> propertyDefinitionList = new ArrayList<>();
        List<LlmModelProperty> propertyList = propertyService.listByModelId(modelInformation.getId());
        for (LlmModelProperty modelProperty : propertyList) {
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
                propertyDefinition.setExtraInfos(new TreeMap<>(extraObj));
            }
            propertyDefinition.setOrder(modelProperty.getOrdinal());
            propertyDefinitionList.add(propertyDefinition);
        }
        definition.setProperties(propertyDefinitionList);
        // 模型服务、模型服务实现
        List<ServiceDefinition> serviceDefinitionList = new ArrayList<>();
        List<ServiceImplementationDefinition> serviceImplementationDefinitionList = new ArrayList<>();
        List<LlmModelService> modelServiceList = serviceService.listByModelId(modelInformation.getId());
        for (LlmModelService modelService : modelServiceList) {
            // 服务
            ServiceDefinition serviceDefinition = new ServiceDefinition();
            serviceDefinition.setId(modelService.getId());
            serviceDefinition.setName(modelService.getName());
            serviceDefinition.setCode(modelService.getCode());
            serviceDefinition.setDescription(modelService.getDescription());
            serviceDefinition.setCreateTime(modelService.getCreateTime());
            serviceDefinition.setUpdateTime(modelService.getUpdateTime());
            serviceDefinition.setSourceType(OriginType.UserDef.name());
            serviceDefinition.setSourceCode(definition.getCode());
            if (StrUtil.isNotEmpty(modelService.getExtraInfo())) {
                JSONObject extraInfoObj = JSON.parseObject(modelService.getExtraInfo());
                serviceDefinition.setExtraInfos(new TreeMap<>(extraInfoObj));
            }

            // parameter
            List<LlmModelServiceParam> modelServiceInfoList = serviceParamService.listByServiceId(modelService.getId());
            List<FieldDefinition> fieldDefinitionList = modelServiceInfoList.stream().map(e -> {
                FieldDefinition field = new FieldDefinition();
                field.setName(e.getName());
                field.setCode(e.getCode());
                field.setDescription(e.getDescription());
                field.setCreateTime(e.getCreateTime());
                field.setUpdateTime(e.getUpdateTime());
                field.setDataType(e.getDataType());
                if (StrUtil.isNotEmpty(e.getExtraInfo())) {
                    JSONObject extraInfoObj = JSON.parseObject(e.getExtraInfo());
                    field.setExtraInfos(new TreeMap<>(extraInfoObj));
                }
                return field;
            }).collect(Collectors.toList());
            serviceDefinition.setParameters(fieldDefinitionList);
            // result
            FieldDefinition result = new FieldDefinition();
            result.setCode(modelService.getResponseName());
            result.setName(modelService.getResponseName());
            result.setDescription(modelService.getResponseDescription());
            result.setCreateTime(modelService.getCreateTime());
            result.setUpdateTime(modelService.getUpdateTime());
            result.setDataType(modelService.getResponseType());
            serviceDefinition.setResult(result);
            serviceDefinitionList.add(serviceDefinition);
            // 服务实现
            ServiceImplementationDefinition serviceImplementationDefinition = new ServiceImplementationDefinition();
            serviceImplementationDefinition.setName(modelService.getName());
            serviceImplementationDefinition.setCode(modelService.getCode());
            serviceImplementationDefinition.setCreateTime(modelService.getCreateTime());
            serviceImplementationDefinition.setUpdateTime(modelService.getUpdateTime());
            serviceImplementationDefinition.setProcessType(modelService.getProcessType());
            Map<String, Object> map = new HashMap<>();
            map.put("source", modelService.getSource());
            //drools规则时，将规则用到的属性放到drools_rule_text_obj,规则执行时用
            if (ProcessType.DROOLS.name().equalsIgnoreCase(modelService.getProcessType()) && !CharSequenceUtil.isEmpty(modelService.getExtraInfo())){
                map.put("drools_rule_text_obj", modelService.getExtraInfo());
            }
            serviceImplementationDefinition.setExtraInfos(map);
            serviceImplementationDefinitionList.add(serviceImplementationDefinition);
        }
        definition.setServices(serviceDefinitionList);
        definition.setServiceImplementations(serviceImplementationDefinitionList);
        return definition;
    }
}