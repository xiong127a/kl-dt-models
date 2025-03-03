package com.zb.kl.busi.table.service;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.vo.ModelInformationVo;
import com.zb.kl.busi.table.entity.TableModelInformation;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.util.tree.Node;

import java.util.List;

/**
 * 基础模型服务接口
 *
 * @author qianyue
 * @since 2024-12-27
 */
public interface IBaseModelService<T> {

    /**
     * 根据id查询构建后的模型定义详情
     * @param id 主键id
     * @return 模型定义详情
     */
    APIResponse<BaseModelDefinition> definitionDetailById(String id);

    /**
     * 根据code查询构建后的模型定义详情
     * @param code 孪生体编码
     * @return 模型定义详情
     */
    APIResponse<BaseModelDefinition> definitionDetailByCode(String code);

    /**
     * 根据id查询详情
     *
     * @param id 主键id
     * @return 模型详情
     */
    default APIResponse<T> detailById(String id) {
        return null;
    }

    /**
     * 新增或者更新
     *
     * @param entity 需要处理的对象
     * @return 是否成功
     */
    default APIResponse<Object> saveOrUpdateModel(T entity) {
        return null;
    }

    /**
     * 按条件进行删除
     *
     * @param ids 主键id,多个之间用逗号分隔
     * @return 是否成功
     */
    default APIResponse<List<String>> deleteModel(String ids) {
        return null;
    }

    /**
     * 获取树形菜单
     * @param id 根id
     * @return 树形菜单
     */
    default APIResponse<List<Node>> getTreeNode(String id) {
        return null;
    }

    /**
     * 模型发布
     * @param id 模型id
     * @return 是否成功
     */
    APIResponse<Object> release(String id);

    /**
     * 生成原始模型定义
     * @param code 模型code
     * @return 模型定义
     */
    JSONObject definitionGenOriginalByCode(String code);

    /**
     * 生成原始模型定义
     * @param id 模型id
     * @return 模型定义
     */
    JSONObject definitionGenOriginal(String id);

    /**
     * 自定义的原始模型定义的解析方法
     * @param modelContent 自定义的原始模型定义
     * @return 模型
     */
    TableModelInformation definitionGenOriginalResolve(String modelContent);

    /**
     * 模型定义
     * @param id 模型id
     * @return 模型定义
     */
    BaseModelDefinition definitionGen(String id);
}
