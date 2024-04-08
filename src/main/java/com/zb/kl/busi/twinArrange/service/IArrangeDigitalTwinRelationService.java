package com.zb.kl.busi.twinArrange.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinRelation;
import com.zb.kl.common.APIResponse;

import java.util.List;


/**
 * <p>
 * 孪生体编排关系表 服务类
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:40:27
 */
public interface IArrangeDigitalTwinRelationService extends IService<ArrangeDigitalTwinRelation> {


    /**
     * 按条件查询列表
     * @param arrangeDigitalTwinRelation 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ArrangeDigitalTwinRelation>> getArrangeDigitalTwinRelationList(ArrangeDigitalTwinRelation arrangeDigitalTwinRelation);


    /**
     * 通过孪生体id查询孪生体关系
     * @param twinId 孪生体id
     * @return 孪生体关系列表
     */
    List<ArrangeDigitalTwinRelation> getTwinRelationListByTwinId(String twinId);

    /**
     * 批量保存关系
     * @param list 孪生体关系列表
     * @param twinId 孪生体主键id
     */
    void saveList(List<ArrangeDigitalTwinRelation> list, String twinId);

    /**
     * 批量保存关系
     *
     * @param list          孪生体关系列表
     * @param arrangeTwinId
     * @param twinId        孪生体主键id
     */
    void updateList(List<ArrangeDigitalTwinRelation> list, String arrangeTwinId, String twinId, String abilityId);

    /**
     * 删除关系
     *
     * @param arrangeTwinId 孪生体主键id
     */
    void deleteByTwinIdAbilityId(String arrangeTwinId);

   
}