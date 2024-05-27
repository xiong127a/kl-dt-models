package com.zb.kl.busi.twinArrange.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;

import java.util.List;


/**
 * <p>
 * 孪生体编排表 Mapper 接口
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:44:19
 */
public interface ArrangeDigitalTwinManageMenuMapper extends BaseMapper<ArrangeDigitalTwinManageMenu>{

    int selectTwinCount(String name, String abilityId);

    List<ArrangeDigitalTwinManageMenu> selectTwinList(String name, Long start, Long pageSize, String abilityId);

}