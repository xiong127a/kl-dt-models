package com.zb.kl.busi.twinArrange.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.norinrd.interfaces.api.CommonInterface;
import com.norinrd.interfaces.dto.UserDto;
import com.zb.kl.busi.abilityCenter.service.IAbilityCenterService;
import com.zb.kl.busi.abilityCenter.vo.AbilityCenterDigitalTwinDbVo;
import com.zb.kl.busi.abilityCenter.vo.AbilityCenterVo;
import com.zb.kl.busi.abilityCenter.vo.QueryAbilityCenterVo;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateAbilityRelationEntity;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateCenterEntity;
import com.zb.kl.busi.digital_thread.service.ITaskService;
import com.zb.kl.busi.digital_thread.service.ITwinCalculateAbilityRelationService;
import com.zb.kl.busi.digital_thread.service.ITwinCalculateCenterService;
import com.zb.kl.busi.digitaltwin.service.impl.DigitalTwinManageMenuServiceImpl;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinProperty;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinRelation;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinServiceInfo;
import com.zb.kl.busi.twinArrange.enums.ArrangeTwinState;
import com.zb.kl.busi.twinArrange.enums.ArrangeTwinSyncState;
import com.zb.kl.busi.twinArrange.mapper.ArrangeDigitalTwinManageMenuMapper;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinPropertyService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinRelationService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinServiceInfoService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinServiceService;
import com.zb.kl.busi.twinArrange.service.IDigitalTwinEntityService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinManageMenuVo;
import com.zb.kl.busi.twinArrange.vo.InstanceTwinQueryVo;
import com.zb.kl.busi.twinArrange.vo.TwinTreeVo;
import com.zb.kl.client.BuilderAspectsClient;
import com.zb.kl.client.BuilderTwinClient;
import com.zb.kl.client.DigitalSystemClient;
import com.zb.kl.common.*;
import com.zb.kl.common.api.DtBuilderApi;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.ability_center.AbilityCenterStatisticsRequestParam;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.EntityReferencesDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.PropertyBindingDefinition;
import com.zb.kl.kldtmetadata.metadata.PropertyDefinition;
import com.zb.kl.kldtmetadata.metadata.RelationshipDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceImplementationDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.util.DateUtil;
import com.zb.kl.util.FileUtil;
import com.zb.kl.util.UuidUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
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
public class ArrangeDigitalTwinManageMenuServiceImpl extends ServiceImpl<ArrangeDigitalTwinManageMenuMapper, ArrangeDigitalTwinManageMenu>
        implements IArrangeDigitalTwinManageMenuService {

    @Autowired
    private ArrangeDigitalTwinManageMenuMapper arrangeDigitalTwinManageMenuMapper;

    @Resource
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

    @Autowired
    private BuilderAspectsClient builderAspectsClient;

    @Autowired
    private ITaskService taskService;

    @Autowired
    private DigitalSystemClient digitalSystemClient;

    @Autowired
    private BuilderTwinClient builderTwinClient;

    @Autowired
    private IDigitalTwinEntityService digitalTwinEntityService;

    @Resource
    private DigitalTwinManageMenuServiceImpl digitalTwinManageMenuService;

    @Resource
    DtBuilderApi dtBuilderApi;


    @Override
    public Object listDataSource(String name) {
        return digitalSystemClient.listDataSource(name);
    }

    @Transactional(rollbackFor = {GlobalException.class})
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
        if (Constent.PUBLISH_FINISH_STATE.equals(arrangeDigitalTwinManageMenu.getTwinState())){
            throw new GlobalException(1, "孪生体已发布，不能删除");
        }

//        /*删除构建孪生体*/
//        String result = dtBuilderApi.deleteTwins(twinId, abilityId);
//        if (CharSequenceUtil.isNotBlank(result)) {
//            JSONObject responseJson = JSON.parseObject(result);
//
//            String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg"); //调用响应消息
//            String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code"); //调用响应码
//            if (ObjectUtil.isEmpty(responseJson) || !invokeResCode.equals("0")) {
//                log.error("调用接口失败!响应码为:{},错误原因为:{}", invokeResCode, invokeResMsg);
//                throw new GlobalException(Integer.valueOf(invokeResCode), invokeResMsg);
//            } else {
                this.removeById(arrangeDigitalTwinManageMenu.getId());

                arrangeDigitalTwinPropertyService.deleteByArrangeTwinId(arrangeDigitalTwinManageMenu.getId());
                arrangeDigitalTwinRelationService.deleteByTwinIdAbilityId(arrangeDigitalTwinManageMenu.getId());
                arrangeDigitalTwinServiceService.deleteByArrangeTwinId(arrangeDigitalTwinManageMenu.getId());
//            }
//        }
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
//        arrangeDigitalTwinManageMenuDb.setName(arrangeDigitalTwinManageMenu.getName());
        arrangeDigitalTwinManageMenuDb.setDescription(arrangeDigitalTwinManageMenu.getDescription());
        arrangeDigitalTwinManageMenuDb.setSource(arrangeDigitalTwinManageMenu.getSource());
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
            arrangeDigitalTwinRelationService.updateList(arrangeDigitalTwinManageMenu.getArrangeDigitalTwinRelationList(),
                    arrangeTwinId, arrangeDigitalTwinManageMenuDb.getTwinId(), arrangeDigitalTwinManageMenu.getAbilityId());
        } else {
            //更新当前记录
            arrangeTwinId = arrangeDigitalTwinManageMenuDb.getId();
            this.updateById(arrangeDigitalTwinManageMenuDb);
        }
        arrangeDigitalTwinPropertyService.updatePropertyList(arrangeDigitalTwinManageMenu.getArrangeDigitalTwinPropertyList(),
                arrangeTwinId, arrangeDigitalTwinManageMenu.getTwinId(), arrangeDigitalTwinManageMenu.getAbilityId());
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

    /**
     *  合并孪生体(同步孪生体库)
     */
    public void mergeDigitalTwin(ArrangeDigitalTwinManageMenu arrangedTwin, String twinId) {
        LambdaUpdateWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, twinId);
        wrapper.isNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        // 获取孪生体模板
        ArrangeDigitalTwinManageMenu digitalTwin = getOne(wrapper);
        if (Objects.isNull(digitalTwin)) {
            throw new GlobalException(1, "同步孪生体库-获取孪生体模板失败.");
        }

        /*获取孪生体模板属性、关系*/
        getOriginDigitalTwin(digitalTwin);

        //更新孪生体基本信息
        arrangedTwin.setArrangeState(ArrangeTwinState.SAVE.getCode());
        arrangedTwin.setSyncState(ArrangeTwinSyncState.SYNCED.getCode());
        arrangedTwin.setCode(digitalTwin.getCode());
        arrangedTwin.setName(digitalTwin.getName());
        arrangedTwin.setDescription(digitalTwin.getDescription());
        arrangedTwin.setParentId(digitalTwin.getParentId());
        arrangedTwin.setUpdateTime(LocalDateTime.now());
        //  更新用户信息
        arrangedTwin.setUpdateUserId(commonInterface.getUserId());
        boolean b = this.updateById(arrangedTwin);
        if (!b) {
            throw new GlobalException(1, "同步孪生体库-更新孪生体基本信息失败.");
        }

        String arrangedTwinId = arrangedTwin.getId();
        /*更新孪生体属性*/
        arrangeDigitalTwinPropertyService.crudList(digitalTwin.getArrangeDigitalTwinPropertyList(),
                digitalTwin.getTwinId(), arrangedTwin.getAbilityId());

        /*覆盖孪生体关系*/
        arrangeDigitalTwinRelationService.updateList(digitalTwin.getArrangeDigitalTwinRelationList(), arrangedTwinId,
                digitalTwin.getTwinId(), arrangedTwin.getAbilityId());

    }

    /**
     * 获取孪生体模板属性、关系
     *
     * @param digitalTwin 孪生体模板
     */
    private void getOriginDigitalTwin(ArrangeDigitalTwinManageMenu digitalTwin) {

        //查询孪生体绑定的属性的信息
//        LambdaQueryWrapper<ArrangeDigitalTwinProperty> qwP = new LambdaQueryWrapper<>();
//        qwP.eq(ArrangeDigitalTwinProperty::getDtmmId, digitalTwin.getTwinId());
//        qwP.isNull(ArrangeDigitalTwinProperty::getAbilityId);
//        List<ArrangeDigitalTwinProperty> proList = arrangeDigitalTwinPropertyService.list(qwP);
        List<ArrangeDigitalTwinProperty> proList = arrangeDigitalTwinPropertyService.getArrangeDigitalTwinProperties(digitalTwin.getTwinId());


        //查询孪生体绑定的关系的信息
        LambdaQueryWrapper<ArrangeDigitalTwinRelation> qwR = new LambdaQueryWrapper<>();
        qwR.eq(ArrangeDigitalTwinRelation::getTwinId, digitalTwin.getTwinId());
        qwR.isNull(ArrangeDigitalTwinRelation::getAbilityId);
        List<ArrangeDigitalTwinRelation> relationList = arrangeDigitalTwinRelationService.list(qwR);

        digitalTwin.setArrangeDigitalTwinPropertyList(proList);
        digitalTwin.setArrangeDigitalTwinRelationList(relationList);
    }

    /**
     * Receive the new definition of digital twins published by the management center.
     *
     */
    @Override
    public void publishDigitalTwin(ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu) {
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
        arrangeDigitalTwinManageMenu.setCreateTime(LocalDateTime.now());
        arrangeDigitalTwinManageMenu.setUpdateUserId(commonInterface.getUserId());
        arrangeDigitalTwinManageMenu.setCreateUserId(commonInterface.getUserId());

        arrangeDigitalTwinManageMenu.setLastModifiedTimestamp(String.valueOf(DateUtil.dateToTimestamp(new Date())));


        if (CollectionUtils.isEmpty(list)) { /*PUBLISH*/
//            //更新parentId
//            arrangeDigitalTwinManageMenu.setParentId(getNewParentId(arrangeDigitalTwinManageMenu.getParentId(), arrangeDigitalTwinManageMenu.getAbilityId()));

            arrangeDigitalTwinManageMenu.setId(UuidUtil.getUuid());
            arrangeDigitalTwinManageMenu.setSyncState(ArrangeTwinSyncState.SYNCED.getCode());
            //保存孪生体
            this.save(arrangeDigitalTwinManageMenu);
        } else { /*RENEWAL*/
            ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenuDb = list.stream().filter(twin -> Objects.isNull(twin.getAbilityId())).findFirst().orElse(new ArrangeDigitalTwinManageMenu());
            arrangeDigitalTwinManageMenu.setId(arrangeDigitalTwinManageMenuDb.getId());

            this.updateById(arrangeDigitalTwinManageMenu);
        }
        //复制属性
        arrangeDigitalTwinPropertyService.saveList(arrangeDigitalTwinManageMenu.getArrangeDigitalTwinPropertyList(), arrangeDigitalTwinManageMenu.getId());
        //复制关系
        arrangeDigitalTwinRelationService.saveList(arrangeDigitalTwinManageMenu.getArrangeDigitalTwinRelationList(), arrangeDigitalTwinManageMenu.getTwinId());


        updateDigitalTwinSyncState(arrangeDigitalTwinManageMenu);
    }

    /**
     * 更新孪生体同步状态
     */
    private void updateDigitalTwinSyncState(ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu) {
        List<ArrangeDigitalTwinManageMenu> twinManageMenus = twinInheritanceChainDown(arrangeDigitalTwinManageMenu.getTwinId());
        List<String> twinList = twinManageMenus.stream().map(ArrangeDigitalTwinManageMenu::getTwinId).collect(Collectors.toList());

        // update the arranged DigitalTwin syncState to unsync. add by wangxy
        LambdaUpdateWrapper<ArrangeDigitalTwinManageMenu> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(ArrangeDigitalTwinManageMenu::getTwinId, twinList);
        updateWrapper.isNotNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        updateWrapper.set(ArrangeDigitalTwinManageMenu::getSyncState, ArrangeTwinSyncState.UNSYNC.getCode());
        boolean b = this.update(updateWrapper);
        if (!b) {
            throw new GlobalException(1, "更新孪生体同步状态失败.");
        }
    }

    @Override
    public PageInfo<ArrangeDigitalTwinManageMenu> getArrangeDigitalTwinManageMenuPageList(ArrangeDigitalTwinManageMenuVo arrangeDigitalTwinManageMenu) {
        PageInfo<ArrangeDigitalTwinManageMenu> response = null;
        try {
            log.info("ArrangeDigitalTwinManageMenuServiceImpl.getArrangeDigitalTwinManageMenuPageList,孪生体编排表分页查询列表的请求参数为:{}", JSON.toJSONString(arrangeDigitalTwinManageMenu));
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
            log.info("ArrangeDigitalTwinManageMenuServiceImpl.getArrangeDigitalTwinManageMenuPageList,孪生体编排表分页查询列表的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ArrangeDigitalTwinManageMenuServiceImpl.getArrangeDigitalTwinManageMenuPageList,孪生体编排表分页查询列表的异常:", e);
        }
        return response;
    }

    private void fillUserName(List<ArrangeDigitalTwinManageMenu> list){
        if(CollectionUtils.isEmpty(list)){
            return;
        }
        Set<String> userSet = new HashSet<>();
        list.forEach(twin ->{
            userSet.add(twin.getCreateUserId());
            userSet.add(twin.getUpdateUserId());
        });
        List<String> userList = new ArrayList<>(userSet);
        List<UserDto> usersInfoByUserIds = commonInterface.getUsersInfoByUserIds(userList);
        log.info("当前数据所属用户数量：" + usersInfoByUserIds.size());
        if(CollectionUtils.isEmpty(usersInfoByUserIds)){
            for (String userId : userList) {
                UserDto realTimeUsersById = commonInterface.getRealTimeUsersById(userId);
                if (realTimeUsersById != null) {
                    usersInfoByUserIds.add(realTimeUsersById);
                }
            }
            log.info("当前数据所属用户数量2：" + usersInfoByUserIds.size());
        }
        log.info("当前数据所属用户有：" + JSON.toJSONString(usersInfoByUserIds));
        if(CollectionUtils.isEmpty(usersInfoByUserIds)){
            log.info("当前数据所属用户数量3：0 | null");
            return;
        }
        log.info("当前数据所属用户数量4：" + usersInfoByUserIds.size());
        Map<String, String> userNameMap =
                usersInfoByUserIds.stream()
                        .collect(Collectors.toMap(userDto -> userDto.getUserId()+"", UserDto::getUserName, (bean1, bean2) -> bean2));
        list.forEach(twin -> {
            twin.setCreateUserName(userNameMap.get(twin.getCreateUserId()));
            twin.setUpdateUserName(userNameMap.get(twin.getUpdateUserId()));
        });
    }

    private void fillInfo(List<ArrangeDigitalTwinManageMenu> arrangeDigitalTwinManageMenus, String abilityId) {
        if (CollectionUtils.isEmpty(arrangeDigitalTwinManageMenus)) {
            return;
        }

        //设置创建人名称和更新人名称
        fillUserName(arrangeDigitalTwinManageMenus);

        //设置孪生体状态和孪生体编排id
        List<String> twinIdList = arrangeDigitalTwinManageMenus.stream().map(ArrangeDigitalTwinManageMenu::getTwinId).collect(Collectors.toList());
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ArrangeDigitalTwinManageMenu::getTwinId, twinIdList);
        wrapper.eq(ArrangeDigitalTwinManageMenu::getAbilityId, abilityId);
        List<ArrangeDigitalTwinManageMenu> list = this.list(wrapper);
        if (CollectionUtils.isNotEmpty(list)) {
            Map<String, ArrangeDigitalTwinManageMenu> twinMap = list.stream().collect(Collectors.toMap(ArrangeDigitalTwinManageMenu::getTwinId, Function.identity(), (bean1, bean2) -> bean2));
            InstanceTwinQueryVo instanceTwinQueryVo = new InstanceTwinQueryVo();
            arrangeDigitalTwinManageMenus.forEach(twin -> {
                ArrangeDigitalTwinManageMenu twinManageMenu = twinMap.get(twin.getTwinId());
                if (Objects.nonNull(twinManageMenu)) {
                    instanceTwinQueryVo.setArrangeTwinId(twinManageMenu.getId());
                    Long total = digitalTwinEntityService.findPage(instanceTwinQueryVo).getTotal();
                    twin.setArrangeState(twinManageMenu.getArrangeState());
                    twin.setArrangeTwinId(twinManageMenu.getId());
                    twin.setEntityNum(total);
                }
            });
        }
    }

    @Override
    public APIResponse<Void> unpublishArrangeTwin(String twinId, String abilityId) {
        ArrangeDigitalTwinManageMenu arrangeTwin = this.findArrangeTwinByTwinId(twinId, abilityId);

        if (Objects.isNull(arrangeTwin)) {
            return APIResponse.failure(1, ResponseEnum.TWIN_BODY_GET_ERROR.getZhMsg());
        }
        if (!Objects.equals(arrangeTwin.getArrangeState(), ArrangeTwinState.PUBLISH.getCode())) {
            throw new GlobalException("孪生体状态不是已发布状态，撤销发布失败");
        }
        //查询孪生体被哪些数字线程引用
//        LambdaQueryWrapper<TaskEntity> wrapper = new LambdaQueryWrapper<>();
//        wrapper.eq(TaskEntity::getTwinBodyId, arrangeTwin.getId());
//        List<TaskEntity> list = taskService.list(wrapper);
//        if (CollectionUtils.isNotEmpty(list)) {
//            throw new GlobalException("孪生体被引用，撤销发布失败");
//        }

        // 调用构建模块撤销发布
        APIResponse<Object> resultResponse = builderTwinClient.twinningUnrelease(twinId + "_" + abilityId);
        if (!ResponseCode.SUCCESS.getCode().equals(resultResponse.getCode())) {
            log.info("孪生体在构建模块撤消发布失败！ " + resultResponse.getMsg());
            return APIResponse.failure(resultResponse.getCode(), resultResponse.getMsg());
        }

        arrangeTwin.setArrangeState(ArrangeTwinState.SAVE.getCode());
        this.updateById(arrangeTwin);
        return APIResponse.success();
    }

    /**
     *
     * @author wangxy
     * @since 2024-04-02
     */
    @Override
    public void syncArrangedTwin(String twinId, String abilityId) {

        if (StringUtils.isEmpty(twinId) || StringUtils.isEmpty(abilityId)) {
            throw new GlobalException(1, "请求参数不能为空.");
        }

        ArrangeDigitalTwinManageMenu arrangedTwin = this.findArrangeTwinByTwinId(twinId, abilityId);
        if (Objects.isNull(arrangedTwin)) {
            throw new GlobalException(1, ResponseEnum.TWIN_BODY_GET_ERROR.getZhMsg());
        }

        /*if (Objects.equals(ArrangeTwinState.PUBLISH.getCode(), arrangedTwin.getArrangeState())) {
            throw new GlobalException(1, "能力中心不允许同步【已发布】状态的孪生体.");
        }*/

        if (Objects.equals(ArrangeTwinSyncState.SYNCED.getCode(), arrangedTwin.getSyncState())) {
            return;
        }

        /*合并孪生体*/
        mergeDigitalTwin(arrangedTwin, twinId);

    }

    @Override
    public void publishArrangeTwin(String twinId, String abilityId) {

        if (StringUtils.isEmpty(twinId) || StringUtils.isEmpty(abilityId)) {
            throw new GlobalException(1, "请求参数不能为空");
        }

        ArrangeDigitalTwinManageMenu arrangeTwin = this.findArrangeTwinByTwinId(twinId, abilityId);

        if (Objects.isNull(arrangeTwin)) {
            throw new GlobalException(1, ResponseEnum.TWIN_BODY_GET_ERROR.getZhMsg());
        }


        //校验
        publishCheck(arrangeTwin);

        TwinningDefinition twin = TwinningDefinition.from(JSON.toJSONString(arrangeTwin));
        twin.setId(arrangeTwin.getId());
        twin.setCentre(arrangeTwin.getAbilityId());
        twin.setParentId(getNewParentId(arrangeTwin.getParentId(), arrangeTwin.getAbilityId()));

        List<ArrangeDigitalTwinProperty> list = arrangeDigitalTwinPropertyService.getArrangeDigitalTwinPropertyList(arrangeTwin.getId());
        twin.setProperties(getProperties(list));
        twin.setPropertyBindings(getPropertyBindingDefinition(list));


        ArrangeDigitalTwinService service = new ArrangeDigitalTwinService();
        service.setArrangeTwinId(arrangeTwin.getId());
        List<ArrangeDigitalTwinService> serviceList = arrangeDigitalTwinServiceService.getArrangeDigitalTwinServiceList(null, twinId, abilityId);
        if (CollectionUtils.isNotEmpty(serviceList)) {
            twin.setServiceImplementations(getServiceImplementationDefinition(serviceList));
            twin.setServices(getServiceDefinition(serviceList));

        }

        twin.setEntityReferences(getEntityReferences(twinId, abilityId));

        String twinJson = JSON.toJSONString(twin, SerializerFeature.DisableCircularReferenceDetect);
        log.info("发布的孪生体[{}]", twinJson);
        String version = builderTwinClient.twinningRelease(twinJson);


        //更新孪生体状态
        arrangeTwin.setArrangeState(ArrangeTwinState.PUBLISH.getCode());
        arrangeTwin.setVersion(version);
        this.updateById(arrangeTwin);
    }

    private EntityReferencesDefinition getEntityReferences(String twinId, String ability) {
        EntityReferencesDefinition referencesDefinition = new EntityReferencesDefinition();
        List<RelationshipDefinition> list = new ArrayList<>();
        //绑定属性关系
        List<ArrangeDigitalTwinProperty> propertyList = arrangeDigitalTwinPropertyService.getTwinPropertyListByAbilityId(twinId, ability);
        List<String> aspectIdList = propertyList.stream().map(ArrangeDigitalTwinProperty::getAspectId).collect(Collectors.toList());
        Map<String, String> aspectMap= new HashMap<>();
        if(CollectionUtils.isNotEmpty(aspectIdList)){
            JSONArray jsonArray = builderAspectsClient.queryAspectsByIds(String.join(",", aspectIdList));
            jsonArray.forEach(json ->{
                JSONObject jsonObject = (JSONObject) json;
                aspectMap.put(jsonObject.getString("id"), jsonObject.getString("name"));
            });
        }
        if (CollectionUtils.isNotEmpty(propertyList)) {
            list.addAll(propertyList.stream().map(property -> {
                RelationshipDefinition definition = new RelationshipDefinition();
                definition.setModelId(property.getAspectId());
                definition.setModelCode(aspectMap.get(property.getAspectId()));
                definition.setModelType(ModelType.AspectModel);
                definition.setRelationshipType(RelationshipType.DEPENDENCY);
                definition.setMemberType(MemberType.Property);
                return definition;
            }).toList());

        }

        //绑定孪生体关系
        List<ArrangeDigitalTwinRelation> twinRelationList = arrangeDigitalTwinRelationService.getTwinRelationListByTwinId(twinId);
        if (CollectionUtils.isNotEmpty(twinRelationList)) {
            list.addAll(twinRelationList.stream().map(relation -> {
                RelationshipDefinition definition = new RelationshipDefinition();
                definition.setModelId(relation.getTwinRelationId() + "_" + ability);
                definition.setModelCode(relation.getTwinRelationName());
                definition.setMemberName(relation.getName());
                definition.setModelType(ModelType.DigitalTwin);
                definition.setRelationshipType(RelationshipType.DEPENDENCY);
                definition.setMemberType(MemberType.Service);
                return definition;
            }).toList());

        }
        referencesDefinition.setReferences(list);
        return referencesDefinition;

    }


    private void publishCheck(ArrangeDigitalTwinManageMenu arrangeTwin) {
        if (!Objects.equals(arrangeTwin.getArrangeState(), ArrangeTwinState.SAVE.getCode())) {
            throw new GlobalException("孪生体不是已保存状态，该孪生体不能发布");
        }

        ArrangeDigitalTwinManageMenu parentTwin = findArrangeTwinByTwinId2(arrangeTwin.getParentId(), arrangeTwin.getAbilityId());
        //查询不到说明是内置函数，不做发布编排校验
        if (Objects.nonNull(parentTwin)) {

            if (Objects.isNull(parentTwin.getAbilityId())) {
                throw new GlobalException("父节点没有编排，该孪生体不能发布");
            }
            TwinningDefinition publishTwinDetail = getPublishTwinDetail(null, null, parentTwin.getId());
            if (Objects.isNull(publishTwinDetail)) {
                throw new GlobalException("父节点没有发布，该孪生体不能发布");
            }
        }
    }

    private List<ServiceImplementationDefinition> getServiceImplementationDefinition(List<ArrangeDigitalTwinService> list) {
        return list.stream()
                .map((this::buildServiceImplementationDefinition)).collect(Collectors.toList());
    }

    private ServiceImplementationDefinition buildServiceImplementationDefinition(ArrangeDigitalTwinService service) {
        ServiceImplementationDefinition definition = new ServiceImplementationDefinition();
        definition.setName(service.getName());
        definition.setCode(service.getCode());
        definition.setProcessType(service.getProcessType());
        Map<String, Object> map = new HashMap<>();
        map.put("source", service.getSource());
        //drools规则时，将规则用到的属性放到drools_rule_text_obj,规则执行时用
        if (ProcessType.DROOLS.name().equalsIgnoreCase(service.getProcessType()) && !CharSequenceUtil.isEmpty(service.getExtraInfo())){
            map.put("drools_rule_text_obj", service.getExtraInfo());
        }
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
        //definition.setCode(null);
        List<ArrangeDigitalTwinServiceInfo> arrangeDigitalTwinServiceInfos = serviceInfoMap.get(service.getId());
        if (CollectionUtils.isNotEmpty(arrangeDigitalTwinServiceInfos)) {
            List<FieldDefinition> fieldDefinitionList = arrangeDigitalTwinServiceInfos.stream().map(this::buildFieldDefinition).collect(Collectors.toList());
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

    private FieldDefinition buildFieldDefinition(ArrangeDigitalTwinServiceInfo info) {
        FieldDefinition field = new FieldDefinition();
        field.setName(info.getName());
        field.setCode(info.getName());
        field.setDescription(info.getDescription());
        field.setDataType(info.getDataType());
        field.setExtraInfos(JSON.parseObject(info.getExtraInfo(), Map.class));
        return field;
    }

    private List<PropertyBindingDefinition> getPropertyBindingDefinition(List<ArrangeDigitalTwinProperty> list) {
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        return list.stream().map(property -> {
            PropertyBindingDefinition definition = BeanUtil.copyProperties(property, PropertyBindingDefinition.class);
            definition.setDigitalSystemID(property.getDigitalSystemId());
            return definition;
        }).collect(Collectors.toList());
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
        if (StringUtils.isEmpty(arrangeTwinId)) {
            ArrangeDigitalTwinManageMenu arrangeTwinByTwinId = findArrangeTwinByTwinId(twinId, abilityId);
            if (Objects.isNull(arrangeTwinByTwinId)) {
                return null;
            }
            arrangeTwinId = arrangeTwinByTwinId.getId();
        }
        return builderTwinClient.findBuilderTwin(arrangeTwinId);
//        return ArrangeDigitalTwinManageMenu.fromTwinningDefinition(twinning);
    }

    @Override
    public AspectDefinition getPublishAspectDetail(String aspectId) {
        if (StringUtils.isEmpty(aspectId)) {
            return null;
        }
        return builderAspectsClient.findBuilderAspect(aspectId);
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
            return ResponseEnum.TWIN_BODY_GET_ERROR.getZhMsg();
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
                twin.setSource(twinManageMenu.getSource());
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

    public List<ArrangeDigitalTwinManageMenu> twinInheritanceChain(String twinId) {
        return twinInheritanceChain(twinId, new ArrayList<>());
    }

    private List<ArrangeDigitalTwinManageMenu> twinInheritanceChain(String twinId, List<ArrangeDigitalTwinManageMenu> data) {
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, twinId);
        wrapper.isNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        List<ArrangeDigitalTwinManageMenu> list = this.list(wrapper);
        for (ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu : list) {
            twinInheritanceChain(arrangeDigitalTwinManageMenu.getParentId(), data);
            data.add(arrangeDigitalTwinManageMenu);
        }
        return data;
    }

    public List<ArrangeDigitalTwinManageMenu> twinInheritanceChainDown(String twinId) {
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ArrangeDigitalTwinManageMenu::getTwinId, twinId);
        lqw.isNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        List<ArrangeDigitalTwinManageMenu> list = this.list(lqw);
        return twinInheritanceChainDown(twinId, list);
    }

    private List<ArrangeDigitalTwinManageMenu> twinInheritanceChainDown(String twinId, List<ArrangeDigitalTwinManageMenu> data) {
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getParentId, twinId);
        wrapper.isNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        List<ArrangeDigitalTwinManageMenu> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return data;
        }
        for (ArrangeDigitalTwinManageMenu adtmm : list) {
            twinInheritanceChainDown(adtmm.getTwinId(), data);
            data.add(adtmm);
        }
        return data;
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
    public void twinExport(HttpServletRequest request, HttpServletResponse response, String processType, String twinId, String abilityId) {
        ArrangeDigitalTwinManageMenu arrangeTwin = findArrangeTwinById(twinId, abilityId);
        List<ArrangeDigitalTwinService> serviceList = arrangeDigitalTwinServiceService.getArrangeDigitalTwinServiceList(processType, twinId, abilityId);
        List<String> serviceIdList = serviceList.stream().map(ArrangeDigitalTwinService::getId).collect(Collectors.toList());
        Map<String, List<ArrangeDigitalTwinServiceInfo>> serviceInfoMap = arrangeDigitalTwinServiceInfoService.getServiceInfoByServiceIds(serviceIdList);
        serviceList.forEach(service -> service.setArrangeDigitalTwinServiceInfoList(serviceInfoMap.get(service.getId())));
        arrangeTwin.setArrangeDigitalTwinServiceList(serviceList);
        FileUtil.exportJson(response, arrangeTwin, arrangeTwin.getName() + "孪生体.json");
    }


    @Override
    public AbilityCenterDigitalTwinDbVo twinStatistics(AbilityCenterStatisticsRequestParam param) {


        AbilityCenterDigitalTwinDbVo twinVo = new AbilityCenterDigitalTwinDbVo();
        twinVo.setDigitalTwinCount(getDigitalTwinCount(param));
        twinVo.setEntityCount(digitalTwinEntityService.instanceTwinCount(getArrangeTwinIdList(param)));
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
                        .like(ArrangeDigitalTwinManageMenu::getName, param.getName()));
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
                    .like(ArrangeDigitalTwinManageMenu::getName, param.getName()));
        }
        if (StringUtils.isNotEmpty(param.getTwinIds())) {
            wrapper.in(ArrangeDigitalTwinManageMenu::getTwinId, Arrays.asList(param.getTwinIds().split(",")));
        }

        return this.list(wrapper).stream().map(ArrangeDigitalTwinManageMenu::getId).collect(Collectors.toList());
    }


    @Override
    public List<ArrangeDigitalTwinManageMenu> twinList() {
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinState, Constent.PUBLISH_FINISH_STATE);
        return this.list(wrapper);
    }

}
