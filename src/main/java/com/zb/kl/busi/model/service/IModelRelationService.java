package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digitaltwin.dto.TwinRelation;
import com.zb.kl.busi.model.entity.ModelRelation;
import com.zb.kl.busi.model.vo.ModelRelationGraphRequestVo;
import com.zb.kl.busi.model.vo.ModelRelationGraphResponseVo;
import com.zb.kl.busi.model.vo.ModelRelationInsertVo;
import com.zb.kl.busi.model.vo.ModelRelationVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 关系（孪生体） 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:25:53
 */
public interface IModelRelationService extends IService<ModelRelation> {

    /**
     * 分页查询列表
     * @param modelRelation 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ModelRelation>> getModelRelationPageList(ModelRelationVo modelRelation);

    /**
     * 按条件查询列表
     * @param modelRelation 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ModelRelation>> getModelRelationList(ModelRelation modelRelation);

    /**
     * 获取构建后的完整关系列表
     * @param modelId 模型id
     * @param search 名称、编码、描述
     * @param sourceType 来源
     * @return 构建后的完整关系列表
     */
    APIResponse<List<ModelRelation>> getModelRelationFullList(String modelId, String search, String sourceType);

    /**
     * 获取构建后的完整关系列表（分页）
     * @param modelId 模型id
     * @param search 名称、编码、描述
     * @param sourceType 来源
     * @param current 当前页
     * @param size 页大小
     * @return 构建后的完整关系列表（分页）
     */
    APIResponse<IPage<ModelRelation>> getModelRelationFullPageList(String modelId, String search, String sourceType, long current, long size);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return 详情信息
     */
    APIResponse<ModelRelationInsertVo> getModelRelationDetailById(String id);

    /**
     * 新增或者更新
     * @param modelRelation 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateModelRelation(ModelRelationInsertVo modelRelation);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteModelRelation(String ids);

    /**
     * 根据模型id删除模型关系
     * @param modelId 模型id
     * @return 是否删除
     */
    boolean deleteByModelId(String modelId);

    /**
     * 查询孪生体关系图
     * @param request
     * @return
     */
    APIResponse<List<ModelRelationGraphResponseVo>> getTwinRelationGraph(ModelRelationGraphRequestVo request);

    /**
     * 根据模型id查询该模型下的所有关系
     * @param modelId 模型id
     * @return 模型下的所有关系
     */
    List<ModelRelation> listByModelId(String modelId);

    List<TwinRelation> getOrganizationRelation(String twinCode, String twinRelationCode);

}