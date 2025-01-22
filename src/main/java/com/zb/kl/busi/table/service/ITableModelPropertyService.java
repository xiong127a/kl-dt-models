package com.zb.kl.busi.table.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.model.service.IModelCommonService;
import com.zb.kl.busi.table.entity.TableModelProperty;
import com.zb.kl.busi.table.vo.TableModelPropertyVo;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * table_model_property 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:08:58
 */
public interface ITableModelPropertyService extends IModelCommonService<TableModelProperty> {

    /**
     * 分页查询列表
     * @param tableModelProperty 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return 响应
     */
    APIResponse<PageInfo<TableModelProperty>> getTableModelPropertyPageList(TableModelPropertyVo tableModelProperty);


    /**
     * 按条件查询列表
     * @param tableModelProperty 查询的数据的字段名和字段值
     * @return 响应
     */
    APIResponse<List<TableModelProperty>> getTableModelPropertyList(TableModelProperty tableModelProperty);

    /**
     * 按条件查询构建后的完整属性列表（分页）
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @param current 当前页
     * @param size 页大小
     * @return 属性列表（分页）
     */
    APIResponse<IPage<TableModelPropertyVo>> getModelPropertyFullPageList(String modelId, String search, long current, long size);

    /**
     * 按条件查询构建后的完整属性列表
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @return 属性列表
     */
    APIResponse<List<TableModelPropertyVo>> getModelPropertyFullList(String modelId, String search);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return 响应
     */
    APIResponse<TableModelProperty> getTableModelPropertyDetailById(String id);

    /**
     * 新增或更新数据表模型属性列表
     * @param propertyList 数据表模型属性列表
     * @return 新增或更新响应结果
     */
    APIResponse<Object> saveOrUpdateTableModelPropertyList(List<TableModelProperty> propertyList);

    /**
     * 新增或者更新
     * @param tableModelProperty 需要处理的对象
     * @return 响应
     */
    APIResponse<Object> saveOrUpdateTableModelProperty(TableModelPropertyVo tableModelProperty);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 响应
     */
    @Deprecated
    APIResponse<Object> deleteTableModelProperty(String ids);

    
}