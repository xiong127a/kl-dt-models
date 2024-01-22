package com.zb.kl.busi.twinArrange.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinManageMenuVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 孪生体编排表 服务类
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:44:19
 */
public interface IArrangeDigitalTwinManageMenuService extends IService<ArrangeDigitalTwinManageMenu> {

    /**
     * 分页查询列表
     * @param arrangeDigitalTwinManageMenu 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ArrangeDigitalTwinManageMenu>> getArrangeDigitalTwinManageMenuPageList(ArrangeDigitalTwinManageMenuVo arrangeDigitalTwinManageMenu);

    /**
     * 查询编排孪生体
     * @param idList 孪生体id
     */
    List<ArrangeDigitalTwinManageMenu> findArrangeTwinList(List<String> idList);
    /**
     * 添加可编排孪生体
     * @param id 孪生体id
     */
    void addArrangeTwin(String id);

    /**
     * 添加可编排孪生体
     * @param twinId 孪生体id
     */
    void updateTwinState(String twinId, String state);
   
}