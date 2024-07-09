package com.zb.kl.busi.twinArrange.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinServiceVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;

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
     * @param twinId 孪生体id
     * @param abilityId 能力id
     * @return
     */
    List<ArrangeDigitalTwinService> getArrangeDigitalTwinServiceList(String processType, String twinId, String abilityId);


    /**
     * 按条件查询列表所有的（包含父节点已经发布的）
     * @param twinId 孪生体id
     * @param abilityId 能力id
     * @param exclude 列表排除的
     * @return 服务列表
     */
    List<ServiceDefinition> getArrangeDigitalTwinServiceListAll(String processType, String twinId, String abilityId, String exclude);

    /**
     * 新增或者更新
     * @param arrangeDigitalTwinService 需要处理的对象
     * @return
     */
    APIResponse<Void> saveOrUpdateArrangeDigitalTwinService(ArrangeDigitalTwinService arrangeDigitalTwinService);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse<Void> deleteArrangeDigitalTwinService(String ids);

    /**
     * 按孪生体编排主键id进行删除
     * @param arrangeTwinId 孪生体编排主键id
     * @return
     */
    void deleteByArrangeTwinId(String arrangeTwinId);

    /**
     * 按孪生体编排主键id列表进行删除
     * @param arrangeTwinIdList 孪生体编排主键id列表
     * @return
     */
    void deleteByArrangeTwinIdList(List<String> arrangeTwinIdList);

    /**
     * 批量保存孪生体服务列表
     * @param arrangeTwinId 孪生体编排主键id
     * @param arrangeDigitalTwinManageMenuList 孪生体编排列表
     * @return
     */
    void batchSaveTwinService(List<ArrangeDigitalTwinManageMenu> arrangeDigitalTwinManageMenuList, String arrangeTwinId);

    /**
     * 通过主键查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<ArrangeDigitalTwinService> findById(String id);

    /**
     * 对外服务保存
     * @param ids 主键id，对外服务列表
     * @return
     */
    APIResponse<Void> updateExternalService(String ids);

    /**
     * 查询规则服务列表
     * @param arrangeDigitalTwinService
     * @return
     */
    APIResponse<PageInfo<ArrangeDigitalTwinService>> getRuleServicePageList(ArrangeDigitalTwinServiceVo arrangeDigitalTwinService);
}