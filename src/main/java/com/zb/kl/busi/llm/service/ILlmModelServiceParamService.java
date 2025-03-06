package com.zb.kl.busi.llm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.llm.entity.LlmModelServiceParam;
import com.zb.kl.busi.llm.vo.LlmModelServiceParamVo;
import com.zb.kl.busi.table.entity.TableModelServiceParam;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * LLM数字模型服务参数 服务类
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:59:33
 */
public interface ILlmModelServiceParamService extends IService<LlmModelServiceParam> {

    /**
     * 分页查询列表
     * @param llmModelServiceParam 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return 响应
     */
    APIResponse<PageInfo<LlmModelServiceParam>> getPage(LlmModelServiceParamVo llmModelServiceParam);

    /**
     * 按条件查询列表
     * @param llmModelServiceParam 查询的数据的字段名和字段值
     * @return 响应
     */
    APIResponse<List<LlmModelServiceParam>> getList(LlmModelServiceParam llmModelServiceParam);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return 响应
     */
    APIResponse<LlmModelServiceParam> getDetailById(String id);

    /**
     * 新增或者更新
     * @param llmModelServiceParam 需要处理的对象
     * @return 响应
     */
    APIResponse<Object> saveOrUpdate2(LlmModelServiceParam llmModelServiceParam);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 响应
     */
    APIResponse<Object> deleteByIds(String ids);

    /**
     * 根据服务id删除服务信息（参数）
     * @param serviceId 服务id
     * @return 是否删除
     */
    boolean deleteByServiceId(String serviceId);

    /**
     * 根据服务id查询服务参数详情
     * @param serviceId 服务id
     * @return 服务参数详情
     */
    List<LlmModelServiceParam> listByServiceId(String serviceId);
}