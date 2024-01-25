package com.zb.kl.busi.twinArrange.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinServiceInfo;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinServiceInfoVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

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
     * 分页查询列表
     * @param arrangeDigitalTwinServiceInfo 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ArrangeDigitalTwinServiceInfo>> getArrangeDigitalTwinServiceInfoPageList(ArrangeDigitalTwinServiceInfoVo arrangeDigitalTwinServiceInfo);

    /**
     * 按条件查询列表
     * @param arrangeDigitalTwinServiceInfo 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ArrangeDigitalTwinServiceInfo>> getArrangeDigitalTwinServiceInfoList(ArrangeDigitalTwinServiceInfo arrangeDigitalTwinServiceInfo);

    /**
     * 新增或者更新
     * @param arrangeDigitalTwinServiceInfo 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateArrangeDigitalTwinServiceInfo(ArrangeDigitalTwinServiceInfo arrangeDigitalTwinServiceInfo);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteArrangeDigitalTwinServiceInfo(String ids);

    /**
     * 批量新增或者更新服务请求参数
     * @param list 服务请求参数列表
     * @param serviceId 服务id
     */
    void saveOrUpdateArrangeDigitalTwinServiceInfoList(List<ArrangeDigitalTwinServiceInfo> list, String serviceId);

    /**
     * 通过服务的ids删除服务请求参数
     * @param serviceIds 服务ids
     */
    void deleteByServiceIds(List<String> serviceIds);

    /**
     * 通过服务的ids删除服务请求参数
     * @param serviceIds 服务ids
     */
    Map<String,List<ArrangeDigitalTwinServiceInfo>> getServiceInfoByServiceIds(List<String> serviceIds);

   
}