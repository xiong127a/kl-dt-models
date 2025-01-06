package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.model.entity.*;
import com.zb.kl.busi.model.service.IModelEventFieldService;
import com.zb.kl.busi.model.service.IModelEventSupportService;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.busi.model.vo.ModelEventFieldVo;
import com.zb.kl.busi.model.vo.ModelEventVo;
import com.zb.kl.busi.model.mapper.ModelEventMapper;
import com.zb.kl.busi.model.service.IModelEventService;
import com.zb.kl.client.BuilderTwinningClient;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.util.PageUtils;
import com.zb.kl.util.UuidUtil;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;

/**
 * <p>
 * 模型（孪生体）事件 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:05:43
 */
@Slf4j
@Service
@Transactional
public class ModelEventServiceImpl extends ModelCommonServiceImpl<ModelEventMapper, ModelEvent> implements IModelEventService {

    @Autowired
    private  ObjectMapper objectMapper;
    @Resource
    private CommonInterface commonInterface;
    @Resource
    private IModelInformationService informationService;
    @Resource
    private IModelEventFieldService eventParamService;
    @Resource
    private BuilderTwinningClient twinningClient;
    @Resource
    private IModelEventSupportService eventSupportService;

    @Override
    public APIResponse<List<ModelEvent>> getModelEventList(ModelEvent modelEvent){
        APIResponse<List<ModelEvent>> response=new APIResponse<>();
        try{
            log.info("ModelEventServiceImpl.getModelEventList,模型（孪生体）事件查询列表的请求参数为:{}",JSONObject.toJSONString(modelEvent));
            List<ModelEvent> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelEvent)){
                Map<String, Object> map = objectMapper.convertValue(modelEvent, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelEventServiceImpl.getModelEventList,模型（孪生体）事件查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelEventServiceImpl.getModelEventList,模型（孪生体）事件查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<List<ModelEventVo>> getModelEventFullList(String modelId,
                                                                 String search,
                                                                 String sourceType) {
        log.info("ModelEventServiceImpl.getModelEventFullList, 事件（孪生体、数字模型等）查询构建后的完整列表的请求参数为:{},{},{}", modelId, search, sourceType);
        List<ModelEventVo> retList = new ArrayList<>();
        // 获取当前孪生体模型自定义事件
        LambdaQueryWrapper<ModelEvent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelEvent::getModelId, modelId);
        wrapper.orderByDesc(ModelBaseEntity::getCreateTime);
        List<ModelEvent> modelEventList = this.list(wrapper);
        for (ModelEvent modelService : modelEventList) {
            ModelEventVo modelEventVo = JSONObject.parseObject(JSONObject.toJSONString(modelService), ModelEventVo.class);
            // 添加服务参数
            List<ModelEventField> modelEventFieldList = eventParamService.listByEventId(modelEventVo.getId());
            List<ModelEventFieldVo> modelEventFieldVoList = new ArrayList<>();
            modelEventFieldList.forEach(e -> modelEventFieldVoList.add(JSONObject.parseObject(JSONObject.toJSONString(e), ModelEventFieldVo.class)));
            modelEventVo.setFields(modelEventFieldVoList);
            retList.add(modelEventVo);
        }
        TwinningDefinition definition = twinningClient.detail(modelId);
        if (definition != null) {
            List<EventDefinition> events = definition.getEvents();
            // 去掉当前孪生体模型自定义事件
            Map<String, EventDefinition> eventMap = events.stream().collect(Collectors.toMap(EventDefinition::getCode, Function.identity(), (value1, value2) -> value1));
            modelEventList.forEach(e -> eventMap.remove(e.getCode()));
            // 组装新的VO
            List<EventDefinition> tempList = new ArrayList<>(eventMap.values());
            for (EventDefinition eventDefinition : tempList) {
                ModelEventVo eventVo = new ModelEventVo();
                eventVo.setId(eventDefinition.getId());
                eventVo.setName(eventDefinition.getName());
                eventVo.setCode(eventDefinition.getCode());
                eventVo.setDescription(eventDefinition.getDescription());
                eventVo.setModelId(definition.getId());
                eventVo.setCategory(eventDefinition.getCategory());
                eventVo.setEventType(eventDefinition.getEventType());
                eventVo.setOriginType(eventDefinition.getOriginType());
                // 来源
                eventVo.setSourceType(eventDefinition.getSourceType());
                eventVo.setSourceCode(eventDefinition.getSourceCode());
                // 时间
                eventVo.setCreateTime(eventDefinition.getCreateTime());
                eventVo.setUpdateTime(eventDefinition.getUpdateTime());
                // 参数
                List<ModelEventFieldVo> fieldList = new ArrayList<>();
                for (FieldDefinition parameter : eventDefinition.getFields()) {
                    ModelEventFieldVo eventParamVo = new ModelEventFieldVo();
                    eventParamVo.setId(parameter.getId());
                    eventParamVo.setName(parameter.getName());
                    eventParamVo.setCode(parameter.getCode());
                    eventParamVo.setDescription(parameter.getDescription());
                    eventParamVo.setDataType(parameter.getDataType());
                    eventParamVo.setOrdinal(parameter.getOrder());
                    eventParamVo.setExtraInfo(JSON.toJSONString(parameter.getExtraInfos()));
                    eventParamVo.setCreateTime(parameter.getCreateTime());
                    eventParamVo.setUpdateTime(parameter.getUpdateTime());
                    fieldList.add(eventParamVo);
                }
                eventVo.setFields(fieldList);
                retList.add(eventVo);
            }
        }
        // 搜索筛选
        retList = filtration(retList, search, sourceType);
        // 填充所属能力中心
        retList.forEach(e -> {
            List<ModelEventSupport> supportList = eventSupportService.listByCondition(e.getId(), null);
            if (!supportList.isEmpty()) {
                ModelEventSupport support = supportList.get(0);
                e.setAbilityName(support.getAbilityName());
                e.setAbilityCode(support.getAbilityCode());
            }
        });
        return APIResponse.success(retList);
    }

    /**
     * 搜索过滤
     * @param list 需要过滤的集合
     * @param search 名称、编码、描述
     * @param sourceType 来源
     * @return 过滤后的集合
     */
    private List<ModelEventVo> filtration(List<ModelEventVo> list, String search, String sourceType) {
        if (StrUtil.isNotEmpty(search)) {
            list = list.stream().filter(e -> (e.getName() != null && e.getName().contains(search)) || (e.getCode() != null && e.getCode().contains(search)) || (e.getDescription() != null && e.getDescription().contains(search))).toList();
        }
        if (StrUtil.isNotEmpty(sourceType)) {
            list = list.stream().filter(e -> e.getSourceType().equalsIgnoreCase(sourceType)).toList();
        }
        return list;
    }

    @Override
    public APIResponse<IPage<ModelEventVo>> getModelEventFullPageList(String modelId,
                                                                 String search,
                                                                 String sourceType, long current, long size) {
        log.info("ModelEventServiceImpl.getModelEventFullPageList, 事件（孪生体、数字模型等）查询构建后的完整分页列表的请求参数为:{},{},{},{},{}", modelId, search, sourceType, current, size);
        APIResponse<List<ModelEventVo>> modelEventFullList = getModelEventFullList(modelId, search, sourceType);
        return APIResponse.success(PageUtils.pageList(modelEventFullList.getData(), current, size));
    }

    @Override
    public APIResponse<PageInfo<ModelEvent>> getModelEventPageList(ModelEventVo modelEvent){
        APIResponse<PageInfo<ModelEvent>> response=new APIResponse<>();
        try{
            log.info("ModelEventServiceImpl.getModelEventPageList,模型（孪生体）事件分页查询列表的请求参数为:{}",JSONObject.toJSONString(modelEvent));
            if(ObjectUtil.isNotEmpty(modelEvent)){
                QueryWrapper<ModelEvent> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(modelEvent, new TypeReference<Map<String, Object>>() {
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

                IPage<ModelEvent> page = new Page<>(pageNo, pageSize);
                IPage<ModelEvent> pageInfo = this.page(page, qw);
                PageInfo<ModelEvent> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("ModelEventServiceImpl.getModelEventPageList,模型（孪生体）事件分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelEventServiceImpl.getModelEventPageList,模型（孪生体）事件分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<ModelEventVo> getModelEventDetailById(String id) {
        APIResponse<ModelEventVo> response;
        try {
            log.info("ModelEventServiceImpl.getModelEventDetailById,模型（孪生体）事件的详情的请求参数id为:{}", id);
            ModelEventVo eventVo = new ModelEventVo();
            if (StrUtil.isNotBlank(id)) {
                ModelEvent modelEvent = this.getById(id);
                if (modelEvent != null) {
                    eventVo = JSONObject.parseObject(JSONObject.toJSONString(modelEvent), ModelEventVo.class);
                    LambdaQueryWrapper<ModelEventField> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(ModelEventField::getEventId, id);
                    List<ModelEventField> list = eventParamService.list(wrapper);
                    List<ModelEventFieldVo> listVo = JSONObject.parseArray(JSONArray.toJSONString(list), ModelEventFieldVo.class);
                    eventVo.setFields(listVo);
                    List<ModelEventSupport> supportList = eventSupportService.listByCondition(id, null);
                    if (!supportList.isEmpty()) {
                        ModelEventSupport support = supportList.get(0);
                        eventVo.setAbilityName(support.getAbilityName());
                        eventVo.setAbilityCode(support.getAbilityCode());
                    }
                }
            }
            response = APIResponse.success(eventVo);
            log.info("ModelEventServiceImpl.getModelEventDetailById,模型（孪生体）事件的详情的响应结果为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelEventServiceImpl.getModelEventDetailById,模型（孪生体）事件的详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure();
        }
        return response;
    }


    @Override
    public APIResponse<Object> saveOrUpdateModelEvent(ModelEventVo modelEventVo){
        APIResponse<Object> response = APIResponse.failure(1,"保存失败!");
        try{
            log.info("ModelEventServiceImpl.saveOrUpdateModelEvent,模型（孪生体）事件新增或者修改的请求参数为:{}", JSONObject.toJSONString(modelEventVo));
            APIResponse<Object> checkResponse = check(modelEventVo);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), checkResponse.getCode())) {
                return checkResponse;
            }
            if(StrUtil.isNotBlank(modelEventVo.getId())){
                modelEventVo.setUpdaterId(commonInterface.getUserId());
                modelEventVo.setUpdateTime(LocalDateTime.now());
            } else {
                modelEventVo.setId(IdUtil.simpleUUID());
                modelEventVo.setDeleted(false);
                modelEventVo.setCreatorId(commonInterface.getUserId());
                modelEventVo.setUpdaterId(commonInterface.getUserId());
                modelEventVo.setCreateTime(LocalDateTime.now());
                modelEventVo.setUpdateTime(LocalDateTime.now());
                modelEventVo.setSourceType(OriginType.UserDef.name());
                ModelInformation modelInformation = informationService.getById(modelEventVo.getModelId());
                if (modelInformation != null) {
                    modelEventVo.setSourceCode(modelInformation.getCode());
                }
            }
            boolean flag = this.saveOrUpdate(modelEventVo);
            if(flag){
                response=APIResponse.success(0,"成功!", modelEventVo.getModelId());
            }else {
                response=APIResponse.failure(1,"失败!");
            }
            List<ModelEventFieldVo> eventFieldList = modelEventVo.getFields();
            LambdaQueryWrapper<ModelEventField> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelEventField::getEventId, modelEventVo.getId());
            eventParamService.remove(wrapper);
            if(CollectionUtils.isNotEmpty(eventFieldList)){
                eventFieldList.forEach(service ->{
                    if(StringUtils.isEmpty(service.getId())){
                        service.setId(UuidUtil.getUuid());
                    }
                    service.setEventId(modelEventVo.getId());
                });
                List<ModelEventField> infoList = new ArrayList<>();
                for (ModelEventFieldVo vo : eventFieldList) {
                    ModelEventField info = (ModelEventField) vo;
                    info.setUpdaterId(commonInterface.getUserId());
                    info.setCreatorId(commonInterface.getUserId());
                    info.setDeleted(false);
                    info.setCreateTime(LocalDateTime.now());
                    info.setUpdateTime(LocalDateTime.now());
                    infoList.add(info);
                }
                eventParamService.saveBatch(infoList);
            }
            // 记录跟领域相关的服务
            if (StrUtil.isNotEmpty(modelEventVo.getAbilityCode())) {
                List<ModelEventSupport> modelServiceSupportList = eventSupportService.listByCondition(modelEventVo.getId(), modelEventVo.getAbilityCode());
                ModelEventSupport support;
                if (modelServiceSupportList.isEmpty()) {
                    support = new ModelEventSupport();
                    support.setId(IdUtil.simpleUUID());
                    support.setModelId(modelEventVo.getModelId());
                    support.setEventId(modelEventVo.getId());
                    support.setAbilityCode(modelEventVo.getAbilityCode());
                    support.setAbilityName(modelEventVo.getAbilityName());
                    support.setDeleted(false);
                    support.setCreatorId(commonInterface.getUserId());
                    support.setCreateTime(LocalDateTime.now());
                } else {
                    support = modelServiceSupportList.get(0);
                    support.setUpdaterId(commonInterface.getUserId());
                }
                support.setUpdaterId(commonInterface.getUserId());
                support.setUpdateTime(LocalDateTime.now());
                eventSupportService.saveOrUpdate(support);
            }
            log.info("ModelEventServiceImpl.saveOrUpdateModelEvent,模型（孪生体）事件新增或者修改的响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelEventServiceImpl.saveOrUpdateModelEvent,模型（孪生体）事件新增或者修改的异常:{}", e.getMessage());
        }
        return response;
    }

//    private APIResponse<Object> checkEvent(ModelEventVo modelEventVo) {
//        // 检查name是否填写
//        if (StrUtil.isEmpty(modelEventVo.getName())) {
//            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，名称[name]缺失！");
//        }
//        // 检查code是否填写
//        if (StrUtil.isEmpty(modelEventVo.getCode())) {
//            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]缺失！");
//        }
//        // 检查modelId是否填写
//        if (StrUtil.isEmpty(modelEventVo.getModelId())) {
//            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]缺失！");
//        } else {
//            ModelInformation modelInformation = informationService.getById(modelEventVo.getModelId());
//            if (modelInformation == null) {
//                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]错误，对应模型不存在！");
//            }
//        }
//        // 新增code不能重复
//        if (StrUtil.isEmpty(modelEventVo.getId())) {
//            LambdaQueryWrapper<ModelEvent> wrapper = new LambdaQueryWrapper<>();
//            wrapper.eq(ModelEvent::getCode, modelEventVo.getCode());
//            wrapper.eq(ModelEvent::getModelId, modelEventVo.getModelId());
//            List<ModelEvent> list = this.list(wrapper);
//            if (!list.isEmpty()) {
//                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]已存在！");
//            }
//            // 编辑code不能重复
//        } else {
//            LambdaQueryWrapper<ModelEvent> wrapper = new LambdaQueryWrapper<>();
//            wrapper.eq(ModelEvent::getCode, modelEventVo.getCode());
//            wrapper.eq(ModelEvent::getId, modelEventVo.getId());
//            wrapper.eq(ModelEvent::getModelId, modelEventVo.getModelId());
//            List<ModelEvent> list = this.list(wrapper);
//            if (list.isEmpty()) {
//                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，该事件id下无数据！");
//            }
//            if (list.size() > 1) {
//                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]已存在！");
//            }
//        }
//        return APIResponse.success();
//    }

//    @Override
//    public boolean deleteByModelId(String modelId) {
//        LambdaUpdateWrapper<ModelEvent> wrapper = new LambdaUpdateWrapper<>();
//        wrapper.eq(ModelEvent::getModelId, modelId);
//        List<ModelEvent> list = this.list(wrapper);
//        List<String> idList = list.stream().map(ModelEvent::getId).toList();
//        if (!idList.isEmpty()) {
//            APIResponse<Object> response = deleteModelEvent(String.join(",", idList));
//            return ResponseCode.SUCCESS.getCode().equals(response.getCode());
//        }
//        return false;
//    }

    @Override
    protected APIResponse<Object> check(ModelEvent modelElementVo) {
        if (StrUtil.isNotEmpty(modelElementVo.getModelId())) {
            ModelInformation modelInformation = informationService.getById(modelElementVo.getModelId());
            if (modelInformation == null) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]错误，对应模型不存在！");
            }
        }
        return super.check(modelElementVo);
    }

    @Override
    public APIResponse<Object> deleteModelEvent(String ids) {
        APIResponse<Object> response = super.deleteModelElement(ids);
        if (ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
            try{
                log.info("ModelEventServiceImpl.deleteModelEvent,模型（孪生体）事件删除的请求参数为:{}",ids);
                List<String> idList = StrUtil.split(ids, ",");
                for (String eventId : idList) {
                    LambdaQueryWrapper<ModelEventField> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(ModelEventField::getEventId, eventId);
                    eventParamService.remove(wrapper);
                    // 删除事件支撑数据（能力相关）
                    eventSupportService.deleteByEventId(eventId);
                }
                log.info("ModelEventServiceImpl.deleteModelEvent,模型（孪生体）事件删除的响应参数为:{}",JSONObject.toJSONString(response));
            }catch (Exception e){
                log.error("ModelEventServiceImpl.deleteModelEvent,模型（孪生体）事件删除异常:{}", e.getMessage());
            }
        }
        return response;
    }

//    @Override
//    public List<ModelEvent> listByModelId(String modelId) {
//        LambdaQueryWrapper<ModelEvent> wrapper = new LambdaQueryWrapper<>();
//        wrapper.eq(ModelEvent::getModelId, modelId);
//        return this.list(wrapper);
//    }


}