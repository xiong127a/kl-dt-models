package com.zb.kl.busi.aspectmodel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.aspectmodel.entity.AspectModelServiceEntity;
import com.zb.kl.busi.aspectmodel.vo.AspectModelServiceVo;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.metadata.ServiceDefinition;

import java.util.List;


/**
 * <p>
 * 自定义模型的服务定义表 服务类
 * </p>
 *
 * @author hhw
 * @since 2024-04-17 15:24:38
 */
public interface IAspectModelServiceService extends IService<AspectModelServiceEntity> {

    /**
     * 分页查询列表
     *
     * @param aspectModelService 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<AspectModelServiceEntity>> getAspectModelServicePageList(AspectModelServiceVo aspectModelService);

    /**
     * 按条件查询列表
     *
     * @param aspectModelService 查询的数据的字段名和字段值
     * @return
     */
    List<ServiceDefinition> getAspectModelServiceList(AspectModelServiceEntity aspectModelService);

    /**
     * 根据id查询详情
     *
     * @param id 主键id
     * @return
     */
    APIResponse<AspectModelServiceEntity> getAspectModelServiceDetailById(String id);

    /**
     * 新增或者更新
     *
     * @param aspectModelService 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateAspectModelService(AspectModelServiceEntity aspectModelService);

    /**
     * 按条件进行删除
     *
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteAspectModelService(String ids);


}