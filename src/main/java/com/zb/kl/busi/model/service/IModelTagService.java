package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelTag;
import com.zb.kl.busi.model.vo.ModelTagVo;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 模型标签（别名） 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-11-26 17:29:33
 */
public interface IModelTagService extends IService<ModelTag> {

    /**
     * 分页查询列表
     * @param modelTag 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return 响应，列表（分页）
     */
    APIResponse<PageInfo<ModelTag>> getModelTagPageList(ModelTagVo modelTag);

    /**
     * 按条件查询列表
     * @param modelTag 查询的数据的字段名和字段值
     * @return 响应，列表
     */
    APIResponse<List<ModelTag>> getModelTagList(ModelTag modelTag);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return 响应
     */
    APIResponse<ModelTag> getModelTagDetailById(String id);

    /**
     * 新增或者更新
     * @param modelTag 需要处理的对象
     * @return 响应
     */
    APIResponse<Object> saveOrUpdateModelTag(ModelTag modelTag);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 响应
     */
    APIResponse<Object> deleteModelTag(String ids);

    /**
     * 根据模型id删除模型标签
     * @param modelId 模型id
     * @return 是否删除
     */
    boolean deleteByModelId(String modelId);
}