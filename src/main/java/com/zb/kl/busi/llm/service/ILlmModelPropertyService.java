package com.zb.kl.busi.llm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.llm.entity.LlmModelProperty;
import com.zb.kl.busi.llm.vo.LlmModelPropertyVo;
import com.zb.kl.busi.model.service.IModelCommonService;

import com.zb.kl.busi.table.vo.TableModelPropertyVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * LLM数字模型属性 服务类
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:53:36
 */
public interface ILlmModelPropertyService extends IModelCommonService<LlmModelProperty> {

    /**
     * 分页查询列表
     * @param llmModelProperty 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return 响应
     */
    APIResponse<PageInfo<LlmModelProperty>> getPage(LlmModelPropertyVo llmModelProperty);

    /**
     * 按条件查询列表
     * @param llmModelProperty 查询的数据的字段名和字段值
     * @return 响应
     */
    APIResponse<List<LlmModelProperty>> getList(LlmModelProperty llmModelProperty);

    /**
     * 按条件查询构建后的完整属性列表（分页）
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @param current 当前页
     * @param size 页大小
     * @return 属性列表（分页）
     */
    APIResponse<IPage<LlmModelPropertyVo>> fullPage(String modelId, String search, long current, long size);

    /**
     * 按条件查询构建后的完整属性列表
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @return 属性列表
     */
    APIResponse<List<LlmModelPropertyVo>> fullList(String modelId, String search);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return 响应
     */
    APIResponse<LlmModelProperty> getDetailById(String id);

    /**
     * 新增或更新数据表模型属性列表
     * @param propertyList 数据表模型属性列表
     * @return 新增或更新响应结果
     */
    APIResponse<Object> saveOrUpdateProperties(List<LlmModelProperty> propertyList);

    /**
     * 新增或者更新
     * @param llmModelProperty 需要处理的对象
     * @return 响应
     */
    APIResponse<Object> saveOrUpdate2(LlmModelPropertyVo llmModelProperty);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 响应
     */
    APIResponse<Object> deleteByIds(String ids);

    
}