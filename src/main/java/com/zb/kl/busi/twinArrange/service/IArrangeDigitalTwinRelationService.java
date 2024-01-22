package com.zb.kl.busi.twinArrange.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinRelation;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinRelationVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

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
     * 分页查询列表
     * @param arrangeDigitalTwinRelation 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ArrangeDigitalTwinRelation>> getArrangeDigitalTwinRelationPageList(ArrangeDigitalTwinRelationVo arrangeDigitalTwinRelation);

    /**
     * 按条件查询列表
     * @param arrangeDigitalTwinRelation 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ArrangeDigitalTwinRelation>> getArrangeDigitalTwinRelationList(ArrangeDigitalTwinRelation arrangeDigitalTwinRelation);

    /**
     * 新增或者更新
     * @param arrangeDigitalTwinRelation 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateArrangeDigitalTwinRelation(ArrangeDigitalTwinRelation arrangeDigitalTwinRelation);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteArrangeDigitalTwinRelation(String ids);


    /**
     * 批量保存关系
     * @param list 孪生体关系列表
     * @param twinId 孪生体主键id
     */
    void saveList(List<ArrangeDigitalTwinRelation> list, String twinId);

   
}