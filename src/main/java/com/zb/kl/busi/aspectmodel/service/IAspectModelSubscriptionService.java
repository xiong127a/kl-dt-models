package com.zb.kl.busi.aspectmodel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.aspectmodel.entity.AspectModelSubscription;
import com.zb.kl.busi.aspectmodel.vo.AspectModelSubscriptionVo;
import com.zb.kl.busi.model.entity.ModelSubscription;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 数字模型的事件订阅信息 服务类
 * </p>
 *
 * @author hhw
 * @since 2024-04-22 14:14:11
 */
public interface IAspectModelSubscriptionService extends IService<AspectModelSubscription> {

    /**
     * 分页查询列表
     * @param aspectModelSubscription 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<AspectModelSubscription>> getAspectModelSubscriptionPageList(AspectModelSubscriptionVo aspectModelSubscription);

    /**
     * 按条件查询列表
     * @param aspectModelSubscription 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<AspectModelSubscription>> getAspectModelSubscriptionList(AspectModelSubscription aspectModelSubscription);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<AspectModelSubscription> getAspectModelSubscriptionDetailById(String id);

    /**
     * 新增或者更新
     * @param aspectModelSubscription 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateAspectModelSubscription(AspectModelSubscription aspectModelSubscription);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteAspectModelSubscription(String ids);


    /**
     * 查询模型的订阅列表
     * @param modelId 模型id
     * @return 订阅列表
     */
    List<AspectModelSubscription> listByModelId(String modelId);
}