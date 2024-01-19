package com.zb.kl.busi.twinArrange.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.mapper.ArrangeDigitalTwinManageMenuMapper;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinManageMenuVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    @Override
    public void updateTwinState(String name, String state){

        LambdaUpdateWrapper<ArrangeDigitalTwinManageMenu> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ArrangeDigitalTwinManageMenu::getName, name);
        wrapper.isNull(ArrangeDigitalTwinManageMenu::getArrangeState);
        wrapper.set(ArrangeDigitalTwinManageMenu::getTwinState, state);
        this.update(wrapper);

    }

    @Override
    public void addArrangeTwin(String id){
        // todo copy孪生体信息
        //复制孪生体
        //复制服务
        //复制属性
        //复制关系
    }

    @Override
    public APIResponse<PageInfo<ArrangeDigitalTwinManageMenu>> getArrangeDigitalTwinManageMenuPageList(ArrangeDigitalTwinManageMenuVo arrangeDigitalTwinManageMenu){
        APIResponse<PageInfo<ArrangeDigitalTwinManageMenu>> response=new APIResponse<>();
        try{
            log.info("ArrangeDigitalTwinManageMenuServiceImpl.getArrangeDigitalTwinManageMenuPageList,孪生体编排表分页查询列表的请求参数为:{}",JSONObject.toJSONString(arrangeDigitalTwinManageMenu));

            int i = arrangeDigitalTwinManageMenuMapper.selectCount(arrangeDigitalTwinManageMenu.getName());
            Long pageNo = Objects.isNull(arrangeDigitalTwinManageMenu.getPageNo())? 1: arrangeDigitalTwinManageMenu.getPageNo();
            Long pageSize = Objects.isNull(arrangeDigitalTwinManageMenu.getPageSize())? 20: arrangeDigitalTwinManageMenu.getPageSize();

            if(i <= (pageNo -1)* pageSize){
                return APIResponse.success(PageInfo.page(new Page<>(pageNo, pageSize, i)));
            }
            List<ArrangeDigitalTwinManageMenu> arrangeDigitalTwinManageMenus = arrangeDigitalTwinManageMenuMapper.selectList(arrangeDigitalTwinManageMenu.getName(), (pageNo - 1) * pageSize, pageSize);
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