package com.zb.kl.busi.llm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.llm.entity.LlmModelInformation;
import com.zb.kl.busi.llm.vo.LlmModelInformationVo;
import com.zb.kl.busi.table.service.IBaseModelService;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * LLM数字模型主体 服务类
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:43:59
 */
public interface ILlmModelInformationService extends IService<LlmModelInformation>, IBaseModelService<LlmModelInformation> {

    /**
     * 分页查询列表
     * @param llmModelInformation 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return 响应
     */
    APIResponse<PageInfo<LlmModelInformation>> getPage(LlmModelInformationVo llmModelInformation);

    /**
     * 按条件查询列表
     * @param llmModelInformation 查询的数据的字段名和字段值
     * @return 响应
     */
    APIResponse<List<LlmModelInformation>> getList(LlmModelInformation llmModelInformation);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return 响应
     */
    APIResponse<LlmModelInformationVo> getDetailById(String id);

    /**
     * 新增或者更新
     * @param llmModelInformation 需要处理的对象
     * @return 响应
     */
    APIResponse<Object> saveOrUpdate2(LlmModelInformationVo llmModelInformation);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 响应
     */
    APIResponse<Object> deleteByIds(String ids);

    
}