package com.zb.kl.busi.aspectmodel.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.aspectmodel.entity.AspectModelInformation;
import com.zb.kl.busi.aspectmodel.entity.AspectModelProperty;
import com.zb.kl.busi.aspectmodel.request.AspectModelInformationRequest;
import com.zb.kl.busi.aspectmodel.request.AspectModelServersRequest;
import com.zb.kl.busi.aspectmodel.vo.AspectModelInformationVo;
import com.zb.kl.busi.aspectmodel.vo.AspectModelPropertyVo;
import com.zb.kl.busi.aspectmodel.vo.ServerInfoVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;

import java.util.List;


/**
 * <p>
 * 数字模型列表 服务类
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 17:24:08
 */
public interface IAspectModelInformationService extends IService<AspectModelInformation> {


    /**
     * 数字模型的详情查询
     *
     * @param id   数字模型的主键id
     * @param name
     * @return
     */
    APIResponse<AspectModelInformationRequest> getModelAndPropertyDetailById(String id, String name);

    /**
     * 根据模型id获取属性列表
     * @param id 模型id
     * @return
     */
    APIResponse<List<AspectModelProperty>> getPropertyByModelId(String id);

    /**
     * 数字模型列表分页查询列表
     * @param aspectModelInformation 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<AspectModelInformation>> getAspectModelInformationPageList(AspectModelInformationVo aspectModelInformation);

    /**
     * 数字模型属性列表分页查询列表
     * @param aspectModelProperty 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<AspectModelProperty>> getAspectModelPropertyPageList(AspectModelPropertyVo aspectModelProperty);

    /**
     * 查询服务列表
     * @param request
     * @return
     */
    APIResponse<PageInfo<ServerInfoVo>> getAllServersPageList(AspectModelServersRequest request);

    /**
     * 新增或者更新
     * @param aspectModelInformation 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateAspectModelInformation(AspectModelInformationRequest aspectModelInformation);

    /**
     * 新增或者更新
     * @param propertyList 需要处理的对象
     * @param modelId 数字模型id
     */
    APIResponse aspectModelProperty(List<AspectModelProperty> propertyList, String modelId);
    APIResponse saveAspectModelProperty(AspectModelProperty property);

    /**
     * 模型信息发布和撤回
     * @param ids  模型信息的主键id,多个之间以逗号分隔
     * @param operateType 发布和撤回类型: publish:发布  revocation:撤回
     * @return
     */
    APIResponse modelInformationPublishOrRevocation(String ids,String operateType);

    /**
     * 根据模型的id集合查询模型属性信息
     * @param id 主键id
     * @return
     */
    APIResponse queryModelPropertyById(String id);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteAspectModelInformation(String ids);


    /**
     * 根据模型的id集合查询模型信息
     * @param ids 主键id，多个之间以逗号分隔
     * @return
     */
    List<AspectModelInformation> queryModelsByIds(String ids);

    /**
     * 根据模型的id集合查询模型信息
     * @param id 主键id
     */
    AspectDefinition modelCombination(String id, String operate);

    /**
     * 模型列表-包含内置孪生体
     * aspectModelInformation 模型列表查询条件
     * @return 模型列表
     */
    PageInfo<AspectModelInformation> getAspectModelList(AspectModelInformationVo aspectModelInformation);

    /**
     * 数字系统-模型列表
     * @return 模型列表
     */
    APIResponse getDigitalSystemListModels(String name, String description);

    /**
     * 数字系统-详情
     * @return 数字系统-详情
     */
    APIResponse getDigitalSystemModel(String digitalSystemCode);

    /**
     * 生成原始模型定义
     * @param code 模型code
     * @return 原始模型定义
     */
    JSONObject definitionGenOriginalByCode(String code);

    /**
     * 生成原始模型定义
     * @param id 模型id
     * @return 原始模型定义
     */
    JSONObject definitionGenOriginal(String id);

    /**
     * 自定义的原始模型定义的解析方法
     * @param modelContent 自定义的原始模型定义
     * @return 模型
     */
    AspectModelInformation definitionGenOriginalResolve(String modelContent);

    /**
     * 数字模型定义生成
     * @param id 数字模型id
     * @return 数字模型定义
     */
    AspectDefinition definition(String id);

    /**
     *
     * @param id
     * @return
     */
    APIResponse<Object> release(String id);

    /**
     * 根据数字模型id查询数字模型构建后的完整定义
     * @param id 数字模型id
     * @return 完整定义
     */
    APIResponse<AspectDefinition> definitionDetailById(String id);
}