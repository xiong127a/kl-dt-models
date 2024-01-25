package com.zb.kl.busi.twinArrange.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinServiceVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 孪生体编排服务表 服务类
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:39:59
 */
public interface IArrangeDigitalTwinServiceService extends IService<ArrangeDigitalTwinService> {

    /**
     * 分页查询列表
     * @param arrangeDigitalTwinService 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ArrangeDigitalTwinService>> getArrangeDigitalTwinServicePageList(ArrangeDigitalTwinServiceVo arrangeDigitalTwinService);

    /**
     * 按条件查询列表
     * @param arrangeDigitalTwinService 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ArrangeDigitalTwinService>> getArrangeDigitalTwinServiceList(ArrangeDigitalTwinService arrangeDigitalTwinService);

    /**
     * 新增或者更新
     * @param arrangeDigitalTwinService 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateArrangeDigitalTwinService(ArrangeDigitalTwinService arrangeDigitalTwinService);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteArrangeDigitalTwinService(String ids);

    /**
     * 按条件进行删除
     * @param arrangeTwinId 孪生体编排主键id
     * @return
     */
    void deleteByArrangeTwinId(String arrangeTwinId);

    /**
     * 通过主键查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<ArrangeDigitalTwinService> findById(String id);

    /**
     * 对外服务保存
     * @param ids 主键id，对外服务列表
     * @param arrangeTwinId 孪生体编排主键id
     * @return
     */
    APIResponse updateExternalService(String ids, String arrangeTwinId);

   
}