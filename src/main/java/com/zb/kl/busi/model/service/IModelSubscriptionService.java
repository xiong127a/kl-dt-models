package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelSubscription;
import com.zb.kl.busi.model.vo.ModelSubscriptionVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 模型（孪生体模型）订阅 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-18 11:15:13
 */
public interface IModelSubscriptionService extends IModelCommonService<ModelSubscription> {

    /**
     * 分页查询列表
     * @param modelSubscription 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ModelSubscription>> getModelSubscriptionPageList(ModelSubscriptionVo modelSubscription);

    /**
     * 构建后的完整订阅列表（分页）
     * @param modelId 模型id
     * @param eventName 事件名称
     * @param search 编辑、名称、描述
     * @param isAsync 是否异步
     * @param current 当前页
     * @param size 页大小
     * @param entityCode 实体code，如果有值则按条件过滤，没有则是全部，非必填
     * @return 完整订阅列表（分页）
     */
    APIResponse<IPage<ModelSubscriptionVo>> getModelSubscriptionFullPageList(String modelId, String eventName, String search, Boolean isAsync, long current, long size, String entityCode);

    /**
     * 按条件查询列表
     * @param modelSubscription 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ModelSubscription>> getModelSubscriptionList(ModelSubscription modelSubscription);

    /**
     * 构建后的完整订阅列表
     * @param modelId 模型id
     * @param eventName 事件名称
     * @param search 编辑、名称、描述
     * @param isEnable 是否启用 true:启用，false:停用
     * @param entityCode 实体code，如果有值则按条件过滤，没有则是全部，非必填
     * @return 完整订阅列表
     */
    APIResponse<List<ModelSubscriptionVo>> getModelSubscriptionFullList(String modelId, String eventName, String search, Boolean isEnable, String entityCode);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<ModelSubscriptionVo> getModelSubscriptionDetailById(String id);

    /**
     * 新增或者更新
     * @param subscriptionVo 需要处理的对象
     * @return 是否保存成功
     */
    APIResponse<Object> saveOrUpdateModelSubscription(ModelSubscriptionVo subscriptionVo);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse<Object> deleteModelSubscription(String ids);

    /**
     * 是否启用该订阅
     * @param id 订阅id
     * @param isEnable 是否启用   true:启用，false:停用
     * @return 当前模型的id
     */
    String enable(String id, boolean isEnable);

    /**
     * 根据模型id查询该模型下的所有订阅
     * @param modelId 模型id
     * @return 订阅列表
     */
    List<ModelSubscription> listByModelId(String modelId);

    boolean deleteByModelId(String modelId);
}