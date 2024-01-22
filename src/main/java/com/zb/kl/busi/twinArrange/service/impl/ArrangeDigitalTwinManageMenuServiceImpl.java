package com.zb.kl.busi.twinArrange.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.mapper.ArrangeDigitalTwinManageMenuMapper;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinPropertyService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinRelationService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinManageMenuVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.util.UuidUtil;
import lombok.extern.slf4j.Slf4j;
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
    private  ObjectMapper objectMapper;

    @Autowired
    public ArrangeDigitalTwinManageMenuMapper arrangeDigitalTwinManageMenuMapper;

    @Autowired
    public IArrangeDigitalTwinPropertyService arrangeDigitalTwinPropertyService;

    @Autowired
    public IArrangeDigitalTwinRelationService arrangeDigitalTwinRelationService;


    @Override
    public List<ArrangeDigitalTwinManageMenu> findArrangeTwinList(List<String> idList){

        if(CollectionUtils.isEmpty(idList)){
            return new ArrayList<>();
        }
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ArrangeDigitalTwinManageMenu::getTwinId, idList);
        wrapper.isNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        return this.list(wrapper);
    }

    @Override
    public void updateTwinState(String twinId, String state){

        LambdaUpdateWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, twinId);
        wrapper.isNull(ArrangeDigitalTwinManageMenu::getAbilityId);
        wrapper.set(ArrangeDigitalTwinManageMenu::getTwinState, state);
        this.update(wrapper);

    }


    @Override
    public void publishArrangeTwin(ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu){
        if(Objects.isNull(arrangeDigitalTwinManageMenu)){
            return;
        }
        LambdaQueryWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaQueryWrapper();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getTwinId, arrangeDigitalTwinManageMenu);
        List<ArrangeDigitalTwinManageMenu> list = this.list(wrapper);
        if(CollectionUtils.isEmpty(list)){
            arrangeDigitalTwinManageMenu.setId(UuidUtil.getUuid());
            //保存孪生体
            this.save(arrangeDigitalTwinManageMenu);
        }else {
            ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenuDB = list.get(0);
            arrangeDigitalTwinManageMenu.setId(arrangeDigitalTwinManageMenuDB.getId());

            this.updateById(arrangeDigitalTwinManageMenu);
        }
        //复制属性
        arrangeDigitalTwinPropertyService.saveList(arrangeDigitalTwinManageMenu.getArrangeDigitalTwinPropertyList(), arrangeDigitalTwinManageMenu.getTwinId());
        //复制关系
        arrangeDigitalTwinRelationService.saveList(arrangeDigitalTwinManageMenu.getArrangeDigitalTwinRelationList(), arrangeDigitalTwinManageMenu.getTwinId());
    }

    @Override
    public APIResponse<PageInfo<ArrangeDigitalTwinManageMenu>> getArrangeDigitalTwinManageMenuPageList(ArrangeDigitalTwinManageMenuVo arrangeDigitalTwinManageMenu){
        APIResponse<PageInfo<ArrangeDigitalTwinManageMenu>> response=new APIResponse<>();
        try{
            log.info("ArrangeDigitalTwinManageMenuServiceImpl.getArrangeDigitalTwinManageMenuPageList,孪生体编排表分页查询列表的请求参数为:{}",JSONObject.toJSONString(arrangeDigitalTwinManageMenu));

            int i = arrangeDigitalTwinManageMenuMapper.selectTwinCount(arrangeDigitalTwinManageMenu.getName());
            Long pageNo = Objects.isNull(arrangeDigitalTwinManageMenu.getPageNo())? 1: arrangeDigitalTwinManageMenu.getPageNo();
            Long pageSize = Objects.isNull(arrangeDigitalTwinManageMenu.getPageSize())? 20: arrangeDigitalTwinManageMenu.getPageSize();

            if(i <= (pageNo -1)* pageSize){
                return APIResponse.success(PageInfo.page(new Page<>(pageNo, pageSize, i)));
            }
            List<ArrangeDigitalTwinManageMenu> arrangeDigitalTwinManageMenus = arrangeDigitalTwinManageMenuMapper.selectTwinList(arrangeDigitalTwinManageMenu.getName(), (pageNo - 1) * pageSize, pageSize);
            Page<ArrangeDigitalTwinManageMenu> page = new Page<>(pageNo, pageSize, i);
            page.setRecords(arrangeDigitalTwinManageMenus);
            response = APIResponse.success(PageInfo.page(page));
            log.info("ArrangeDigitalTwinManageMenuServiceImpl.getArrangeDigitalTwinManageMenuPageList,孪生体编排表分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ArrangeDigitalTwinManageMenuServiceImpl.getArrangeDigitalTwinManageMenuPageList,孪生体编排表分页查询列表的异常:",e);
        }
        return response;
    }
  
}