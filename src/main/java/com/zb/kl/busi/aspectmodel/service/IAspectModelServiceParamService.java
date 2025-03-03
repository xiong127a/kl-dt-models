package com.zb.kl.busi.aspectmodel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.aspectmodel.entity.AspectModelServiceParam;
import com.zb.kl.busi.aspectmodel.vo.AspectModelServiceParamVo;

import com.zb.kl.busi.model.entity.ModelServiceInfo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;
import java.util.Map;


/**
 * <p>
 * 数字模型输入（参数）接口类
 * </p>
 *
 * @author hhw
 * @since 2024-04-18 10:37:13
 */
public interface IAspectModelServiceParamService extends IService<AspectModelServiceParam> {

    /**
     * 分页查询列表
     * @param aspectModelServiceInfo 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<AspectModelServiceParam>> getAspectModelServiceInfoPageList(AspectModelServiceParamVo aspectModelServiceInfo);

    /**
     * 按条件查询列表
     * @param aspectModelServiceParam 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<AspectModelServiceParam>> getAspectModelServiceInfoList(AspectModelServiceParam aspectModelServiceParam);

    /**
     * 通过服务的查询服务请求参数
     *
     * @param serviceIds 服务ids
     */
    Map<String, List<AspectModelServiceParam>> getServiceInfoByServiceIds(List<String> serviceIds);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<AspectModelServiceParam> getAspectModelServiceInfoDetailById(String id);

    /**
     * 新增或者更新
     * @param aspectModelServiceParam 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateAspectModelServiceInfo(AspectModelServiceParam aspectModelServiceParam);

    /**
     * 新增或者更新
     * @param serviceId 服务id
     * @param list 需要处理的对象
     * @return
     */
    void saveOrUpdateAspectModelServiceInfoList(List<AspectModelServiceParam> list, String serviceId);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteAspectModelServiceInfo(String ids);


    /**
     * 查询服务参数列表
     * @param serviceId 服务id
     * @return 参数列表
     */
    List<AspectModelServiceParam> listByServiceId(String serviceId);
}