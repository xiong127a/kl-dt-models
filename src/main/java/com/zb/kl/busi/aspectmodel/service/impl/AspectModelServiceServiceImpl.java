package com.zb.kl.busi.aspectmodel.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.aspectmodel.entity.AspectModelProperty;
import com.zb.kl.busi.aspectmodel.entity.AspectModelServiceParam;
import com.zb.kl.busi.aspectmodel.entity.AspectModelService;
import com.zb.kl.busi.aspectmodel.mapper.AspectModelServiceMapper;
import com.zb.kl.busi.aspectmodel.service.IAspectModelPropertyService;
import com.zb.kl.busi.aspectmodel.service.IAspectModelServiceParamService;
import com.zb.kl.busi.aspectmodel.service.IAspectModelServiceService;
import com.zb.kl.busi.aspectmodel.vo.AspectModelServiceVo;
import com.zb.kl.busi.aspectmodel.vo.ServiceDefinitionVo;
import com.zb.kl.busi.model.entity.ModelService;
import com.zb.kl.busi.twinArrange.enums.ExternalServiceState;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.common.api.DtBuilderApi;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceImplementationDefinition;
import com.zb.kl.kldtmetadata.types.ProcessType;
import com.zb.kl.util.UuidUtil;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 数字模型的服务定义表 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-04-17 15:24:38
 */
@Slf4j
@Service
@Transactional
public class AspectModelServiceServiceImpl extends ServiceImpl<AspectModelServiceMapper, AspectModelService> implements IAspectModelServiceService {

    @Autowired
    private ObjectMapper objectMapper;

    @Resource
    public CommonInterface commonInterface;

    @Resource
    public IAspectModelPropertyService aspectModelPropertyService;

    @Resource
    public IAspectModelServiceParamService aspectModelServiceParamService;

    @Resource
    DtBuilderApi dtBuilderApi;

    @Override
    public List<ServiceDefinition> getAspectModelServiceList(AspectModelService aspectModelService) {
        List<ServiceDefinition> serviceDefinition = new ArrayList<>();
        try {
            log.info("AspectModelServiceServiceImpl.getAspectModelServiceList,数字模型的服务与内置服务列表查询的请求参数为:{}", JSON.toJSONString(aspectModelService));
            List<AspectModelService> list = getAspectModelServiceImplEntityList(aspectModelService);
            serviceDefinition = getServiceDefinition(list);
            log.info("AspectModelServiceServiceImpl.getAspectModelServiceList,数字模型的服务与内置服务列表的响应参数为:{}", serviceDefinition);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelServiceServiceImpl.getAspectModelServiceList,数字模型的服务与内置服务列表查询异常:", e);
        }
        return serviceDefinition;
    }

    @Override
    public List<ServiceDefinitionVo> getAspectModelServices(AspectModelService aspectModelService) {
        List<ServiceDefinitionVo> serviceDefinition = new ArrayList<>();
        try {
            log.info("AspectModelServiceServiceImpl.getAspectModelServices,数字模型的服务与内置服务列表查询的请求参数为:{}", JSON.toJSONString(aspectModelService));
            List<AspectModelService> list = getAspectModelServiceImplEntityList(aspectModelService);
            serviceDefinition = getServiceDefinitionVo(list);
            log.info("AspectModelServiceServiceImpl.getAspectModelServices,数字模型的服务与内置服务列表的响应参数为:{}", serviceDefinition);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelServiceServiceImpl.getAspectModelServices,数字模型的服务与内置服务列表查询异常:", e);
        }
        return serviceDefinition;
    }

    @Override
    public List<AspectModelService> getAspectModelServiceImplEntityList(AspectModelService aspectModelService) {
        List<AspectModelService> list = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(aspectModelService)) {
            Map<String, Object> map = objectMapper.convertValue(aspectModelService, new TypeReference<Map<String, Object>>() {
            });
            Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
            list = this.listByMap(columnMap);
            /*封装服务定义与实现数据列表*/
        }
        return list;
    }

    @Override
    public List<ServiceImplementationDefinition> getServiceImplementationDefinition(List<AspectModelService> list) {
        return list.stream()
                .map((this::buildServiceImplementationDefinition)).collect(Collectors.toList());
    }

    private ServiceImplementationDefinition buildServiceImplementationDefinition(AspectModelService service) {
        ServiceImplementationDefinition definition = new ServiceImplementationDefinition();
        definition.setId(service.getId());
        definition.setName(service.getName());
        definition.setCode(service.getCode());
        definition.setDescription(service.getDescription());
        definition.setProcessType(service.getProcessType());
        Map<String, Object> map = new HashMap<>();
        map.put("source", service.getSource());
        definition.setExtraInfos(map);
        return definition;
    }

    @Override
    public APIResponse<PageInfo<AspectModelService>> getAspectModelServicePageList(AspectModelServiceVo aspectModelService) {
        APIResponse<PageInfo<AspectModelService>> response = new APIResponse<>();
        try {
            log.info("AspectModelServiceServiceImpl.getAspectModelServicePageList,数字模型的服务定义表分页查询列表的请求参数为:{}", JSON.toJSONString(aspectModelService));
            if (ObjectUtil.isNotEmpty(aspectModelService)) {
                QueryWrapper<AspectModelService> qw = new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(aspectModelService, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current = CharSequenceUtil.isNotBlank(current) ? current : Constent.PAGE_NO;
                String size = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_SIZE_KEY);
                size = CharSequenceUtil.isNotBlank(size) ? size : Constent.PAGE_SIZE;
                Long pageNo = Long.parseLong(current); //开始页
                Long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue()) && !v.getKey().equals(Constent.PAGE_NO_KEY) && !v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                for (Map.Entry<String, Object> mp : columnMap.entrySet()) {
                    String key = mp.getKey();
                    Object value = mp.getValue();
                    if (ObjectUtil.isNotEmpty(value)) {
                        qw.eq(key, value);
                    }
                }

                IPage<AspectModelService> page = new Page<>(pageNo, pageSize);
                IPage<AspectModelService> pageInfo = this.page(page, qw);
                PageInfo<AspectModelService> result = PageInfo.page(pageInfo);
                response = APIResponse.success(result);
            }
            log.info("AspectModelServiceServiceImpl.getAspectModelServicePageList,数字模型的服务定义表分页查询列表的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelServiceServiceImpl.getAspectModelServicePageList,数字模型的服务定义表分页查询列表的异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<AspectModelService> getAspectModelServiceDetailById(String id) {
        APIResponse<AspectModelService> response = new APIResponse<>();
        try {
            log.info("AspectModelServiceServiceImpl.getAspectModelServiceDetailById,数字模型的服务定义表的详情的请求参数id为:{}", id);
            AspectModelService aspectModelService = new AspectModelService();
            if (CharSequenceUtil.isNotBlank(id)) {
                aspectModelService = this.getById(id);
            }

            if (StringUtils.isNotEmpty(aspectModelService.getExtraInfo())) {
                JSONObject json = JSON.parseObject(aspectModelService.getExtraInfo());
                aspectModelService.setExtraInfos(json);
            }
            AspectModelServiceParam aspectModelServiceParam = new AspectModelServiceParam();
            aspectModelServiceParam.setServiceId(id);
            aspectModelService.setAspectModelServiceInfoEntities(aspectModelServiceParamService.getAspectModelServiceInfoList(aspectModelServiceParam).getData());


            response = APIResponse.success(aspectModelService);
            log.info("AspectModelServiceServiceImpl.getAspectModelServiceDetailById,数字模型的服务定义表的详情的请求参数id为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelServiceServiceImpl.getAspectModelServiceDetailById,数字模型的服务定义表的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Transactional(rollbackFor = {GlobalException.class})
    @Override
    public APIResponse saveOrUpdateAspectModelService(AspectModelService aspectModelService) {
        APIResponse response = new APIResponse();
        /*校验名称*/
        checkName(aspectModelService);
        try {
            log.info("AspectModelServiceServiceImpl.saveOrUpdateAspectModelService,数字模型的服务定义表新增或者修改的请求参数为:{}", JSON.toJSONString(aspectModelService));

            aspectModelService.setExtraInfo(JSON.toJSONString(aspectModelService.getExtraInfos()));
            aspectModelService.setExternalService(ExternalServiceState.OUTSIDE.getCode());
            aspectModelService.setUpdateTime(LocalDateTime.now());
            aspectModelService.setProcessType(ProcessType.JS.name());
            aspectModelService.setUpdateUserId(commonInterface.getUserId());
            if (CharSequenceUtil.isNotBlank(aspectModelService.getId())) {
                boolean flag = this.saveOrUpdate(aspectModelService);
                if (flag) {
                    response = APIResponse.success(0, "更新成功!", aspectModelService.getAmiId());
                } else {
                    response = APIResponse.failure(1, "更新失败!");
                }
            } else {
                aspectModelService.setCreateTime(LocalDateTime.now());
                aspectModelService.setCreateUserId(commonInterface.getUserId());
                aspectModelService.setId(UuidUtil.getUuid());
                boolean flag = this.saveOrUpdate(aspectModelService);
                if (flag) {
                    response = APIResponse.success(0, "新增成功!", aspectModelService.getAmiId());
                } else {
                    response = APIResponse.failure(1, "新增失败!");
                }
            }
            List<AspectModelServiceParam> aspectModelServiceParamList = aspectModelService.getAspectModelServiceInfoEntities();
            aspectModelServiceParamService.saveOrUpdateAspectModelServiceInfoList(aspectModelServiceParamList, aspectModelService.getId());

            log.info("AspectModelServiceServiceImpl.saveOrUpdateAspectModelService,数字模型的服务定义表新增或者修改的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelServiceServiceImpl.saveOrUpdateAspectModelService,数字模型的服务定义表新增或者修改的异常:", e);
            throw new GlobalException("保存失败！");
        }
        return response;
    }

    @Override
    public APIResponse<Object> deleteAspectModelService(String ids) {
        APIResponse<Object> response = APIResponse.failure(1,"删除失败!");
        try{
            log.info("AspectModelServiceServiceImpl.deleteAspectModelService,服务（数字模型）删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                HashSet<String> modelIdSet = new HashSet<>();
                for (String id : idList) {
                    AspectModelService modelService = this.getById(id);
                    if (modelService == null) {
                        throw new GlobalException("删除失败！服务[id:" + id + "]不存在！");
                    }
                    modelIdSet.add(modelService.getAmiId());
                }
                if (modelIdSet.size() != 1) {
                    return APIResponse.failure(1,"删除失败！集合中包含不同模型服务！");
                }
                for (String serviceId : idList) {
                    LambdaQueryWrapper<AspectModelServiceParam> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(AspectModelServiceParam::getServiceId, serviceId);
                    aspectModelServiceParamService.remove(wrapper);
                }
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response = APIResponse.success(0,"删除成功!", new ArrayList<>(modelIdSet).get(0));
                }
            }
            log.info("AspectModelServiceServiceImpl.deleteAspectModelService,服务（数字模型）删除的响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("AspectModelServiceServiceImpl.deleteAspectModelService,服务（数字模型）删除异常:",e);
            throw new GlobalException("删除失败！");
        }
        return response;
    }

    @Override
    public boolean deleteByModelId(String modelId) {
        LambdaUpdateWrapper<AspectModelService> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AspectModelService::getAmiId, modelId);
        List<AspectModelService> list = this.list(wrapper);
        List<String> idList = list.stream().map(AspectModelService::getId).toList();
        if (!idList.isEmpty()) {
            APIResponse<Object> response = deleteAspectModelService(String.join(",", idList));
            return ResponseCode.SUCCESS.getCode().equals(response.getCode());
        }
        return false;
    }

    /**
     * 校验名称
     *
     * @param aspectModelService 数字模型服务定义
     */
    private void checkName(AspectModelService aspectModelService) {
        String serviceCode = aspectModelService.getCode();
        String serviceId = aspectModelService.getId();
        if (CharSequenceUtil.isNotBlank(serviceId)) {
            LambdaQueryWrapper<AspectModelService> qw = new LambdaQueryWrapper<>();
            qw.eq(AspectModelService::getCode, serviceCode);
            qw.eq(AspectModelService::getAmiId, aspectModelService.getAmiId());
            List<AspectModelService> aspectModelServiceEntities = this.list(qw);
            if (!CollectionUtils.isEmpty(aspectModelServiceEntities)) {
                AspectModelService aspectModelServiceEntity = aspectModelServiceEntities.get(0);
                if (!aspectModelServiceEntity.getId().equals(serviceId)) {
                    throw new GlobalException(1, "服务编码已存在！");
                }
            }
        }

        try {
            /*模型-服务列表*/
            String result = dtBuilderApi.getModelServer(Constent.ASPECT_MODEL);

            if (CharSequenceUtil.isNotBlank(result)) {
                JSONObject ja = JSON.parseObject(result);
                if (!CollectionUtils.isEmpty(ja)) {
                    String code = GetDataByObjectUtill.getStringToObject(ja, "code");
                    String msg = GetDataByObjectUtill.getStringToObject(ja, "msg");
                    if ("0".equals(code)) {
                        JSONObject data = ja.getJSONObject("data");
                        if (ObjectUtil.isNotEmpty(data)) {
//                            AspectDefinition definition = objectMapper.convertValue(data, AspectDefinition.class);
                            AspectDefinition definition = JSON.parseObject(ja.getString("data"), AspectDefinition.class);
                            List<ServiceDefinition> services = definition.getServices();   //获取服务列表
                            if (!CollectionUtils.isEmpty(services)) {
                                for (ServiceDefinition serviceDefinition : services) {
                                    String serviceDefinitionCode = serviceDefinition.getCode();
                                    if (CharSequenceUtil.isNotBlank(serviceDefinitionCode) && serviceDefinitionCode.equals(serviceCode)) {
                                        throw new GlobalException(1, "内置服务名称重复.");
                                    }
                                }
                            }
                        }
                    } else {
                        log.error("失败原因为:" + msg);
                        throw new GlobalException(msg);
                    }
                }
            }
        } catch (Exception e) {
            throw new GlobalException(1, "调用内置服务列表接口失败.");
        }

        //校验是否和属性重名
        LambdaQueryWrapper<AspectModelProperty> propertyWrapper = new LambdaQueryWrapper<>();
        propertyWrapper.eq(AspectModelProperty::getCode, aspectModelService.getCode());
        List<AspectModelProperty> twinPropertyList = aspectModelPropertyService.list(propertyWrapper);
        if (!CollectionUtils.isEmpty(twinPropertyList)) {
            throw new GlobalException(1, "服务编码和属性编码重复！");
        }

    }

    public List<ServiceDefinition> getServiceDefinition(List<AspectModelService> list) {
        List<String> serviceIds = list.stream().map(AspectModelService::getId).collect(Collectors.toList());
        Map<String, List<AspectModelServiceParam>> serviceInfoMap = aspectModelServiceParamService.getServiceInfoByServiceIds(serviceIds);
        return list.stream()
                .map(service -> buildServiceDefinition(service, serviceInfoMap)).collect(Collectors.toList());
    }

    @Override
    public List<AspectModelService> listByModelId(String modelId) {
        LambdaQueryWrapper<AspectModelService> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AspectModelService::getAmiId, modelId);
        return this.list(wrapper);
    }

    private ServiceDefinition buildServiceDefinition(AspectModelService service, Map<String, List<AspectModelServiceParam>> serviceInfoMap) {
        ServiceDefinition definition = BeanUtil.copyProperties(service, ServiceDefinition.class);
        //definition.setCode(null);
        List<AspectModelServiceParam> aspectModelServiceParamList = serviceInfoMap.get(service.getId());
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(aspectModelServiceParamList)) {
            List<FieldDefinition> fieldDefinitionList = aspectModelServiceParamList.stream().map(this::buildFieldDefinition).collect(Collectors.toList());
            definition.setParameters(fieldDefinitionList);
        }
        FieldDefinition result = new FieldDefinition();
        result.setCode(service.getResponseName());
        result.setName(service.getResponseName());
        result.setDescription(service.getDescription());
        result.setDataType(service.getResponseType());
        definition.setResult(result);
        //definition.setOriginType(OriginType.UserDef);
        definition.setExtraInfos(JSON.parseObject(service.getExtraInfo(), Map.class));
        return definition;
    }

    public List<ServiceDefinitionVo> getServiceDefinitionVo(List<AspectModelService> list) {
        List<String> serviceIds = list.stream().map(AspectModelService::getId).collect(Collectors.toList());
        Map<String, List<AspectModelServiceParam>> serviceInfoMap = aspectModelServiceParamService.getServiceInfoByServiceIds(serviceIds);
        return list.stream()
                .map(service -> buildServiceDefinitionVo(service, serviceInfoMap)).collect(Collectors.toList());
    }

    private ServiceDefinitionVo buildServiceDefinitionVo(AspectModelService service, Map<String, List<AspectModelServiceParam>> serviceInfoMap) {
        ServiceDefinitionVo definition = BeanUtil.copyProperties(service, ServiceDefinitionVo.class);
        //definition.setCode(null);
        List<AspectModelServiceParam> aspectModelServiceParamList = serviceInfoMap.get(service.getId());
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(aspectModelServiceParamList)) {
            List<FieldDefinition> fieldDefinitionList = aspectModelServiceParamList.stream().map(this::buildFieldDefinition).collect(Collectors.toList());
            definition.setParameters(fieldDefinitionList);
        }
        FieldDefinition result = new FieldDefinition();
        result.setCode(service.getResponseName());
        result.setName(service.getResponseName());
        result.setDescription(service.getDescription());
        result.setDataType(service.getResponseType());
        definition.setResult(result);
        //definition.setOriginType(OriginType.UserDef);
        definition.setExtraInfos(JSON.parseObject(service.getExtraInfo(), Map.class));
        definition.setCreateTime(service.getCreateTime());
        definition.setUpdateTime(service.getUpdateTime());
        return definition;
    }

    private FieldDefinition buildFieldDefinition(AspectModelServiceParam info) {
        FieldDefinition field = new FieldDefinition();
        field.setCode(info.getCode());
        field.setName(info.getName());
        field.setDescription(info.getDescription());
        field.setDataType(info.getDataType());
        field.setExtraInfos(JSON.parseObject(info.getExtraInfo(), Map.class));
        return field;
    }

}