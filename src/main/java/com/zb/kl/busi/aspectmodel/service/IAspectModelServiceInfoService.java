package com.zb.kl.busi.aspectmodel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.aspectmodel.entity.AspectModelServiceInfoEntity;
import com.zb.kl.busi.aspectmodel.vo.AspectModelServiceInfoVo;

import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinServiceInfo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;
import java.util.Map;


/**
 * <p>
 * 自定义模型的服务实现表 服务类
 * </p>
 *
 * @author hhw
 * @since 2024-04-18 10:37:13
 */
public interface IAspectModelServiceInfoService extends IService<AspectModelServiceInfoEntity> {

    /**
     * 分页查询列表
     * @param aspectModelServiceInfo 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<AspectModelServiceInfoEntity>> getAspectModelServiceInfoPageList(AspectModelServiceInfoVo aspectModelServiceInfo);

    /**
     * 按条件查询列表
     * @param aspectModelServiceInfo 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<AspectModelServiceInfoEntity>> getAspectModelServiceInfoList(AspectModelServiceInfoEntity aspectModelServiceInfo);

    /**
     * 通过服务的查询服务请求参数
     *
     * @param serviceIds 服务ids
     */
    Map<String, List<AspectModelServiceInfoEntity>> getServiceInfoByServiceIds(List<String> serviceIds);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<AspectModelServiceInfoEntity> getAspectModelServiceInfoDetailById(String id);

    /**
     * 新增或者更新
     * @param aspectModelServiceInfo 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateAspectModelServiceInfo(AspectModelServiceInfoEntity aspectModelServiceInfo);

    /**
     * 新增或者更新
     * @param serviceId 服务id
     * @param list 需要处理的对象
     * @return
     */
    void saveOrUpdateAspectModelServiceInfoList(List<AspectModelServiceInfoEntity> list, String serviceId);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteAspectModelServiceInfo(String ids);

    
}