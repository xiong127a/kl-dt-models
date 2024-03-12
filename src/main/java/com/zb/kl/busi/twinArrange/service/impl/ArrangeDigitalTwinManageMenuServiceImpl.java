package com.zb.kl.busi.twinArrange.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.abilityCenter.service.IAbilityCenterService;
import com.zb.kl.busi.abilityCenter.vo.AbilityCenterDigitalTwinDbVo;
import com.zb.kl.busi.abilityCenter.vo.AbilityCenterVo;
import com.zb.kl.busi.abilityCenter.vo.QueryAbilityCenterVo;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateAbilityRelationEntity;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateCenterEntity;
import com.zb.kl.busi.digital_thread.service.ITwinCalculateAbilityRelationService;
import com.zb.kl.busi.digital_thread.service.ITwinCalculateCenterService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinProperty;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinRelation;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinServiceInfo;
import com.zb.kl.busi.twinArrange.enums.ArrangeTwinState;
import com.zb.kl.busi.twinArrange.mapper.ArrangeDigitalTwinManageMenuMapper;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinPropertyService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinRelationService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinServiceInfoService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinServiceService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinManageMenuVo;
import com.zb.kl.busi.twinArrange.vo.TwinTreeVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.ability_center.AbilityCenterStatisticsRequestParam;
import com.zb.kl.kldtcommons.metadata.AspectDefinition;
import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import com.zb.kl.kldtcommons.metadata.PropertyBindingDefinition;
import com.zb.kl.kldtcommons.metadata.PropertyDefinition;
import com.zb.kl.kldtcommons.metadata.ServiceDefinition;
import com.zb.kl.kldtcommons.metadata.ServiceImplementationDefinition;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.OriginType;
import com.zb.kl.util.DateUtil;
import com.zb.kl.util.FileUtil;
import com.zb.kl.util.UuidUtil;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 孪生体编排表 服务实现类
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:44:19
 */
@Slf4j
@Service
public class ArrangeDigitalTwinManageMenuServiceImpl extends ServiceImpl<ArrangeDigitalTwinManageMenuMapper, ArrangeDigitalTwinManageMenu> implements IArrangeDigitalTwinManageMenuService {

    @Autowired
    private ArrangeDigitalTwinManageMenuMapper arrangeDigitalTwinManageMenuMapper;

    @Autowired
    private IArrangeDigitalTwinPropertyService arrangeDigitalTwinPropertyService;

    @Autowired
    private IArrangeDigitalTwinRelationService arrangeDigitalTwinRelationService;

    @Autowired
    private IArrangeDigitalTwinServiceService arrangeDigitalTwinServiceService;

    @Autowired
    private IArrangeDigitalTwinServiceInfoService arrangeDigitalTwinServiceInfoService;

    @Autowired
    @Lazy
    private IAbilityCenterService abilityCenterService;

    @Autowired
    @Lazy
    private ITwinCalculateCenterService twinCalculateCenterService;

    @Autowired
    private ITwinCalculateAbilityRelationService twinCalculateAbilityRelationService;

    @Autowired
    private CommonInterface commonInterface;

    @Value("${app.http.builder-digital-system-list-url}")
    private String digitalSystemListUrl;

    @Value("${app.http.builder-twinning-release-url}")
    private String twinningReleaseUrl;

    @Value("${app.http.builder-twinning-detail-url}")
    private String twinningDetailUrl;

    @Value("${app.http.builder-aspect-detail-url}")
    private String aspectDetailUrl;

    @Value("${app.http.builder-instance-twin-count-url}")
    private String instanceTwinCountUrl;


    /**
     * 调用外部接口
     *
     * @return Httpclient
     */
    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }

    @Override
    public void deleteArrangeTwinByTwinId(String twinId, String abilityId) {
        if (StringUtils.isEmpty(twinId) || StringUtils.isEmpty(abilityId)) {
            return;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getAbilityId, abilityId);
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, twinId);
        List<ArrangeDigitalTwinManageMenu> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu = list.get(0);
        this.removeById(arrangeDigitalTwinManageMenu.getId());
        arrangeDigitalTwinPropertyService.deleteByArrangeTwinId(arrangeDigitalTwinManageMenu.getId());
        arrangeDigitalTwinServiceService.deleteByArrangeTwinId(arrangeDigitalTwinManageMenu.getId());
    }


    @Override
    public ArrangeDigitalTwinManageMenu findArrangeTwinById(String twinId, String abilityId) {
        ArrangeDigitalTwinManageMenu twin = findArrangeTwinByTwinId2(twinId, abilityId);
        if (Objects.isNull(twin)) {
            return null;
        }

        //孪生体编辑（如果能力为空代表能力未被编排）
        if (StringUtils.isNotEmpty(twin.getAbilityId())) {
            List<ArrangeDigitalTwinProperty> arrangeDigitalTwinPropertyList = arrangeDigitalTwinPropertyService.getArrangeDigitalTwinPropertyList(twin.getId());
            twin.setArrangeDigitalTwinPropertyList(arrangeDigitalTwinPropertyList);
        }

        ArrangeDigitalTwinRelation relation = new ArrangeDigitalTwinRelation();
        relation.setTwinId(twinId);
        APIResponse<List<ArrangeDigitalTwinRelation>> arrangeDigitalTwinRelationList = arrangeDigitalTwinRelationService.getArrangeDigitalTwinRelationList(relation);
        twin.setArrangeDigitalTwinRelationList(arrangeDigitalTwinRelationList.getData());

        return twin;
    }


    @Override
    public ArrangeDigitalTwinManageMenu findArrangeTwinByTwinId2(String twinId, String abilityId) {
        ArrangeDigitalTwinManageMenu twinManageMenu = null;
        if (StringUtils.isEmpty(twinId)) {
            return null;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, twinId);
        List<ArrangeDigitalTwinManageMenu> arrangeDigitalTwinManageMenuList = this.list(wrapper);
        if (CollectionUtils.isEmpty(arrangeDigitalTwinManageMenuList)) {
            return null;
        }
        for (ArrangeDigitalTwinManageMenu twin : arrangeDigitalTwinManageMenuList) {
            if (Objects.equals(twin.getAbilityId(), abilityId)) {
                twinManageMenu = twin;
                break;
            }
        }
        if (Objects.isNull(twinManageMenu)) {
            for (ArrangeDigitalTwinManageMenu twin : arrangeDigitalTwinManageMenuList) {
                if (Objects.isNull(twin.getAbilityId())) {
                    twinManageMenu = twin;
                    break;
                }
            }
        }
        return twinManageMenu;
    }

    @Override
    public ArrangeDigitalTwinManageMenu findArrangeTwinByTwinId(String twinId, String abilityId) {
        if (StringUtils.isEmpty(twinId) || StringUtils.isEmpty(abilityId)) {
            return null;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getAbilityId, abilityId);
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, twinId);

        List<ArrangeDigitalTwinManageMenu> arrangeDigitalTwinManageMenuList = this.list(wrapper);
        if (CollectionUtils.isEmpty(arrangeDigitalTwinManageMenuList)) {
            return null;
        }
        return arrangeDigitalTwinManageMenuList.get(0);
    }

    @Override
    public void twinSaveOrUpdate(ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu) {

        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getAbilityId, arrangeDigitalTwinManageMenu.getAbilityId());
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, arrangeDigitalTwinManageMenu.getTwinId());
        List<ArrangeDigitalTwinManageMenu> list = this.list(wrapper);
        ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenuDb;
        if (CollectionUtils.isEmpty(list)) {
            LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> menuWrapper = new LambdaQueryWrapper<>();
            menuWrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, arrangeDigitalTwinManageMenu.getTwinId());
            menuWrapper.isNull(ArrangeDigitalTwinManageMenu::getAbilityId);
            arrangeDigitalTwinManageMenuDb = this.list(menuWrapper).get(0);
        } else {
            arrangeDigitalTwinManageMenuDb = list.get(0);
        }


        arrangeDigitalTwinManageMenuDb.setArrangeState(ArrangeTwinState.SAVE.getCode());
        arrangeDigitalTwinManageMenuDb.setShowName(arrangeDigitalTwinManageMenu.getShowName());
        arrangeDigitalTwinManageMenuDb.setDescription(arrangeDigitalTwinManageMenu.getDescription());
        arrangeDigitalTwinManageMenuDb.setCode(arrangeDigitalTwinManageMenu.getCode());
        arrangeDigitalTwinManageMenuDb.setProcessType(arrangeDigitalTwinManageMenu.getProcessType());


        String arrangeTwinId;
        //  更新用户信息和时间信息
        arrangeDigitalTwinManageMenuDb.setUpdateUserId(commonInterface.getUserId());

        arrangeDigitalTwinManageMenuDb.setUpdateTime(LocalDateTime.now());
        if (StringUtils.isEmpty(arrangeDigitalTwinManageMenuDb.getAbilityId())) {

            //需要复制一份到新的记录
            arrangeTwinId = arrangeDigitalTwinManageMenuDb.getTwinId() + "_" + arrangeDigitalTwinManageMenu.getAbilityId();
            arrangeDigitalTwinManageMenuDb.setId(arrangeTwinId);
            arrangeDigitalTwinManageMenuDb.setAbilityId(arrangeDigitalTwinManageMenu.getAbilityId());
            this.save(arrangeDigitalTwinManageMenuDb);
        } else {
            //更新当前记录
            arrangeTwinId = arrangeDigitalTwinManageMenuDb.getId();
            this.updateById(arrangeDigitalTwinManageMenuDb);
        }
        arrangeDigitalTwinPropertyService.updatePropertyList(arrangeDigitalTwinManageMenu.getArrangeDigitalTwinPropertyList(), arrangeTwinId, arrangeDigitalTwinManageMenu.getTwinId(), arrangeDigitalTwinManageMenu.getAbilityId());
    }

    /**
     * 获取新的parentId
     *
     * @param parentId  孪生体parentId
     * @param abilityId 能力中心
     * @return 新的parentId
     */
    private String getNewParentId(String parentId, String abilityId) {

        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, parentId);
        if (Objects.isNull(abilityId)) {
            wrapper.isNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        } else {
            wrapper.eq(ArrangeDigitalTwinManageMenu::getAbilityId, abilityId);
        }
        List<ArrangeDigitalTwinManageMenu> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return parentId;
        }
        return list.get(0).getId();
    }


    @Override
    public List<ArrangeDigitalTwinManageMenu> findArrangeTwinList(List<String> idList) {

        if (CollectionUtils.isEmpty(idList)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ArrangeDigitalTwinManageMenu::getTwinId, idList);
        wrapper.isNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        return this.list(wrapper);
    }

    @Override
    public void updateArrangeState(String id, Integer state) {
        LambdaUpdateWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getId, id);
        wrapper.set(ArrangeDigitalTwinManageMenu::getArrangeState, state);
        this.update(wrapper);
    }

    @Override
    public void updateTwinState(String twinId, String state) {

        LambdaUpdateWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, twinId);
        wrapper.isNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        wrapper.set(ArrangeDigitalTwinManageMenu::getTwinState, state);
        this.update(wrapper);

    }


    @Override
    public void publishArrangeTwin(ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu) {
        if (Objects.isNull(arrangeDigitalTwinManageMenu)) {
            return;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, arrangeDigitalTwinManageMenu.getTwinId());
        List<ArrangeDigitalTwinManageMenu> list = this.list(wrapper);

        //临时测试使用，等孪生体定义修改树形结构后（包含内置孪生体后删除）
        if (Objects.equals(arrangeDigitalTwinManageMenu.getParentId(), "635d5aee09424c5eb0959c71e7a1ca25")) {
            arrangeDigitalTwinManageMenu.setParentId(Constent.TWIN_PARAM_NAME);
        }
        arrangeDigitalTwinManageMenu.setArrangeState(ArrangeTwinState.INIT.getCode());
        arrangeDigitalTwinManageMenu.setUpdateTime(LocalDateTime.now());
        arrangeDigitalTwinManageMenu.setUpdateUserId(commonInterface.getUserId());

        arrangeDigitalTwinManageMenu.setLastModifiedTimestamp(String.valueOf(DateUtil.dateToTimestamp(new Date())));


        if (CollectionUtils.isEmpty(list)) {
//            //更新parentId
//            arrangeDigitalTwinManageMenu.setParentId(getNewParentId(arrangeDigitalTwinManageMenu.getParentId(), arrangeDigitalTwinManageMenu.getAbilityId()));

            arrangeDigitalTwinManageMenu.setId(UuidUtil.getUuid());
            //保存孪生体
            this.save(arrangeDigitalTwinManageMenu);
        } else {
            ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenuDb = list.stream().filter(twin -> Objects.isNull(twin.getAbilityId())).findFirst().orElse(new ArrangeDigitalTwinManageMenu());
            arrangeDigitalTwinManageMenu.setId(arrangeDigitalTwinManageMenuDb.getId());

            this.updateById(arrangeDigitalTwinManageMenu);
        }
        //复制属性
        arrangeDigitalTwinPropertyService.saveList(arrangeDigitalTwinManageMenu.getArrangeDigitalTwinPropertyList(), arrangeDigitalTwinManageMenu.getId());
        //复制关系
        arrangeDigitalTwinRelationService.saveList(arrangeDigitalTwinManageMenu.getArrangeDigitalTwinRelationList(), arrangeDigitalTwinManageMenu.getTwinId());
    }

    @Override
    public PageInfo<ArrangeDigitalTwinManageMenu> getArrangeDigitalTwinManageMenuPageList(ArrangeDigitalTwinManageMenuVo arrangeDigitalTwinManageMenu) {
        PageInfo<ArrangeDigitalTwinManageMenu> response = null;
        try {
            log.info("ArrangeDigitalTwinManageMenuServiceImpl.getArrangeDigitalTwinManageMenuPageList,孪生体编排表分页查询列表的请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinManageMenu));
            long pageNo = Objects.isNull(arrangeDigitalTwinManageMenu.getPageNo()) ? 1 : arrangeDigitalTwinManageMenu.getPageNo();
            long pageSize = Objects.isNull(arrangeDigitalTwinManageMenu.getPageSize()) ? 20 : arrangeDigitalTwinManageMenu.getPageSize();

            if (StringUtils.isEmpty(arrangeDigitalTwinManageMenu.getAbilityId())) {
                log.error("ArrangeDigitalTwinManageMenuServiceImpl.getArrangeDigitalTwinManageMenuPageList, 能力id不能为空");
                return PageInfo.page(new Page<>(pageNo, pageSize, 0));
            }


            int i = arrangeDigitalTwinManageMenuMapper.selectTwinCount(arrangeDigitalTwinManageMenu.getName(), arrangeDigitalTwinManageMenu.getAbilityId());

            if (i <= (pageNo - 1) * pageSize) {
                return PageInfo.page(new Page<>(pageNo, pageSize, i));
            }
            List<ArrangeDigitalTwinManageMenu> arrangeDigitalTwinManageMenus =
                    arrangeDigitalTwinManageMenuMapper.selectTwinList(arrangeDigitalTwinManageMenu.getName(), (pageNo - 1) * pageSize, pageSize, arrangeDigitalTwinManageMenu.getAbilityId());

            fillInfo(arrangeDigitalTwinManageMenus, arrangeDigitalTwinManageMenu.getAbilityId());

            Page<ArrangeDigitalTwinManageMenu> page = new Page<>(pageNo, pageSize, i);
            page.setRecords(arrangeDigitalTwinManageMenus);
            response = PageInfo.page(page);
            log.info("ArrangeDigitalTwinManageMenuServiceImpl.getArrangeDigitalTwinManageMenuPageList,孪生体编排表分页查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ArrangeDigitalTwinManageMenuServiceImpl.getArrangeDigitalTwinManageMenuPageList,孪生体编排表分页查询列表的异常:", e);
        }
        return response;
    }

    private void fillInfo(List<ArrangeDigitalTwinManageMenu> arrangeDigitalTwinManageMenus, String abilityId) {
        if (CollectionUtils.isEmpty(arrangeDigitalTwinManageMenus)) {
            return;
        }
        List<String> twinIdList = arrangeDigitalTwinManageMenus.stream().map(ArrangeDigitalTwinManageMenu::getTwinId).collect(Collectors.toList());
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ArrangeDigitalTwinManageMenu::getTwinId, twinIdList);
        wrapper.eq(ArrangeDigitalTwinManageMenu::getAbilityId, abilityId);
        List<ArrangeDigitalTwinManageMenu> list = this.list(wrapper);
        if (CollectionUtils.isNotEmpty(list)) {
            Map<String, ArrangeDigitalTwinManageMenu> twinMap = list.stream().collect(Collectors.toMap(ArrangeDigitalTwinManageMenu::getTwinId, Function.identity(), (bean1, bean2) -> bean2));
            arrangeDigitalTwinManageMenus.forEach(twin -> {
                ArrangeDigitalTwinManageMenu twinManageMenu = twinMap.get(twin.getTwinId());
                if (Objects.nonNull(twinManageMenu)) {
                    twin.setArrangeState(twinManageMenu.getArrangeState());
                    twin.setArrangeTwinId(twinManageMenu.getId());
                }
            });
        }
    }

    @Override
    public APIResponse<Void> unpublishArrangeTwin(String twinId, String abilityId) {
        ArrangeDigitalTwinManageMenu arrangeTwin = this.findArrangeTwinByTwinId(twinId, abilityId);

        if (Objects.isNull(arrangeTwin)) {
            return APIResponse.failure(1, "查找孪生体失败");
        }
        //查询孪生体被哪些数字线程引用


        // TODO 调用构建模块撤销发布

        arrangeTwin.setArrangeState(ArrangeTwinState.SAVE.getCode());
        this.updateById(arrangeTwin);
        return APIResponse.success();
    }

    @Override
    public void publishArrangeTwin(String twinId, String abilityId) {

        if (StringUtils.isEmpty(twinId) || StringUtils.isEmpty(abilityId)) {
            throw new GlobalException(1, "请求参数不能为空");
        }

        ArrangeDigitalTwinManageMenu arrangeTwin = this.findArrangeTwinByTwinId(twinId, abilityId);

        if (Objects.isNull(arrangeTwin)) {
            throw new GlobalException(1, "查找孪生体失败");
        }

        //更新parentId
        arrangeTwin.setParentId(getNewParentId(arrangeTwin.getParentId(), arrangeTwin.getAbilityId()));

        //校验
        publishCheck(arrangeTwin);

        TwinningDefinition twin = TwinningDefinition.from(JSONObject.toJSONString(arrangeTwin));
        twin.setId(arrangeTwin.getId());
        twin.setCentre(arrangeTwin.getAbilityId());

        List<ArrangeDigitalTwinProperty> list = arrangeDigitalTwinPropertyService.getArrangeDigitalTwinPropertyList(arrangeTwin.getId());
        twin.setProperties(getProperties(list));
        twin.setPropertyBindings(getPropertyBindingDefinition(list));


        ArrangeDigitalTwinService service = new ArrangeDigitalTwinService();
        service.setArrangeTwinId(arrangeTwin.getId());
        List<ArrangeDigitalTwinService> serviceList = arrangeDigitalTwinServiceService.getArrangeDigitalTwinServiceList(twinId, abilityId);
        if (CollectionUtils.isNotEmpty(serviceList)) {
            twin.setServiceImplementations(getServiceImplementationDefinition(serviceList));
            twin.setServices(getServiceDefinition(serviceList));

        }

        //todo 调用模型构建,孪生体缺少关系相关
        log.info("发布的孪生体[{}]", JSONObject.toJSONString(twin));
        twinningRelease(JSONObject.toJSONString(twin));


        //更新孪生体状态
        arrangeTwin.setArrangeState(ArrangeTwinState.PUBLISH.getCode());
        this.updateById(arrangeTwin);
    }

    private void twinningRelease(String twin) {
        String result = httpclient().postJSON(twinningReleaseUrl, JSONObject.parseObject(twin));
        log.info("ArrangeDigitalTwinManageMenuServiceImpl.twinningRelease.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("孪生体发布构建失败");
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("孪生体发布构建失败" + result);
        }
    }

    private void publishCheck(ArrangeDigitalTwinManageMenu arrangeTwin) {
        // TODO 判断父节点是否已经发布
        // TODO 判断所有数字模型是否已经发布
    }

    private List<ServiceImplementationDefinition> getServiceImplementationDefinition(List<ArrangeDigitalTwinService> list) {
        return list.stream()
                .map((this::buildServiceImplementationDefinition)).collect(Collectors.toList());
    }

    private ServiceImplementationDefinition buildServiceImplementationDefinition(ArrangeDigitalTwinService service) {
        ServiceImplementationDefinition definition = new ServiceImplementationDefinition();
        definition.setName(service.getName());
        definition.setProcessType(service.getProcessType());
        Map<String, Object> map = new HashMap<>();
        map.put("code", service.getCode());
        definition.setExtraInfos(map);
        return definition;
    }

    @Override
    public List<ServiceDefinition> getServiceDefinition(List<ArrangeDigitalTwinService> list) {
        List<String> serviceIds = list.stream().map(ArrangeDigitalTwinService::getId).collect(Collectors.toList());
        Map<String, List<ArrangeDigitalTwinServiceInfo>> serviceInfoMap = arrangeDigitalTwinServiceInfoService.getServiceInfoByServiceIds(serviceIds);
        return list.stream()
                .map(service -> buildServiceDefinition(service, serviceInfoMap)).collect(Collectors.toList());
    }

    private ServiceDefinition buildServiceDefinition(ArrangeDigitalTwinService service, Map<String, List<ArrangeDigitalTwinServiceInfo>> serviceInfoMap) {
        ServiceDefinition definition = BeanUtil.copyProperties(service, ServiceDefinition.class);
        definition.setCode(null);
        List<ArrangeDigitalTwinServiceInfo> arrangeDigitalTwinServiceInfos = serviceInfoMap.get(service.getId());
        if (CollectionUtils.isNotEmpty(arrangeDigitalTwinServiceInfos)) {
            List<FieldDefinition> fieldDefinitionList = arrangeDigitalTwinServiceInfos.stream().map(this::buildFieldDefinition).collect(Collectors.toList());
            definition.setParameters(fieldDefinitionList);
        }
        FieldDefinition result = new FieldDefinition();
        result.setName(service.getResponseName());
        result.setDescription(service.getDescription());
        result.setDataType(service.getResponseType());
        definition.setResults(result);
        definition.setOriginType(OriginType.UserDef);
        return definition;
    }

    private FieldDefinition buildFieldDefinition(ArrangeDigitalTwinServiceInfo info) {
        FieldDefinition field = new FieldDefinition();
        field.setName(info.getName());
        field.setDescription(info.getDescription());
        field.setDataType(info.getDataType());
        field.setExtraInfos(JSONObject.parseObject(info.getExtraInfo(), Map.class));
        return field;
    }

    private List<PropertyBindingDefinition> getPropertyBindingDefinition(List<ArrangeDigitalTwinProperty> list) {
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        return list.stream().map(property -> BeanUtil.copyProperties(property, PropertyBindingDefinition.class)).collect(Collectors.toList());
    }

    private List<PropertyDefinition> getProperties(List<ArrangeDigitalTwinProperty> list) {

        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        return list.stream().map(this::buildPropertyDefinition).collect(Collectors.toList());
    }

    private PropertyDefinition buildPropertyDefinition(ArrangeDigitalTwinProperty property) {
        PropertyDefinition propertyDefinition = BeanUtil.copyProperties(property, PropertyDefinition.class);
        propertyDefinition.setDataType(DataType.ASPECT.name());
        return propertyDefinition;
    }

    @Override
    public TwinningDefinition getPublishTwinDetail(String twinId, String abilityId, String arrangeTwinId) {
        if(StringUtils.isEmpty(arrangeTwinId)){
            ArrangeDigitalTwinManageMenu arrangeTwinByTwinId = findArrangeTwinByTwinId(twinId, abilityId);
            if (Objects.isNull(arrangeTwinByTwinId)) {
                return null;
            }
            arrangeTwinId = arrangeTwinByTwinId.getId();
        }
        return findBuilderTwin(arrangeTwinId);
//        return ArrangeDigitalTwinManageMenu.fromTwinningDefinition(twinning);
    }

    @Override
    public AspectDefinition getPublishAspectDetail(String aspectId) {
        if (StringUtils.isEmpty(aspectId)) {
            return null;
        }
        return findBuilderAspect(aspectId);
    }

    /**
     * 查询构建后的孪生体详情
     *
     * @param twinId 编排孪生体id
     */
    private AspectDefinition findBuilderAspect(String twinId) {
        String result = httpclient().get(aspectDetailUrl + "?id=" + twinId);
        log.info("ArrangeDigitalTwinManageMenuServiceImpl.findBuilderAspect.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("孪生体查询失败");
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("孪生体查询失败" + result);
        }

        return jsonObject.getObject("data", AspectDefinition.class);
    }

    /**
     * 查询构建后的孪生体详情
     *
     * @param arrangeTwinId 编排孪生体id
     */
    @Override
    public TwinningDefinition findBuilderTwin(String arrangeTwinId) {
        String result = httpclient().get(twinningDetailUrl + "?id=" + arrangeTwinId);
        log.info("ArrangeDigitalTwinManageMenuServiceImpl.findBuilderTwin.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("孪生体查询失败");
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("孪生体查询失败" + result);
        }

        return jsonObject.getObject("data", TwinningDefinition.class);
    }


    @Override
    public String authorization(String twinIds, String abilityIds, String abilityId) {
        if (StringUtils.isEmpty(twinIds) || StringUtils.isEmpty(abilityIds) || StringUtils.isEmpty(abilityId)) {
            return "请求参数不能为空";
        }
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();

        wrapper.in(ArrangeDigitalTwinManageMenu::getTwinId, Arrays.asList(twinIds.split(",")));
        wrapper.eq(ArrangeDigitalTwinManageMenu::getAbilityId, abilityId);
        List<ArrangeDigitalTwinManageMenu> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return "查找孪生体失败";
        }

        StringBuffer message = new StringBuffer();
        list.forEach(twin -> {
            if (Objects.equals(ArrangeTwinState.PUBLISH.getCode(), twin.getArrangeState())) {
                //复制一份到能力中心
                authorization(twin, abilityIds);
                //批量构建
                Arrays.stream(abilityIds.split(",")).forEach(ability -> publishArrangeTwin(twin.getTwinId(), ability));
            } else {
                message.append(twin.getName()).append(",");
            }
        });
        String str = message.toString();
        if (StringUtils.isEmpty(str)) {
            return str;
        }
        return str.substring(0, str.length() - 1) + "状态不是已发布状态";

    }

    public void authorization(ArrangeDigitalTwinManageMenu twinManageMenu, String abilityIds) {
        if (Objects.isNull(twinManageMenu) || StringUtils.isEmpty(abilityIds)) {
            return;
        }
        String[] abilityIdList = abilityIds.split(",");


        //查询被授权的能力中心是否原来有编排过的孪生体
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, twinManageMenu.getTwinId());
        wrapper.in(ArrangeDigitalTwinManageMenu::getAbilityId, Arrays.asList(abilityIdList));
        List<ArrangeDigitalTwinManageMenu> list = this.list(wrapper);

        if (CollectionUtils.isNotEmpty(list)) {
            //删除原有的信息
            List<String> arrangeTwinIdList = list.stream().map(ArrangeDigitalTwinManageMenu::getId).collect(Collectors.toList());
            arrangeDigitalTwinPropertyService.deleteByArrangeTwinIdList(arrangeTwinIdList);
            arrangeDigitalTwinServiceService.deleteByArrangeTwinIdList(arrangeTwinIdList);
        }
        Map<String, ArrangeDigitalTwinManageMenu> twinMap = list.stream().collect(Collectors.toMap(ArrangeDigitalTwinManageMenu::getTwinId, Function.identity(), (bean1, bean2) -> bean1));
        List<ArrangeDigitalTwinManageMenu> twinList = Arrays.stream(abilityIdList).map(abilityId -> {
            ArrangeDigitalTwinManageMenu twin = twinMap.get(abilityId);
            if (Objects.isNull(twin)) {
                twin = BeanUtil.copyProperties(twinManageMenu, ArrangeDigitalTwinManageMenu.class);
            } else {
                twin.setCode(twinManageMenu.getCode());
                twin.setArrangeState(twinManageMenu.getArrangeState());
                twin.setProcessType(twinManageMenu.getProcessType());
                twin.setName(twinManageMenu.getName());
                twin.setDescription(twinManageMenu.getDescription());
                twin.setShowName(twinManageMenu.getShowName());
                twin.setVersion(twinManageMenu.getVersion());
            }
            //  更新用户信息和时间信息
            twin.setUpdateUserId(commonInterface.getUserId());
            twin.setUpdateTime(LocalDateTime.now());
            twin.setAbilityId(abilityId);
            twin.setId(UuidUtil.getUuid());
            return twin;
        }).collect(Collectors.toList());

        //批量保存
        this.saveBatch(twinList);
        arrangeDigitalTwinPropertyService.batchSaveTwinProperty(twinList, twinManageMenu.getId());
        arrangeDigitalTwinServiceService.batchSaveTwinService(twinList, twinManageMenu.getId());
    }

    @Override
    public TwinTreeVo twinTree(String twinId, String abilityId) {
        return twinTree(twinId, abilityId, null);
    }

    private TwinTreeVo twinTree(String twinId, String abilityId, TwinTreeVo twinTreeVo) {
        ArrangeDigitalTwinManageMenu twin = findArrangeTwinByTwinId(twinId, abilityId);
        if (Objects.isNull(twin)) {
            return twinTreeVo;
        }
        TwinTreeVo build = TwinTreeVo.builder()
                .id(twin.getId())
                .name(twin.getName())
                .build();
        if (Objects.nonNull(twinTreeVo)) {
            build.setChildren(Collections.singletonList(twinTreeVo));
        }

        return twinTree(twin.getParentId(), abilityId, build);
    }

    @Override
    public List<AbilityCenterVo> twinAbilityList(String twinId, String abilityId) {

        if (StringUtils.isEmpty(twinId) || StringUtils.isEmpty(abilityId)) {
            return null;
        }

        List<String> abilityIdList = getAbilityIds(twinId, abilityId);

        QueryAbilityCenterVo abilityVo = new QueryAbilityCenterVo();
        abilityVo.setPageNo(1L);
        abilityVo.setPageSize(10000L);
        PageInfo<AbilityCenterVo> abilityCenterPage = abilityCenterService.findAbilityCenterPage(abilityVo);
        if (Objects.isNull(abilityCenterPage) || Objects.isNull(abilityCenterPage.getTotalList())) {
            return null;
        }
        List<AbilityCenterVo> totalList = abilityCenterPage.getTotalList();
        List<AbilityCenterVo> returnList = new ArrayList<>();


        for (AbilityCenterVo ability : totalList) {
            if (abilityIdList.contains(ability.getId())) {
                returnList.add(ability);
            }
        }
        return returnList;
    }

    private List<String> getAbilityIds(String twinId, String abilityId) {
        ArrangeDigitalTwinManageMenu arrangeTwin = findArrangeTwinByTwinId(twinId, abilityId);
        List<String> abilityIdList = new ArrayList<>();
        if (Objects.nonNull(arrangeTwin)) {
            LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, twinId);
            wrapper.eq(ArrangeDigitalTwinManageMenu::getVersion, arrangeTwin.getVersion());
            List<ArrangeDigitalTwinManageMenu> list = this.list(wrapper);
            if (CollectionUtils.isNotEmpty(list)) {
                abilityIdList.addAll(list.stream().map(ArrangeDigitalTwinManageMenu::getAbilityId).collect(Collectors.toList()));
            }

        } else {
            abilityIdList.add(abilityId);
        }
        return abilityIdList;
    }

    @Override
    public List<TwinCalculateCenterEntity> twinCalculateList(String twinId, String abilityId) {
        if (StringUtils.isEmpty(twinId) || StringUtils.isEmpty(abilityId)) {
            return null;
        }

        List<String> abilityIdList = getAbilityIds(twinId, abilityId);

        return findTwinCalculateCenterEntityByAbilityId(abilityIdList);
    }


    private List<TwinCalculateCenterEntity> findTwinCalculateCenterEntityByAbilityId(List<String> abilityIds) {
        if (CollectionUtils.isEmpty(abilityIds)) {
            return null;
        }
        LambdaQueryWrapper<TwinCalculateAbilityRelationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(TwinCalculateAbilityRelationEntity::getAbilityCenterId, abilityIds);

        List<TwinCalculateAbilityRelationEntity> list = twinCalculateAbilityRelationService.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        List<Long> calculateIds = list.stream().map(TwinCalculateAbilityRelationEntity::getCalculateCenterId).collect(Collectors.toList());
        LambdaQueryWrapper<TwinCalculateCenterEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(TwinCalculateCenterEntity::getId, calculateIds);
        return twinCalculateCenterService.list(queryWrapper);
    }

    @Override
    public void twinExport(HttpServletRequest request, HttpServletResponse response, String twinId, String abilityId) {
        ArrangeDigitalTwinManageMenu arrangeTwin = findArrangeTwinById(twinId, abilityId);
        List<ArrangeDigitalTwinService> serviceList = arrangeDigitalTwinServiceService.getArrangeDigitalTwinServiceList(twinId, abilityId);
        List<String> serviceIdList = serviceList.stream().map(ArrangeDigitalTwinService::getId).collect(Collectors.toList());
        Map<String, List<ArrangeDigitalTwinServiceInfo>> serviceInfoMap = arrangeDigitalTwinServiceInfoService.getServiceInfoByServiceIds(serviceIdList);
        serviceList.forEach(service -> service.setArrangeDigitalTwinServiceInfoList(serviceInfoMap.get(service.getId())));
        arrangeTwin.setArrangeDigitalTwinServiceList(serviceList);
        FileUtil.exportJson(response, arrangeTwin, arrangeTwin.getName() + "孪生体.json");
    }


    /**
     * 数字系统列表
     *
     * @param name 数字系统名称
     */
    @Override
    public Object listDataSource(String name) {
        String url;
        if (StringUtils.isNotEmpty(name)) {
            url = digitalSystemListUrl + "?name=" + name;
        } else {
            url = digitalSystemListUrl + "?name=";
        }
        String result = httpclient().postJSON(url, null);
        log.info("ArrangeDigitalTwinManageMenuServiceImpl.findBuilderAspect.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("数字系统列表失败");
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("数字系统列表失败" + result);
        }

        return jsonObject.getJSONArray("data");
    }

    @Override
    public AbilityCenterDigitalTwinDbVo twinStatistics(AbilityCenterStatisticsRequestParam param) {


        AbilityCenterDigitalTwinDbVo twinVo = new AbilityCenterDigitalTwinDbVo();
        twinVo.setDigitalTwinCount(getDigitalTwinCount(param));
        twinVo.setEntityCount(instanceTwinCount(getArrangeTwinIdList(param)));
        return twinVo;
    }

    private Long getDigitalTwinCount(AbilityCenterStatisticsRequestParam param) {
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinState, Constent.PUBLISH_FINISH_STATE);
        if (Objects.nonNull(param)) {
            if (StringUtils.isNotEmpty(param.getName())) {
                wrapper.and(condition -> condition.like(ArrangeDigitalTwinManageMenu::getName, param.getName())
                        .or()
                        .like(ArrangeDigitalTwinManageMenu::getShowName, param.getName()));
            }
            if (StringUtils.isNotEmpty(param.getTwinIds())) {
                wrapper.in(ArrangeDigitalTwinManageMenu::getTwinId, Arrays.asList(param.getTwinIds().split(",")));
            }
        }
        return this.count(wrapper);
    }

    @Override
    public List<String> getArrangeTwinIdList(AbilityCenterStatisticsRequestParam param) {
        if (StringUtils.isEmpty(param.getName()) && StringUtils.isEmpty(param.getName())) {
            return null;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinState, Constent.PUBLISH_FINISH_STATE);
        if (StringUtils.isNotEmpty(param.getName())) {
            wrapper.and(condition -> condition.like(ArrangeDigitalTwinManageMenu::getName, param.getName())
                    .or()
                    .like(ArrangeDigitalTwinManageMenu::getShowName, param.getName()));
        }
        if (StringUtils.isNotEmpty(param.getTwinIds())) {
            wrapper.in(ArrangeDigitalTwinManageMenu::getTwinId, Arrays.asList(param.getTwinIds().split(",")));
        }

        return this.list(wrapper).stream().map(ArrangeDigitalTwinManageMenu::getId).collect(Collectors.toList());
    }

    /**
     * 查询数量列表
     *
     * @param arrangeTwinId 编排孪生体id列表
     */
    private Long instanceTwinCount(List<String> arrangeTwinId) {
        Map<String, Object> map = new HashMap<>();
        if (CollectionUtils.isEmpty(arrangeTwinId)) {
            map.put("twinIds", "");
        } else {
            map.put("twinIds", String.join(",", arrangeTwinId));

        }
        String result = httpclient().postJSON(instanceTwinCountUrl, map);
        log.info("ArrangeDigitalTwinManageMenuServiceImpl.instanceTwinCount.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("孪生体实体数量查询失败");
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("孪生体实体数量查询失败" + result);
        }

        return jsonObject.getLong("data");
    }


    @Override
    public List<ArrangeDigitalTwinManageMenu> twinList() {
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinState, Constent.PUBLISH_FINISH_STATE);
        return this.list(wrapper);
    }

}