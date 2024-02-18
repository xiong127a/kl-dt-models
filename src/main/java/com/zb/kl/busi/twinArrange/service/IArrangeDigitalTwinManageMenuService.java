package com.zb.kl.busi.twinArrange.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.abilityCenter.vo.AbilityCenterVo;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinManageMenuVo;
import com.zb.kl.busi.twinArrange.vo.TwinTreeVo;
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
     * @return 孪生体编排列表
     */
    APIResponse<PageInfo<ArrangeDigitalTwinManageMenu>> getArrangeDigitalTwinManageMenuPageList(ArrangeDigitalTwinManageMenuVo arrangeDigitalTwinManageMenu);

    /**
     * 查询编排孪生体
     * @param idList 孪生体id
     */
    List<ArrangeDigitalTwinManageMenu> findArrangeTwinList(List<String> idList);


    /**
     * 撤销发布编排完孪生体-页面调用
     * @param twinId 孪生体主键id
     * @param abilityId 能力中心id
     */
    APIResponse<Void> unpublishArrangeTwin(String twinId,String abilityId);

    /**
     * 发布编排完孪生体-页面调用
     * @param twinId 孪生体主键id
     * @param abilityId 能力中心id
     */
    APIResponse<Void> publishArrangeTwin(String twinId,String abilityId);

    /**
     * 发布可编排孪生体-发布调用
     * @param arrangeDigitalTwinManageMenu 孪生体
     */
    void publishArrangeTwin(ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu);

    /**
     * 修改可编排孪生体状态-撤销发布调用
     * @param twinId 孪生体id
     */
    void updateTwinState(String twinId, String state);


    /**
     * 修改孪生体的编排状态
     * @param id 编排孪生体id
     * @param state 状态
     */
    void updateArrangeState(String id, Integer state);
    /**
     * 基本信息保存
     * @param arrangeDigitalTwinManageMenu 孪生体id
     */
    APIResponse<Boolean> twinSaveOrUpdate(ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu);

    /**
     * 编排孪生体查询详情
     * @param id 主键id
     * @return 编排孪生体
     */
    APIResponse<ArrangeDigitalTwinManageMenu> findArrangeTwinById(String id);
    /**
     * 编排孪生体查询详情
     * @param twinId 孪生体主键id
     * @param abilityId 能力中心id
     * @return 编排孪生体（如果查询不到返回能力中心为空的编排孪生体）
     */
    APIResponse<ArrangeDigitalTwinManageMenu> findArrangeTwinById(String twinId,String abilityId);

    /**
     * 编排孪生体查询详情
     * @param twinId 孪生体主键id
     * @param abilityId 能力中心id
     * @return 编排孪生体
     */
    ArrangeDigitalTwinManageMenu findArrangeTwinByTwinId(String twinId, String abilityId);

    /**
     * 删除孪生体编排
     * @param twinId 孪生体主键id
     * @param abilityId 能力中心id
     */
    APIResponse<Void> deleteArrangeTwinByTwinId(String twinId,String abilityId);

    /**
     * 查询构建后的孪生体详情
     * @param twinId 孪生体id
     * @param abilityId 能力id
     * @return
     */
    ArrangeDigitalTwinManageMenu getPublishTwinDetail(String twinId, String abilityId);

    /**
     * 孪生体编排授权
     * @param twinIds 孪生体id列表
     * @param abilityIds 被授权能力id列表
     * @param abilityId 能力中心
     */
    String authorization(String twinIds, String abilityIds, String abilityId);


    /**
     * 能力中心列表-孪生体编排使用
     * @param twinId 孪生体id
     * @param abilityId 能力中心id
     * @return 能力中心列表
     */
    List<AbilityCenterVo> twinAbilityList(String twinId,String abilityId);


    /**
     * 孪生体属性结构
     * @param twinId 孪生体id
     * @param abilityId 能力中心id
     * @return 孪生体属性结构
     */
    TwinTreeVo twinTree(String twinId, String abilityId);
   
}