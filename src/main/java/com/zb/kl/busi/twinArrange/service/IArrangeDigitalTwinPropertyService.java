package com.zb.kl.busi.twinArrange.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinProperty;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinPropertyVo;
import com.zb.kl.common.APIResponse;

import java.util.List;


/**
 * <p>
 * 孪生体编排属性表 服务类
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:40:46
 */
public interface IArrangeDigitalTwinPropertyService extends IService<ArrangeDigitalTwinProperty> {

    /**
     * 查询属性列表
     * @param arrangeTwinId 孪生体编排id
     * @return 孪生体属性列表
     */
    List<ArrangeDigitalTwinProperty> getArrangeDigitalTwinPropertyList(String arrangeTwinId);

    /**
     * 查询属性列表
     * @param dtmmId 孪生体id
     * @param abilityId 能力中心id
     * @return 孪生体属性列表
     */
    List<ArrangeDigitalTwinProperty> getTwinPropertyListByAbilityId(String dtmmId, String abilityId);
    /**
     * 查询属性列表
     * @param arrangeDigitalTwinProperty 孪生体属性
     * @return 孪生体属性列表
     */
    APIResponse<List<ArrangeDigitalTwinProperty>> getArrangeDigitalTwinPropertyList(ArrangeDigitalTwinPropertyVo arrangeDigitalTwinProperty);

    /**
     * 批量添加属性列表
     * @param arrangeDigitalTwinPropertyList 属性列表
     * @param arrangeTwinId 编排孪生体id
     */
    void saveList(List<ArrangeDigitalTwinProperty> arrangeDigitalTwinPropertyList, String arrangeTwinId);

    /**
     * 更新属性列表
     * @param arrangeDigitalTwinProperty 属性列表
     * @param arrangeTwinId 编排孪生id
     * @param oldArrangeTwinId 原始的编排孪生id
     * @param abilityId 能力中心id
     */
    void updatePropertyList(List<ArrangeDigitalTwinProperty> arrangeDigitalTwinProperty, String arrangeTwinId, String oldArrangeTwinId, String abilityId);

    /**
     * 通过编排孪生体id删除属性
     * @param arrangeTwinId 编排孪生体id
     */
    void deleteByArrangeTwinId(String arrangeTwinId);


    /**
     * 通过编排孪生体id列表删除属性
     * @param arrangeTwinIdList 编排孪生体id列表
     */
    void deleteByArrangeTwinIdList(List<String> arrangeTwinIdList);


    /**
     * 批量保存孪生体属性
     * @param twinManageMenuList 编排孪生体列表
     * @param arrangeTwinId 编排孪生体id
     */
    void batchSaveTwinProperty(List<ArrangeDigitalTwinManageMenu> twinManageMenuList, String arrangeTwinId);

    /**
     * 更新，删除孪生体属性
     * @param arrangeDigitalTwinPropertyList 孪生体属性列表
     * @param twinId 孪生体id
     * @param abilityId 能力id
     */
    void crudList(List<ArrangeDigitalTwinProperty> arrangeDigitalTwinPropertyList, String twinId, String abilityId);

    /**
     * 根据孪生体id查询孪生体继承链属性信息
     * @param dtmmId 孪生体id
     */
    List<ArrangeDigitalTwinProperty> getArrangeDigitalTwinProperties(String dtmmId);
}