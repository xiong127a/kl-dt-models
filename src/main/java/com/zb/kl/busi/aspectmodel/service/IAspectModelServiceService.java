package com.zb.kl.busi.aspectmodel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.aspectmodel.entity.AspectModelService;
import com.zb.kl.busi.aspectmodel.vo.AspectModelServiceVo;

import com.zb.kl.busi.aspectmodel.vo.ServiceDefinitionVo;
import com.zb.kl.busi.model.entity.ModelService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceImplementationDefinition;

import java.util.List;


/**
 * <p>
 * 数字模型的服务定义表 服务类
 * </p>
 *
 * @author hhw
 * @since 2024-04-17 15:24:38
 */
public interface IAspectModelServiceService extends IService<AspectModelService> {

    /**
     * 分页查询列表
     *
     * @param aspectModelService 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<AspectModelService>> getAspectModelServicePageList(AspectModelServiceVo aspectModelService);

    /**
     * 按条件查询列表
     *
     * @param aspectModelService 查询的数据的字段名和字段值
     * @return
     */
    List<ServiceDefinition> getAspectModelServiceList(AspectModelService aspectModelService);

    /**
     * 按条件查询列表
     *
     * @param aspectModelService 查询的数据的字段名和字段值
     * @return
     */
    List<ServiceDefinitionVo> getAspectModelServices(AspectModelService aspectModelService);

    /**
     * 按条件查询列表
     *
     * @param aspectModelService 查询的数据的字段名和字段值
     * @return
     */
    List<AspectModelService> getAspectModelServiceImplEntityList(AspectModelService aspectModelService);

    /**
     * 根据id查询详情
     *
     * @param id 主键id
     * @return
     */
    APIResponse<AspectModelService> getAspectModelServiceDetailById(String id);

    /**
     * 新增或者更新
     *
     * @param aspectModelService 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateAspectModelService(AspectModelService aspectModelService);

    /**
     * 按条件进行删除
     *
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteAspectModelService(String ids);

    /**
     * 根据模型id删除模型服务
     * @param modelId 模型id
     * @return 是否删除
     */
    boolean deleteByModelId(String modelId);

    /**
     *  service转definition
     * @param list 服务列表
     * @return 服务实现列表
     */
    List<ServiceImplementationDefinition> getServiceImplementationDefinition(List<AspectModelService> list);

    /**
     *  service转definition
     * @param list 服务列表
     * @return 服务定义列表
     */
    List<ServiceDefinition> getServiceDefinition(List<AspectModelService> list);


    /**
     * 查询数字模型服务
     * @param modelId 模型id
     * @return 服务列表
     */
    List<AspectModelService> listByModelId(String modelId);
}