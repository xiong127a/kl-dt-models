package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelPropertySupport;
import com.zb.kl.busi.model.vo.ModelPropertySupportVo;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 模型（孪生体、数字模型等）属性支撑表 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-20 15:44:16
 */
public interface IModelPropertySupportService extends IService<ModelPropertySupport> {

    /**
     * 分页查询列表
     * @param modelPropertySupport 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ModelPropertySupport>> getModelPropertySupportPageList(ModelPropertySupportVo modelPropertySupport);

    /**
     * 按条件查询列表
     * @param modelPropertySupport 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ModelPropertySupport>> getModelPropertySupportList(ModelPropertySupport modelPropertySupport);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<ModelPropertySupport> getModelPropertySupportDetailById(String id);

    /**
     * 根据属性id和能力code查询支撑列表
     * @param propertyId 属性id
     * @param abilityCode 能力code
     * @return 支撑列表
     */
    List<ModelPropertySupport> listByCondition(String propertyId, String abilityCode);

    /**
     * 新增或者更新
     * @param modelPropertySupport 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateModelPropertySupport(ModelPropertySupport modelPropertySupport);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteModelPropertySupport(String ids);

    
}