package com.zb.kl.busi.twinArrange.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.norinrd.interfaces.dto.UserDto;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinProperty;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinServiceInfo;
import com.zb.kl.busi.twinArrange.enums.ArrangeTwinState;
import com.zb.kl.busi.twinArrange.enums.ExternalServiceState;
import com.zb.kl.busi.twinArrange.enums.ProcessTypeEnum;
import com.zb.kl.busi.twinArrange.mapper.ArrangeDigitalTwinServiceMapper;
import com.zb.kl.busi.twinArrange.service.*;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinServiceVo;
import com.zb.kl.client.BuilderTwinClient;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.util.UuidUtil;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 孪生体编排服务表 服务实现类
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:39:59
 */
@Slf4j
@Service
public class ArrangeDigitalTwinServiceServiceImpl extends ServiceImpl<ArrangeDigitalTwinServiceMapper, ArrangeDigitalTwinService> implements IArrangeDigitalTwinServiceService {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IArrangeDigitalTwinServiceInfoService arrangeDigitalTwinServiceInfoService;

    @Autowired
    private IArrangeDigitalTwinManageMenuService arrangeDigitalTwinManageMenuService;

    @Autowired
    private IArrangeDigitalTwinPropertyService arrangeDigitalTwinPropertyService;

    @Autowired
    public CommonInterface commonInterface;

    @Autowired
    private BuilderTwinClient builderTwinClient;

    @Resource
    private RuleService ruleService;

    @Override
    public List<ServiceDefinition> getArrangeDigitalTwinServiceListAll(String processType, String twinId, String abilityId, String exclude) {
        if (StringUtils.isEmpty(twinId) || StringUtils.isEmpty(abilityId)) {
            return new ArrayList<>();
        }
        List<ArrangeDigitalTwinService> arrangeDigitalTwinServiceList = getArrangeDigitalTwinServiceList(processType, twinId, abilityId);
        ArrangeDigitalTwinManageMenu twin = arrangeDigitalTwinManageMenuService.findArrangeTwinByTwinId2(twinId, abilityId);
        List<ServiceDefinition> serviceDefinition = arrangeDigitalTwinManageMenuService.getServiceDefinition(arrangeDigitalTwinServiceList);

        List<ServiceDefinition> parentService = getParentService(twin.getParentId(), abilityId);
//        arrangeDigitalTwinServiceList.addAll(ArrangeDigitalTwinService.getService(parentService, null));
        serviceDefinition.addAll(parentService);
        return serviceDefinition;
    }


    /**
     * 获取父节点的服务列表
     *
     * @param twinId    孪生体id
     * @param abilityId 能力id
     * @return
     */
    private List<ServiceDefinition> getParentService(String twinId, String abilityId) {
        ArrangeDigitalTwinManageMenu twin = arrangeDigitalTwinManageMenuService.findArrangeTwinByTwinId2(twinId, abilityId);
        if (Objects.isNull(twin)) {
            //查询内置孪生体服务
            TwinningDefinition twinningDefinition = builderTwinClient.builtinTwin(twinId);
            if (Objects.isNull(twinningDefinition)){
                //TODO
                throw new GlobalException("孪生体不存在");
            }
            return twinningDefinition.getServices();
        }

        //如果父节点没有能力中心，说明父节点没有被编排过
        if (StringUtils.isEmpty(twin.getAbilityId())) {
            return getParentService(twin.getParentId(), abilityId);
        }
        TwinningDefinition publishTwinDetail = builderTwinClient.findBuilderTwin(twin.getId());
        if (Objects.isNull(publishTwinDetail)) {
            //publishTwinDetail 为空说明父节点没有发布过
            return getParentService(twin.getParentId(), abilityId);

        }
        return publishTwinDetail.getServices();
    }


    @Override
    public List<ArrangeDigitalTwinService> getArrangeDigitalTwinServiceList(String processType, String twinId, String abilityId) {
        List<ArrangeDigitalTwinService> list = new ArrayList<>();
        try {
            log.info("ArrangeDigitalTwinServiceServiceImpl.getArrangeDigitalTwinServiceList,孪生体编排服务表查询列表的请求参数为:twinId：{}，abilityId：{}", twinId, abilityId);
            if (StringUtils.isEmpty(twinId) || StringUtils.isEmpty(abilityId)) {
                return list;
            }

            LambdaQueryWrapper<ArrangeDigitalTwinService> wrapper = new LambdaQueryWrapper<>();
            //类型不为空时，加上类型查询
            if (CharSequenceUtil.isNotEmpty(processType)){
                wrapper.eq(ArrangeDigitalTwinService::getProcessType, processType);
            }
            wrapper.eq(ArrangeDigitalTwinService::getTwinId, twinId);
            wrapper.eq(ArrangeDigitalTwinService::getAbilityId, abilityId);
            wrapper.orderByDesc(ArrangeDigitalTwinService::getCreateTime);
            list = this.list(wrapper);
            setUserName(list);

            log.info("ArrangeDigitalTwinServiceServiceImpl.getArrangeDigitalTwinServiceList,孪生体编排服务表查询列表的响应参数为:{}", JSON.toJSONString(list));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ArrangeDigitalTwinServiceServiceImpl.getArrangeDigitalTwinServiceList,孪生体编排服务表查询列表异常:", e);
        }
        return list;
    }

    private void setUserName(List<ArrangeDigitalTwinService> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<String> createUserIdList = list.stream()
                .filter(service -> StringUtils.isNotEmpty(service.getCreateUserId()))
                .map(ArrangeDigitalTwinService::getCreateUserId)
                .collect(Collectors.toList());
        List<String> updateUserIdList = list.stream()
                .filter(service -> StringUtils.isNotEmpty(service.getUpdateUserId()))
                .map(ArrangeDigitalTwinService::getUpdateUserId)
                .collect(Collectors.toList());
        createUserIdList.addAll(updateUserIdList);
        if (CollectionUtils.isEmpty(createUserIdList)) {
            return;
        }
        List<UserDto> usersInfoByUserIds = commonInterface.getUsersInfoByUserIds(createUserIdList);
        if (CollectionUtils.isEmpty(updateUserIdList)) {
            return;
        }
        Map<Long, String> nameMap = usersInfoByUserIds.stream().collect(Collectors.toMap(UserDto::getUserId, UserDto::getUserName));
        list.forEach(service -> {
            if (StringUtils.isNotEmpty(service.getCreateUserId())) {
                service.setCreateUserName(nameMap.get(Long.parseLong(service.getCreateUserId())));
            }
            if (StringUtils.isNotEmpty(service.getUpdateUserId())) {
                service.setUpdateUserName(nameMap.get(Long.parseLong(service.getUpdateUserId())));
            }
        });

    }

    @Override
    public APIResponse<PageInfo<ArrangeDigitalTwinService>> getArrangeDigitalTwinServicePageList(ArrangeDigitalTwinServiceVo arrangeDigitalTwinService) {
        APIResponse<PageInfo<ArrangeDigitalTwinService>> response = new APIResponse<>();
        try {
            log.info("ArrangeDigitalTwinServiceServiceImpl.getArrangeDigitalTwinServicePageList,孪生体编排服务表分页查询列表的请求参数为:{}", JSON.toJSONString(arrangeDigitalTwinService));
            if (ObjectUtil.isNotEmpty(arrangeDigitalTwinService)) {
                QueryWrapper<ArrangeDigitalTwinService> qw = new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(arrangeDigitalTwinService, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current = CharSequenceUtil.isNotBlank(current) ? current : Constent.PAGE_NO;
                String size = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_SIZE_KEY);
                size = CharSequenceUtil.isNotBlank(size) ? size : Constent.PAGE_SIZE;
                long pageNo = Long.parseLong(current); //开始页
                long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue()) && !v.getKey().equals(Constent.PAGE_NO_KEY) && !v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), Map.Entry::getValue));
                for (Map.Entry<String, Object> mp : columnMap.entrySet()) {
                    String key = mp.getKey();
                    Object value = mp.getValue();
                    if (ObjectUtil.isNotEmpty(value)) {
                        qw.eq(key, value);
                    }
                }

                IPage<ArrangeDigitalTwinService> page = new Page<>(pageNo, pageSize);
                IPage<ArrangeDigitalTwinService> pageInfo = this.page(page, qw);
                PageInfo<ArrangeDigitalTwinService> result = PageInfo.page(pageInfo);
                response = APIResponse.success(result);
            }
            log.info("ArrangeDigitalTwinServiceServiceImpl.getArrangeDigitalTwinServicePageList,孪生体编排服务表分页查询列表的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ArrangeDigitalTwinServiceServiceImpl.getArrangeDigitalTwinServicePageList,孪生体编排服务表分页查询列表的异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<Void> saveOrUpdateArrangeDigitalTwinService(ArrangeDigitalTwinService arrangeDigitalTwinService) {
        APIResponse<Void> response;

        log.info("ArrangeDigitalTwinServiceServiceImpl.saveOrUpdateArrangeDigitalTwinService,孪生体编排服务表新增或者修改的请求参数为:{}", JSON.toJSONString(arrangeDigitalTwinService));

        ArrangeDigitalTwinManageMenu arrangeTwin = arrangeDigitalTwinManageMenuService.findArrangeTwinByTwinId(arrangeDigitalTwinService.getTwinId(), arrangeDigitalTwinService.getAbilityId());
        if (Objects.isNull(arrangeTwin)) {
            throw new GlobalException("请先保存基本信息，再添加服务");
        }

        checkName(arrangeDigitalTwinService, arrangeTwin.getId());

        /**
         * DROOLS类型的需要解析成DROOLS的DRL语言
         */
        String processType = arrangeDigitalTwinService.getProcessType();
        if (processType.equalsIgnoreCase(ProcessTypeEnum.DROOLS.getDesc())){
            //生成规则drl内容
            String drl = ruleService.generateDrl(arrangeDigitalTwinService);
            if (CharSequenceUtil.isEmpty(drl)){
                return APIResponse.failure(-1, "规则DRL内容生成失败！");
            }
            arrangeDigitalTwinService.setSource(drl);
            arrangeDigitalTwinService.setResponseName("result");
            arrangeDigitalTwinService.setResponseType(DataType.NOTHING.friendlyName());

        }

//        setExtraInfo(arrangeDigitalTwinService);
        arrangeDigitalTwinService.setExtraInfo(JSON.toJSONString(arrangeDigitalTwinService.getExtraInfos()));
        arrangeDigitalTwinService.setExternalService(ExternalServiceState.UNOUTSIDE.getCode());
        arrangeDigitalTwinService.setUpdateTime(LocalDateTime.now());
        arrangeDigitalTwinService.setUpdateUserId(commonInterface.getUserId());
        arrangeDigitalTwinService.setArrangeTwinId(arrangeTwin.getId());
        if (CharSequenceUtil.isNotBlank(arrangeDigitalTwinService.getId())) {
            boolean flag = this.updateById(arrangeDigitalTwinService);
            if (flag) {
                response = APIResponse.success(0, ResponseEnum.TWIN_BODY_UPDATE_SUCCESSFUL.getZhMsg());
            } else {
                response = APIResponse.failure(1, "更新失败!");
            }
        } else {
            arrangeDigitalTwinService.setCreateTime(LocalDateTime.now());
            arrangeDigitalTwinService.setCreateUserId(commonInterface.getUserId());
            arrangeDigitalTwinService.setId(UuidUtil.getUuid());
            boolean flag = this.save(arrangeDigitalTwinService);
            if (flag) {
                response = APIResponse.success(0, "新增成功!");
            } else {
                response = APIResponse.failure(1, "新增失败!");
            }
        }
        List<ArrangeDigitalTwinServiceInfo> arrangeDigitalTwinServiceInfoList = arrangeDigitalTwinService.getArrangeDigitalTwinServiceInfoList();
        if (CollUtil.isNotEmpty(arrangeDigitalTwinServiceInfoList)){
            arrangeDigitalTwinServiceInfoList.forEach(info -> info.setAbilityId(arrangeDigitalTwinService.getAbilityId()));
            arrangeDigitalTwinServiceInfoService.saveOrUpdateArrangeDigitalTwinServiceInfoList(arrangeDigitalTwinServiceInfoList, arrangeDigitalTwinService.getId());
        }
        arrangeDigitalTwinManageMenuService.updateArrangeState(arrangeDigitalTwinService.getArrangeTwinId(), ArrangeTwinState.SAVE.getCode());
        log.info("ArrangeDigitalTwinServiceServiceImpl.saveOrUpdateArrangeDigitalTwinService,孪生体编排服务表新增或者修改的响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

//    private void setExtraInfo(ArrangeDigitalTwinService arrangeDigitalTwinService) {
//        Map<String, Object> map = new HashMap<>();
//        if (Objects.nonNull(arrangeDigitalTwinService.getAsyncExec())) {
//            map.put("asyncExec", arrangeDigitalTwinService.getAsyncExec());
//        }
//        if (Objects.nonNull(arrangeDigitalTwinService.getOverride())) {
//            map.put("override", arrangeDigitalTwinService.getOverride());
//        }
//        arrangeDigitalTwinService.setExtraInfos(JSON.toJSONString(map));
//    }

    private void checkName(ArrangeDigitalTwinService service,  String arrangeTwinId) {
        //本孪生体中的服务名称不能相同
        LambdaQueryWrapper<ArrangeDigitalTwinService> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinService::getName, service.getName());
        wrapper.eq(ArrangeDigitalTwinService::getArrangeTwinId, arrangeTwinId);
        List<ArrangeDigitalTwinService> list = this.list(wrapper);
        if(CollectionUtils.isNotEmpty(list)){
            if(!(StringUtils.isNotEmpty(service.getId()) && list.size() == 1 && Objects.equals(list.get(0).getId(), service.getId()))){

                throw new GlobalException("服务名称重复！");
            }
        }
        //校验是否和属性重名
        LambdaQueryWrapper<ArrangeDigitalTwinProperty> propertyWrapper = new LambdaQueryWrapper<>();
        propertyWrapper.eq(ArrangeDigitalTwinProperty::getName, service.getName());
        propertyWrapper.isNull(ArrangeDigitalTwinProperty::getAbilityId);
        propertyWrapper.eq(ArrangeDigitalTwinProperty::getDtmmId, service.getTwinId());
        List<ArrangeDigitalTwinProperty> twinPropertyList = arrangeDigitalTwinPropertyService.list(propertyWrapper);
        if(CollectionUtils.isNotEmpty(twinPropertyList)){
            throw new GlobalException("服务名称和属性名称重复！");
        }
    }

    @Override
    public APIResponse<Void> deleteArrangeDigitalTwinService(String ids) {
        APIResponse<Void> response = new APIResponse<>();
        try {
            log.info("ArrangeDigitalTwinServiceServiceImpl.deleteArrangeDigitalTwinService,孪生体编排服务表删除的请求参数为:{}", ids);
            if (CharSequenceUtil.isNotBlank(ids)) {
                List<String> idList = CharSequenceUtil.split(ids, ",");
                List<ArrangeDigitalTwinService> arrangeDigitalTwinServices = this.listByIds(idList);
                boolean flag = this.removeByIds(idList);
                if (flag) {
                    response = APIResponse.success(0, "删除成功!");
                } else {
                    response = APIResponse.failure(1, "删除失败!");

                }
                arrangeDigitalTwinServiceInfoService.deleteByServiceIds(idList);
                Set<String> arrangeTwinIds = arrangeDigitalTwinServices.stream().map(ArrangeDigitalTwinService::getArrangeTwinId).collect(Collectors.toSet());
                arrangeTwinIds.forEach(id -> arrangeDigitalTwinManageMenuService.updateArrangeState(id, ArrangeTwinState.SAVE.getCode()));
            }
            log.info("ArrangeDigitalTwinServiceServiceImpl.deleteArrangeDigitalTwinService,孪生体编排服务表删除的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ArrangeDigitalTwinServiceServiceImpl.deleteArrangeDigitalTwinService,孪生体编排服务表删除异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<ArrangeDigitalTwinService> findById(String id) {
        if (StringUtils.isEmpty(id)) {
            return APIResponse.success();
        }
        ArrangeDigitalTwinService arrangeDigitalTwinService = this.getById(id);
        if (StringUtils.isNotEmpty(arrangeDigitalTwinService.getExtraInfo())) {
            JSONObject json = JSON.parseObject(arrangeDigitalTwinService.getExtraInfo());
//            arrangeDigitalTwinService.setAsyncExec(json.getBoolean("asyncExec"));
//            arrangeDigitalTwinService.setOverride(json.getBoolean("override"));
            arrangeDigitalTwinService.setExtraInfos(json);
        }
        ArrangeDigitalTwinServiceInfo arrangeDigitalTwinServiceInfo = new ArrangeDigitalTwinServiceInfo();
        arrangeDigitalTwinServiceInfo.setServiceId(id);
        arrangeDigitalTwinService.setArrangeDigitalTwinServiceInfoList(arrangeDigitalTwinServiceInfoService.getArrangeDigitalTwinServiceInfoList(arrangeDigitalTwinServiceInfo).getData());
        return APIResponse.success(arrangeDigitalTwinService);
    }


    @Override
    public void deleteByArrangeTwinIdList(List<String> arrangeTwinIdList) {
        if (CollectionUtils.isEmpty(arrangeTwinIdList)) {
            return;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinService> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ArrangeDigitalTwinService::getArrangeTwinId, arrangeTwinIdList);
        List<ArrangeDigitalTwinService> list = this.list(wrapper);
        List<String> serviceIds = list.stream().map(ArrangeDigitalTwinService::getId).collect(Collectors.toList());
        this.remove(wrapper);

        arrangeDigitalTwinServiceInfoService.deleteByServiceIds(serviceIds);
    }


    @Override
    public void deleteByArrangeTwinId(String arrangeTwinId) {
        if (StringUtils.isEmpty(arrangeTwinId)) {
            return;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinService> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinService::getArrangeTwinId, arrangeTwinId);
        List<ArrangeDigitalTwinService> list = this.list(wrapper);
        List<String> serviceIds = list.stream().map(ArrangeDigitalTwinService::getId).collect(Collectors.toList());
        this.remove(wrapper);


        arrangeDigitalTwinServiceInfoService.deleteByServiceIds(serviceIds);
    }

    @Override
    public APIResponse<Void> updateExternalService(String ids) {
        if (StringUtils.isEmpty(ids)) {
            return APIResponse.success(0, ResponseEnum.TWIN_BODY_UPDATE_SUCCESSFUL.getZhMsg());
        }
        Set<String> idSet = Arrays.stream(ids.split(",")).collect(Collectors.toSet());
        LambdaQueryWrapper<ArrangeDigitalTwinService> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ArrangeDigitalTwinService::getId, idSet);
        List<ArrangeDigitalTwinService> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return APIResponse.success(0, ResponseEnum.TWIN_BODY_UPDATE_SUCCESSFUL.getZhMsg());
        }
        list.forEach(service -> {
            if (idSet.contains(service.getId())) {
                service.setExternalService(ExternalServiceState.OUTSIDE.getCode());
            } else {
                service.setExternalService(ExternalServiceState.UNOUTSIDE.getCode());
            }
        });
        this.updateBatchById(list);
        return APIResponse.success(0, ResponseEnum.TWIN_BODY_UPDATE_SUCCESSFUL.getZhMsg());
    }

    @Override
    public void batchSaveTwinService(List<ArrangeDigitalTwinManageMenu> arrangeDigitalTwinManageMenuList, String arrangeTwinId) {
        if (CollectionUtils.isEmpty(arrangeDigitalTwinManageMenuList) || StringUtils.isEmpty(arrangeTwinId)) {
            return;
        }

        LambdaQueryWrapper<ArrangeDigitalTwinService> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinService::getArrangeTwinId, arrangeTwinId);
        List<ArrangeDigitalTwinService> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        //先移除原有的服务
        List<String> arrangeTwinIdList = arrangeDigitalTwinManageMenuList.stream().map(ArrangeDigitalTwinManageMenu::getId).collect(Collectors.toList());
        //先移除原来的
        LambdaQueryWrapper<ArrangeDigitalTwinService> removeWrapper = new LambdaQueryWrapper<>();
        removeWrapper.in(ArrangeDigitalTwinService::getArrangeTwinId, arrangeTwinIdList);
        this.remove(removeWrapper);

        List<ArrangeDigitalTwinService> serviceList = new ArrayList<>();
        Map<String, List<ArrangeDigitalTwinService>> serviceMap = new HashMap<>();

        arrangeDigitalTwinManageMenuList.forEach(twin -> {
            List<ArrangeDigitalTwinService> services = list.stream().map(service -> {
                ArrangeDigitalTwinService arrangeDigitalTwinService = BeanUtil.copyProperties(service, ArrangeDigitalTwinService.class);
                arrangeDigitalTwinService.setArrangeTwinId(twin.getId());
                arrangeDigitalTwinService.setAbilityId(twin.getAbilityId());
                arrangeDigitalTwinService.setId(UuidUtil.getUuid());
                List<ArrangeDigitalTwinService> serviceList1 = serviceMap.get(service.getId());
                if (CollectionUtils.isEmpty(serviceList1)) {
                    serviceList1 = new ArrayList<>();
                    serviceMap.put(service.getId(), serviceList1);
                }
                serviceList1.add(arrangeDigitalTwinService);
                return arrangeDigitalTwinService;
            }).collect(Collectors.toList());
            serviceList.addAll(services);
        });

        if (CollectionUtils.isNotEmpty(serviceList)) {
            this.saveBatch(serviceList);
        }

        //批量保存请求参数
        arrangeDigitalTwinServiceInfoService.batchSaveTwinServiceInfo(serviceMap);

    }

    @Override
    public APIResponse<PageInfo<ArrangeDigitalTwinService>> getRuleServicePageList(ArrangeDigitalTwinServiceVo arrangeDigitalTwinService) {
        APIResponse<PageInfo<ArrangeDigitalTwinService>> response = new APIResponse<>();
        try {
            log.info("ArrangeDigitalTwinServiceServiceImpl.getArrangeDigitalTwinServicePageList,孪生体编排服务表分页查询列表的请求参数为:{}", JSON.toJSONString(arrangeDigitalTwinService));
            if (ObjectUtil.isNotEmpty(arrangeDigitalTwinService)) {
                QueryWrapper<ArrangeDigitalTwinService> qw = new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(arrangeDigitalTwinService, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current = CharSequenceUtil.isNotBlank(current) ? current : Constent.PAGE_NO;
                String size = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_SIZE_KEY);
                size = CharSequenceUtil.isNotBlank(size) ? size : Constent.PAGE_SIZE;
                long pageNo = Long.parseLong(current); //开始页
                long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue()) && !v.getKey().equals(Constent.PAGE_NO_KEY) && !v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), Map.Entry::getValue));
                for (Map.Entry<String, Object> mp : columnMap.entrySet()) {
                    String key = mp.getKey();
                    Object value = mp.getValue();
                    if (ObjectUtil.isNotEmpty(value)) {
                        qw.eq(key, value);
                    }
                }

                IPage<ArrangeDigitalTwinService> page = new Page<>(pageNo, pageSize);
                IPage<ArrangeDigitalTwinService> pageInfo = this.page(page, qw);
                PageInfo<ArrangeDigitalTwinService> result = PageInfo.page(pageInfo);
                response = APIResponse.success(result);
            }
            log.info("ArrangeDigitalTwinServiceServiceImpl.getRuleServicePageList,孪生体编排服务表分页查询列表的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            log.error("ArrangeDigitalTwinServiceServiceImpl.getRuleServicePageList,孪生体编排服务表分页查询列表的异常:", e);
        }
        return response;
    }


}