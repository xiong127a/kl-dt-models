package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelConfiguration;
import com.zb.kl.busi.model.vo.ModelConfigurationVo;
import com.zb.kl.busi.model.vo.ModelPropertyVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 模型（孪生体模型）配置 服务类
 * </p>
 *
 * @author qianyue
 * @since 2025-03-23 16:51:07
 */
public interface IModelConfigurationService extends IService<ModelConfiguration> {

    /**
     * 按条件查询构建后的完整配置列表（分页）
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @param sourceType 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     * @param current 当前页
     * @param size 页大小
     * @return 属性列表（分页）
     */
    APIResponse<IPage<ModelConfigurationVo>> fullPageList(String modelId, String search, String sourceType, long current, long size);

    /**
     * 按条件查询构建后的完整配置列表
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @param sourceType 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     * @return 属性列表
     */
    APIResponse<List<ModelConfigurationVo>> fullList(String modelId, String search, String sourceType);

    /**
     * 分页查询列表
     * @param modelConfiguration 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<ModelConfiguration>> getModelConfigurationPageList(ModelConfigurationVo modelConfiguration);

    /**
     * 按条件查询列表
     * @param modelConfiguration 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<ModelConfiguration>> getModelConfigurationList(ModelConfiguration modelConfiguration);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<ModelConfigurationVo> getModelConfigurationDetailById(String id);

    /**
     * 保存或更新
     * @param modelConfigurationVo 需要处理的对象
     * @return 响应
     */
    APIResponse<Object> saveOrUpdateModelConfiguration(ModelConfigurationVo modelConfigurationVo);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 响应
     */
    APIResponse<Object> deleteModelConfiguration(String ids);

    
}