package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelEventField;
import com.zb.kl.busi.model.vo.ModelEventFieldVo;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 模型（孪生体模型）事件字段 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:07:33
 */
public interface IModelEventFieldService extends IService<ModelEventField> {

    /**
     * 分页查询列表
     * @param modelEventParam 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ModelEventField>> getModelEventFieldPageList(ModelEventFieldVo modelEventParam);

    /**
     * 按条件查询列表
     * @param modelEventField 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ModelEventField>> getModelEventFieldList(ModelEventField modelEventField);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<ModelEventField> getModelEventFieldDetailById(String id);

    /**
     * 新增或者更新
     * @param modelEventField 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateModelEventField(ModelEventField modelEventField);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteModelEventField(String ids);


    /**
     * 根据事件id查询事件参数详情
     * @param eventId 事件id
     * @return 事件参数详情
     */
    List<ModelEventField> listByEventId(String eventId);

    /**
     * 根据事件id删除事件参数
     * @param eventId 事件id
     * @return 是否删除成功
     */
    boolean deleteByEventId(String eventId);
}