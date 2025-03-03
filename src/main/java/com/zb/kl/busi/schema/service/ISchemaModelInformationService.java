package com.zb.kl.busi.schema.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.schema.dto.SchemaModelCmd;
import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.vo.SchemaModelInformationVo;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;

import java.util.List;


/**
 * <p>
 * 自定义模型列表 服务类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:22:05
 */
public interface ISchemaModelInformationService extends IService<SchemaModelInformation> {

    /**
     * 分页查询列表
     * @param schemaModelInformation 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<SchemaModelInformation>> getSchemaModelInformationPageList(SchemaModelInformationVo schemaModelInformation);

    /**
     * 按条件查询列表
     * @param schemaModelInformation 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<SchemaModelInformation>> getSchemaModelInformationList(SchemaModelInformation schemaModelInformation);

    /**
     * 根据id查询详情
     * @param id 主键id
     * @return
     */
    APIResponse<SchemaModelCmd> getSchemaModelInformationDetailById(String id);

    /**
     * 新增或者更新
     *
     * @param cmd 数据模型VO对象
     * @return 响应（数据模型id）
     */
    APIResponse<Object> saveOrUpdateSchemaModelInformation(SchemaModelCmd cmd);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse<Object> deleteSchemaModelInformation(String ids);

    APIResponse<AspectDefinition> definitionDetailById(String id);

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
    SchemaModelInformation definitionGenOriginalResolve(String modelContent);

    /**
     * 模型定义生成
     * @param id 模型id
     * @return 模型定义
     */
    BaseModelDefinition definitionGen(String id);
}