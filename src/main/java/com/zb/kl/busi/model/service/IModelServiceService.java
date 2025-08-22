package com.zb.kl.busi.model.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelService;
import com.zb.kl.busi.model.entity.ModelServiceSource;
import com.zb.kl.busi.model.vo.ModelServiceExternalVo;
import com.zb.kl.busi.model.vo.ModelServiceVo;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.types.OriginType;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 服务（孪生体、数字模型等） 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-29 14:26:31
 */
public interface IModelServiceService extends IModelCommonService<ModelService> {

    /**
     * 查询孪生体模型构建的完整服务列表
     * @param modelId 孪生体模型id
     * @return 完整服务列表
     */
    APIResponse<List<ModelServiceVo>> getModelServiceFullList(String modelId, String search, String sourceType, String processType, Boolean externalMcp, String category);

    /**
     * 分页查询列表
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @param sourceType 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     * @param processType 辅助代码类型（js、drools）
     * @param current 当前页
     * @param size 页大小
     * @return 列表
     */
    APIResponse<IPage<ModelServiceVo>> getModelServicePageList(String modelId, String search, String sourceType, String processType, long current, long size);

    /**
     * 完整分页查询列表（构建后）
     * @param modelId 模型id
     * @param search 搜索关键字（名称、编码、描述）
     * @param sourceType 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     * @param processType 辅助代码类型（js、drools）
     * @param externalMcp MCP 是否对外
     * @param category 所属分类
     * @param current 当前页
     * @param size 页大小
     * @return 列表
     */
    APIResponse<IPage<ModelServiceVo>> getModelServiceFullPageList(String modelId, String search, String sourceType, String processType, Boolean externalMcp, String category, long current, long size);

    /**
     * 按条件查询列表
     * @param modelService 查询的数据的字段名和字段值
     * @return 列表
     */
    APIResponse<List<ModelService>> getModelServiceList(ModelService modelService);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return 详情信息
     */
    APIResponse<ModelServiceVo> getModelServiceDetailById(String id, String modelId);

    /**
     * 新增或者更新
     * @param modelServiceVo 需要处理的对象
     * @return 是否成功
     */
    APIResponse<Object> saveOrUpdateModelService(ModelServiceVo modelServiceVo);

    /**
     * 根据模型id删除模型服务
     * @param modelId 模型id
     * @return 是否删除
     */
    boolean deleteByModelId(String modelId);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 是否成功
     */
    APIResponse<Object> deleteModelService(String ids, String modelId);

    /**
     * 对外服务操作
     * @param externalVoList 对外服务列表
     * @return 是否成功
     */
    APIResponse<Object> external(List<ModelServiceExternalVo> externalVoList);

    /**
     * 根据模型id查询该模型下的所有服务
     * @param modelId 模型id
     * @return 模型下的所有服务
     */
    List<ModelService> listByModelId(String modelId);

    /**
     * 根据模型id查询该模型下的所有服务（包含重写服务）
     * @param modelId 模型id
     * @return 模型下的所有服务（包含重写服务)
     */
    List<ModelServiceVo> listVoByModelId(String modelId);

    /**
     * 查询服务详情，包含服务声明和服务实现
     * @param id 服务id （model_service表id）
     * @param modelId 当前模型id
     * @return 服务详情
     */
    ModelServiceVo selectServiceVo(String id, String modelId);

    /**
     * 新增或者更新服务（MCP，是否对外）
     * @param modelServiceVo 需要处理的对象
     * @return 是否成功
     */
    APIResponse<Object> saveOrUpdateService(ModelServiceVo modelServiceVo);

    /**
     * 获取服务分类列表
     * @return 响应
     */
    APIResponse<Object> categories();

    /**
     * 合并服务，服务声明和服务实现合并
     * @param modelService 服务声明
     * @param modelServiceSource 服务实现
     * @return 合并后的服务
     */
    ModelServiceVo mergeService(ModelService modelService, ModelServiceSource modelServiceSource);
}