package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.model.entity.*;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.busi.model.service.IModelSubscriptionSupportService;
import com.zb.kl.busi.model.vo.ModelSubscriptionVo;
import com.zb.kl.busi.model.mapper.ModelSubscriptionMapper;
import com.zb.kl.busi.model.service.IModelSubscriptionService;
import com.zb.kl.client.BuilderTwinningClient;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.util.PageUtils;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import jakarta.annotation.Resource;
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
 * 模型（孪生体模型）订阅 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-18 11:15:13
 */
@Slf4j
@Service
@Transactional
public class ModelSubscriptionServiceImpl extends ModelCommonServiceImpl<ModelSubscriptionMapper, ModelSubscription> implements IModelSubscriptionService {

    @Resource
    protected IModelInformationService informationService;

    @Autowired
    private  ObjectMapper objectMapper;
    @Resource
    private CommonInterface commonInterface;
    @Resource
    private BuilderTwinningClient twinningClient;
    @Resource
    private IModelSubscriptionSupportService subscriptionSupportService;

    @Override
    public APIResponse<List<ModelSubscription>> getModelSubscriptionList(ModelSubscription modelSubscription){
        APIResponse<List<ModelSubscription>> response=new APIResponse<>();
        try{
            log.info("ModelSubscriptionServiceImpl.getModelSubscriptionList,模型（孪生体模型）订阅查询列表的请求参数为:{}",JSONObject.toJSONString(modelSubscription));
            List<ModelSubscription> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelSubscription)){
                Map<String, Object> map = objectMapper.convertValue(modelSubscription, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelSubscriptionServiceImpl.getModelSubscriptionList,模型（孪生体模型）订阅查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelSubscriptionServiceImpl.getModelSubscriptionList,模型（孪生体模型）订阅查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<List<ModelSubscriptionVo>> getModelSubscriptionFullList(String modelId, String eventName, String search, Boolean isEnable,String entityCode) {
        log.info("ModelSubscriptionServiceImpl.getModelSubscriptionFullList, 订阅（孪生体、数字模型等）查询构建后的完整列表的请求参数为:{},{},{},{},{}", modelId, eventName, search, isEnable,entityCode);
        List<ModelSubscriptionVo> retList = new ArrayList<>();
        // 获取当前孪生体模型自定义服务（及服务实现）
        LambdaQueryWrapper<ModelSubscription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelSubscription::getModelId, modelId);
        if (StrUtil.isNotEmpty(eventName)) {
            wrapper.like(ModelSubscription::getEventName, eventName);
        }
        if (isEnable != null) {
            wrapper.eq(ModelSubscription::getEnable, isEnable);
        }
        if (StrUtil.isNotEmpty(search)) {
            wrapper.and( w -> {
                w.like(ModelSubscription::getCode, search).or();
                w.like(ModelSubscription::getName, search).or();
                w.like(ModelSubscription::getDescription, search);
            });
        }
        wrapper.orderByDesc(ModelBaseEntity::getCreateTime);
        List<ModelSubscription> modelSubscriptionList = this.list(wrapper);
        for (ModelSubscription modelSubscription : modelSubscriptionList) {
            retList.add(JSONObject.parseObject(JSONObject.toJSONString(modelSubscription), ModelSubscriptionVo.class));
        }
        TwinningDefinition definition = twinningClient.detail(modelId);
        if (definition != null) {
            List<SubscriptionDefinition> subscriptions = definition.getSubscriptions();
            // 去掉当前孪生体模型自定义订阅
            Map<String, SubscriptionDefinition> subscriptionMap = subscriptions.stream().collect(Collectors.toMap(SubscriptionDefinition::getCode, Function.identity(), (value1, value2) -> value1));
            modelSubscriptionList.forEach(e -> subscriptionMap.remove(e.getCode()));
            // 组装新的VO
            List<SubscriptionDefinition> tempList = new ArrayList<>(subscriptionMap.values());
            for (SubscriptionDefinition subscriptionDefinition : tempList) {
                ModelSubscriptionVo subscription = new ModelSubscriptionVo();
                subscription.setId(subscriptionDefinition.getId());
                subscription.setName(subscriptionDefinition.getName());
                subscription.setCode(subscriptionDefinition.getCode());
                subscription.setDescription(subscriptionDefinition.getDescription());
                subscription.setModelId(definition.getId());
                subscription.setEventName(subscriptionDefinition.getEventName());
                subscription.setEventCode(subscriptionDefinition.getEventCode());
                // 来源
                subscription.setSourceType(subscriptionDefinition.getSourceType());
                subscription.setSourceCode(subscriptionDefinition.getSourceCode());
                // 时间
                subscription.setCreateTime(subscriptionDefinition.getCreateTime());
                subscription.setUpdateTime(subscriptionDefinition.getUpdateTime());
                // 触发信息
                SubscriptionDefinition.Trigger trigger = subscriptionDefinition.getTrigger();
                if (trigger != null) {
                    subscription.setTriggerCode(trigger.getTriggerCode());
                    subscription.setTriggerType(trigger.getTriggerType());
                    subscription.setTriggerEntitySetType(trigger.getEntitySetType());
//                    subscription.setTriggerEntitySet(JSON.toJSONString(trigger.getEntitySet()));
                    subscription.setTriggerEntitySet(trigger.getEntitySet());
                    subscription.setTriggerEntityRuleCode(trigger.getEntityRuleCode());
                    subscription.setTriggerEntityRelationCode(trigger.getEntityRelationCode());
                    subscription.setTriggerMemberCode(trigger.getMemberCode());
                }
                // 订阅信息
                SubscriptionDefinition.Subscriber subscriber = subscriptionDefinition.getSubscriber();
                if (subscriber != null) {
                    subscription.setSubscriberEntitySetType(subscriber.getEntitySetType());
//                    subscription.setSubscriberEntitySet(JSON.toJSONString(subscriber.getEntitySet()));
                    subscription.setSubscriberEntitySet(subscriber.getEntitySet());
                    subscription.setSubscriberEntityRuleCode(subscriber.getEntityRuleCode());
                }
                // 回调
                SubscriptionDefinition.Callback callback = subscriptionDefinition.getCallback();
                if (callback != null) {
                    subscription.setCallbackProcessType(callback.getProcessType());
                    subscription.setCallbackProcessCode(callback.getProcessCode());
                }
                retList.add(subscription);
            }
        }
        // 搜索筛选
        retList = filtration(retList, search, eventName, isEnable,entityCode);
        // 填充所属能力中心
        retList.forEach(e -> {
            List<ModelSubscriptionSupport> supportList = subscriptionSupportService.listByCondition(e.getId(), null);
            if (!supportList.isEmpty()) {
                ModelSubscriptionSupport support = supportList.get(0);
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
     * @param eventName 事件名称
     * @param isAsync 是否异步标识
     * @return 过滤后的集合
     */
    private List<ModelSubscriptionVo> filtration(List<ModelSubscriptionVo> list, String search, String eventName, Boolean isAsync,String entityCode) {
        if (StrUtil.isNotEmpty(search)) {
            list = list.stream().filter(e -> (e.getName() != null && e.getName().contains(search)) || (e.getCode() != null && e.getCode().contains(search)) || (e.getDescription() != null && e.getDescription().contains(search))).toList();
        }
        if (StrUtil.isNotEmpty(eventName)) {
            list = list.stream().filter(e -> e.getEventName() != null && e.getEventName().contains(eventName)).toList();
        }
        if (isAsync != null) {
            list = list.stream().filter(e -> e.getAsync() == isAsync).toList();
        }
        if(StrUtil.isNotBlank(entityCode)){
            list = list.stream().filter(e -> e.getSubscriberEntitySet() != null && e.getSubscriberEntitySet().contains(entityCode)).toList();
        }
        return list;
    }

    @Override
    public APIResponse<IPage<ModelSubscriptionVo>> getModelSubscriptionFullPageList(String modelId, String eventName, String search, Boolean isEnable, long current, long size,String entityCode) {
        log.info("ModelSubscriptionServiceImpl.getModelSubscriptionFullPageList, 订阅（孪生体、数字模型等）查询构建后的完整分页列表的请求参数为:{},{},{},{},{},{},{}", modelId, eventName, search, isEnable, current, size,entityCode);
        APIResponse<List<ModelSubscriptionVo>> modelSubscriptionFullList = getModelSubscriptionFullList(modelId, eventName, search, isEnable,entityCode);
        return APIResponse.success(PageUtils.pageList(modelSubscriptionFullList.getData(), current, size));
    }

    @Override
    public APIResponse<PageInfo<ModelSubscription>> getModelSubscriptionPageList(ModelSubscriptionVo modelSubscription){
        APIResponse<PageInfo<ModelSubscription>> response=new APIResponse<>();
        try{
            log.info("ModelSubscriptionServiceImpl.getModelSubscriptionPageList,模型（孪生体模型）订阅分页查询列表的请求参数为:{}",JSONObject.toJSONString(modelSubscription));
            if(ObjectUtil.isNotEmpty(modelSubscription)){
                QueryWrapper<ModelSubscription> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(modelSubscription, new TypeReference<Map<String, Object>>() {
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

                IPage<ModelSubscription> page = new Page<>(pageNo, pageSize);
                IPage<ModelSubscription> pageInfo = this.page(page, qw);
                PageInfo<ModelSubscription> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("ModelSubscriptionServiceImpl.getModelSubscriptionPageList,模型（孪生体模型）订阅分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelSubscriptionServiceImpl.getModelSubscriptionPageList,模型（孪生体模型）订阅分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<ModelSubscriptionVo> getModelSubscriptionDetailById(String id) {
        APIResponse<ModelSubscriptionVo> response = new APIResponse<>();
        try {
            log.info("ModelSubscriptionServiceImpl.getModelSubscriptionDetailById,模型（孪生体模型）订阅的详情的请求参数id为:{}", id);
            ModelSubscriptionVo subscriptionVo = new ModelSubscriptionVo();
            if (StrUtil.isNotBlank(id)) {
                ModelSubscription modelSubscription = this.getById(id);
                if (modelSubscription != null) {
                    subscriptionVo = JSONObject.parseObject(JSONObject.toJSONString(modelSubscription), ModelSubscriptionVo.class);
                    List<ModelSubscriptionSupport> supportList = subscriptionSupportService.listByCondition(id, null);
                    if (!supportList.isEmpty()) {
                        ModelSubscriptionSupport support = supportList.get(0);
                        subscriptionVo.setAbilityName(support.getAbilityName());
                        subscriptionVo.setAbilityCode(support.getAbilityCode());
                    }
                }
            }
            response = APIResponse.success(subscriptionVo);
            log.info("ModelSubscriptionServiceImpl.getModelSubscriptionDetailById,模型（孪生体模型）订阅的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelSubscriptionServiceImpl.getModelSubscriptionDetailById,模型（孪生体模型）订阅的详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse<Object> saveOrUpdateModelSubscription(ModelSubscriptionVo subscriptionVo){
        APIResponse<Object> response = APIResponse.failure(1,"保存失败!");
        try{
            log.info("ModelSubscriptionServiceImpl.saveOrUpdateModelSubscription,模型（孪生体模型）订阅新增或者修改的请求参数为:{}", JSONObject.toJSONString(subscriptionVo));
            APIResponse<Object> checkResponse = check(subscriptionVo);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), checkResponse.getCode())) {
                return checkResponse;
            }
            if(StrUtil.isNotBlank(subscriptionVo.getId())){
                subscriptionVo.setUpdaterId(commonInterface.getUserId());
                subscriptionVo.setUpdateTime(LocalDateTime.now());
            } else {
                subscriptionVo.setId(IdUtil.simpleUUID());
                subscriptionVo.setDeleted(false);
                subscriptionVo.setCreatorId(commonInterface.getUserId());
                subscriptionVo.setUpdaterId(commonInterface.getUserId());
                subscriptionVo.setCreateTime(LocalDateTime.now());
                subscriptionVo.setUpdateTime(LocalDateTime.now());
                subscriptionVo.setSourceType(OriginType.UserDef.name());
                ModelInformation modelInformation = informationService.getById(subscriptionVo.getModelId());
                if (modelInformation != null) {
                    subscriptionVo.setSourceCode(modelInformation.getCode());
                }
            }
            boolean flag = this.saveOrUpdate(subscriptionVo);
            if(flag){
                response=APIResponse.success(0,"成功!", subscriptionVo.getModelId());
            }else {
                response=APIResponse.failure(1,"失败!");
            }
            // 记录跟领域相关的服务
            if (StrUtil.isNotEmpty(subscriptionVo.getAbilityCode())) {
                List<ModelSubscriptionSupport> supportList = subscriptionSupportService.listByCondition(subscriptionVo.getId(), subscriptionVo.getAbilityCode());
                ModelSubscriptionSupport support;
                if (supportList.isEmpty()) {
                    support = new ModelSubscriptionSupport();
                    support.setId(IdUtil.simpleUUID());
                    support.setModelId(subscriptionVo.getModelId());
                    support.setSubscriptionId(subscriptionVo.getId());
                    support.setAbilityCode(subscriptionVo.getAbilityCode());
                    support.setAbilityName(subscriptionVo.getAbilityName());
                    support.setDeleted(false);
                    support.setCreatorId(commonInterface.getUserId());
                    support.setCreateTime(LocalDateTime.now());
                } else {
                    support = supportList.get(0);
                    support.setUpdaterId(commonInterface.getUserId());
                }
                support.setUpdaterId(commonInterface.getUserId());
                support.setUpdateTime(LocalDateTime.now());
                subscriptionSupportService.saveOrUpdate(support);
            }
            log.info("ModelSubscriptionServiceImpl.saveOrUpdateModelSubscription,模型（孪生体模型）订阅新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelSubscriptionServiceImpl.saveOrUpdateModelSubscription,模型（孪生体模型）订阅新增或者修改的异常:{}", e.getMessage());
        }
        return response;
    }

    private APIResponse<Object> checkSubscription(ModelSubscriptionVo subscriptionVo) {
        // 检查name是否填写
        if (StrUtil.isEmpty(subscriptionVo.getName())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，名称[name]缺失！");
        }
        // 检查code是否填写
        if (StrUtil.isEmpty(subscriptionVo.getCode())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]缺失！");
        }
        // 检查modelId是否填写
        if (StrUtil.isEmpty(subscriptionVo.getModelId())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]缺失！");
        } else {
            ModelInformation modelInformation = informationService.getById(subscriptionVo.getModelId());
            if (modelInformation == null) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]错误，对应模型不存在！");
            }
        }
        // 检查code是否重复
        // 新增code不能重复
        if (StrUtil.isEmpty(subscriptionVo.getId())) {
            LambdaQueryWrapper<ModelSubscription> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelSubscription::getCode, subscriptionVo.getCode());
            wrapper.eq(ModelSubscription::getModelId, subscriptionVo.getModelId());
            List<ModelSubscription> list = this.list(wrapper);
            if (!list.isEmpty()) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]已存在！");
            }
            // 编辑code不能重复
        } else {
            LambdaQueryWrapper<ModelSubscription> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelSubscription::getCode, subscriptionVo.getCode());
            wrapper.eq(ModelSubscription::getId, subscriptionVo.getId());
            wrapper.eq(ModelSubscription::getModelId, subscriptionVo.getModelId());
            List<ModelSubscription> list = this.list(wrapper);
            if (list.isEmpty()) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，该订阅id下无数据！");
            }
            if (list.size() > 1) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]已存在！");
            }
        }
        return APIResponse.success();
    }

    @Override
    public APIResponse<Object> deleteModelSubscription(String ids) {
        APIResponse<Object> response = APIResponse.failure(1,"删除失败!");
        try{
            log.info("ModelSubscriptionServiceImpl.deleteModelSubscription,模型（孪生体模型）订阅删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                HashSet<String> modelIdSet = new HashSet<>();
                for (String id : idList) {
                    ModelSubscription modelSubscription = this.getById(id);
                    modelIdSet.add(modelSubscription.getModelId());
                }
                if (modelIdSet.size() != 1) {
                    return APIResponse.failure(1,"删除失败！集合中包含不同模型订阅！");
                }
                for (String eventId : idList) {
                    // 删除事件支撑数据（能力相关）
                    subscriptionSupportService.deleteBySubscriptionId(eventId);
                }
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response = APIResponse.success(0,"删除成功!", new ArrayList<>(modelIdSet).get(0));
                }
            }
            log.info("ModelSubscriptionServiceImpl.deleteModelSubscription,模型（孪生体模型）订阅删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelSubscriptionServiceImpl.deleteModelSubscription,模型（孪生体模型）订阅删除异常:{}", e.getMessage());
            throw new GlobalException(e.getMessage());
        }
        return response;
    }

    @Override
    public String enable(String id, boolean isEnable) {
        ModelSubscription modelSubscription = this.getById(id);
        modelSubscription.setEnable(isEnable);
        boolean res = this.saveOrUpdate(modelSubscription);
        return res ? modelSubscription.getModelId() : null;
    }

    @Override
    public List<ModelSubscription> listByModelId(String modelId) {
        LambdaQueryWrapper<ModelSubscription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelSubscription::getModelId, modelId);
        return this.list(wrapper);
    }

    @Override
    protected APIResponse<Object> check(ModelSubscription modelElementVo) {
        if (StrUtil.isNotEmpty(modelElementVo.getModelId())) {
            ModelInformation modelInformation = informationService.getById(modelElementVo.getModelId());
            if (modelInformation == null) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]错误，对应模型不存在！");
            }
        }
        return super.check(modelElementVo);
    }

    @Override
    public boolean deleteByModelId(String modelId) {
        LambdaUpdateWrapper<ModelSubscription> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ModelSubscription::getModelId, modelId);
        List<ModelSubscription> list = this.list(wrapper);
        List<String> idList = list.stream().map(ModelSubscription::getId).toList();
        if (!idList.isEmpty()) {
            APIResponse<Object> response = deleteModelSubscription(String.join(",", idList));
            return ResponseCode.SUCCESS.getCode().equals(response.getCode());
        }
        return false;
    }


}