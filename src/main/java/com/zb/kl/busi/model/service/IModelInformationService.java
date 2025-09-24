package com.zb.kl.busi.model.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.entity.ModelPropertySetting;
import com.zb.kl.busi.model.vo.ModelInformationVo;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.util.tree.Node;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;

import java.util.List;


/**
 * <p>
 * 模型（孪生体、数字模型）表 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-26 11:15:32
 */
public interface IModelInformationService extends IService<ModelInformation> {

    /**
     * 分页查询列表
     * @param parentId 父孪生体id
     * @param search 查询关键字
     * @param current 当前页
     * @param size 页大小
     * @param originType 来源
     * @return 分页列表
     */
    APIResponse<IPage<ModelInformationVo>> getModelInformationPageList(String parentId, String search, long current, long size, String originType);

    /**
     * 按条件查询列表
     * @param modelInformation 查询的数据的字段名和字段值
     * @return 列表
     */
    APIResponse<List<ModelInformation>> getModelInformationList(ModelInformation modelInformation);

    /**
     * 根据id查询构建后的模型定义详情
     * @param id 主键id
     * @return 模型定义详情
     */
    APIResponse<TwinningDefinition> getModelInformationDefinitionDetailById(String id);

    /**
     * 根据code查询构建后的模型定义详情
     * @param code 孪生体编码
     * @return 模型定义详情
     */
    APIResponse<TwinningDefinition> getModelInformationDefinitionDetailByCode(String code);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return 模型详情
     */
    APIResponse<ModelInformationVo> getModelInformationDetailById(String id);

    /**
     * 新增或者更新
     * @param modelInformationVo 需要处理的对象
     * @return 是否成功
     */
    APIResponse<Object> saveOrUpdateModelInformation(ModelInformationVo modelInformationVo);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return 是否成功
     */
    APIResponse<List<String>> deleteModelInformation(String ids);

    /**
     * 获取树形菜单
     * @param id 根id
     * @return 树形菜单
     */
    APIResponse<List<Node>> getTreeNode(String id);

    /**
     * 获取本体树形菜单
     * @param id  跟节点的id
     * @param type 本体树类型：org：组织结构树，other：非本体结构树 all：所有树形结构
     * @return
     */
    APIResponse<JSONObject> getOntologyTree(String id,String type);

    /**
     * 模型发布
     * @param id 模型id
     * @return 是否成功
     */
    APIResponse<Object> release(String id);

    /**
     * 模型定义
     * @param code 模型code
     * @return 模型定义
     */
    TwinningDefinition definitionGen(String code);

    /**
     * 模型定义原始数据JSON
     * @param code 模型code
     * @return 原始模型定义（拼装）
     */
    JSONObject definitionGenOriginalByCode(String code);

    /**
     * 自定义的原始模型定义的解析方法
     * @param modelContent 自定义的原始模型定义
     * @return 模型
     */
    ModelInformation definitionGenOriginalResolve(String modelContent);

    /**
     * 模型定义原始数据JSON
     * @param id 模型id
     * @return 模型定义（拼装）
     */
    JSONObject definitionGenOriginal(String id);

    /**
     * 模型定义
     * @param id 模型id
     * @return 模型定义
     */
    TwinningDefinition definition(String id);

    /**
     * 根据名称获取孪生体
     * @param name
     * @return
     */
    ModelInformation getTwinByName(String name);

    /**
     * 获取全部孪生体
     * @return
     */
    List<ModelInformation> getAllDigitalTwin();

    /**
     * 面属性排序、显示设置信息
     * @param setting
     * @return
     */
    APIResponse<Object> saveModelPropertySetting(ModelPropertySetting setting);

    ModelPropertySetting getModelPropertySetting(String abilityCode, String twinCode);

    /**
     * 新增或者更新模型概述
     * @param modelInformation 模型信息
     * @return 响应
     */
    APIResponse<Object> saveOrUpdateModel(ModelInformation modelInformation);

    /**
     * 获取指定孪生体的所有子孪生体（支持通过孪生体名称检索）
     * @param twinCode
     * @param parentId
     * @param search
     * @return
     */
    List<ModelInformation> listAllChildren(String twinCode, String parentId, String search);
}