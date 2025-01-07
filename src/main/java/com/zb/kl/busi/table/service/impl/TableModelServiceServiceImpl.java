package com.zb.kl.busi.table.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.model.entity.*;
import com.zb.kl.busi.model.service.impl.ModelCommonServiceImpl;
import com.zb.kl.busi.model.vo.ModelServiceVo;
import com.zb.kl.busi.table.vo.TableModelServiceParamVo;
import com.zb.kl.busi.table.entity.TableModelInformation;
import com.zb.kl.busi.table.entity.TableModelService;
import com.zb.kl.busi.table.entity.TableModelServiceParam;
import com.zb.kl.busi.table.service.ITableModelInformationService;
import com.zb.kl.busi.table.service.ITableModelServiceParamService;
import com.zb.kl.busi.table.vo.TableModelServiceVo;
import com.zb.kl.busi.table.mapper.TableModelServiceMapper;
import com.zb.kl.busi.table.service.ITableModelServiceService;
import com.zb.kl.client.BuilderDataTableClient;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.util.PageUtils;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;

/**
 * <p>
 * table_model_service 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:09:25
 */
@Slf4j
@Service
@Transactional
public class TableModelServiceServiceImpl extends ModelCommonServiceImpl<TableModelServiceMapper, TableModelService> implements ITableModelServiceService {

    @Autowired
    private  ObjectMapper objectMapper;
    @Resource
    private CommonInterface commonInterface;
    @Resource
    private ITableModelInformationService informationService;
    @Resource
    private ITableModelServiceParamService serviceParamService;
    @Resource
    private BuilderDataTableClient dataTableClient;

    public APIResponse<List<TableModelServiceVo>> getModelServiceFullList(String modelId,
                                                                       String search,
                                                                       String sourceType,
                                                                       String processType) {
        log.info("ModelServiceServiceImpl.getModelServiceFullList,服务（孪生体、数字模型等）查询构建后的完整列表的请求参数为:{},{},{},{}", modelId, search, sourceType, processType);
        List<TableModelServiceVo> retList = new ArrayList<>();
        // 获取当前孪生体模型自定义服务（及服务实现）
        LambdaQueryWrapper<TableModelService> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TableModelService::getModelId, modelId);
        wrapper.orderByDesc(ModelBaseEntity::getCreateTime);
        List<TableModelService> modelServiceList = this.list(wrapper);
        TableModelInformation tableModelInformation = informationService.getById(modelId);
        for (TableModelService modelService : modelServiceList) {
            TableModelServiceVo modelServiceVo = JSONObject.parseObject(JSONObject.toJSONString(modelService), TableModelServiceVo.class);
            // 添加服务参数
            List<TableModelServiceParam> modelServiceParamList = serviceParamService.listByServiceId(modelServiceVo.getId());
            List<TableModelServiceParamVo> modelServiceParamVoList = new ArrayList<>();
            modelServiceParamList.forEach(modelServiceParam -> modelServiceParamVoList.add(JSONObject.parseObject(JSONObject.toJSONString(modelServiceParam), com.zb.kl.busi.table.vo.TableModelServiceParamVo.class)));
            modelServiceVo.setParams(modelServiceParamVoList);
            modelServiceVo.setSourceType(OriginType.UserDef.name());
            modelServiceVo.setSourceCode(tableModelInformation.getCode());
            retList.add(modelServiceVo);
        }
        DataTableDefinition definition = dataTableClient.detail(modelId);
        if (definition != null) {
            List<ServiceDefinition> services = definition.getServices();
            List<ServiceImplementationDefinition> serviceImplementations = definition.getServiceImplementations();
            // 去掉当前孪生体模型自定义服务及服务实现
            Map<String, ServiceDefinition> serviceMap = services.stream().collect(Collectors.toMap(ServiceDefinition::getCode, Function.identity(), (value1, value2) -> value1));
            Map<String, ServiceImplementationDefinition> serviceImplementationsMap = serviceImplementations.stream().collect(Collectors.toMap(ServiceImplementationDefinition::getCode, Function.identity(), (value1, value2) -> value1));
            modelServiceList.forEach(e -> serviceMap.remove(e.getCode()));
            modelServiceList.forEach(e -> serviceImplementationsMap.remove(e.getCode()));
            // 组装新的VO
            List<ServiceDefinition> tempList = new ArrayList<>(serviceMap.values());
            for (ServiceDefinition serviceDefinition : tempList) {
                ServiceImplementationDefinition serviceImplementationDefinition = serviceImplementationsMap.get(serviceDefinition.getCode());

                TableModelServiceVo serviceVo = new TableModelServiceVo();
                serviceVo.setId(serviceDefinition.getId());
                serviceVo.setName(serviceDefinition.getName());
                serviceVo.setCode(serviceDefinition.getCode());
                serviceVo.setDescription(serviceDefinition.getDescription());
//                serviceVo.setModelId(definition.getId());
                // 来源
                serviceVo.setSourceType(serviceDefinition.getSourceType());
                serviceVo.setSourceCode(serviceDefinition.getSourceCode());
                // 时间
                serviceVo.setCreateTime(serviceDefinition.getCreateTime());
                serviceVo.setUpdateTime(serviceDefinition.getUpdateTime());
                // 参数
                List<TableModelServiceParamVo> paramList = new ArrayList<>();
                for (FieldDefinition parameter : serviceDefinition.getParameters()) {
                    TableModelServiceParamVo serviceInfoVo = new TableModelServiceParamVo();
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
                serviceVo.setParams(paramList);
                // 响应
                FieldDefinition result = serviceDefinition.getResult();
                serviceVo.setResponseName(result.getName());
                serviceVo.setResponseType(result.getDataType());
                serviceVo.setResponseDescription(result.getDescription());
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
        retList = serviceFiltration(retList, search, sourceType, processType);
        return APIResponse.success(retList);
    }

    private List<TableModelServiceVo> serviceFiltration(List<TableModelServiceVo> list, String search, String sourceType, String processType) {
        if (StrUtil.isNotEmpty(search)) {
            list = list.stream().filter(e -> (e.getName() != null && e.getName().contains(search)) || (e.getCode() != null && e.getCode().contains(search)) || (e.getDescription() != null && e.getDescription().contains(search))).toList();
        }
        if (StrUtil.isNotEmpty(sourceType)) {
            list = list.stream().filter(e -> e.getSourceType().equalsIgnoreCase(sourceType)).toList();
        }
        if (StrUtil.isNotEmpty(processType)) {
            list = list.stream().filter(e -> e.getProcessType().equalsIgnoreCase(processType)).toList();
        }
        return list;
    }

    @Override
    public APIResponse<IPage<TableModelServiceVo>> getModelServiceFullPageList(String modelId, String search, String sourceType, String processType, long current, long size) {
        APIResponse<List<TableModelServiceVo>> response = getModelServiceFullList(modelId, search, sourceType, processType);
        return APIResponse.success(PageUtils.pageList(response.getData(), current, size));
    }

    @Override
    public APIResponse<List<TableModelService>> getTableModelServiceList(TableModelService tableModelService){
        APIResponse<List<TableModelService>> response=new APIResponse<>();
        try{
            log.info("TableModelServiceServiceImpl.getTableModelServiceList,table_model_service查询列表的请求参数为:{}",JSONObject.toJSONString(tableModelService));
            List<TableModelService> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(tableModelService)){
                Map<String, Object> map = objectMapper.convertValue(tableModelService, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("TableModelServiceServiceImpl.getTableModelServiceList,table_model_service查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("TableModelServiceServiceImpl.getTableModelServiceList,table_model_service查询列表异常:{}", e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<TableModelService>> getTableModelServicePageList(TableModelServiceVo tableModelService){
        APIResponse<PageInfo<TableModelService>> response=new APIResponse<>();
        try{
            log.info("TableModelServiceServiceImpl.getTableModelServicePageList,table_model_service分页查询列表的请求参数为:{}",JSONObject.toJSONString(tableModelService));
            if(ObjectUtil.isNotEmpty(tableModelService)){
                QueryWrapper<TableModelService> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(tableModelService, new TypeReference<Map<String, Object>>() {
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

                IPage<TableModelService> page = new Page<>(pageNo, pageSize);
                IPage<TableModelService> pageInfo = this.page(page, qw);
                PageInfo<TableModelService> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("TableModelServiceServiceImpl.getTableModelServicePageList,table_model_service分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("TableModelServiceServiceImpl.getTableModelServicePageList,table_model_service分页查询列表的异常:{}", e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<TableModelService> getTableModelServiceDetailById(String id) {
        APIResponse<TableModelService> response = new APIResponse<>();
        try {
            log.info("TableModelServiceServiceImpl.getTableModelServiceDetailById, 模型服务详情的请求参数id为:{}", id);
            TableModelService tableModelService = new TableModelService();
            if (StrUtil.isNotBlank(id)) {
                tableModelService=this.getById(id);
            }
            response = APIResponse.success(tableModelService);
            log.info("TableModelServiceServiceImpl.getTableModelServiceDetailById, 模型服务的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("TableModelServiceServiceImpl.getTableModelServiceDetailById, 模型服务的详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }

    @Override
    protected APIResponse<Object> check(TableModelService modelElementVo) {
        if (StrUtil.isNotEmpty(modelElementVo.getModelId())) {
            TableModelInformation modelInformation = informationService.getById(modelElementVo.getModelId());
            if (modelInformation == null) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]错误，对应模型不存在！");
            }
        }
        return super.check(modelElementVo);
    }

    @Override
    public APIResponse<Object> saveOrUpdateTableModelService(TableModelServiceVo modelServiceVo){
        APIResponse<Object> response = APIResponse.failure();
        try{
            log.info("TableModelServiceServiceImpl.saveOrUpdateTableModelService, 模型服务新增或编辑的请求参数为:{}", JSONObject.toJSONString(modelServiceVo));
            APIResponse<Object> checkResponse = check(modelServiceVo);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), checkResponse.getCode())) {
                return checkResponse;
            }
            if(StrUtil.isNotBlank(modelServiceVo.getId())){
                modelServiceVo.setUpdaterId(commonInterface.getUserId());
                modelServiceVo.setUpdateTime(LocalDateTime.now());
            } else {
                modelServiceVo.setId(IdUtil.simpleUUID());
                modelServiceVo.setDeleted(false);
                modelServiceVo.setCreatorId(commonInterface.getUserId());
                modelServiceVo.setUpdaterId(commonInterface.getUserId());
                modelServiceVo.setCreateTime(LocalDateTime.now());
                modelServiceVo.setUpdateTime(LocalDateTime.now());
            }
            boolean flag = this.saveOrUpdate(modelServiceVo);
            if(flag){
                response=APIResponse.success(0,"成功!", modelServiceVo.getModelId());
            }else {
                response=APIResponse.failure(1,"失败!");
            }
            List<com.zb.kl.busi.table.vo.TableModelServiceParamVo> serviceParamVoList = modelServiceVo.getParams();
            LambdaQueryWrapper<TableModelServiceParam> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TableModelServiceParam::getServiceId, modelServiceVo.getId());
            serviceParamService.remove(wrapper);
            if(CollectionUtils.isNotEmpty(serviceParamVoList)){
                serviceParamVoList.forEach(service ->{
                    if(StringUtils.isEmpty(service.getId())){
                        service.setId(IdUtil.simpleUUID());
                    }
                    service.setServiceId(modelServiceVo.getId());
                });
                List<TableModelServiceParam> infoList = new ArrayList<>();
                for (com.zb.kl.busi.table.vo.TableModelServiceParamVo vo : serviceParamVoList) {
                    TableModelServiceParam info = (TableModelServiceParam) vo;
                    info.setId(IdUtil.simpleUUID());
                    info.setServiceId(modelServiceVo.getId());
                    info.setUpdaterId(commonInterface.getUserId());
                    info.setCreatorId(commonInterface.getUserId());
                    info.setDeleted(false);
                    info.setCreateTime(LocalDateTime.now());
                    info.setUpdateTime(LocalDateTime.now());
                    infoList.add(info);
                }
                serviceParamService.saveBatch(infoList);
            }
            log.info("TableModelServiceServiceImpl.saveOrUpdateTableModelService, 模型服务新增或编辑的响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("TableModelServiceServiceImpl.saveOrUpdateTableModelService, 模型服务新增或编辑的异常:{}", e.getMessage());
            throw new GlobalException(" 模型服务新增或编辑失败！");
        }
        return response;
    }

    @Override
    public APIResponse<Object> deleteTableModelService(String ids) {
        APIResponse<Object> response = APIResponse.failure();
        try{
            log.info("TableModelServiceServiceImpl.deleteTableModelService, 模型服务删除的请求参数为:{}",ids);
            response = super.deleteModelElement(ids);
            if (ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
                List<String> idList = StrUtil.split(ids, ",");
                for (String id : idList) {
                    serviceParamService.deleteByServiceId(id);
                }
            }
            log.info("TableModelServiceServiceImpl.deleteTableModelService, 模型服务删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("TableModelServiceServiceImpl.deleteTableModelService, 模型服务删除异常:{}", e.getMessage());
            throw new GlobalException("模型服务删除失败！");
        }
        return response;
    }

  
}