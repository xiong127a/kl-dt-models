package com.zb.kl.busi.aspectmodel.service.impl;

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
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import com.norinrd.interfaces.api.CommonInterface;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.aspectmodel.entity.*;
import com.zb.kl.busi.aspectmodel.mapper.AspectModelInformationMapper;
import com.zb.kl.busi.aspectmodel.request.AspectModelInformationRequest;
import com.zb.kl.busi.aspectmodel.request.AspectModelServersRequest;
import com.zb.kl.busi.aspectmodel.service.*;
import com.zb.kl.busi.aspectmodel.vo.*;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinManageMenu;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinManageMenuService;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinPropertyService;
import com.zb.kl.busi.digitaltwin.vo.ServerLinkInfoVo;
import com.zb.kl.busi.model.entity.*;
import com.zb.kl.busi.model.service.IModelPropertyService;
import com.zb.kl.client.BuilderAspectsClient;
import com.zb.kl.common.*;
import com.zb.kl.common.api.DtBuilderApi;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.rule.RuleText;
import com.zb.kl.kldtcommons.rule.RuleTextObject;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtmetadata.types.ProcessType;
import com.zb.kl.kldtmetadata.types.collections.ExtraInfoCollection;
import com.zb.kl.kldtmetadata.types.constants.ExtraInfos;
import com.zb.kl.util.CodeGenerateUtil;
import com.zb.kl.util.Const;
import com.zb.kl.util.DateUtil;
import com.zb.kl.util.PageUtils;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.http.Httpclient;
import com.zb.util.util.collection.ListOperationUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMethod;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 数字模型列表 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 17:24:08
 */
@Slf4j
@Service
public class AspectModelInformationServiceImpl extends ServiceImpl<AspectModelInformationMapper, AspectModelInformation> implements IAspectModelInformationService {

    @Resource
    private IAspectModelPropertyService propertyService;
    @Resource
    private IAspectModelServiceService serviceService;
    @Resource
    private IAspectModelServiceParamService serviceParamService;
    @Resource
    private IAspectModelSubscriptionService subscriptionService;

    @Resource
    private IDigitalTwinPropertyService twinPropertyService;
    @Resource
    private IModelPropertyService modelPropertyService;
    @Resource
    private IAspectModelTypeService aspectModelTypeService;

    @Resource
    private IDigitalTwinManageMenuService twinManageMenuService;

    @Resource
    private BuilderAspectsClient builderAspectsClient;

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private IAspectModelServiceService aspectModelServiceService;
    @Resource
    private CommonInterface commonInterface;

    @Resource
    Constants constants;

    @Resource
    DtBuilderApi dtBuilderApi;
    @Resource
    private BuilderAspectsClient aspectClient;

    /**
     * 调用外部接口
     *
     * @return
     */
    private Httpclient httpclient() {
        Map<String, String> token = new HashMap<String, String>();
        String id = UserInfoUtil.getSessionId();
        token.put("satoken", id);
        Httpclient http = new Httpclient(token);
        return http;
    }

    /**
     * 获取连接信息的url
     *
     * @param twinName
     * @param serverName
     * @return
     */
    private String getLinkUrl(String twinName, String serverName) {
        String result = "";
        result = constants.linkInfoPrefixUrl + twinName + "/Services" + serverName;
        return result;
    }

    @Override
    public APIResponse<AspectModelInformationRequest> getModelAndPropertyDetailById(String id, String name) {
        APIResponse<AspectModelInformationRequest> response = new APIResponse<>();
        try {
            log.info("AspectModelInformationServiceImpl.getAspectModelInformationList,数字模型列表查询列表的请求参数为:{}", id);

            AspectModelInformation information = this.baseMapper.getModelInformationList(id);  //模型定义的基本信息
            if (ObjectUtils.isEmpty(information)) {
                throw new GlobalException("模型定义不存在！");
            }

            if (CharSequenceUtil.isNotBlank(information.getDigitalSystemCode())) {
                /*获取数字系统-模型详情*/
                this.fillDigitalSystem(information.getDigitalSystemCode(), information);
            }

            LambdaQueryWrapper<AspectModelProperty> qw = new LambdaQueryWrapper<>();
            qw.eq(AspectModelProperty::getAmiId, id);
            if (StrUtil.isNotBlank(name)) {
                qw.like(AspectModelProperty::getName, name);
                qw.or().like(AspectModelProperty::getCode, name);
            }
            List<AspectModelProperty> list = propertyService.list(qw);  //属性列表
//            List<AspectModelProperty> resultList = ListOperationUtil.sortedFieldOperate(list, "asc", "ordinal");

            response = APIResponse.success(AspectModelInformationRequest.builder()
                    .modelInformation(information)
                    .propertyList(list)
                    .build());

            log.info("AspectModelInformationServiceImpl.getAspectModelInformationList,数字模型列表查询列表的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelInformationServiceImpl.getAspectModelInformationList,数字模型列表查询列表异常:", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<List<AspectModelProperty>> getPropertyByModelId(String id) {
        APIResponse<List<AspectModelProperty>> response = new APIResponse<>();
        try {
            log.info("AspectModelInformationServiceImpl.getPropertyByModelId,根据模型id查询属性列表的请求参数为:{}", id);
            List<AspectModelProperty> list = new ArrayList<>();
            if (CharSequenceUtil.isNotBlank(id)) {
                LambdaQueryWrapper<AspectModelProperty> qw = new LambdaQueryWrapper<>();
                qw.eq(AspectModelProperty::getAmiId, id);
                list = propertyService.list(qw);
            }
            List<AspectModelProperty> resultList = ListOperationUtil.sortedFieldOperate(list, "asc", "ordinal");
            response = APIResponse.success(resultList);
            log.info("AspectModelInformationServiceImpl.getPropertyByModelId,根据模型id查询属性列表的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            response = APIResponse.failure(1, e.getMessage());
            log.error("AspectModelInformationServiceImpl.getPropertyByModelId,根据模型id查询属性列表的异常:{}", e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<AspectModelInformation>> getAspectModelInformationPageList(AspectModelInformationVo aspectModelInformation) {
        APIResponse<PageInfo<AspectModelInformation>> response = new APIResponse<>();
        try {
            log.info("AspectModelInformationServiceImpl.getAspectModelInformationPageList,数字模型列表分页查询列表的请求参数为:{}", JSON.toJSONString(aspectModelInformation));
            if (ObjectUtil.isNotEmpty(aspectModelInformation)) {

                IPage<AspectModelInformation> list = getAspectModelInformationIPage(aspectModelInformation);

                PageInfo<AspectModelInformation> result = PageInfo.page(list);
                response = APIResponse.success(result);
            }
            log.info("AspectModelInformationServiceImpl.getAspectModelInformationPageList,数字模型列表分页查询列表的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelInformationServiceImpl.getAspectModelInformationPageList,数字模型列表分页查询列表的异常:", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<AspectModelProperty>> getAspectModelPropertyPageList(AspectModelPropertyVo aspectModelProperty) {
        return propertyService.getAspectModelPropertyPageList(aspectModelProperty);
    }

    /**
     * 填充数字系统信息
     *
     * @param digitalSystemCode
     * @param information
     */
    private void fillDigitalSystem(String digitalSystemCode, AspectModelInformation information) {
        String listModels = dtBuilderApi.getDigitalSystemModel(digitalSystemCode);
        if (!StringUtils.hasText(listModels)) {
            log.error("数字系统 {} 不存在！", digitalSystemCode);
            return;
        }

        JSONObject ja = JSON.parseObject(listModels);
        String code = GetDataByObjectUtill.getStringToObject(ja, "code");
        String msg = GetDataByObjectUtill.getStringToObject(ja, "msg");
        if ("0".equals(code)) {
            JSONObject data = ja.getJSONObject("data");
//            DigitalSystemDefinition digitalSystemDefinition = objectMapper.convertValue(data, DigitalSystemDefinition.class);
            DigitalSystemDefinition digitalSystemDefinition = JSON.parseObject(ja.getString("data"), DigitalSystemDefinition.class);
            if (Objects.nonNull(digitalSystemDefinition)) {
                information.setSourceName(digitalSystemDefinition.getName());
            }
        } else {
            log.error("获取数字系统-模型详情失败:" + msg);
            throw new GlobalException(msg);
        }
    }

    private IPage<AspectModelInformation> getAspectModelInformationIPage(AspectModelInformationVo aspectModelInformation) {
        long pageNo = null == aspectModelInformation.getPageNo() ? 1L : aspectModelInformation.getPageNo(); //开始页
        long pageSize = null == aspectModelInformation.getPageSize() ? 20L : aspectModelInformation.getPageSize();  //每页显示多少条
        IPage<AspectModelInformation> page = new Page<>(pageNo, pageSize);
        return this.baseMapper.getModelInformationPageList(page, aspectModelInformation);
    }

    @Override
    public APIResponse<PageInfo<ServerInfoVo>> getAllServersPageList(AspectModelServersRequest request) {
        APIResponse<PageInfo<ServerInfoVo>> response = new APIResponse();
        try {
            log.info("AspectModelInformationServiceImpl.getAllServersPageList,数字模型或者孪生体的服务列表的请求参数为:{}", JSON.toJSONString(request));
            String serviceType = request.getServiceType();
            List<ServerInfoVo> serverInfoVoList = new ArrayList<>();
            String url = "";
            if (Constent.ASPECT_MODEL.equals(serviceType)) {
                url = constants.modelServerUrl;
            } else if (Constent.DIGITAL_TWIN.equals(serviceType)) {
                url = constants.twinServerUrl;
            }
            String result = httpclient().get(url + "?id=" + ModelType.AspectModel.name());

            if (CharSequenceUtil.isBlank(result)) {
                return response;
            }

            if (CharSequenceUtil.isNotBlank(result)) {
                JSONObject ja = JSON.parseObject(result);
                if (!CollectionUtils.isEmpty(ja)) {
                    String code = GetDataByObjectUtill.getStringToObject(ja, "code");
                    String msg = GetDataByObjectUtill.getStringToObject(ja, "msg");
                    if ("0".equals(code)) {
                        JSONObject data = ja.getJSONObject("data");

                        if (Constent.ASPECT_MODEL.equals(serviceType)) {
                            serverInfoVoList = modelService(data, request.getId(), request.getServiceCategory());   //模型相关的服务解析
                        } else if (Constent.DIGITAL_TWIN.equals(serviceType)) {
                            serverInfoVoList = twinService(data, request.getId());   //孪生体相关的服务解析
                        }
                        PageInfo<ServerInfoVo> pageInfo = new PageInfo<>();
                        if (!CollectionUtils.isEmpty(serverInfoVoList)) {
                            // 获取服务列表
                            List<ServerInfoVo> serverList = getServerList(serverInfoVoList, request);
                            pageInfo = PageUtils.getPageList(serverList, request.getPageNo(), request.getPageSize());
                        }
                        response = APIResponse.success(pageInfo);
                        log.info("最终的服务的分页列表的json为:{}", JSON.toJSONString(response));

                    } else {
                        log.error("失败原因为:" + msg);
                        response = APIResponse.failure(1, "调用服务查询接口失败!");
                    }
                }
            }
            log.info("AspectModelInformationServiceImpl.getAllServersPageList,数字模型的服务列表的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            response = APIResponse.failure(1, e.getMessage());
            log.error("AspectModelInformationServiceImpl.getAllServersPageList,数字模型的服务列表异常:{}", e);
        }
        return response;
    }

    /**
     * 获取模型相关的服务
     *
     * @param data
     * @param id
     */
    private List<ServerInfoVo> modelService(JSONObject data, String id, String serviceCategory) {
        AspectModelService aspectModelService = new AspectModelService();
        aspectModelService.setAmiId(id);
        List<ServerInfoVo> serverInfoVoList = new ArrayList<>();
        if (Constent.DIGITAL_TWIN_TYPE_CUSTOM.equals(serviceCategory)) {
            /*数字模型服务信息*/
            List<ServiceDefinitionVo> aspectModelServiceList = aspectModelServiceService.getAspectModelServices(aspectModelService);
            serverInfoVoList = builderServerInfoVos(id, aspectModelServiceList, serverInfoVoList, OriginType.UserDef.name());
        } else if (Constent.DIGITAL_TWIN_TYPE_BUILD_IN.equals(serviceCategory)) {
            /*内置服务*/
            AspectDefinition definition = JSON.parseObject(data.toJSONString(), AspectDefinition.class);
            if (ObjectUtil.isNotEmpty(definition)) {
                List<ServiceDefinition> services = definition.getServices();   //获取服务列表
                serverInfoVoList = builderServerInfo(ModelType.AspectModel.name(), services, OriginType.Builtin.name());
            }
        } else {
            /*数字模型服务信息*/
            List<ServiceDefinitionVo> aspectModelServiceList = aspectModelServiceService.getAspectModelServices(aspectModelService);
            serverInfoVoList = builderServerInfoVos(id, aspectModelServiceList, serverInfoVoList, OriginType.UserDef.name());

            /*内置服务*/
            AspectDefinition definition = JSON.parseObject(data.toJSONString(), AspectDefinition.class);
            if (ObjectUtil.isNotEmpty(definition)) {
                List<ServiceDefinition> services = definition.getServices();   //获取服务列表
                List<ServerInfoVo> serverInfoVoList2 = builderServerInfo(ModelType.AspectModel.name(), services, OriginType.Builtin.name());
                serverInfoVoList.addAll(serverInfoVoList2);
            }
        }

        return serverInfoVoList;
    }

    /**
     * 封装模型服务
     */
    private List<ServerInfoVo> builderServerInfo(String id, List<ServiceDefinition> services, String originType) {
        List<ServerInfoVo> serverInfoVoList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(services)) {
            serverInfoVoList = services.stream().map(v -> {

                DigitalTwinAspectModelServiceVo serviceInfo = DigitalTwinAspectModelServiceVo.builder()
                        .id(v.getId())
                        .code(v.getCode())
                        .name(v.getName())
                        .description(v.getDescription())
                        .responseType(v.getResult().getDataType())
                        .responseDescribe(v.getResult().getDescription())
                        .serviceType(Constent.DIGITAL_TWIN_TYPE_BUILD_IN)
                        .build();
                serviceInfo.setCreateTime(v.getCreateTime());
                serviceInfo.setUpdateTime(v.getUpdateTime());
                //封装参数列表
                return getServerInfoVo(id, originType, v, serviceInfo);
            }).collect(Collectors.toList());

        }

        return serverInfoVoList;
    }

    /**
     * 封装模型服务
     */
    private List<ServerInfoVo> builderServerInfoVos(String id, List<ServiceDefinitionVo> services, List<ServerInfoVo> serverInfoVoList, String originType) {
        if (!CollectionUtils.isEmpty(services)) {
            serverInfoVoList = services.stream().map(v -> {

                DigitalTwinAspectModelServiceVo serviceInfo = DigitalTwinAspectModelServiceVo.builder()
                        .id(v.getId())
                        .code(v.getCode())
                        .name(v.getName())
                        .description(v.getDescription())
                        .responseType(v.getResult().getDataType())
                        .responseDescribe(v.getResult().getDescription())
                        .createTime(v.getCreateTime())
                        .updateTime(v.getUpdateTime())
                        .serviceType(Constent.DIGITAL_TWIN_TYPE_CUSTOM)
                        .build();
                //封装参数列表
                return getServerInfoVo(id, originType, v, serviceInfo);
            }).collect(Collectors.toList());

        }

        return serverInfoVoList;
    }

    /**
     * 封装模型服务
     */
    private ServerInfoVo getServerInfoVo(String id, String originType, ServiceDefinition v, DigitalTwinAspectModelServiceVo serviceInfo) {
        //获取参数列表
        List<FieldDefinition> parameters = v.getParameters();
        List<DigitalTwinAspectModelServiceInfoVo> serviceInfoList = new ArrayList<>();
        List<DigitalTwinAspectModelServiceInfoVo> parameterList = parameters.stream().map(k -> {
            DigitalTwinAspectModelServiceInfoVo serverPro = DigitalTwinAspectModelServiceInfoVo.builder()
                    .name(k.getName()).description(k.getDescription())
                    .modelFieldTypemodelFieldType(k.getDataType())
                    .modelFieldName(k.getName())
                    .requestType(Constent.PARAMS)
                    .paramFieldRelation(Constent.EQUALS_CONTENT).build();
            return serverPro;
        }).collect(Collectors.toList());
        //设置请求头的内容
        DigitalTwinAspectModelServiceInfoVo headerParam = DigitalTwinAspectModelServiceInfoVo.builder()
                .name(Constent.XXL_SSO_SESSIONID)
                .description(Constent.SSO_NAME)
                .requestType(Constent.HEADERS)
                .build();
        if (!CollectionUtils.isEmpty(parameterList)) {
            serviceInfoList.addAll(parameterList);
        }
        serviceInfoList.add(headerParam);
        Map<String, List<DigitalTwinAspectModelServiceInfoVo>> paramMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(serviceInfoList)) {
            paramMap = serviceInfoList.stream().filter(obj -> ObjectUtil.isNotEmpty(obj)).collect(Collectors.groupingBy(DigitalTwinAspectModelServiceInfoVo::getRequestType));
        }

        //组装连接请求参数
        Map<String, Object> requestParam = new HashMap<>();
        String name;
        for (DigitalTwinAspectModelServiceInfoVo vo : parameterList) {
            if (!StringUtils.hasText(name = vo.getName())) {
                continue;
            }

            requestParam.put(name, vo.getDescription());
        }

        AspectModelInformation modelInformation = this.getById(id);
        String twinName = ""; //孪生体名称
        if (ObjectUtil.isNotEmpty(modelInformation)) {
            twinName = modelInformation.getName();
        }
        String serviceName = v.getName(); //服务名称
        String linkUrl = getLinkUrl(twinName, serviceName);
        Map<String, Object> headerMap = new HashMap<>();
        headerMap.put(headerParam.getName(), headerParam.getDescription());
        ServerLinkInfoVo linkInfoVo = ServerLinkInfoVo.builder()
                .type(RequestMethod.POST.name())
                .params(requestParam)
                .headers(headerMap)
                .url(linkUrl)
                .build();
        ServerInfoVo serverInfoVo = ServerInfoVo.builder()
                .digitalTwinService(serviceInfo)
                .paramList(paramMap)
                .linkInfoVo(linkInfoVo)
                .originType(originType)
                .build();
        return serverInfoVo;
    }

    /**
     * 获取孪生体相关的服务
     *
     * @param data
     * @param id
     */
    private List<ServerInfoVo> twinService(JSONObject data, String id) {
        List<ServerInfoVo> serverInfoVoList = new ArrayList<>();
        TwinningDefinition definition = objectMapper.convertValue(data, TwinningDefinition.class);
        if (ObjectUtil.isNotEmpty(definition)) {
            List<ServiceDefinition> services = definition.getServices();   //获取服务列表
            if (!CollectionUtils.isEmpty(services)) {
                serverInfoVoList = services.stream().map(v -> {

                    DigitalTwinAspectModelServiceVo serviceInfo = DigitalTwinAspectModelServiceVo.builder()
                            .id(v.getId())
                            .code(v.getCode())
                            .name(v.getName())
                            .description(v.getDescription())
                            .responseType(v.getResult().getDataType())
                            .responseDescribe(v.getResult().getDescription())
                            .build();
                    serviceInfo.setCreateTime(v.getCreateTime());
                    serviceInfo.setUpdateTime(v.getUpdateTime());
                    //获取参数列表
                    List<FieldDefinition> parameters = v.getParameters();
                    List<DigitalTwinAspectModelServiceInfoVo> serviceInfoList = new ArrayList<>();
                    List<DigitalTwinAspectModelServiceInfoVo> parameterList = parameters.stream().map(k -> {
                        DigitalTwinAspectModelServiceInfoVo serverPro = DigitalTwinAspectModelServiceInfoVo.builder()
                                .name(k.getName()).description(k.getDescription())
                                .modelFieldTypemodelFieldType(k.getDataType())
                                .modelFieldName(k.getName())
                                .requestType(Constent.PARAMS)
                                .paramFieldRelation(Constent.EQUALS_CONTENT).build();
                        return serverPro;
                    }).collect(Collectors.toList());
                    //设置请求头的内容
                    DigitalTwinAspectModelServiceInfoVo headerParam = DigitalTwinAspectModelServiceInfoVo.builder()
                            .name(Constent.XXL_SSO_SESSIONID)
                            .description(Constent.SSO_NAME)
                            .requestType(Constent.HEADERS)
                            .build();
                    if (!CollectionUtils.isEmpty(parameterList)) {
                        serviceInfoList.addAll(parameterList);
                    }
                    serviceInfoList.add(headerParam);
                    Map<String, List<DigitalTwinAspectModelServiceInfoVo>> paramMap = new HashMap<>();
                    if (!CollectionUtils.isEmpty(serviceInfoList)) {
                        paramMap = serviceInfoList.stream().filter(obj -> ObjectUtil.isNotEmpty(obj)).collect(Collectors.groupingBy(DigitalTwinAspectModelServiceInfoVo::getRequestType));
                    }

                    //组装连接请求参数
                    Map<String, Object> requestParam = parameterList.stream().collect(Collectors.toMap(DigitalTwinAspectModelServiceInfoVo::getName, DigitalTwinAspectModelServiceInfoVo::getDescription));

                    DigitalTwinManageMenu modelInformation = this.twinManageMenuService.getById(id);
                    String twinName = ""; //孪生体名称
                    if (ObjectUtil.isNotEmpty(modelInformation)) {
                        twinName = modelInformation.getName();
                    }
                    String serviceName = v.getName(); //服务名称
                    String linkUrl = getLinkUrl(twinName, serviceName);
                    Map<String, Object> headerMap = new HashMap<>();
                    headerMap.put(headerParam.getName(), headerParam.getDescription());
                    ServerLinkInfoVo linkInfoVo = ServerLinkInfoVo.builder()
                            .type(RequestMethod.POST.name())
                            .params(requestParam)
                            .headers(headerMap)
                            .url(linkUrl)
                            .build();
                    ServerInfoVo serverInfoVo = ServerInfoVo.builder()
                            .digitalTwinService(serviceInfo)
                            .paramList(paramMap)
                            .linkInfoVo(linkInfoVo)
                            .build();
                    return serverInfoVo;
                }).collect(Collectors.toList());

            }
        }
        return serverInfoVoList;
    }


    /**
     * 获取服务列表
     *
     * @param serverInfoVoList
     * @param request
     * @return
     */
    private static List<ServerInfoVo> getServerList(List<ServerInfoVo> serverInfoVoList, AspectModelServersRequest request) {
        List<ServerInfoVo> result = serverInfoVoList;
//        if (CharSequenceUtil.isNotBlank(request.getCode())) {
//            result = result.stream().filter(k -> CharSequenceUtil.isNotBlank(k.getDigitalTwinService().getName())).collect(Collectors.toList());
//            if (!CollectionUtils.isEmpty(result)) {
//                result = result.stream().filter(v -> v.getDigitalTwinService().getName().toUpperCase().contains(request.getCode().toUpperCase())).collect(Collectors.toList());
//            }
//        }

        if (CharSequenceUtil.isNotBlank(request.getName())) {
            result = result.stream()
                    .filter(k -> CharSequenceUtil.isNotBlank(k.getDigitalTwinService().getName()))
                    .filter(k -> CharSequenceUtil.isNotBlank(k.getDigitalTwinService().getCode()))
                    .collect(Collectors.toList());
            log.info("过滤数字孪生服务名称和代码均不为空的结果列表:{}", JSON.toJSONString(result));
            if (!CollectionUtils.isEmpty(result)) {
                result = result.stream()
                        .filter(v -> v.getDigitalTwinService().getName().toUpperCase().contains(request.getName().toUpperCase())
                                || v.getDigitalTwinService().getCode().toUpperCase().contains(request.getName().toUpperCase()))
                        .collect(Collectors.toList());
                log.info("过滤数字孪生服务名称和代码包含输入参数的结果列表:{}", JSON.toJSONString(result));
            }
        }

        if (CharSequenceUtil.isNotBlank(request.getDataType())) {
            result = result.stream().filter(k -> CharSequenceUtil.isNotBlank(k.getDigitalTwinService().getResponseType())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(result)) {
                result = result.stream().filter(v -> v.getDigitalTwinService().getResponseType().toUpperCase().contains(request.getDataType().toUpperCase())).collect(Collectors.toList());
            }
        }
        result = result.stream().sorted((v1, v2) -> v2.getDigitalTwinService().getCreateTime().compareTo(v1.getDigitalTwinService().getCreateTime())).toList();

        return result;
    }


    @Override
    public APIResponse saveOrUpdateAspectModelInformation(AspectModelInformationRequest aspectModelInformation) {
        APIResponse response = new APIResponse();
        try {
            log.info("AspectModelInformationServiceImpl.saveOrUpdateAspectModelInformation,数字模型列表新增或者修改的请求参数为:{}", JSON.toJSONString(aspectModelInformation));
            if (ObjectUtil.isNotEmpty(aspectModelInformation)) {
                AspectModelInformation modelInformation = aspectModelInformation.getModelInformation();  //模型的基本信息
                List<AspectModelProperty> propertyList = aspectModelInformation.getPropertyList(); //属性定义的基本信息

                if (!StringUtils.hasText(modelInformation.getCode())) {
                    modelInformation.setCode(String.valueOf(CodeGenerateUtil.getInstance().genCode()));
                }

                //保存或者更新基本信息
                if (ObjectUtil.isNotEmpty(modelInformation)) {
                    String modelId = modelInformation.getId();
                    if (CharSequenceUtil.isNotBlank(modelId)) {
                        String code = modelInformation.getCode();
                        LambdaQueryWrapper<AspectModelInformation> qw = new LambdaQueryWrapper<>();
                        //不加数字模型分类判断
//                        qw.eq(AspectModelInformation::getCode, code).or().eq(AspectModelInformation::getName, modelInformation.getName());
                        qw.eq(AspectModelInformation::getName, modelInformation.getName());
                        //加数字模型分类判断
//                        qw.eq(AspectModelInformation::getAspectModelType, modelInformation.getAspectModelType());
//                        qw.and(lqw -> lqw.eq(AspectModelInformation::getCode, code).or().eq(AspectModelInformation::getName, modelInformation.getName()));
                        //判断编码是否重复
                        List<AspectModelInformation> list = this.list(qw);
                        List<AspectModelInformation> result = list.stream().filter(v -> !v.getId().equals(modelInformation.getId())).toList();
                        if (result.size() > 0) {
                            response = APIResponse.failure(1, "模型名称或编码已经存在,请重新输入！");
                        } else {
                            if (Objects.equals(Constent.PUBLISH_FINISH_STATE, modelInformation.getModelState())) {
                                modelInformation.setModelState(Constent.UPDATE_STATE); //待更新(更新)
                            }
                            modelInformation.setLastModifiedTimestamp(DateUtil.dateToTimestamp(new Date()));
                            modelInformation.setUpdateTime(LocalDateTime.now());
                            if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                                modelInformation.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                            }
                            boolean flag = this.saveOrUpdate(modelInformation);
                            if (flag) {
                                //需求变更-属性信息不同步保存
                                //operateProperty(propertyList, modelId); //更新属性信息
                                response = APIResponse.success(0, "更新成功!", modelId);
                                //保存时同步更新模型状态
                                // 此处发布操作改用切面发布
//                                modelInformationPublishOrRevocation(modelId, Constent.RENEWAL);
                            } else {
                                response = APIResponse.failure(1, "更新失败!");
                            }
                        }
                    } else {
                        String code = modelInformation.getCode();
                        LambdaQueryWrapper<AspectModelInformation> qw = new LambdaQueryWrapper<>();
                        //不加数字模型分类判断
                        qw.eq(AspectModelInformation::getCode, code).or().eq(AspectModelInformation::getName, modelInformation.getName());
                        //加数字模型分类判断
//                        qw.eq(AspectModelInformation::getAspectModelType, modelInformation.getAspectModelType());
//                        qw.and(lqw -> lqw.eq(AspectModelInformation::getCode, code).or().eq(AspectModelInformation::getName, modelInformation.getName()));
                        List<AspectModelInformation> list = this.list(qw);

                        if (!CollectionUtils.isEmpty(list)) {
                            response = APIResponse.failure(1, "模型名称或编码已经存在,请重新输入!");
                        } else {
                            modelId = IdUtil.simpleUUID();
                            //此处后期需要调用刘成的接口获取版本号
                            modelInformation.setModelState(Constent.NO_PUBLISH_STATE); //未发布(新增)
                            modelInformation.setLastModifiedTimestamp(DateUtil.dateToTimestamp(new Date()));
                            modelInformation.setVersion(Constent.ASPECT_MODEL_VERSION);
                            modelInformation.setCategory(Constent.CATEGORY);
                            modelInformation.setOriginType(Constent.ORIGIN_TYPE);
                            modelInformation.setModelType(Constent.ASPECT_MODEL);
                            modelInformation.setId(modelId);
                            LocalDateTime localDateTime = LocalDateTime.now();
                            modelInformation.setCreateTime(localDateTime);
                            modelInformation.setUpdateTime(localDateTime);
                            if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                                modelInformation.setCreateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                            }
                            boolean flag = this.saveOrUpdate(modelInformation);
                            if (flag) {
                                //需求变更-属性信息不同步保存
                                //operateProperty(propertyList, modelId); //新增属性信息
                                response = APIResponse.success(0, "新增成功!", modelId);
                                //保存时同步更新模型状态
//                                modelInformationPublishOrRevocation(modelId, Constent.PUBLISH);
                            } else {
                                response = APIResponse.failure(1, "新增失败!");
                            }
                        }
                    }

                }

            }

            log.info("AspectModelInformationServiceImpl.saveOrUpdateAspectModelInformation,数字模型列表新增或者修改的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelInformationServiceImpl.saveOrUpdateAspectModelInformation,数字模型列表新增或者修改的异常:", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }

    /**
     * 操作属性的新增和修改
     *
     * @param propertyList 模型属性
     * @param modelId      数字模型id
     */
    @Override
    public APIResponse aspectModelProperty(List<AspectModelProperty> propertyList, String modelId) {
        APIResponse response = new APIResponse();

        //保存或者更新属性的信息
        if (!CollectionUtils.isEmpty(propertyList)) {
            List<AspectModelProperty> list = propertyList.stream().map(aspectModelProperty -> {
                AspectModelProperty amp = new AspectModelProperty();
                String id = aspectModelProperty.getId();
                if (CharSequenceUtil.isNotBlank(id)) {
                    aspectModelProperty.setUpdateTime(LocalDateTime.now());
                    if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                        aspectModelProperty.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                    }
                } else {
                    id = IdUtil.simpleUUID();
                    aspectModelProperty.setId(id);
                    aspectModelProperty.setAmiId(modelId);
                    LocalDateTime localDateTime = LocalDateTime.now();
                    aspectModelProperty.setCreateTime(localDateTime);
                    aspectModelProperty.setUpdateTime(localDateTime);
                    if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                        aspectModelProperty.setCreateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                        aspectModelProperty.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                    }
                }
                BeanUtils.copyProperties(aspectModelProperty, amp);
                return amp;
            }).collect(Collectors.toList());

            if (!CollectionUtils.isEmpty(list)) {
                for (AspectModelProperty property : list) {
                    LambdaQueryWrapper<AspectModelProperty> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                    lambdaQueryWrapper.eq(AspectModelProperty::getAmiId, modelId);
                    lambdaQueryWrapper.ne(AspectModelProperty::getId, property.getId());
                    lambdaQueryWrapper.and(lqw -> lqw.eq(AspectModelProperty::getName, property.getName()).or().eq(AspectModelProperty::getCode, property.getCode()));
                    List<AspectModelProperty> oldPropertyList = propertyService.list(lambdaQueryWrapper);
                    if (!CollectionUtils.isEmpty(oldPropertyList)) {
                        return APIResponse.failure(1, "属性名称或编码已经存在,请重新输入!");
                    }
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

    /**
     * 操作属性的新增和修改
     *
     * @param property 模型属性
     */
    @Override
    public APIResponse saveAspectModelProperty(AspectModelProperty property) {
        return propertyService.saveOrUpdateAspectModelProperty(property);
    }

    @Override
    public APIResponse modelInformationPublishOrRevocation(String ids, String operateType) {
        APIResponse response = new APIResponse();
        try {
            log.info("AspectModelInformationServiceImpl.saveOrUpdateAspectModelInformation,数字模型列表发布或者撤回的请求参数id为:{},操作类型:{}", ids, operateType);
            if (CharSequenceUtil.isNotBlank(ids)) {
                List<String> idList = CharSequenceUtil.split(ids, ",");
                LambdaUpdateWrapper<AspectModelInformation> qw = new LambdaUpdateWrapper<>();
                qw.in(AspectModelInformation::getId, idList);


                List<AspectDefinition> definitionList = new ArrayList<>();
                String msg = "";
                for (String id : idList) {
                    AspectDefinition aspectDefinition = new AspectDefinition();
                    if (Constent.PUBLISH.equals(operateType)) {   //模型定义发布
                        qw.set(AspectModelInformation::getModelState, Constent.PUBLISH_FINISH_STATE); //已发布
                        msg = Constent.PUBLISH_MSG;
                        aspectDefinition = modelCombination(id, operateType);   //此处需要给刘成组合成元数据的模型定义对象
                    } else if (Constent.REVOCATION.equals(operateType)) {    //模型定义撤回
                        qw.set(AspectModelInformation::getModelState, Constent.REVOCATION_STATE); //已撤回
                        msg = Constent.REVOCATION_MSG;
                        aspectDefinition = modelCombination(id, operateType);
                    } else if (Constent.RENEWAL.equals(operateType)) {  //更新
                        qw.set(AspectModelInformation::getModelState, Constent.PUBLISH_FINISH_STATE); //已发布
                        msg = Constent.RENEWAL_MSG;
                        aspectDefinition = modelCombination(id, operateType);   //此处需要给刘成组合成元数据的模型定义对象
                    }
                    if (ObjectUtil.isNotEmpty(aspectDefinition)) {
                        definitionList.add(aspectDefinition);
                    }

                }
                Boolean modelFlag = false;
                //此处需要调用刘成的模型定义的接口
                if (!CollectionUtils.isEmpty(definitionList)) {
//                        definitionList.forEach(v->{
                    // TODO: need refactor  -- 2024-03-14
                    AspectDefinition v = definitionList.get(0);
                    if (Constent.REVOCATION.equals(operateType)) {    //模型定义撤回 TODO 临时处理BUG，撤回时后续需要调用构建撤回
                        APIResponse<Object> resp = builderAspectsClient.delete(v.getId());
                        modelFlag = ResponseCode.SUCCESS.getCode().equals(resp.getCode());
                    } else {
                        modelFlag = invokeModelInterface(v);
                    }
                    if (modelFlag) {
                        boolean flag = this.update(qw);
                        if (flag) {
                            response = APIResponse.success(0, msg + "成功!");
                        } else {
                            response = APIResponse.failure(1, msg + "失败!");
                        }
                    } else {
                        response = APIResponse.failure(1, msg + "失败!!");
                    }
//                        });
                }
            }
            log.info("AspectModelInformationServiceImpl.saveOrUpdateAspectModelInformation,数字模型列表发布或者撤回的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }

    /**
     * 调用模型定义的接口
     *
     * @param aspectDefinition 模型定义的对象
     */
    private boolean invokeModelInterface(AspectDefinition aspectDefinition) {
        boolean modelFlag = false;
        try {
            log.info("最终提供给模型定义的json:{}", objectMapper.writeValueAsString(aspectDefinition));
            Map<String, Object> param = this.objectMapper.convertValue(aspectDefinition, Map.class);
            // 调用模型定义的接口
            String result = httpclient().postJSON(constants.modelDefinetionUrl, param);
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


    /**
     * 模型组合
     *
     * @param id 模型定义的主键id
     * @return
     */
    @Override
    public AspectDefinition modelCombination(String id, String operate) {
        AspectDefinition aspectDefinition = new AspectDefinition();
        if (CharSequenceUtil.isNotBlank(id)) {
            /*数字模型基本信息*/
            getModelInformation(id, aspectDefinition);
            /*数字模型属性信息*/
            getModelProperty(id, aspectDefinition);
            /*数字模型服务信息*/
            if (Constent.DETAIL.equals(operate)) {
                getModelServiceDetail(id, aspectDefinition);
            } else {
                getModelService(id, aspectDefinition);
            }
            /*数字模型订阅信息*/
            getModelSubscription(id, aspectDefinition);
        }

        return aspectDefinition;
    }


    /**
     * 数字模型订阅
     */
    private void getModelSubscription(String id, AspectDefinition aspectDefinition) {
        /*数字模型订阅信息*/
        LambdaQueryWrapper<AspectModelSubscription> qwSubscription = new LambdaQueryWrapper<>();
        qwSubscription.eq(AspectModelSubscription::getAmiId, id);
        List<AspectModelSubscription> subscriptionList = subscriptionService.list(qwSubscription);   //获取数字模型订阅信息

        /*获取数字系统列表*/
        List<DigitalSystemDefinition> modelList = dtBuilderApi.getDigitalSystemModelList();
        if (!CollectionUtils.isEmpty(modelList)) {
            Map<String, DigitalSystemDefinition> modelMap = modelList.stream().filter(v -> StringUtils.hasText(v.getCode())).collect(Collectors.toMap(DigitalSystemDefinition::getCode, v -> v));
            subscriptionList.forEach(v -> {
                DigitalSystemDefinition model = modelMap.get(v.getDigitalSystemCode());
                if (ObjectUtil.isNotEmpty(model)) {
                    v.setSourceName(model.getName());
                    v.setSourceType(model.getModelType().name());
                }
            });
        }

        //订阅列表
        if (!CollectionUtils.isEmpty(subscriptionList)) {
            List<SubscriptionDefinition> subscriptionDefinitionList = subscriptionList.stream().filter(ObjectUtil::isNotEmpty).map(v -> {
                SubscriptionDefinition sub = new SubscriptionDefinition();
                sub.setName(v.getSubscriptionName());
                sub.setCode(v.getCode());
                sub.setDescription(v.getDescription());

                sub.setSourceModelType(Enum.valueOf(ModelType.class, CharSequenceUtil.isNotBlank(v.getSourceType()) ? v.getSourceType() : ModelType.DigitalSystem.name()));
                sub.setSourceEntity(v.getSourceName());
                sub.setProcessType(ProcessType.valueOf(v.getProcessType().toUpperCase(Locale.ROOT)));
                sub.setEventName(v.getEventName());

                sub.setEnabled("1".equals(v.getEnabled()));
                Map<String, Object> map = new HashMap<>();
                map.put("source", v.getSource());
                sub.setExtraInfos(map);
                return sub;
            }).collect(Collectors.toList());

            aspectDefinition.setSubscriptions(subscriptionDefinitionList); //设置订阅信息列表
        }
    }

    /**
     * 数字模型服务信息-更新发布
     */
    private void getModelService(String id, AspectDefinition aspectDefinition) {
        /*数字模型服务信息*/
        AspectModelService aspectModelService = new AspectModelService();
        aspectModelService.setAmiId(id);
        List<AspectModelService> serviceImplList = aspectModelServiceService.getAspectModelServiceImplEntityList(aspectModelService);

        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(serviceImplList)) {
            aspectDefinition.setServiceImplementations(aspectModelServiceService.getServiceImplementationDefinition(serviceImplList));
            aspectDefinition.setServices(aspectModelServiceService.getServiceDefinition(serviceImplList));
        }
    }

    /**
     * 数字模型服务信息-查看详情
     */
    private void getModelServiceDetail(String id, AspectDefinition aspectDefinition) {
        /*数字模型服务信息*/
        AspectModelService aspectModelService = new AspectModelService();
        aspectModelService.setAmiId(id);
        List<ServiceDefinition> serviceDefinitionList = aspectModelServiceService.getAspectModelServiceList(aspectModelService);

        /*模型-服务列表(内置服务)*/
        String result = dtBuilderApi.getModelServer(Constent.ASPECT_MODEL);
        if (CharSequenceUtil.isNotBlank(result)) {
            JSONObject ja = JSON.parseObject(result);
            if (!CollectionUtils.isEmpty(ja)) {
                String code = GetDataByObjectUtill.getStringToObject(ja, "code");
                String msg = GetDataByObjectUtill.getStringToObject(ja, "msg");
                if ("0".equals(code)) {
                    String data = ja.getString("data");
                    if (StrUtil.isNotEmpty(data)) {
//                        AspectDefinition definition = objectMapper.convertValue(data, AspectDefinition.class);
                        AspectDefinition definition = JSON.parseObject(data, AspectDefinition.class);
                        List<ServiceDefinition> services = definition.getServices();   //获取服务列表
                        if (!CollectionUtils.isEmpty(services)) {
                            serviceDefinitionList.addAll(services);
                        }
                    }
                } else {
                    log.error("请求‘模型-服务列表(内置服务)’失败原因为:" + msg);
                    throw new GlobalException(msg);
                }
            }
        }


        aspectDefinition.setServices(serviceDefinitionList); //设置属性定义列表
    }

    /**
     * 数字模型基本信息
     */
    private void getModelInformation(String id, AspectDefinition aspectDefinition) {
        AspectModelInformation information = this.getById(id);  //获取模型定义的基本信息

        if (ObjectUtil.isNotEmpty(information)) {
            aspectDefinition.setId(id);
            aspectDefinition.setCode(information.getCode()); // 编码
            aspectDefinition.setName(information.getName());
            aspectDefinition.setDescription(information.getDescription());
            aspectDefinition.setCategory(information.getAspectModelType());
            aspectDefinition.setModelType(ModelType.AspectModel);
            aspectDefinition.setOriginType(OriginType.UserDef);
            aspectDefinition.setCreateTime(information.getCreateTime());
            aspectDefinition.setUpdateTime(information.getUpdateTime());
            aspectDefinition.setVersion(information.getVersion());

        }
    }

    /**
     * 数字模型属性
     */
    private void getModelProperty(String id, AspectDefinition aspectDefinition) {
        LambdaQueryWrapper<AspectModelProperty> qw = new LambdaQueryWrapper<>();
        qw.eq(AspectModelProperty::getAmiId, id);
        qw.orderByAsc(AspectModelProperty::getOrdinal);
        List<AspectModelProperty> list = propertyService.list(qw);   //获取属性定义的列表
        //属性定义列表
        if (!CollectionUtils.isEmpty(list)) {
            List<PropertyDefinition> propertyDefinitionList = list.stream().filter(v -> ObjectUtil.isNotEmpty(v)).map(v -> {
                PropertyDefinition pro = new PropertyDefinition();
                pro.setId(v.getId());
                pro.setCode(v.getCode());
                pro.setName(v.getName());
                pro.setDescription(v.getDescription());
                pro.setDataType(v.getDataType());
//                pro.setOrder(v.getOrdinal());
                pro.setIsLocalOnly(false);
                boolean isLogged = Const.ENABLED.equals(v.getStoreHistoricalData());
                pro.setIsLogged(isLogged);
                boolean isPersistent = Const.ENABLED.equals(v.getPersistence());
                pro.setIsPersistent(isPersistent);
                pro.setIsReadOnly(false);
                pro.setIsPrivate(false);

                boolean isEntityKey = "1".equals(v.getEntityKey());
                pro.setIsEntityKey(isEntityKey);

//                    //拓展信息的对象 去掉长度解析
//                    ExtraInfo extraInfo = ExtraInfo.builder()
//                            .maxLength(Integer.parseInt(v.getDataLength()))
//                            .build();

                //拓展信息的对象 去掉长度解析
                Map<String, Object> extraInfoMap = Maps.newHashMap();
                Object dataLength;
                if (null != (dataLength = (v.getDataLength())) && CharSequenceUtil.isNumeric(Convert.toStr(dataLength))) {
                    extraInfoMap.put("maxLength", Integer.parseInt(Convert.toStr(dataLength)));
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


            aspectDefinition.setProperties(propertyDefinitionList); //设置属性定义列表
        }
    }

    @Transactional(rollbackFor = GlobalException.class)
    @Override
    public APIResponse deleteAspectModelInformation(String ids) {
        APIResponse response = new APIResponse();
        try {
            log.info("AspectModelInformationServiceImpl.deleteAspectModelInformation,数字模型列表删除的请求参数为:{}", ids);
            if (CharSequenceUtil.isNotBlank(ids)) {
                List<String> idList = CharSequenceUtil.split(ids, ",");
                //需求修改状态不做判断
//                LambdaQueryWrapper<AspectModelInformation> wrapper = new LambdaQueryWrapper<>();
//                wrapper.in(AspectModelInformation::getId, idList);
//                wrapper.in(AspectModelInformation::getModelState, Arrays.asList(Constent.PUBLISH_FINISH_STATE, Constent.UPDATE_STATE));
//                List<AspectModelInformation> list = this.list(wrapper);
//                if (!CollectionUtils.isEmpty(list)) {
//                    response = APIResponse.failure(1, "该记录的状态为“已发布”或“待更新”，不可删除!");
//                } else {
                LambdaQueryWrapper<ModelProperty> twinProQw = new LambdaQueryWrapper<>();
                twinProQw.in(ModelProperty::getAspectId, idList);
                List<ModelProperty> twinProperty2List = modelPropertyService.list(twinProQw);
                if (!CollectionUtils.isEmpty(twinProperty2List)) {
                    AspectModelInformation modelInformation = this.getById(twinProperty2List.get(0).getModelId());
                    response = APIResponse.failure(1, String.format("删除失败！该模型已经被孪生体[%s]的属性[%s]绑定，不可删除!", modelInformation.getCode(), twinProperty2List.get(0).getCode()));
                } else {
                    for (String modelId : idList) {
                        if (StrUtil.isNotEmpty(modelId)) {
                            // 删除模型属性
                            propertyService.deleteByModelId(modelId);
                            // 删除模型服务
                            serviceService.deleteByModelId(modelId);
                            // 删除模型订阅
//                            subscriptionService.deleteByModelId(modelId);
                        }
                    }
                    // 调用构建服务删除
                    for (String id : idList) {
                        aspectClient.delete(id);
                    }
                    // 删除模型基本信息
                    boolean flag = this.removeByIds(idList);
                    if(flag){
                        response = APIResponse.success(0,"删除成功!", idList);
                    } else {
                        throw  new GlobalException("删除失败！");
                    }
                }
            }
            log.info("AspectModelInformationServiceImpl.deleteAspectModelInformation,数字模型列表删除的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            log.error("AspectModelInformationServiceImpl.deleteAspectModelInformation,数字模型列表删除异常:", e);
            throw new GlobalException(e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse queryModelPropertyById(String id) {
        try {
            return APIResponse.success(propertyService.getById(id));
        } catch (Exception e) {
            e.printStackTrace();
            return APIResponse.failure(1, "查询失败.");
        }
    }

    @Override
    public List<AspectModelInformation> queryModelsByIds(String ids) {
        List<AspectModelInformation> list = new ArrayList<>();
        try {
            log.info("AspectModelInformationServiceImpl.queryModelsByIds,数字模型列表查询的请求参数为:{}", ids);
            List<String> idList = new ArrayList<>();
            LambdaQueryWrapper<AspectModelInformation> qw = new LambdaQueryWrapper<>();
            if (CharSequenceUtil.isNotBlank(ids)) {
                idList = CharSequenceUtil.split(ids, ",");
                qw.in(AspectModelInformation::getId, idList);
            }
            list = this.list(qw);
            log.info("AspectModelInformationServiceImpl.queryModelsByIds,数字模型列表查询的响应参数为:{}", JSON.toJSONString(list));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<AspectModelInformation> queryModelsByModelTypeIds(String ids) {
        List<AspectModelInformation> list = new ArrayList<>();
        try {
            log.info("AspectModelInformationServiceImpl.queryModelsByModelTypeIds,数字模型列表查询的请求参数为:{}", ids);
            List<String> idList = new ArrayList<>();
            LambdaQueryWrapper<AspectModelInformation> qw = new LambdaQueryWrapper<>();
            if (CharSequenceUtil.isNotBlank(ids)) {
                idList = CharSequenceUtil.split(ids, ",");
                qw.in(AspectModelInformation::getModelTypeId, idList);
            }
            list = this.list(qw);
            log.info("AspectModelInformationServiceImpl.queryModelsByModelTypeIds,数字模型列表查询的响应参数为:{}", JSON.toJSONString(list));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public PageInfo<AspectModelInformation> getAspectModelList(AspectModelInformationVo query) {

        List<AspectDefinition> aspectListAll = builderAspectsClient.listAll();
        List<AspectModelInformation> list = this.baseMapper.getAspectModelList(query);
        Set<String> idSet = list.stream().map(AspectModelInformation::getId).collect(Collectors.toSet());
        aspectListAll.forEach(aspect -> {
            if (!idSet.contains(aspect.getId())) {

                AspectModelInformation information = new AspectModelInformation();

                information.setId(aspect.getId());
                information.setCode(aspect.getCode()); // 编码
                information.setName(aspect.getName());
                information.setDescription(aspect.getDescription());
                information.setCategory(aspect.getCategory());
                if (Objects.nonNull(aspect.getModelType())) {
                    information.setModelType(aspect.getModelType().name());
                }
                if (Objects.nonNull(aspect.getOriginType())) {
                    information.setOriginType(aspect.getOriginType().name());
                }
                information.setCreateTime(aspect.getCreateTime());
                information.setUpdateTime(aspect.getUpdateTime());
                information.setVersion(aspect.getVersion());
                list.add(information);
            }
        });
        long pageSize = Objects.isNull(query.getPageSize()) ? 20L : query.getPageSize();
        long pageNo = Objects.isNull(query.getPageNo()) ? 1L : query.getPageNo();

        long totalPage = list.size() % pageSize > 0 ? list.size() / pageSize + 1 : list.size() / pageSize;
        if (list.size() < (pageNo - 1) * pageSize) {
            return new PageInfo<>(null, (long) list.size(), totalPage, pageNo, pageSize);
        }
        List<AspectModelInformation> aspectList = list.subList((Integer.parseInt(pageNo + "") - 1) * Integer.parseInt(pageSize + ""), (int) Math.min(pageNo * pageSize, list.size()));
        return new PageInfo<>(aspectList, (long) list.size(), totalPage, pageNo, pageSize);
    }

    @Override
    public APIResponse getDigitalSystemListModels(String name, String description) {
        /*获取数字系统-模型列表*/
        List<DigitalSystemDefinition> list = dtBuilderApi.getDigitalSystemModelList();
        if (StrUtil.isNotEmpty(name) && StrUtil.isNotEmpty(description)) {
            list = list.stream().filter(e -> e.getName().toUpperCase().contains(name.toUpperCase()) || e.getDescription().toUpperCase().contains(description.toUpperCase())).toList();
        } else if (StrUtil.isNotEmpty(name)) {
            list = list.stream().filter(e -> e.getName().toUpperCase().contains(name.toUpperCase())).toList();
        } else if (StrUtil.isNotEmpty(description)) {
            list = list.stream().filter(e -> e.getDescription().toUpperCase().contains(description.toUpperCase())).toList();
        }
        return APIResponse.success(list);
    }

    @Override
    public APIResponse getDigitalSystemModel(String digitalSystemCode) {
        /*获取数字系统详情*/
        String listModels = dtBuilderApi.getDigitalSystemModel(digitalSystemCode);
        if (CharSequenceUtil.isNotBlank(listModels)) {
            JSONObject ja = JSON.parseObject(listModels);
            String code = GetDataByObjectUtill.getStringToObject(ja, "code");
            String msg = GetDataByObjectUtill.getStringToObject(ja, "msg");
            if ("0".equals(code)) {
                JSONObject data = ja.getJSONObject("data");
//                return APIResponse.success(objectMapper.convertValue(data, DigitalSystemDefinition.class));
                return APIResponse.success(JSON.parseObject(ja.getString("data"), DigitalSystemDefinition.class));
            } else {
                log.error("获取数字系统-模型详情失败:" + msg);
                throw new GlobalException(msg);
            }
        }

        return APIResponse.success(new DigitalSystemDefinition());
    }

    public JSONObject definitionGenOriginalByCode(String code) {
        LambdaQueryWrapper<AspectModelInformation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AspectModelInformation::getCode, code);
        AspectModelInformation m = this.getOne(wrapper);
        return m == null ? null : definitionGenOriginal(m.getId());
    }

    public JSONObject definitionGenOriginal(String id) {
        // ---孪生体模型发布---
        log.info("AspectModelInformationServiceImpl.definitionOriginal:数字模型定义:id:{}", id);
        JSONObject modelObj = new JSONObject();
        // 孪生体模型基础信息
        AspectModelInformation modelInformation = this.getById(id);
        if (modelInformation == null) {
            return null;
        }
        // 模型基础信息
        modelObj.put("base", modelInformation);

        // 孪生体模型属性、孪生体模型属性绑定
        List<AspectModelProperty> propertyList = propertyService.listByModelId(modelInformation.getId());
        modelObj.put("properties", propertyList);

        // 孪生体模型服务、孪生体模型服务实现
        List<AspectModelService> modelServiceList = serviceService.listByModelId(modelInformation.getId());
        JSONArray serviceArr = new JSONArray();
        for (AspectModelService modelService : modelServiceList) {
            // 服务
            JSONObject serviceObj = new JSONObject();
            serviceObj.put("base", modelService);
            // 参数
            List<AspectModelServiceParam> modelServiceInfoList = serviceParamService.listByServiceId(modelService.getId());
            serviceObj.put("params", modelServiceInfoList);
            serviceArr.add(serviceObj);
        }
        modelObj.put("services", serviceArr);

        // 孪生体模型订阅
        List<AspectModelSubscription> modelSubscriptionList = subscriptionService.listByModelId(modelInformation.getId());
        modelObj.put("subscriptions", modelSubscriptionList);

        return modelObj;
    }

    /**
     * 自定义的原始模型定义的解析方法
     * @param modelContent 自定义的原始模型定义
     * @return 模型
     */
    public AspectModelInformation definitionGenOriginalResolve(String modelContent) {
        // ---解析自定义的原始模型定义---
        log.info("AspectModelInformationServiceImpl.definitionGenOriginalResolve:数字模型内容::modelContent::{}", modelContent);
        JSONObject customDefinitionObj = JSON.parseObject(modelContent);
        JSONObject baseObj = customDefinitionObj.getJSONObject("base");
        AspectModelInformation tempModelInformation = baseObj.toJavaObject(AspectModelInformation.class);
        JSONObject originalDefObj = this.definitionGenOriginalByCode(tempModelInformation.getCode());
        if (originalDefObj == null) {
            // 若当前模型存在分类，则保存并关联分类
            JSONObject categoryObj = customDefinitionObj.getJSONObject("category");
            AspectModelType tempAspectModelType = categoryObj.toJavaObject(AspectModelType.class);
            LambdaQueryWrapper<AspectModelType> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AspectModelType::getName, tempAspectModelType.getName());
            wrapper.eq(AspectModelType::getAspectModelType, tempAspectModelType.getAspectModelType());
            List<AspectModelType> aspectModelTypeList = aspectModelTypeService.list(wrapper);
            AspectModelType realAspectModelType = null;
            if (!aspectModelTypeList.isEmpty()) {
                realAspectModelType = aspectModelTypeList.get(0);
            } else {
                tempAspectModelType.setCreateTime(LocalDateTime.now());
                tempAspectModelType.setUpdateTime(LocalDateTime.now());
                tempAspectModelType.setCreateUserId(commonInterface.getUserId());
                tempAspectModelType.setUpdateUserId(commonInterface.getUserId());
                aspectModelTypeService.save(tempAspectModelType);
            }
            // 保存模型主体
            String tempModelId = IdUtil.simpleUUID();
            tempModelInformation.setCreateTime(LocalDateTime.now());
            tempModelInformation.setUpdateTime(LocalDateTime.now());
            tempModelInformation.setId(tempModelId);
            tempModelInformation.setCreateUserId(commonInterface.getUserId());
            tempModelInformation.setUpdateUserId(commonInterface.getUserId());
            tempModelInformation.setModelTypeId(realAspectModelType != null ? realAspectModelType.getId() : tempAspectModelType.getId());
            this.save(tempModelInformation);
            // 保存模型属性
            JSONArray propertiesArr = customDefinitionObj.getJSONArray("properties");
            List<AspectModelProperty> tempModelProperty = propertiesArr.toJavaList(AspectModelProperty.class);
            tempModelProperty.forEach(e -> {
                e.setAmiId(tempModelId);
                e.setCreateTime(LocalDateTime.now());
                e.setUpdateTime(LocalDateTime.now());
                e.setCreateUserId(commonInterface.getUserId());
                e.setUpdateUserId(commonInterface.getUserId());
                propertyService.save(e);
            });
            // 保存模型服务
            JSONArray servicesArr = customDefinitionObj.getJSONArray("services");
            for (int i = 0; i < servicesArr.size(); i++) {
                JSONObject eleObj = servicesArr.getJSONObject(i);
                // 服务
                JSONObject serviceObj = eleObj.getJSONObject("base");
                AspectModelService tempModelService = serviceObj.toJavaObject(AspectModelService.class);
                String tempServiceId = IdUtil.simpleUUID();
                tempModelService.setId(tempServiceId);
                tempModelService.setAmiId(tempModelId);
                tempModelService.setCreateUserId(commonInterface.getUserId());
                tempModelService.setUpdateUserId(commonInterface.getUserId());
                serviceService.save(tempModelService);
                // 参数
                JSONArray serviceParamsArr = eleObj.getJSONArray("params");
                List<AspectModelServiceParam> tempModelServiceParamList = serviceParamsArr.toJavaList(AspectModelServiceParam.class);
                tempModelServiceParamList.forEach(e -> {
                    e.setId(IdUtil.simpleUUID());
                    e.setCreateTime(LocalDateTime.now());
                    e.setUpdateTime(LocalDateTime.now());
                    e.setServiceId(tempServiceId);
                    e.setCreateUserId(commonInterface.getUserId());
                    e.setUpdateUserId(commonInterface.getUserId());
                    serviceParamService.save(e);
                });
            }
            // 保存模型订阅
            JSONArray subscriptionsArr = customDefinitionObj.getJSONArray("subscriptions");
            List<AspectModelSubscription> tempModelSubscription = subscriptionsArr.toJavaList(AspectModelSubscription.class);
            tempModelSubscription.forEach(e -> {
                e.setId(IdUtil.simpleUUID());
                e.setCreateTime(LocalDateTime.now());
                e.setUpdateTime(LocalDateTime.now());
                e.setAmiId(tempModelId);
                e.setCreateUserId(commonInterface.getUserId());
                e.setUpdateUserId(commonInterface.getUserId());
                subscriptionService.save(e);
            });

        }
        return tempModelInformation;
    }

    @Override
    public AspectDefinition definition(String id) {
        AspectModelInformation information = this.getById(id);  //获取模型定义的基本信息
        if (information == null) {
            return null;
        }
        return modelCombination(id, null);
    }

    @Override
    public APIResponse<Object> release(String id) {
        // ---数字模型发布---
        log.info("AspectModelInformationServiceImpl.release:数字模型发布:id:{}", id);
        if (StrUtil.isEmpty(id)) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "发布的模型id不能为空！");
        }
        AspectDefinition definition = this.definition(id);
        if (definition == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), String.format("发布失败！该模型id[%s]对应的数字模型源数据不存在！", id));
        }
        String modelJson = JSON.toJSONString(definition, SerializerFeature.DisableCircularReferenceDetect);
        log.info("AspectModelInformationServiceImpl.release:数字模型完整定义发布:modelJson:{}", modelJson);
        APIResponse<Object> releaseResp = aspectClient.release(modelJson);
        log.info("AspectModelInformationServiceImpl.release:数字模型发布结果:{}", JSON.toJSONString(releaseResp));
        return releaseResp;
    }

    @Override
    public APIResponse<AspectDefinition> definitionDetailById(String id) {
        APIResponse<AspectDefinition> response = new APIResponse<>();
        try {
            log.info("AspectModelInformationServiceImpl.definitionDetailById,数字模型的构建定义详情的请求参数id为:{}", id);
            AspectDefinition aspect = aspectClient.detail(id);
            response = APIResponse.success(aspect);
            log.info("AspectModelInformationServiceImpl.definitionDetailById,数字模型的构建定义详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("AspectModelInformationServiceImpl.definitionDetailById,数字模型的构建定义详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, "获取模型定义详情失败！");
        }
        return response;
    }

}
