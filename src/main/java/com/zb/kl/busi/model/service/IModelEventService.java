package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelEvent;
import com.zb.kl.busi.model.vo.ModelEventVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 模型（孪生体）事件 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:05:43
 */
public interface IModelEventService extends IModelCommonService<ModelEvent> {

    /**
     * 分页查询列表
     * @param modelEvent 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ModelEvent>> getModelEventPageList(ModelEventVo modelEvent);

    /**
     * 分页查询构建后的完整事件列表
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @param sourceType 来源类型（内置、继承、自定义）
     * @param current 当前页
     * @param size 页大小
     * @return 事件分页列表
     */
    APIResponse<IPage<ModelEventVo>> getModelEventFullPageList(String modelId,
                                                               String search,
                                                               String sourceType, long current, long size);

    /**
     * 按条件查询列表
     * @param modelEvent 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ModelEvent>> getModelEventList(ModelEvent modelEvent);

    /**
     * 查询构建后的完整事件列表
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @param sourceType 来源类型（内置、继承、自定义）
     * @return 事件列表
     */
    APIResponse<List<ModelEventVo>> getModelEventFullList(String modelId,
                                                          String search,
                                                          String sourceType);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<ModelEventVo> getModelEventDetailById(String id);

    /**
     * 新增或者更新
     * @param modelEventVo 需要处理的对象
     * @return 响应（模型id）
     */
    APIResponse<Object> saveOrUpdateModelEvent(ModelEventVo modelEventVo);

    /**
     * 根据模型id删除事件
     * @param modelId 模型id
     * @return 是否删除成功
     */
    boolean deleteByModelId(String modelId);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 响应
     */
    APIResponse<Object> deleteModelEvent(String ids);

    /**
     * 根据模型id查询该模型下的事件列表
     * @param modelId 模型id
     * @return 事件列表
     */
    List<ModelEvent> listByModelId(String modelId);
}