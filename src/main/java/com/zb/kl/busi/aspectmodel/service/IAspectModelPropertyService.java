package com.zb.kl.busi.aspectmodel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.aspectmodel.entity.AspectModelProperty;
import com.zb.kl.busi.aspectmodel.vo.AspectModelPropertyVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 数字模型中的属性定义表 服务类
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 17:40:45
 */
public interface IAspectModelPropertyService extends IService<AspectModelProperty> {

    /**
     * 分页查询列表
     * @param aspectModelProperty 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<AspectModelProperty>> getAspectModelPropertyPageList(AspectModelPropertyVo aspectModelProperty);

    /**
     * 按条件查询列表
     * @param aspectModelProperty 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<AspectModelProperty>> getAspectModelPropertyList(AspectModelProperty aspectModelProperty);

    /**
     * 新增或者更新
     * @param aspectModelProperty 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateAspectModelProperty(AspectModelProperty aspectModelProperty);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 响应，成功则包含模型id
     */
    APIResponse<Object> deleteAspectModelProperty(String ids);

    /**
     * 根据模型id删除属性
     * @param modelId 模型id
     * @return 是否删除
     */
    boolean deleteByModelId(String modelId);

    /**
     * 查询数字模型属性
     * @param modelId 模型id
     * @return 属性列表
     */
    List<AspectModelProperty> listByModelId(String modelId);
}