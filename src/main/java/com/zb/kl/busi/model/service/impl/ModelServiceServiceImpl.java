package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.model.entity.*;
import com.zb.kl.busi.model.mapper.ModelServiceMapper;
import com.zb.kl.busi.model.service.*;
import com.zb.kl.busi.model.vo.ModelServiceExternalVo;
import com.zb.kl.busi.model.vo.ModelServiceInfoVo;
import com.zb.kl.busi.model.vo.ModelServiceVo;
import com.zb.kl.busi.twinArrange.enums.ProcessTypeEnum;
import com.zb.kl.busi.twinArrange.service.RuleService;
import com.zb.kl.client.BuilderTwinningClient;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceImplementationDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.CategoryType;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtmetadata.types.constants.ExtraInfos;
import com.zb.kl.util.PageUtils;
import com.zb.kl.util.UuidUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务（孪生体、数字模型等） 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-29 14:26:31
 */
@Slf4j
@Service
@Transactional
public class ModelServiceServiceImpl extends ModelCommonServiceImpl<ModelServiceMapper, ModelService> implements IModelServiceService {

    @Resource
    protected IModelInformationService informationService;

    @Autowired
    private  ObjectMapper objectMapper;
    @Resource
    private CommonInterface commonInterface;
    @Resource
    private RuleService ruleService;
    @Resource
    private IModelServiceInfoService serviceInfoService;
    @Resource
    private IModelServiceSourceService serviceSourceService;
    @Resource
    private BuilderTwinningClient twinningClient;
    @Resource
    private IModelServiceSupportService serviceSupportService;
    @Resource
    private IModelServiceSourceService modelServiceSourceService;

    public APIResponse<List<ModelServiceVo>> getModelServiceFullList(String modelId,
                                                                        String search,
                                                                        String sourceType,
                                                                        String processType,
                                                                        Boolean externalMcp,
                                                                        String category) {
        log.info("ModelServiceServiceImpl.getModelServiceFullList,服务（孪生体、数字模型等）查询构建后的完整列表的请求参数为:{},{},{},{},{},{}", modelId, search, sourceType, processType, externalMcp, category);
        List<ModelServiceVo> retList = new ArrayList<>();
        // 获取当前孪生体模型自定义服务（及服务实现）
//        LambdaQueryWrapper<ModelService> wrapper = new LambdaQueryWrapper<>();
//        wrapper.eq(ModelService::getModelId, modelId);
//        wrapper.orderByDesc(ModelBaseEntity::getCreateTime);
//        List<ModelService> modelServiceList = this.list(wrapper);
        List<ModelServiceVo> modelServiceVoList = this.listVoByModelId(modelId, processType);
        for (ModelServiceVo modelServiceVo : modelServiceVoList) {
//            ModelServiceVo modelServiceVo = JSONObject.parseObject(JSONObject.toJSONString(modelService), ModelServiceVo.class);
            // 添加服务参数
            List<ModelServiceInfo> modelServiceInfoList = serviceInfoService.listByServiceId(modelServiceVo.getId());
            List<ModelServiceInfoVo> modelServiceInfoVoList = new ArrayList<>();
            modelServiceInfoList.forEach(modelServiceInfo -> modelServiceInfoVoList.add(JSONObject.parseObject(JSONObject.toJSONString(modelServiceInfo), ModelServiceInfoVo.class)));
            modelServiceVo.setServiceInfos(modelServiceInfoVoList);
            retList.add(modelServiceVo);
        }
        TwinningDefinition definition = twinningClient.detail(modelId);
        if (definition != null) {
            List<ServiceDefinition> services = definition.getServices();
            List<ServiceImplementationDefinition> serviceImplementations = definition.getServiceImplementations();
//            if (services.size() != serviceImplementations.size()) {
//                return APIResponse.failure(ResponseCode.FAILED.getCode(), "孪生体定义异常！服务和服务实现大小不一致！code = " + definition.getCode());
//            }

            // 去掉当前孪生体模型自定义服务及服务实现
            Map<String, ServiceDefinition> serviceMap = services.stream().collect(Collectors.toMap(ServiceDefinition::getCode, Function.identity(), (value1, value2) -> value1));
            Map<String, ServiceImplementationDefinition> serviceImplementationsMap = serviceImplementations.stream().collect(Collectors.toMap(ServiceImplementationDefinition::getCode, Function.identity(), (value1, value2) -> value1));

            // 重写服务存在时，当前服务的父服务“允许重写”设置为false时当前服务变更为继承来源，则要移除查询出来的重写服务
            List<String> extensionCodeList = new ArrayList<>();
            serviceMap.values().forEach(e -> {
                if (OriginType.Extension.name().equals(e.getSourceType())) {
                    extensionCodeList.add(e.getCode());
                }
            });
            for (String code : extensionCodeList) {
                modelServiceVoList.removeIf(ele -> ele.getCode().equals(code));
                retList.removeIf(ele -> ele.getCode().equals(code));
            }

            modelServiceVoList.forEach(e -> serviceMap.remove(e.getCode()));
            modelServiceVoList.forEach(e -> serviceImplementationsMap.remove(e.getCode()));
            // 组装新的VO
            List<ServiceDefinition> tempList = new ArrayList<>(serviceMap.values());
            for (ServiceDefinition serviceDefinition : tempList) {
                ServiceImplementationDefinition serviceImplementationDefinition = serviceImplementationsMap.get(serviceDefinition.getCode());

                ModelServiceVo serviceVo = new ModelServiceVo();
                serviceVo.setId(serviceDefinition.getId());
                serviceVo.setName(serviceDefinition.getName());
                serviceVo.setCode(serviceDefinition.getCode());
                serviceVo.setDescription(serviceDefinition.getDescription());
                serviceVo.setCategory(serviceDefinition.getCategory());
//                serviceVo.setModelId(definition.getId());
                serviceVo.setExtraInfo(JSON.toJSONString(serviceDefinition.getExtraInfos()));
                // 来源
                serviceVo.setSourceType(serviceDefinition.getSourceType());
                serviceVo.setSourceCode(serviceDefinition.getSourceCode());
                // 设置modelId
                TwinningDefinition targetDef = twinningClient.detailByCode(serviceDefinition.getSourceCode());
                if (targetDef != null) {
                    serviceVo.setCurrModelId(targetDef.getId());
                }
                // 时间
                serviceVo.setCreateTime(serviceDefinition.getCreateTime());
                serviceVo.setUpdateTime(serviceDefinition.getUpdateTime());
                // 参数
                List<ModelServiceInfoVo> paramList = new ArrayList<>();
                for (FieldDefinition parameter : serviceDefinition.getParameters()) {
                    ModelServiceInfoVo serviceInfoVo = new ModelServiceInfoVo();
                    serviceInfoVo.setId(parameter.getId());
                    serviceInfoVo.setName(parameter.getName());
                    serviceInfoVo.setCode(parameter.getCode());
                    serviceInfoVo.setDescription(parameter.getDescription());
                    serviceInfoVo.setDataType(parameter.getDataType());
                    serviceInfoVo.setOrdinal(parameter.getOrder());
                    serviceInfoVo.setExtraInfo(JSON.toJSONString(parameter.getExtraInfos()));
                    serviceInfoVo.setCreateTime(parameter.getCreateTime());
                    serviceInfoVo.setUpdateTime(parameter.getUpdateTime());
                    paramList.add(serviceInfoVo);
                }
                serviceVo.setServiceInfos(paramList);
                // 响应
                FieldDefinition result = serviceDefinition.getResult();
                serviceVo.setResponseName(result.getName());
                serviceVo.setResponseType(result.getDataType());
                serviceVo.setResponseDescription(result.getDescription());
                // 扩展信息
                Map<String, Object> extraInfos = serviceDefinition.getExtraInfos();
                if (extraInfos != null) {
                    Object o = extraInfos.get(ExtraInfos.EXTRA_INFO_ISEXTERNALMCP);
                    serviceVo.setExternalMcp(o == null ? null : (Boolean) o);
                }
                if (serviceImplementationDefinition != null) {
                    // 服务类型
                    serviceVo.setProcessType(serviceImplementationDefinition.getProcessType());
                    // 代码
                    Map<String, Object> extraInfo = serviceImplementationDefinition.getExtraInfos();
                    if (extraInfo != null && null != extraInfo.get("source")) {
                        serviceVo.setSource((String) extraInfo.get("source"));
                    }
                }

                retList.add(serviceVo);
            }
        }
        // 搜索筛选
        retList = serviceFiltration(retList, search, sourceType, processType, externalMcp, category);
        // 填充所属能力中心
        retList.forEach(e -> {
            List<ModelServiceSupport> modelServiceSupportList = serviceSupportService.listByCondition(e.getId(), null);
            if (!modelServiceSupportList.isEmpty()) {
                ModelServiceSupport serviceSupport = modelServiceSupportList.get(0);
                e.setAbilityName(serviceSupport.getAbilityName());
                e.setAbilityCode(serviceSupport.getAbilityCode());
            }
        });
        return APIResponse.success(retList);
    }

    private List<ModelServiceVo> serviceFiltration(List<ModelServiceVo> list, String search, String sourceType, String processType, Boolean externalMcp, String category) {
        if (StrUtil.isNotEmpty(search)) {
            list = list.stream().filter(e -> (e.getName() != null && e.getName().contains(search)) || (e.getCode() != null && e.getCode().contains(search)) || (e.getDescription() != null && e.getDescription().contains(search))).toList();
        }
        if (StrUtil.isNotEmpty(sourceType)) {
            if (sourceType.contains(",")) {
                String[] sourceTypes = sourceType.split(",");
                list = list.stream().filter(e -> Arrays.asList(sourceTypes).contains(e.getSourceType())).toList();
            } else {
                list = list.stream().filter(e -> e.getSourceType().equalsIgnoreCase(sourceType)).toList();
            }
        }
        if (StrUtil.isNotEmpty(processType)) {
            list = list.stream().filter(e -> e.getProcessType().equalsIgnoreCase(processType)).toList();
        }
        if (externalMcp != null) {
            list = list.stream().filter(e -> e.getExternalMcp() != null && e.getExternalMcp().equals(externalMcp)).toList();
        }
        if (StrUtil.isNotEmpty(category)) {
            list = list.stream().filter(e ->
                    StrUtil.isNotEmpty(e.getCategory()) && e.getCategory().equalsIgnoreCase(category)
            ).toList();
        }
        return list;
    }

    @Override
    public APIResponse<List<ModelService>> getModelServiceList(ModelService modelService){
        APIResponse<List<ModelService>> response=new APIResponse<>();
        try{
            log.info("ModelServiceServiceImpl.getModelServiceList,服务（孪生体、数字模型等）查询列表的请求参数为:{}",JSONObject.toJSONString(modelService));
            List<ModelService> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelService)){
                Map<String, Object> map = objectMapper.convertValue(modelService, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelServiceServiceImpl.getModelServiceList,服务（孪生体、数字模型等）查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelServiceServiceImpl.getModelServiceList,服务（孪生体、数字模型等）查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<IPage<ModelServiceVo>> getModelServicePageList(String modelId, String search, String sourceType, String processType, long current, long size){
        APIResponse<IPage<ModelServiceVo>> response=new APIResponse<>();
        try{
            log.info("ModelServiceServiceImpl.getModelServicePageList,服务（孪生体、数字模型等）分页查询列表的请求参数为: modelId:{}，search:{}，sourceType:{}，processType:{}，current:{}，size:{}", modelId, search, sourceType, processType, current, size);
            /*
            IPage<ModelService> page = null;
            LambdaQueryWrapper<ModelService> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelService::getModelId, modelId);
            if (StrUtil.isNotEmpty(search)) {
                wrapper.and( w -> {
                    w.like(ModelService::getName, search).or();
                    w.like(ModelService::getCode, search).or();
                    w.like(ModelService::getDescription, search);
                });
            }
            if (sourceType != null) {
                wrapper.eq(ModelService::getSourceType, sourceType);
            }
            if (StrUtil.isNotEmpty(processType)) {
                wrapper.eq(ModelService::getProcessType, processType);
            }
            page = this.page(new Page<>(current, size), wrapper);
            response = APIResponse.success(page);
            */

            // TODO 重构此方法
            LambdaQueryWrapper<ModelServiceSource> sourceWrapper = new LambdaQueryWrapper<>();
            sourceWrapper.eq(ModelServiceSource::getModelId, modelId);
            if (StrUtil.isNotEmpty(sourceType)) {
                sourceWrapper.eq(ModelServiceSource::getSourceType, sourceType);
            }
            if (StrUtil.isNotEmpty(processType)) {
                sourceWrapper.eq(ModelServiceSource::getProcessType, processType);
            }
            List<ModelServiceSource> sourceList = serviceSourceService.list(sourceWrapper);
            List<ModelServiceVo> serviceVoList = new ArrayList<>();
            for (ModelServiceSource source : sourceList) {
                ModelServiceVo serviceVo = JSONObject.parseObject(JSONObject.toJSONString(source), ModelServiceVo.class);
                serviceVo.setImplId(source.getId());
                serviceVo.setSourceType(source.getSourceType());
                serviceVo.setCurrModelId(source.getModelId());
                serviceVoList.add(serviceVo);
            }
            for (ModelServiceVo serviceVo : serviceVoList) {
                ModelService modelService = this.getById(serviceVo.getServiceId());
                serviceVo.setName(modelService.getName());
                serviceVo.setCode(modelService.getCode());
                serviceVo.setDescription(modelService.getDescription());
                serviceVo.setResponseName(modelService.getResponseName());
                serviceVo.setResponseDescription(modelService.getResponseDescription());
                serviceVo.setResponseType(modelService.getResponseType());
                serviceVo.setCategory(modelService.getCategory());
                serviceVo.setModelId(modelService.getModelId());
            }

            if (StrUtil.isNotEmpty(search)) {
                serviceVoList = serviceVoList.stream().filter(e -> (e.getName() != null && e.getName().contains(search)) || (e.getCode() != null && e.getCode().contains(search)) || (e.getDescription() != null && e.getDescription().contains(search))).toList();
            }
            if (StrUtil.isNotEmpty(processType)) {
                serviceVoList = serviceVoList.stream().filter(e -> e.getProcessType().equalsIgnoreCase(processType)).toList();
            }
            response = APIResponse.success(PageUtils.pageList(serviceVoList, current, size));
            log.info("ModelServiceServiceImpl.getModelServicePageList,服务（孪生体、数字模型等）分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelServiceServiceImpl.getModelServicePageList,服务（孪生体、数字模型等）分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<IPage<ModelServiceVo>> getModelServiceFullPageList(String modelId, String search, String sourceType, String processType, Boolean externalMcp, String category, long current, long size) {
        APIResponse<List<ModelServiceVo>> response = getModelServiceFullList(modelId, search, sourceType, processType, externalMcp, category);
        return APIResponse.success(PageUtils.pageList(response.getData(), current, size));
    }

    @Override
    public APIResponse<ModelServiceVo> getModelServiceDetailById(String id, String modelId) {
        APIResponse<ModelServiceVo> response = new APIResponse<>();
        try {
            log.info("ModelServiceServiceImpl.getModelServiceDetailById,服务（孪生体、数字模型等）的详情的请求参数id为:{}", id);
            ModelServiceVo modelServiceVo = null;
            if (StrUtil.isNotBlank(id)) {
                modelServiceVo = this.selectServiceVo(id, modelId);
                if (modelServiceVo != null) {
//                    modelServiceVo = JSONObject.parseObject(JSONObject.toJSONString(modelService), ModelServiceVo.class);
                    LambdaQueryWrapper<ModelServiceInfo> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(ModelServiceInfo::getServiceId, id);
                    List<ModelServiceInfo> list = serviceInfoService.list(wrapper);
//                    List<ModelServiceInfoVo> listVo = list.stream().map(e -> (ModelServiceInfoVo) e).toList(); // cast error.
                    List<ModelServiceInfoVo> listVo = JSONObject.parseArray(JSONArray.toJSONString(list), ModelServiceInfoVo.class);
                    modelServiceVo.setServiceInfos(listVo);
                    List<ModelServiceSupport> supportList = serviceSupportService.listByCondition(id, null);
                    if (!supportList.isEmpty()) {
                        ModelServiceSupport support = supportList.get(0);
                        modelServiceVo.setAbilityName(support.getAbilityName());
                        modelServiceVo.setAbilityCode(support.getAbilityCode());
                    }

                    //查model_service_source表,规则的ruleJson在里面,要返给前端展示
                    LambdaQueryWrapper<ModelServiceSource> modelServiceSourceWrapper = new LambdaQueryWrapper<>();
                    modelServiceSourceWrapper.eq(ModelServiceSource::getServiceId, id);
                    List<ModelServiceSource> modelServiceSourceList = modelServiceSourceService.list(modelServiceSourceWrapper);
                    if (CollUtil.isNotEmpty(modelServiceSourceList)){
                        modelServiceVo.setRuleJson(modelServiceSourceList.get(0).getRuleJson());
                    }
                }
            }
            response = APIResponse.success(modelServiceVo);
            log.info("ModelServiceServiceImpl.getModelServiceDetailById,服务（孪生体、数字模型等）的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelServiceServiceImpl.getModelServiceDetailById,服务（孪生体、数字模型等）的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse<Object> saveOrUpdateModelService(ModelServiceVo modelServiceVo){
        APIResponse<Object> response=new APIResponse<>();
        try{
            log.info("ModelServiceServiceImpl.saveOrUpdateModelService,服务（孪生体、数字模型等）新增或者修改的请求参数为:{}",JSONObject.toJSONString(modelServiceVo));
            if (StrUtil.isEmpty(modelServiceVo.getCurrModelId())) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，当前模型id[currModelId]缺失！");
            }
            APIResponse<Object> checkResponse = check(modelServiceVo);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), checkResponse.getCode())) {
                return checkResponse;
            }
//            ModelService modelService = JSONObject.parseObject(JSONObject.toJSONString(modelServiceVo), ModelService.class);
            ModelService modelService;
            modelService = modelServiceVo;
            ModelServiceSource modelServiceSource = null;

            if (modelServiceVo.getModelId().equals(modelServiceVo.getCurrModelId())) {
                if (StrUtil.isEmpty(modelService.getId())) {
                    modelService.setId(IdUtil.simpleUUID());
                    modelService.setDeleted(false);
                    modelService.setCreatorId(commonInterface.getUserId());
                    modelService.setCreateTime(LocalDateTime.now());
                    modelService.setSourceType(OriginType.UserDef.name());
                    if (StrUtil.isEmpty(modelService.getCategory())) {
                        modelService.setCategory(CategoryType.UNKNOWN);
                    }
                    ModelInformation modelInformation = informationService.getById(modelService.getModelId());
                    if (modelInformation != null) {
                        modelService.setSourceCode(modelInformation.getCode());
                    }
                }
                modelService.setUpdaterId(commonInterface.getUserId());
                modelService.setUpdateTime(LocalDateTime.now());

                String processType = modelServiceVo.getProcessType();
                if (StrUtil.isNotEmpty(processType) && processType.equalsIgnoreCase(ProcessTypeEnum.DROOLS.getDesc())) {
                    modelService.setResponseName("result");
                    modelService.setResponseType(DataType.NOTHING.friendlyName());
                }
                this.saveOrUpdate(modelService);
                List<ModelServiceInfoVo> modelServiceInfoList = modelServiceVo.getServiceInfos();
                LambdaQueryWrapper<ModelServiceInfo> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(ModelServiceInfo::getServiceId, modelService.getId());
                serviceInfoService.remove(wrapper);
                if (CollectionUtils.isNotEmpty(modelServiceInfoList)) {
                    modelServiceInfoList.forEach(service -> {
                        if (StringUtils.isEmpty(service.getId())) {
                            service.setId(UuidUtil.getUuid());
                        }
                        service.setServiceId(modelService.getId());
                    });
                    List<ModelServiceInfo> infoList = new ArrayList<>();
                    for (ModelServiceInfoVo vo : modelServiceInfoList) {
                        ModelServiceInfo info = (ModelServiceInfo) vo;
                        info.setId(IdUtil.simpleUUID());
                        info.setServiceId(modelService.getId());
                        info.setUpdaterId(commonInterface.getUserId());
                        info.setCreatorId(commonInterface.getUserId());
                        info.setDeleted(false);
                        info.setCreateTime(LocalDateTime.now());
                        info.setUpdateTime(LocalDateTime.now());
                        infoList.add(info);
                    }
                    serviceInfoService.saveBatch(infoList);
                }
                // 记录跟领域相关的服务
                if (StrUtil.isNotEmpty(modelServiceVo.getAbilityCode())) {
                    List<ModelServiceSupport> modelServiceSupportList = serviceSupportService.listByCondition(modelService.getId(), modelServiceVo.getAbilityCode());
                    ModelServiceSupport serviceSupport;
                    if (modelServiceSupportList.isEmpty()) {
                        serviceSupport = new ModelServiceSupport();
                        serviceSupport.setId(IdUtil.simpleUUID());
                        serviceSupport.setModelId(modelService.getModelId());
                        serviceSupport.setServiceId(modelService.getId());
                        serviceSupport.setAbilityCode(modelServiceVo.getAbilityCode());
                        serviceSupport.setAbilityName(modelServiceVo.getAbilityName());
                        serviceSupport.setDeleted(false);
                        serviceSupport.setCreatorId(commonInterface.getUserId());
                        serviceSupport.setUpdaterId(commonInterface.getUserId());
                        serviceSupport.setCreateTime(LocalDateTime.now());
                    } else {
                        serviceSupport = modelServiceSupportList.get(0);
                        serviceSupport.setUpdaterId(commonInterface.getUserId());
                    }
                    serviceSupport.setUpdateTime(LocalDateTime.now());
                    serviceSupportService.saveOrUpdate(serviceSupport);
                }
            }

            if (StrUtil.isNotBlank(modelService.getId())) {
                LambdaQueryWrapper<ModelServiceSource> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(ModelServiceSource::getServiceId, modelService.getId());
                wrapper.eq(ModelServiceSource::getModelId, modelServiceVo.getCurrModelId());
                modelServiceSource = serviceSourceService.getOne(wrapper);
                if (modelServiceSource != null) {
                    modelServiceSource.setExternal(modelServiceVo.getExternal());
                    modelServiceSource.setExternalMcp(modelServiceVo.getExternalMcp());
                    modelServiceSource.setExtraInfo(modelServiceVo.getExtraInfo());
                } else {
                    modelServiceSource = initModelServiceSource(modelServiceVo);
                }
            } else {
                modelServiceSource = initModelServiceSource(modelServiceVo);
                ModelInformation modelInformation = informationService.getById(modelServiceVo.getCurrModelId());
                if (modelInformation != null) {
                    modelServiceSource.setSourceCode(modelInformation.getCode());
                }
            }
            modelServiceSource.setUpdaterId(commonInterface.getUserId());
            modelServiceSource.setUpdateTime(LocalDateTime.now());
            modelServiceSource.setServiceId(modelService.getId());
            modelServiceSource.setModelId(modelServiceVo.getCurrModelId());
            modelServiceSource.setSource(modelServiceVo.getSource());
            modelServiceSource.setRuleJson(modelServiceVo.getRuleJson());
            modelServiceSource.setProcessType(modelServiceVo.getProcessType());

            String processType = modelServiceVo.getProcessType();
            if (StrUtil.isNotEmpty(processType) && processType.equalsIgnoreCase(ProcessTypeEnum.DROOLS.getDesc())) {
                //生成规则drl内容
                String drl = ruleService.generateDrl(modelServiceVo);
                if (CharSequenceUtil.isEmpty(drl)) {
                    return APIResponse.failure(1, "规则DRL内容生成失败！");
                }
                modelServiceSource.setSource(drl);
                modelServiceSource.setExtraInfo(modelServiceVo.getExtraInfo());
            }
            boolean flag = serviceSourceService.saveOrUpdate(modelServiceSource);
            if (flag) {
                response = APIResponse.success(0, "成功!", modelServiceVo.getCurrModelId() + "," + modelServiceVo.getId());
            } else {
                response = APIResponse.failure(1, "失败!");
            }

            log.info("ModelServiceServiceImpl.saveOrUpdateModelService,服务（孪生体、数字模型等）新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelServiceServiceImpl.saveOrUpdateModelService,服务（孪生体、数字模型等）新增或者修改的异常:",e);
            throw new GlobalException("保存服务出错了！");
        }
        return response;
    }

    private ModelServiceSource initModelServiceSource(ModelServiceVo modelServiceVo) {
        ModelServiceSource modelServiceSource = new ModelServiceSource();
        modelServiceSource.setId(IdUtil.simpleUUID());
        modelServiceSource.setDeleted(false);
        modelServiceSource.setCreatorId(commonInterface.getUserId());
        modelServiceSource.setUpdaterId(commonInterface.getUserId());
        modelServiceSource.setCreateTime(LocalDateTime.now());
        modelServiceSource.setUpdateTime(LocalDateTime.now());
        modelServiceSource.setExternal(false);
        modelServiceSource.setExternalMcp(false);
        if (modelServiceVo.getModelId().equals(modelServiceVo.getCurrModelId())) {
            modelServiceSource.setSourceType(OriginType.UserDef.name());
        } else {
            modelServiceSource.setSourceType(OriginType.Override.name());
        }
        ModelInformation currModelInformation = informationService.getById(modelServiceVo.getCurrModelId());
        if (currModelInformation != null) {
            modelServiceSource.setSourceCode(currModelInformation.getCode());
        }
        modelServiceSource.setExtraInfo(modelServiceVo.getExtraInfo());
        return modelServiceSource;
    }

    private APIResponse<Object> checkService(ModelServiceVo modelServiceVo) {
        // 检查name是否填写
        if (StrUtil.isEmpty(modelServiceVo.getName())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，名称[name]缺失！");
        }
        // 检查code是否填写
        if (StrUtil.isEmpty(modelServiceVo.getCode())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]缺失！");
        }
        // 检查modelId是否填写
        if (StrUtil.isEmpty(modelServiceVo.getModelId())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]缺失！");
        } else {
            ModelInformation modelInformation = informationService.getById(modelServiceVo.getModelId());
            if (modelInformation == null) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]错误，对应模型不存在！");
            }
        }
        // 检查code是否重复
        // 新增code不能重复
        if (StrUtil.isEmpty(modelServiceVo.getId())) {
            LambdaQueryWrapper<ModelService> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelService::getCode, modelServiceVo.getCode());
            wrapper.eq(ModelService::getModelId, modelServiceVo.getModelId());
            List<ModelService> list = this.list(wrapper);
            if (!list.isEmpty()) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]已存在！");
            }
        // 编辑code不能重复
        } else {
            LambdaQueryWrapper<ModelService> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelService::getId, modelServiceVo.getId());
            wrapper.eq(ModelService::getModelId, modelServiceVo.getModelId());
            wrapper.eq(ModelService::getCode, modelServiceVo.getCode());
            List<ModelService> list = this.list(wrapper);
            if (list.isEmpty()) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，该服务id下无数据！");
            }
            if (list.size() > 1) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]已存在！");
            }
        }
        return APIResponse.success();
    }

    @Override
    public boolean deleteByModelId(String modelId) {
        LambdaUpdateWrapper<ModelServiceSource> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ModelServiceSource::getModelId, modelId);
        List<ModelServiceSource> list = serviceSourceService.list(wrapper);
        List<String> idList = list.stream().map(ModelServiceSource::getServiceId).distinct().toList();
        if (!idList.isEmpty()) {
            APIResponse<Object> response = deleteModelService(String.join(",", idList), modelId);
            return ResponseCode.SUCCESS.getCode().equals(response.getCode());
        }
        return false;
    }

    @Override
    public APIResponse<Object> deleteModelService(String ids, String modelId) {
        APIResponse<Object> response = APIResponse.failure(1,"删除失败!");
        try{
            log.info("ModelServiceServiceImpl.deleteModelService,服务（孪生体、数字模型等）删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                for (String id : idList) {
                    LambdaQueryWrapper<ModelServiceSource> sourceWrapper = new LambdaQueryWrapper<>();
                    sourceWrapper.eq(ModelServiceSource::getServiceId, id);
                    sourceWrapper.eq(ModelServiceSource::getModelId, modelId);
                    ModelServiceSource serviceSource = serviceSourceService.getOne(sourceWrapper);
                    if (serviceSource == null) {
                        throw new GlobalException("删除失败！参数错误！");
                    }
                    if (OriginType.UserDef.name().equals(serviceSource.getSourceType())) {
                        // 删除服务声明
                        this.removeById(serviceSource.getServiceId());
                        // 删除子本体重写服务实现
                        LambdaQueryWrapper<ModelServiceSource> overrideWrapper = new LambdaQueryWrapper<>();
                        overrideWrapper.eq(ModelServiceSource::getServiceId, id);
                        overrideWrapper.eq(ModelServiceSource::getSourceType, OriginType.Override);
                        List<ModelServiceSource> sourceList = serviceSourceService.list(overrideWrapper);
                        serviceSourceService.remove(overrideWrapper);
                        // 注意：此时删除重写服务后需要重新发布所属的子模型
                        for (ModelServiceSource source : sourceList) {
                            ModelInformation modelInformation = informationService.getById(source.getModelId());
                            if (modelInformation == null) {
                                log.error("当前服务实现[id:{}, modelId:{}]所属的模型不存在！请检查！", source.getId(), source.getModelId());
                                continue;
                            }
                            APIResponse<Object> respRelease = informationService.release(source.getModelId());
                            if (!ResponseCode.SUCCESS.getCode().equals(respRelease.getCode())) {
                                throw new GlobalException(respRelease.getMsg());
                            }
                        }
                        // 删除参数
                        LambdaQueryWrapper<ModelServiceInfo> wrapper = new LambdaQueryWrapper<>();
                        wrapper.eq(ModelServiceInfo::getServiceId, id);
                        serviceInfoService.remove(wrapper);
                        // 删除服务支撑数据（能力相关）
                        serviceSupportService.deleteByServiceId(id);
                    }
                    // 删除自身重写服务实现
                    boolean remove = serviceSourceService.remove(sourceWrapper);
                    if (!remove) {
                        throw new GlobalException("删除失败！服务实现删除异常！");
                    }
                }
                response = APIResponse.success(0,"删除成功!", modelId);
            }
            log.info("ModelServiceServiceImpl.deleteModelService,服务（孪生体、数字模型等）删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelServiceServiceImpl.deleteModelService,服务（孪生体、数字模型等）删除异常:",e);
            throw new GlobalException("删除失败！服务删除异常！");
        }
        return response;
    }

    public APIResponse<Object> external(List<ModelServiceExternalVo> externalVoList) {
        log.info("ModelServiceServiceImpl.external,服务（孪生体、数字模型等）对外操作的请求参数为:{}",JSONObject.toJSONString(externalVoList));
        APIResponse<Object> response = null;
        if (CollectionUtils.isNotEmpty(externalVoList)) {
            try {
                for (ModelServiceExternalVo externalVo : externalVoList) {
                    LambdaUpdateWrapper<ModelServiceSource> wrapper = new LambdaUpdateWrapper<>();
                    wrapper.eq(ModelServiceSource::getId, externalVo.getId());
                    wrapper.eq(ModelServiceSource::getModelId, externalVo.getModelId());
                    wrapper.set(ModelServiceSource::getExternal, externalVo.isExternal());
                    serviceSourceService.update(wrapper);
                }
                response = APIResponse.success(0, "成功!");
            } catch (Exception e) {
                log.error(e.getMessage());
                response = APIResponse.success(0, "失败!");
            }
        }
        log.info("ModelServiceServiceImpl.external,服务（孪生体、数字模型等）对外操作的响应结果为:{}",JSONObject.toJSONString(response));
        return APIResponse.success(0, "成功!");
    }

    @Override
    public List<ModelService> listByModelId(String modelId) {
        LambdaQueryWrapper<ModelService> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelService::getModelId, modelId);
        List<ModelService> modelServiceList = this.list(wrapper);
        // 添加重写部分
        LambdaQueryWrapper<ModelServiceSource> sourceWrapper = new LambdaQueryWrapper<>();
        sourceWrapper.eq(ModelServiceSource::getModelId, modelId);
        List<ModelServiceSource> modelServiceSourceList = serviceSourceService.list(sourceWrapper);
        List<String> idList = modelServiceList.stream().map(ModelService::getId).distinct().toList();
        List<String> serviceIdList = new ArrayList<>(modelServiceSourceList.stream().map(ModelServiceSource::getServiceId).distinct().toList());
        serviceIdList.removeAll(idList);
        serviceIdList.forEach(serviceId -> {
            ModelService modelService = this.getById(serviceId);
            modelServiceList.add(modelService);
        });
        return modelServiceList;
    }

    /**
     * 获取模型服务列表
     * @param modelId     模型id
     * @param processType 服务类型:js、drools
     * @return
     */
    public List<ModelServiceVo> listVoByModelId(String modelId, String processType) {
        LambdaQueryWrapper<ModelServiceSource> wrapper = new LambdaQueryWrapper<>();
        //modelId可能为空
        if (StrUtil.isNotEmpty(modelId)) {
            wrapper.eq(ModelServiceSource::getModelId, modelId);
        }
        if (StrUtil.isNotEmpty(processType)){
            wrapper.eq(ModelServiceSource::getProcessType, processType);
        }
        wrapper.orderByDesc(ModelServiceSource::getCreateTime);
        List<ModelServiceSource> modelServiceSourceList = serviceSourceService.list(wrapper);
        List<ModelServiceVo> list = new ArrayList<>();
        List<String> ignoreSourceIds = new ArrayList<>();
        for (ModelServiceSource modelServiceSource : modelServiceSourceList) {
            ModelService modelService = this.getById(modelServiceSource.getServiceId());
            if (modelService == null) {
                ignoreSourceIds.add(modelServiceSource.getId());
                continue;
            }
            ModelServiceVo modelServiceVo = this.mergeService(modelService, modelServiceSource);
            //查询本体名称
            ModelInformation modelInformation = informationService.getById(modelService.getModelId());
            if (modelInformation != null){
                modelServiceVo.setModelCode(modelInformation.getCode());
                modelServiceVo.setModelName(modelInformation.getName());
            }
            list.add(modelServiceVo);

        }
        if (!ignoreSourceIds.isEmpty()) {
            log.error("当前服务实现没有对应的声明，是垃圾数据请删除：{}", JSON.toJSONString(ignoreSourceIds));
        }
        return list;
    }

    public ModelServiceVo selectServiceVo(String id, String modelId) {
        ModelService modelService = this.getById(id);
        if (StrUtil.isEmpty(modelId)) {
            modelId = modelService.getModelId();
        }
        LambdaQueryWrapper<ModelServiceSource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelServiceSource::getServiceId, id);
        wrapper.eq(ModelServiceSource::getModelId, modelId);
        ModelServiceSource modelServiceSource = serviceSourceService.getOne(wrapper);
        return this.mergeService(modelService, modelServiceSource);
    }

    @Override
    public APIResponse<Object> saveOrUpdateService(ModelServiceVo modelServiceVo) {
        if (StrUtil.isNotEmpty(modelServiceVo.getId()) && StrUtil.isNotEmpty(modelServiceVo.getModelId()) && modelServiceVo.getExternalMcp() != null) {
            LambdaQueryWrapper<ModelServiceSource> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelServiceSource::getModelId, modelServiceVo.getModelId());
            wrapper.eq(ModelServiceSource::getServiceId, modelServiceVo.getId());
            ModelServiceSource serviceSource = serviceSourceService.getOne(wrapper);
            if (serviceSource != null) {
                serviceSource.setExternalMcp(modelServiceVo.getExternalMcp());
                serviceSourceService.saveOrUpdate(serviceSource);
                return APIResponse.success(0,"成功!", serviceSource.getModelId() + "," + serviceSource.getId());
            }
        }
        return APIResponse.failure();
    }

    @Override
    protected APIResponse<Object> check(ModelService modelElementVo) {
        if (StrUtil.isNotEmpty(modelElementVo.getModelId())) {
            ModelInformation modelInformation = informationService.getById(modelElementVo.getModelId());
            if (modelInformation == null) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]错误，对应模型不存在！");
            }
        }
        return super.check(modelElementVo);
    }

    @Override
    public APIResponse<Object> categories() {
        LambdaQueryWrapper<ModelService> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(ModelService::getCategory);
        wrapper.orderByDesc(ModelBaseEntity::getCreateTime);
        List<ModelService> modelServiceList = this.list(wrapper);
        List<String> categoryList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(modelServiceList)) {
            categoryList = modelServiceList.stream().map(ModelService::getCategory).distinct().collect(Collectors.toList());
        }
        categoryList.addAll(new ArrayList<>(CategoryType.ALL));
        categoryList = categoryList.stream().distinct().toList();
        return APIResponse.success(categoryList);
    }

    @Override
    public ModelServiceVo mergeService(ModelService modelService, ModelServiceSource modelServiceSource) {
        ModelServiceVo modelServiceVo = JSON.parseObject(JSON.toJSONString(modelService), ModelServiceVo.class);
        if (modelServiceSource != null) {
            modelServiceVo.setSource(modelServiceSource.getSource());
            modelServiceVo.setProcessType(modelServiceSource.getProcessType());
            modelServiceVo.setExtraInfo(modelServiceSource.getExtraInfo());
            modelServiceVo.setSourceType(modelServiceSource.getSourceType());
            modelServiceVo.setSourceCode(modelServiceSource.getSourceCode());
            modelServiceVo.setImplId(modelServiceSource.getId());
            modelServiceVo.setCurrModelId(modelServiceSource.getModelId());
            modelServiceVo.setExternal(modelServiceSource.getExternal());
            modelServiceVo.setExternalMcp(modelServiceSource.getExternalMcp());
            modelServiceVo.setServiceId(modelService.getId());
        }
        return modelServiceVo;
    }
}