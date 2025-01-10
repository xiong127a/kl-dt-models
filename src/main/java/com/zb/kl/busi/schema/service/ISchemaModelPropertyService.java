package com.zb.kl.busi.schema.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.service.IModelCommonService;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import com.zb.kl.busi.schema.vo.SchemaModelPropertyVo;

import com.zb.kl.busi.table.vo.TableModelPropertyVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 自定义模型中的模型定义表 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:26:44
 */
public interface ISchemaModelPropertyService extends IModelCommonService<SchemaModelProperty> {

    /**
     * 分页查询列表
     * @param schemaModelProperty 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return 响应
     */
    APIResponse<PageInfo<SchemaModelProperty>> getSchemaModelPropertyPageList(SchemaModelPropertyVo schemaModelProperty);

    /**
     * 按条件查询列表
     * @param schemaModelProperty 查询的数据的字段名和字段值
     * @return 响应
     */
    APIResponse<List<SchemaModelProperty>> getSchemaModelPropertyList(SchemaModelProperty schemaModelProperty);

    /**
     * 按条件查询构建后的完整属性列表（分页）
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @param current 当前页
     * @param size 页大小
     * @return 属性列表（分页）
     */
    APIResponse<IPage<SchemaModelPropertyVo>> getModelPropertyFullPageList(String modelId, String search, long current, long size);

    /**
     * 按条件查询构建后的完整属性列表
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @return 属性列表
     */
    APIResponse<List<SchemaModelPropertyVo>> getModelPropertyFullList(String modelId, String search);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return 响应
     */
    APIResponse<SchemaModelProperty> getSchemaModelPropertyDetailById(String id);

    /**
     * 新增或更新数据模型属性列表
     * @param propertyList 数据模型属性列表
     * @return 新增或更新响应结果
     */
    APIResponse<Object> saveOrUpdateSchemaModelPropertyList(List<SchemaModelProperty> propertyList, String modelId);

    /**
     * 新增或者更新
     * @param schemaModelProperty 需要处理的对象
     * @return 响应
     */
    APIResponse<Object> saveOrUpdateSchemaModelProperty(SchemaModelProperty schemaModelProperty);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 响应
     */
    APIResponse<Object> deleteSchemaModelProperty(String ids);

    
}