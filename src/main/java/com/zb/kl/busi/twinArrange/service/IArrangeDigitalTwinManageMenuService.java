package com.zb.kl.busi.twinArrange.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.abilityCenter.vo.AbilityCenterDigitalTwinDbVo;
import com.zb.kl.busi.abilityCenter.vo.AbilityCenterVo;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateCenterEntity;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinService;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinManageMenuVo;
import com.zb.kl.busi.twinArrange.vo.TwinTreeVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.ability_center.AbilityCenterStatisticsRequestParam;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
    PageInfo<ArrangeDigitalTwinManageMenu> getArrangeDigitalTwinManageMenuPageList(ArrangeDigitalTwinManageMenuVo arrangeDigitalTwinManageMenu);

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
    void publishArrangeTwin(String twinId,String abilityId);

    /**
     * 同步已编排的孪生体-页面调用
     * @param twinId 孪生体主键id
     * @param abilityId 能力中心id
     */
    void syncArrangedTwin(String twinId,String abilityId);

    /**
     * 发布可编排孪生体-发布调用
     * @param arrangeDigitalTwinManageMenu 孪生体
     */
    void publishDigitalTwin(ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu);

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
    void twinSaveOrUpdate(ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu);

    /**
     * 编排孪生体查询详情
     * @param twinId 孪生体主键id
     * @param abilityId 能力中心id
     * @return 编排孪生体（如果查询不到返回能力中心为空的编排孪生体）
     */
    ArrangeDigitalTwinManageMenu findArrangeTwinById(String twinId,String abilityId);

    /**
     * 编排孪生体查询详情
     * @param twinId 孪生体主键id
     * @param abilityId 能力中心id
     * @return 编排孪生体
     */
    ArrangeDigitalTwinManageMenu findArrangeTwinByTwinId(String twinId, String abilityId);

    /**
     * 如果能力中心没有就查询能力中心为空的
     * @param twinId 孪生体id
     * @param abilityId 能力中心id
     * @return
     */
    ArrangeDigitalTwinManageMenu findArrangeTwinByTwinId2(String twinId, String abilityId);

    /**
     * 删除孪生体编排
     * @param twinId 孪生体主键id
     * @param abilityId 能力中心id
     */
    void deleteArrangeTwinByTwinId(String twinId,String abilityId);

    /**
     * 查询构建后的孪生体详情
     * @param twinId 孪生体id
     * @param abilityId 能力id
     * @param arrangeTwinId 孪生体编排id
     * @return 孪生体详情
     */
    TwinningDefinition getPublishTwinDetail(String twinId, String abilityId, String arrangeTwinId);

    /**
     * 查询构建后的数字模型详情
     * @param aspectId 模型id
     * @return 数字模型详情
     */
    AspectDefinition getPublishAspectDetail(String aspectId);

    /**
     * 孪生体编排授权
     * @param twinIds 孪生体id列表
     * @param abilityIds 被授权能力id列表
     * @param abilityId 能力中心
     * @return 异常信息
     */
    String authorization(String twinIds, String abilityIds, String abilityId);

    /**
     * 孪生体继承链
     * @param twinId 孪生体id
     * @return 继承链集合
     */
    List<ArrangeDigitalTwinManageMenu> twinInheritanceChain(String twinId);

    /**
     * 能力中心列表-孪生体编排使用
     * @param twinId 孪生体id
     * @param abilityId 能力中心id
     * @return 能力中心列表
     */
    List<AbilityCenterVo> twinAbilityList(String twinId,String abilityId);

    /**
     * 能力中心列表-孪生体编排使用
     * @param twinId 孪生体id
     * @param abilityId 能力中心id
     * @return 计算中心列表
     */
    List<TwinCalculateCenterEntity> twinCalculateList(String twinId, String abilityId);


    /**
     * 孪生体属性结构
     * @param twinId 孪生体id
     * @param abilityId 能力中心id
     * @return 孪生体属性结构
     */
    TwinTreeVo twinTree(String twinId, String abilityId);

    /**
     * 孪生体导出
     * @param request 请求
     * @param response 响应
     * @param twinId  孪生体id
     * @param abilityId 能力中心id
     */
    void twinExport(HttpServletRequest request, HttpServletResponse response, String processType, String twinId, String abilityId);

    /**
     * 数字系统列表
     * @param name 数字系统名称
     * @return
     */
    Object listDataSource(String name);


    /**
     * 孪生体统计
     * @param name 数字系统名称
     * @return
     */
    AbilityCenterDigitalTwinDbVo twinStatistics(AbilityCenterStatisticsRequestParam name);

    /**
     * 根据条件查询孪生体编排id
     * @param param 查询条件
     * @return 孪生体编排id列表
     */
    List<String> getArrangeTwinIdList(AbilityCenterStatisticsRequestParam param);

    /**
     * 孪生体列表
     * @return 孪生体编排id列表
     */
    List<ArrangeDigitalTwinManageMenu> twinList();

    /**
     *  service转definition
     * @param list 服务列表
     * @return 服务定义列表
     */
    List<ServiceDefinition> getServiceDefinition(List<ArrangeDigitalTwinService> list);
   
}
