package com.zb.kl.busi.twinArrange.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.mapper.ArrangeDigitalTwinManageMenuMapper;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinPropertyService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinRelationService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinServiceService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinManageMenuVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.util.UuidUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    @Override
    public APIResponse deleteArrangeTwinByTwinId(String twinId,String abilityId){
        if(StringUtils.isEmpty(twinId) || StringUtils.isEmpty(abilityId)){
            return APIResponse.success(0, "删除成功!");
        }
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getAbilityId, abilityId);
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, twinId);
        List<ArrangeDigitalTwinManageMenu> list = this.list(wrapper);
        if(CollectionUtils.isEmpty(list)){
            return APIResponse.success(0, "删除成功!");
        }
        ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu = list.get(0);
        this.removeById(arrangeDigitalTwinManageMenu.getId());
        arrangeDigitalTwinPropertyService.deleteByArrangeTwinId(arrangeDigitalTwinManageMenu.getId());
        arrangeDigitalTwinServiceService.deleteByArrangeTwinId(arrangeDigitalTwinManageMenu.getId());
        return APIResponse.success(0, "删除成功!");
    }

    @Override
    public APIResponse<ArrangeDigitalTwinManageMenu> findArrangeTwinById(String id) {
        if(StringUtils.isEmpty(id)){
            return APIResponse.success();
        }
        ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu = this.getById(id);
        return APIResponse.success(arrangeDigitalTwinManageMenu);
    }

    @Override
    public APIResponse<ArrangeDigitalTwinManageMenu> findArrangeTwinById(String twinId,String abilityId){
        if(StringUtils.isEmpty(twinId) || StringUtils.isEmpty(abilityId)){
            return APIResponse.success();
        }
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getAbilityId, abilityId);
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, twinId);

        List<ArrangeDigitalTwinManageMenu> arrangeDigitalTwinManageMenuList = this.list(wrapper);
        if(CollectionUtils.isEmpty(arrangeDigitalTwinManageMenuList)){
            return APIResponse.success();
        }
        return APIResponse.success(arrangeDigitalTwinManageMenuList.get(0));
    }

    @Override
    public APIResponse<Boolean> twinSaveOrUpdate(ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu) {

        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getAbilityId, arrangeDigitalTwinManageMenu.getAbilityId());
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, arrangeDigitalTwinManageMenu.getTwinId());
        List<ArrangeDigitalTwinManageMenu> list = this.list(wrapper);
        ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenuDb;
        if (CollectionUtils.isEmpty(list)) {
            arrangeDigitalTwinManageMenuDb = this.getById(arrangeDigitalTwinManageMenu.getId());
        } else {
            arrangeDigitalTwinManageMenuDb = list.get(0);
        }


        arrangeDigitalTwinManageMenuDb.setArrangeState("1");
        arrangeDigitalTwinManageMenuDb.setShowName(arrangeDigitalTwinManageMenu.getShowName());
        arrangeDigitalTwinManageMenuDb.setDescription(arrangeDigitalTwinManageMenu.getDescription());
        arrangeDigitalTwinManageMenuDb.setCode(arrangeDigitalTwinManageMenu.getCode());
        arrangeDigitalTwinManageMenuDb.setProcessType(arrangeDigitalTwinManageMenu.getProcessType());

        String oldArrangeTwinId = arrangeDigitalTwinManageMenu.getId();
        String arrangeTwinId;
        // todo 更新用户信息和时间信息
        if (StringUtils.isEmpty(arrangeDigitalTwinManageMenuDb.getAbilityId())) {
            //需要复制一份到新的记录
            arrangeTwinId = UuidUtil.getUuid();
            arrangeDigitalTwinManageMenuDb.setId(arrangeTwinId);
            arrangeDigitalTwinManageMenuDb.setAbilityId(arrangeDigitalTwinManageMenu.getAbilityId());
            this.save(arrangeDigitalTwinManageMenuDb);
        } else {
            //更新当前记录
            arrangeTwinId = arrangeDigitalTwinManageMenuDb.getId();
            this.updateById(arrangeDigitalTwinManageMenuDb);
        }
        arrangeDigitalTwinPropertyService.updatePropertyList(arrangeDigitalTwinManageMenu.getArrangeDigitalTwinPropertyList(), arrangeTwinId, oldArrangeTwinId);

        return APIResponse.success();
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
    public void updateArrangeState(String id, String state) {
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
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, arrangeDigitalTwinManageMenu);
        List<ArrangeDigitalTwinManageMenu> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            arrangeDigitalTwinManageMenu.setId(UuidUtil.getUuid());
            //保存孪生体
            this.save(arrangeDigitalTwinManageMenu);
        } else {
            ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenuDb = list.get(0);
            arrangeDigitalTwinManageMenu.setId(arrangeDigitalTwinManageMenuDb.getId());

            this.updateById(arrangeDigitalTwinManageMenu);
        }
        //复制属性
        arrangeDigitalTwinPropertyService.saveList(arrangeDigitalTwinManageMenu.getArrangeDigitalTwinPropertyList(), arrangeDigitalTwinManageMenu.getTwinId());
        //复制关系
        arrangeDigitalTwinRelationService.saveList(arrangeDigitalTwinManageMenu.getArrangeDigitalTwinRelationList(), arrangeDigitalTwinManageMenu.getTwinId());
    }

    @Override
    public APIResponse<PageInfo<ArrangeDigitalTwinManageMenu>> getArrangeDigitalTwinManageMenuPageList(ArrangeDigitalTwinManageMenuVo arrangeDigitalTwinManageMenu) {
        APIResponse<PageInfo<ArrangeDigitalTwinManageMenu>> response = new APIResponse<>();
        try {
            log.info("ArrangeDigitalTwinManageMenuServiceImpl.getArrangeDigitalTwinManageMenuPageList,孪生体编排表分页查询列表的请求参数为:{}", JSONObject.toJSONString(arrangeDigitalTwinManageMenu));
            long pageNo = Objects.isNull(arrangeDigitalTwinManageMenu.getPageNo()) ? 1 : arrangeDigitalTwinManageMenu.getPageNo();
            long pageSize = Objects.isNull(arrangeDigitalTwinManageMenu.getPageSize()) ? 20 : arrangeDigitalTwinManageMenu.getPageSize();

            if(StringUtils.isEmpty(arrangeDigitalTwinManageMenu.getAbilityId())){
                log.error("ArrangeDigitalTwinManageMenuServiceImpl.getArrangeDigitalTwinManageMenuPageList, 能力id不能为空");
                return APIResponse.success(PageInfo.page(new Page<>(pageNo, pageSize, 0)));
            }
            int i = arrangeDigitalTwinManageMenuMapper.selectTwinCount(arrangeDigitalTwinManageMenu.getName(), arrangeDigitalTwinManageMenu.getAbilityId());

            if (i <= (pageNo - 1) * pageSize) {
                return APIResponse.success(PageInfo.page(new Page<>(pageNo, pageSize, i)));
            }
            List<ArrangeDigitalTwinManageMenu> arrangeDigitalTwinManageMenus =
                    arrangeDigitalTwinManageMenuMapper.selectTwinList(arrangeDigitalTwinManageMenu.getName(), (pageNo - 1) * pageSize, pageSize, arrangeDigitalTwinManageMenu.getAbilityId());
            Page<ArrangeDigitalTwinManageMenu> page = new Page<>(pageNo, pageSize, i);
            page.setRecords(arrangeDigitalTwinManageMenus);
            response = APIResponse.success(PageInfo.page(page));
            log.info("ArrangeDigitalTwinManageMenuServiceImpl.getArrangeDigitalTwinManageMenuPageList,孪生体编排表分页查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ArrangeDigitalTwinManageMenuServiceImpl.getArrangeDigitalTwinManageMenuPageList,孪生体编排表分页查询列表的异常:", e);
        }
        return response;
    }

}