package com.zb.kl.busi.llm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.llm.entity.LlmModelService;
import com.zb.kl.busi.llm.vo.LlmModelServiceVo;
import com.zb.kl.busi.model.service.IModelCommonService;

import com.zb.kl.busi.table.vo.TableModelServiceVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * LLM数字模型服务 服务类
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:59:05
 */
public interface ILlmModelServiceService extends IModelCommonService<LlmModelService> {

    /**
     * 分页查询列表
     * @param llmModelService 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return 响应
     */
    APIResponse<PageInfo<LlmModelService>> getPage(LlmModelServiceVo llmModelService);

    /**
     * 按条件查询列表
     * @param llmModelService 查询的数据的字段名和字段值
     * @return 响应
     */
    APIResponse<List<LlmModelService>> getList(LlmModelService llmModelService);

    /**
     * 完整分页查询列表（构建后）
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @param sourceType 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     * @param processType 辅助代码类型（js、drools）
     * @param current 当前页
     * @param size 页大小
     * @return 列表
     */
    APIResponse<IPage<LlmModelServiceVo>> fullPage(String modelId, String search, String sourceType, String processType, long current, long size);

    /**
     * 完整分页查询列表（构建后）
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @param sourceType 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     * @param processType 辅助代码类型（js、drools）
     * @return 列表
     */
    APIResponse<List<LlmModelServiceVo>> fullList(String modelId, String search, String sourceType, String processType);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return 响应
     */
    APIResponse<LlmModelService> getDetailById(String id);

    /**
     * 新增或者更新
     * @param modelServiceVo 需要处理的对象
     * @return 响应
     */
    APIResponse<Object> saveOrUpdate2(LlmModelServiceVo modelServiceVo);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 响应
     */
    APIResponse<Object> deleteByIds(String ids);

    
}