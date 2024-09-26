package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelEventSupport;
import com.zb.kl.busi.model.entity.ModelSubscriptionSupport;
import com.zb.kl.busi.model.vo.ModelSubscriptionSupportVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 模型（孪生体）订阅支撑 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-26 17:27:49
 */
public interface IModelSubscriptionSupportService extends IService<ModelSubscriptionSupport> {

    /**
     * 分页查询列表
     * @param modelSubscriptionSupport 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ModelSubscriptionSupport>> getModelSubscriptionSupportPageList(ModelSubscriptionSupportVo modelSubscriptionSupport);

    /**
     * 按条件查询列表
     * @param modelSubscriptionSupport 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ModelSubscriptionSupport>> getModelSubscriptionSupportList(ModelSubscriptionSupport modelSubscriptionSupport);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<ModelSubscriptionSupport> getModelSubscriptionSupportDetailById(String id);

    /**
     * 新增或者更新
     * @param modelSubscriptionSupport 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateModelSubscriptionSupport(ModelSubscriptionSupport modelSubscriptionSupport);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteModelSubscriptionSupport(String ids);

    /**
     * 根据条件查询订阅支撑数据
     * @param subscriptionId 订阅id
     * @param abilityCode 能力code
     * @return 事件支撑数据
     */
    List<ModelSubscriptionSupport> listByCondition(String subscriptionId, String abilityCode);

    /**
     * 根据订阅id删除支撑数据
     * @param subscriptionId 订阅id
     * @return 是否成功
     */
    boolean deleteByEventId(String subscriptionId);
}