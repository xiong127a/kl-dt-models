package com.zb.kl.busi.twinArrange.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinServiceInfo;
import com.zb.kl.common.APIResponse;

import java.util.List;
import java.util.Map;


/**
 * <p>
 * 孪生体编排服务详情表 服务类
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:41:04
 */
public interface IArrangeDigitalTwinServiceInfoService extends IService<ArrangeDigitalTwinServiceInfo> {

    /**
     * 按条件查询列表
     *
     * @param arrangeDigitalTwinServiceInfo 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ArrangeDigitalTwinServiceInfo>> getArrangeDigitalTwinServiceInfoList(ArrangeDigitalTwinServiceInfo arrangeDigitalTwinServiceInfo);

    /**
     * 批量新增或者更新服务请求参数
     *
     * @param list      服务请求参数列表
     * @param serviceId 服务id
     */
    void saveOrUpdateArrangeDigitalTwinServiceInfoList(List<ArrangeDigitalTwinServiceInfo> list, String serviceId);

    /**
     * 通过服务的ids删除服务请求参数
     *
     * @param serviceIds 服务ids
     */
    void deleteByServiceIds(List<String> serviceIds);

    /**
     * 通过服务的ids删除服务请求参数
     *
     * @param serviceIds 服务ids
     */
    Map<String, List<ArrangeDigitalTwinServiceInfo>> getServiceInfoByServiceIds(List<String> serviceIds);

    /**
     * 批量保存服务详细信息
     *
     * @param newServiceMap 新的服务列表,按照初始的服务id分组
     */
    void batchSaveTwinServiceInfo(Map<String, List<ArrangeDigitalTwinService>> newServiceMap);


}