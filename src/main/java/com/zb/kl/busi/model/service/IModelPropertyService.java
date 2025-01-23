package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelProperty;
import com.zb.kl.busi.model.vo.ModelPropertyVo;
import com.zb.kl.busi.schema.dto.SchemaModelCmd;
import com.zb.kl.kldtmetadata.types.OriginType;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 模型属性（孪生体、数字模型等） 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-27 17:43:20
 */
public interface IModelPropertyService extends IModelCommonService<ModelProperty> {

    /**
     * 根据模型id查询该模型下的所有属性
     * @param modelId 模型id
     * @return 模型下的所有属性
     */
    List<ModelProperty> listByModelId(String modelId);

    /**
     * 分页查询列表
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @param sourceType 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     * @param aspectId 数字模型id
     * @param current 当前页
     * @param size 页大小
     * @return 分页列表数据
     */
    APIResponse<IPage<ModelProperty>> getModelPropertyPageList(String modelId, String search, String sourceType, String aspectId, long current, long size);

    /**
     * 按条件查询列表
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @param sourceType 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     * @param aspectId 数字模型id
     * @return 属性列表
     */
    APIResponse<List<ModelProperty>> getModelPropertyList(String modelId, String search, String sourceType, String aspectId);

    /**
     * 按条件查询构建后的完整属性列表（分页）
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @param sourceType 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     * @param aspectType 数字模型类型
     * @param current 当前页
     * @param size 页大小
     * @return 属性列表（分页）
     */
    APIResponse<IPage<ModelPropertyVo>> getModelPropertyFullPageList(String modelId, String search, String sourceType, String aspectType, long current, long size);

    /**
     * 按条件查询构建后的完整属性列表
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @param sourceType 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     * @param aspectType 数字模型类型
     * @return 属性列表
     */
    APIResponse<List<ModelPropertyVo>> getModelPropertyFullList(String modelId, String search, String sourceType, String aspectType);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return 属性详情
     */
    APIResponse<ModelPropertyVo> getModelPropertyDetailById(String id);

    /**
     * 新增或者更新（含自定义模型）
     * @param modelPropertyVo 需要处理的对象
     * @return 是否成功
     */
    APIResponse<Object> saveOrUpdateModelProperty(ModelPropertyVo modelPropertyVo);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 是否成功
     */
    APIResponse<Object> deleteModelProperty(String ids);

    /**
     * 根据模型id删除属性
     * @param modelId 模型id
     * @return 是否删除
     */
    boolean deleteByModelId(String modelId);
}