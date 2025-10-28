package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.digitaltwin.dto.TwinRelation;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.entity.ModelRelation;
import com.zb.kl.busi.model.entity.ModelRelationProperty;
import com.zb.kl.busi.model.mapper.ModelRelationMapper;
import com.zb.kl.busi.model.mapper.ModelRelationPropertyMapper;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.busi.model.service.IModelRelationPropertyService;
import com.zb.kl.busi.model.service.IModelRelationService;
import com.zb.kl.busi.model.vo.*;
import com.zb.kl.client.BuilderTwinningClient;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.entity.dto.EntityAlias;
import com.zb.kl.kldtmetadata.metadata.RelationshipDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.LinkType;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtmetadata.types.RelationshipType;
import com.zb.kl.util.PageUtils;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 关系（孪生体） 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:25:53
 */
@Slf4j
@Service
@Transactional
public class ModelRelationServiceImpl extends ModelCommonServiceImpl<ModelRelationMapper, ModelRelation> implements IModelRelationService {

    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private IModelRelationPropertyService relationPropertyService;
    @Resource
    private ModelRelationPropertyMapper modelRelationPropertyMapper;
    @Resource
    private ModelRelationMapper modelRelationMapper;
    @Resource
    private CommonInterface commonInterface;
    @Resource
    private IModelInformationService informationService;
    @Resource
    private IModelInformationService modelInformationService;
    @Resource
    private BuilderTwinningClient twinningClient;

    @Value("${app.http.getEntityByTwinCodes}")
    private String getEntityByTwinCodes;
    //网关服务器IP
    @Value("${app.http.gatewayURL}")
    private String gatewayURL;

    @Value("${software.entity-code}")
    private String softwareEntityCode;
    @Value("${software.twin-code}")
    private String softwareTwinCode;
    @Value("${software.twin-id}")
    private String softwareTwinId;
    @Value("${software.twin-name}")
    private String softwareTwinName;
    @Value("${software.organizationId}")
    private String softwareOrganizationId;

    @Value("${magic.entity-code}")
    private String magicEntityCode;
    @Value("${magic.twin-code}")
    private String magicTwinCode;
    @Value("${magic.twin-id}")
    private String magicTwinId;
    @Value("${magic.twin-name}")
    private String magicTwinName;
    @Value("${magic.ability-Code}")
    private String magicAbilityCode;
    @Value("${magic.organizationId}")
    private String magicOrganizationId;
    @Value("${magic.system-prompt}")
    private String magicSystemPrompt;
    @Value("${magic.next-step-prompt}")
    private String nextStepPrompt;
    @Value("${magic.vllm-datasource}")
    private String magicVLLMDatasource;

    @Value("${magic.organizationModelId}")
    private String organizationModelId;
    @Value("${magic.organizationModelCode}")
    private String organizationModelCode;
    @Value("${magic.organizationModelName}")
    private String organizationModelName;

    @Override
    public APIResponse<List<ModelRelation>> getModelRelationList(ModelRelation modelRelation) {
        APIResponse<List<ModelRelation>> response = new APIResponse<>();
        try {
            log.info("ModelRelationServiceImpl.getModelRelationList,关系（孪生体）查询列表的请求参数为:{}", JSONObject.toJSONString(modelRelation));
            List<ModelRelation> list = new ArrayList<>();
            if (ObjectUtil.isNotEmpty(modelRelation)) {
                Map<String, Object> map = objectMapper.convertValue(modelRelation, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response = APIResponse.success(list);
            }
            log.info("ModelRelationServiceImpl.getModelRelationList,关系（孪生体）查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ModelRelationServiceImpl.getModelRelationList,关系（孪生体）查询列表异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<List<ModelRelationVo>> getModelRelationFullList(String modelId, String search, String sourceType) {
        log.info("ModelRelationServiceImpl.getModelRelationFullList, 关系（孪生体、数字模型等）查询构建后的完整列表的请求参数为:{},{},{}", modelId, search, sourceType);
        // 获取当前孪生体模型自定义事件
        LambdaQueryWrapper<ModelRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelRelation::getModelId, modelId);
        if (StrUtil.isNotEmpty(search)) {
            wrapper.and(w -> {
                w.like(ModelRelation::getCode, search).or();
                w.like(ModelRelation::getName, search).or();
                w.like(ModelRelation::getDescription, search);
            });
        }
        if (StrUtil.isNotEmpty(sourceType)) {
            wrapper.eq(ModelRelation::getSourceType, sourceType);
        }
        wrapper.orderByDesc(ModelRelation::getCreateTime);
        List<ModelRelation> modelRelationList = this.list(wrapper);
        List<ModelRelationVo> retList = new ArrayList<>();
        for (ModelRelation modelRelation : modelRelationList) {
            ModelRelationVo modelRelationVo = JSONObject.parseObject(JSONObject.toJSONString(modelRelation), ModelRelationVo.class);
            retList.add(modelRelationVo);
        }
        TwinningDefinition definition = twinningClient.detail(modelId);
        if (definition != null) {
            List<RelationshipDefinition> relationships = definition.getEntityReferences().getReferences();
            // 去掉当前孪生体模型自定义关系
            Map<String, RelationshipDefinition> relationshipMap = relationships.stream().collect(Collectors.toMap(RelationshipDefinition::getCode, Function.identity(), (value1, value2) -> value1));
            modelRelationList.forEach(e -> relationshipMap.remove(e.getCode()));
            // 组装新的VO
            List<RelationshipDefinition> tempList = new ArrayList<>(relationshipMap.values());
            for (RelationshipDefinition relationshipDefinition : tempList) {
                // 排除掉隐式关系，只保留目标是孪生体的关系（排除属性数字模型）
                if (!ModelType.DigitalTwin.name().equals(relationshipDefinition.getModelType().name())) {
                    continue;
                }
                // 基础信息
                ModelRelationVo modelRelationVo = new ModelRelationVo();
                modelRelationVo.setId(relationshipDefinition.getId());
                modelRelationVo.setName(relationshipDefinition.getName());
                modelRelationVo.setCode(relationshipDefinition.getCode());
                modelRelationVo.setDescription(relationshipDefinition.getDescription());
                modelRelationVo.setModelId(definition.getId());
                modelRelationVo.setLinkType(relationshipDefinition.getLinkType());
                modelRelationVo.setVisible(relationshipDefinition.getVisible());
                modelRelationVo.setRelationType(relationshipDefinition.getRelationshipType());
                // 源
                modelRelationVo.setModelId(modelId);
                modelRelationVo.setModelCode(definition.getCode());
                modelRelationVo.setModelName(definition.getName());
                // 目标
                modelRelationVo.setRelationId(relationshipDefinition.getModelId());
                modelRelationVo.setRelationCode(relationshipDefinition.getModelCode());
                modelRelationVo.setRelationName(relationshipDefinition.getModelName());
                // 来源
                modelRelationVo.setSourceType(relationshipDefinition.getSourceType());
                modelRelationVo.setSourceCode(relationshipDefinition.getSourceCode());
                // 时间
                modelRelationVo.setCreateTime(relationshipDefinition.getCreateTime());
                modelRelationVo.setUpdateTime(relationshipDefinition.getUpdateTime());
                retList.add(modelRelationVo);
            }
        }
        // 搜索筛选
        retList = filtration(retList, search, sourceType);
        return APIResponse.success(retList);
    }

    /**
     * 搜索过滤
     * @param list 需要过滤的集合
     * @param search 名称、编码、描述
     * @param sourceType 来源
     * @return 过滤后的集合
     */
    private List<ModelRelationVo> filtration(List<ModelRelationVo> list, String search, String sourceType) {
        if (StrUtil.isNotEmpty(search)) {
            list = list.stream().filter(e -> (e.getName() != null && e.getName().contains(search)) || (e.getCode() != null && e.getCode().contains(search)) || (e.getDescription() != null && e.getDescription().contains(search))).toList();
        }
        if (StrUtil.isNotEmpty(sourceType)) {
            list = list.stream().filter(e -> e.getSourceType().equalsIgnoreCase(sourceType)).toList();
        }
        return list;
    }

    @Override
    public APIResponse<IPage<ModelRelationVo>> getModelRelationFullPageList(String modelId, String search, String sourceType, long current, long size) {
        log.info("ModelRelationServiceImpl.getModelRelationFullPageList, 关系（孪生体、数字模型等）查询构建后的完整分页列表的请求参数为:{},{},{},{},{}", modelId, search, sourceType, current, size);
        APIResponse<List<ModelRelationVo>> modelRelationFullList = getModelRelationFullList(modelId, search, sourceType);
        return APIResponse.success(PageUtils.pageList(modelRelationFullList.getData(), current, size));
    }

    @Override
    public APIResponse<PageInfo<ModelRelation>> getModelRelationPageList(ModelRelationVo modelRelation) {
        APIResponse<PageInfo<ModelRelation>> response = new APIResponse<>();
        try {
            log.info("ModelRelationServiceImpl.getModelRelationPageList,关系（孪生体）分页查询列表的请求参数为:{}", JSONObject.toJSONString(modelRelation));
            if (ObjectUtil.isNotEmpty(modelRelation)) {
                QueryWrapper<ModelRelation> qw = new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(modelRelation, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current = StrUtil.isNotBlank(current) ? current : Constent.PAGE_NO;
                String size = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_SIZE_KEY);
                size = StrUtil.isNotBlank(size) ? size : Constent.PAGE_SIZE;
                Long pageNo = Long.parseLong(current); //开始页
                Long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue()) && !v.getKey().equals(Constent.PAGE_NO_KEY) && !v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                for (Map.Entry<String, Object> mp : columnMap.entrySet()) {
                    String key = mp.getKey();
                    Object value = mp.getValue();
                    if (ObjectUtil.isNotEmpty(value)) {
                        //如果是关系名称name时模糊查询
                        if (StrUtil.equals(key, "name")) {
                            qw.like(key, value);
                        } else {
                            qw.eq(key, value);
                        }
                    }
                }

                IPage<ModelRelation> page = new Page<>(pageNo, pageSize);
                IPage<ModelRelation> pageInfo = this.page(page, qw);
                PageInfo<ModelRelation> result = PageInfo.page(pageInfo);
                response = APIResponse.success(result);
            }
            log.info("ModelRelationServiceImpl.getModelRelationPageList,关系（孪生体）分页查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ModelRelationServiceImpl.getModelRelationPageList,关系（孪生体）分页查询列表的异常:", e);
        }
        return response;
    }

    /**
     * 查询当前本体的关系,不分页
     *
     * @param modelRelation
     * @return
     */
    @Override
    public APIResponse<ModelAndRelationVo> getModelAndRelationModels(ModelRelationVo modelRelation) {
        try {
            //当前模型id/本体id
            String modelId = modelRelation.getModelId();

            ModelAndRelationVo result = new ModelAndRelationVo();
            //查询当前模型
            LambdaQueryWrapper<ModelInformation> modelInformationQueryWrapper = new LambdaQueryWrapper<>();
            modelInformationQueryWrapper.eq(ModelInformation::getId, modelId);
            ModelInformation modelInformation = modelInformationService.getOne(modelInformationQueryWrapper);
            result.setCurrentModel(modelInformation);

            //查询当前模型的关系模型
            LambdaQueryWrapper<ModelRelation> modelRelationQueryWrapper = new LambdaQueryWrapper<>();
            modelRelationQueryWrapper.eq(ModelRelation::getModelId, modelId);
            List<ModelRelation> modelRelationList = this.list(modelRelationQueryWrapper);
            result.setRelationModelList(modelRelationList);

            return APIResponse.success(result);
        } catch (Exception e) {
            log.error("getModelAndRelationModels异常:", e);
            return APIResponse.failure(-1, "getModelAndRelationModels异常:" + e);
        }
    }

    @Override
    public APIResponse<ModelRelationInsertVo> getModelRelationDetailById(String id) {
        APIResponse<ModelRelationInsertVo> response = new APIResponse<>();
        try {
            log.info("ModelRelationServiceImpl.getModelRelationDetailById,关系（孪生体）的详情的请求参数id为:{}", id);
            ModelRelationInsertVo modelRelationInsertVo = new ModelRelationInsertVo();
            ModelRelation modelRelation = new ModelRelation();
            if (StrUtil.isNotBlank(id)) {
                modelRelation = this.getById(id);
                BeanUtils.copyProperties(modelRelation, modelRelationInsertVo);
            }
            //查询孪生体属性列表
            LambdaQueryWrapper<ModelRelationProperty> queryWrapper = new LambdaQueryWrapper<ModelRelationProperty>();
            queryWrapper.eq(ModelRelationProperty::getRelationId, id);
            List<ModelRelationProperty> modelRelationPropertyList = modelRelationPropertyMapper.selectList(queryWrapper);
            modelRelationInsertVo.setModelRelationPropertyList(modelRelationPropertyList);

            response = APIResponse.success(modelRelationInsertVo);
            log.info("ModelRelationServiceImpl.getModelRelationDetailById,关系（孪生体）的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ModelRelationServiceImpl.getModelRelationDetailById,关系（孪生体）的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public synchronized APIResponse saveOrUpdateModelRelation(ModelRelationInsertVo modelRelationVo) {
        APIResponse response = new APIResponse();
        try {
            log.info("ModelRelationServiceImpl.saveOrUpdateModelRelation,关系（孪生体）新增或者修改的请求参数为:{}", JSONObject.toJSONString(modelRelationVo));
            ModelRelation modelRelation = new ModelRelation();
            BeanUtils.copyProperties(modelRelationVo, modelRelation);
            String relationId;

            boolean flag = false;
            LocalDateTime localDateTime = LocalDateTime.now();
//            synchronized (ModelRelationServiceImpl.class) {
            APIResponse<Object> checkResp = check2(modelRelation);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), checkResp.getCode())) {
                return checkResp;
            }

            //属性列表
            if (StrUtil.isNotBlank(modelRelationVo.getId())) {//更新
                relationId = modelRelationVo.getId();
                modelRelation.setUpdateTime(localDateTime);
                modelRelation.setUpdaterId(commonInterface.getUserId());
            } else {//新增
                relationId = IdUtil.getSnowflakeNextIdStr();
                modelRelation.setId(relationId);
                modelRelation.setCreateTime(localDateTime);
                modelRelation.setUpdateTime(localDateTime);
                modelRelation.setDeleted(false);
                modelRelation.setUpdaterId(commonInterface.getUserId());
                modelRelation.setCreatorId(commonInterface.getUserId());
                modelRelation.setSourceType(OriginType.UserDef.name());
                ModelInformation modelInformation = informationService.getById(modelRelation.getModelId());
                if (modelInformation != null) {
                    modelRelation.setSourceCode(modelInformation.getCode());
                }
            }

            flag = this.saveOrUpdate(modelRelation);
//            }

            if (flag) {
                response = APIResponse.success(0, "成功!", modelRelation.getModelId() + "," + modelRelation.getRelationId());
            } else {
                response = APIResponse.failure(1, "失败!");
            }
            /*
             * 先删除再新增，因为属性列表数据条数可能会变化，这样最简便
             */
            //根据relationId删除modelRelationPropertyService表中数据
            LambdaQueryWrapper<ModelRelationProperty> deleteWrapper = new LambdaQueryWrapper<ModelRelationProperty>();
            deleteWrapper.eq(ModelRelationProperty::getRelationId, modelRelation.getId());
            modelRelationPropertyMapper.delete(deleteWrapper);
            //再新增
            if (CollUtil.isNotEmpty(modelRelationVo.getModelRelationPropertyList())) {
                for (ModelRelationProperty modelRelationProperty : modelRelationVo.getModelRelationPropertyList()) {
                    modelRelationProperty.setId(IdUtil.getSnowflakeNextIdStr());
                    modelRelationProperty.setRelationId(relationId);
                    modelRelationProperty.setCreateTime(localDateTime);
                    modelRelationProperty.setUpdateTime(localDateTime);
                    modelRelationProperty.setUpdaterId(commonInterface.getUserId());
                    modelRelationProperty.setCreatorId(commonInterface.getUserId());
                    modelRelationProperty.setDeleted(false);
                    relationPropertyService.save(modelRelationProperty);
                }
            }
            log.info("ModelRelationServiceImpl.saveOrUpdateModelRelation,关系（孪生体）新增或者修改的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelRelationServiceImpl.saveOrUpdateModelRelation,关系（孪生体）新增或者修改的异常:{}", e.getMessage());
            throw new GlobalException(String.format("孪生体[%s]关系保存失败！", modelRelationVo.getModelCode()));
        }
        return response;
    }

    protected APIResponse<Object> check2(ModelRelation modelRelation) {
        // 自定义关系中关系类型不能包含继承
        if (RelationshipType.GENERALIZATION.equals(modelRelation.getRelationType())) {
            return APIResponse.failure(ResponseCode.SUCCESS.getCode(), "自定义关系中关系类型不能包含继承!");
        }
        APIResponse<Object> check = super.check(modelRelation);
        if (!Objects.equals(ResponseCode.SUCCESS.getCode(), check.getCode())) {
            return check;
        }
        if (modelRelation.getModelId().equals(modelRelation.getRelationId())) {
            // 新增name不能重复
            LambdaQueryWrapper<ModelRelation> wrapper2 = new LambdaQueryWrapper<>();
            wrapper2.eq(ModelRelation::getName, modelRelation.getName());
            wrapper2.eq(ModelRelation::getModelId, modelRelation.getModelId());
            wrapper2.eq(ModelRelation::getRelationId, modelRelation.getRelationId());
            List<ModelRelation> list2 = this.list(wrapper2);
            if (StrUtil.isEmpty(modelRelation.getId())) {
                if (!list2.isEmpty()) {
                    return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，相一孪生体的关系名称[name][" + modelRelation.getName() + "]已存在！");
                }
            } else {
                List<String> idList = list2.stream().map(ModelRelation::getId).toList();
                if (idList.contains(modelRelation.getId())) {
                    if (list2.size() > 1) {
                        return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，同一孪生体的关系名称[name][" + modelRelation.getName() + "]已存在！");
                    }
                } else {
                    if (!list2.isEmpty()) {
                        return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，相一孪生体的关系名称[name][" + modelRelation.getName() + "]已存在！");
                    }
                }
            }
        }
        return APIResponse.success();
    }

    @Override
    public APIResponse<Object> deleteModelRelation(String ids) {
        APIResponse<Object> response = APIResponse.failure(1, "删除失败!");
        try {
            log.info("ModelRelationServiceImpl.deleteModelRelation,关系（孪生体）删除的请求参数为:{}", ids);
            if (StrUtil.isNotBlank(ids)) {
                List<String> idList = StrUtil.split(ids, ",");
                HashSet<String> modelIdSet = new HashSet<>();
                for (String id : idList) {
                    ModelRelation modelRelation = this.getById(id);
                    modelIdSet.add(modelRelation.getModelId());
                }
                if (modelIdSet.size() != 1) {
                    return APIResponse.failure(1, "删除失败！集合中包含不同模型关系！");
                }
                boolean flag = this.removeByIds(idList);
                if (flag) {
                    //根据relationId删除modelRelationPropertyService表中数据
                    LambdaQueryWrapper<ModelRelationProperty> deleteWrapper = new LambdaQueryWrapper<ModelRelationProperty>();
                    deleteWrapper.in(ModelRelationProperty::getRelationId, idList);
                    modelRelationPropertyMapper.delete(deleteWrapper);
                    response = APIResponse.success(0, "删除成功!", new ArrayList<>(modelIdSet).get(0));
                }
            }
            log.info("ModelRelationServiceImpl.deleteModelRelation,关系（孪生体）删除的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelRelationServiceImpl.deleteModelRelation,关系（孪生体）删除异常:{}", e.getMessage());
            throw new GlobalException(e.getMessage());
        }
        return response;
    }

    @Override
    public boolean deleteByModelId(String modelId) {
        LambdaUpdateWrapper<ModelRelation> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ModelRelation::getModelId, modelId);
        List<ModelRelation> list = this.list(wrapper);
        List<String> idList = list.stream().map(ModelRelation::getId).toList();
        if (!idList.isEmpty()) {
            APIResponse<Object> response = deleteModelRelation(String.join(",", idList));
            return ResponseCode.SUCCESS.getCode().equals(response.getCode());
        }
        return false;
    }

    /**
     * 查询孪生体关系图
     * @param request
     * @return
     */
    @Override
    public APIResponse<List<ModelRelationGraphResponseVo>> getTwinRelationGraph(ModelRelationGraphRequestVo request) {
        APIResponse<List<ModelRelationGraphResponseVo>> response = APIResponse.success();
        try {
            log.info("ModelRelationServiceImpl.getTwinRelationGraph,关系（孪生体）删除的请求参数为:{}", JSONObject.toJSONString(request));
            List<ModelRelationGraphResponseVo> list = new ArrayList<>();
            APIResponse<List<ModelRelationVo>> relResp = this.getModelRelationFullList(request.getModelId(), null, null);
            if (ResponseCode.SUCCESS.getCode().equals(relResp.getCode())) {
                List<ModelRelationVo> relList = relResp.getData();
                relList.forEach(e -> {
                    ModelRelationGraphResponseVo vo = new ModelRelationGraphResponseVo();
                    vo.setId(e.getId());
                    vo.setRelaCode(e.getCode());
                    vo.setRelaName(e.getName());
                    vo.setModelId(e.getModelId());
                    vo.setModelName(e.getModelName());
                    ModelInformation modelInformation = informationService.getById(e.getModelId());
                    if (modelInformation != null) {
                        vo.setModelImgUrl(modelInformation.getUrl());
                    }
                    vo.setRelationModelId(e.getRelationId());
                    vo.setRelationModelName(e.getRelationName());
                    ModelInformation modelInformation2 = informationService.getById(e.getRelationId());
                    if (modelInformation2 != null) {
                        vo.setRelationModelImgUrl(modelInformation2.getUrl());
                    }
                    vo.setSourceType(e.getSourceType());
                    list.add(vo);
                });
            }
            response = APIResponse.success(list);
            log.info("ModelRelationServiceImpl.getTwinRelationGraph,关系（孪生体）删除的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelRelationServiceImpl.getTwinRelationGraph,关系（孪生体）删除异常:{}", e.getMessage());
            throw new GlobalException("查询关系图表失败！");
        }
        return response;
    }

    public List<ModelRelation> listByModelId(String modelId) {
        LambdaQueryWrapper<ModelRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelRelation::getModelId, modelId);
        return this.list(wrapper);
    }

    @Override
    protected APIResponse<Object> check(ModelRelation modelElementVo) {
        if (StrUtil.isNotEmpty(modelElementVo.getModelId())) {
            ModelInformation modelInformation = informationService.getById(modelElementVo.getModelId());
            if (modelInformation == null) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]错误，对应模型不存在！");
            }
        }
        return super.check(modelElementVo);
    }

    @Override
    public List<TwinRelation> getOrganizationRelation(String twinCode, String twinRelationCode) {
        LambdaQueryWrapper<ModelRelation> qw = new LambdaQueryWrapper<>();

        //qw.eq(ModelRelation::getModelCode, twinCode).eq(ModelRelation::getRelationCode, twinRelationCode);
        //Modify by wangxy
        qw.eq(ModelRelation::getModelCode, twinCode);
        List<ModelRelation> list = this.list(qw);
        if (list.isEmpty()) {
            return null;
        }

        TwinningDefinition targetTwinDef = twinningClient.detailByCode(twinRelationCode);
        if (null == targetTwinDef || null == targetTwinDef.getEntityReferences()) {

            return null;
        }

        List<String> targetTwinLineages = targetTwinDef.getEntityReferences().getLineages();
        List<TwinRelation> result = new ArrayList<>();
        for (ModelRelation dtr : list) {
            if (!targetTwinLineages.contains(dtr.getRelationCode())) {

                continue;
            }

            TwinRelation tr = new TwinRelation();
            tr.setId(dtr.getId());
            tr.setCode(dtr.getCode());
            tr.setName(dtr.getName());
            result.add(tr);
        }
        return result;

    }

    @Override
    public List<DigitalTwinEntityVo> getTwinRelationEntity(String twinCode, String entityId) {
        // 根据当前孪生体code查询孪生体关系
        LambdaQueryWrapper<ModelRelation> qw = new LambdaQueryWrapper<>();
        qw.eq(ModelRelation::getModelCode, twinCode);
        List<ModelRelation> list = this.list(qw);
        if (list.isEmpty()) {
            return null;
        }
        try {
            List<DigitalTwinEntityVo> voList = null;
            List<String> relationCodeList = list.stream().map(ModelRelation::getRelationCode).toList();
            String codeStr = CollUtil.join(relationCodeList, ",");
            String url = getEntityByTwinCodes + "?twinCodes=" + codeStr + "&entityType=3";
            String response = HttpUtil.get(url);
            System.out.println(response);
            if (StrUtil.isNotEmpty(response)) {
                JSONObject jsonObject = JSON.parseObject(response);
                if (jsonObject.getIntValue("code") != 100000) {
                    return null;
                }
                String data = jsonObject.getString("data");
                System.out.println(data);
                voList = objectMapper.readValue(data, new TypeReference<>() {
                });
            }
            if (voList != null && !voList.isEmpty()) {
                Iterator<DigitalTwinEntityVo> iterator = voList.iterator();
                while (iterator.hasNext()) {
                    DigitalTwinEntityVo vo = iterator.next();
                    if (entityId.equals(vo.getId())) {
                        iterator.remove();
                        break;
                    }
                }
            }
            return voList;
        } catch (Exception e) {
            log.error("ModelRelationServiceImpl.getTwinRelationEntity,查询孪生体关系异常:", e);
        }
        return null;
    }

    /**
     * 能力中心-实体管理-添加实体
     *
     * @param request
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public APIResponse addEntityAndRelation(EntityAndRelationAddVo request) {
        String entityId = null;
        try {
            // 孪生体与组织关系
//            String relationCode = modelRelation(request, request.getTwinCode());
            /**
             * 3.添加实体
             * {"code":0,"msg":"请求成功！","data":{"schema":[{"code":"status","dataType":"BOOLEAN","ordinal":0},{"code":"message","dataType":"STRING","ordinal":0}],"data":[{"message":"e6eb9a5a-126d-46a7-a126-967d6fe8b951","status":true}]}}
             */
            APIResponse addOrgEntityResponse = addOrganizationEntity(request);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), addOrgEntityResponse.getCode())) {
                throw new GlobalException(addOrgEntityResponse.getMsg());
            }
            JSONObject addOrgEntityResponseObj = (JSONObject) addOrgEntityResponse.getData();
            // [{"message":"e6eb9a5a-126d-46a7-a126-967d6fe8b951","status":true}]
            JSONArray jsonArray = addOrgEntityResponseObj.getJSONArray("data");
            if (jsonArray == null) {
                return APIResponse.failure(-1, "添加实体失败，jsonArray is null");
            }
            JSONObject jsonObject = (JSONObject) jsonArray.get(0);
            //添加成功后的实体id
            entityId = String.valueOf(jsonObject.get("message"));

            //4.添加实体别名
            if (CollUtil.isNotEmpty(request.getAlias())) {
                EntityAlias entityAlias = new EntityAlias();
                entityAlias.setEntityId(entityId);
                entityAlias.setAlias(request.getAlias());
                APIResponse saveEntityAliasResponse = this.saveEntityAlias(entityAlias);
                if (!Objects.equals(ResponseCode.SUCCESS.getCode(), saveEntityAliasResponse.getCode())) {
                    throw new GlobalException(saveEntityAliasResponse.getMsg());
                }
            }
            //返回实体id给前端，上传文件用
            Map resultMap = new HashMap<>();
            resultMap.put("entityId", entityId);
            return APIResponse.success(resultMap);
        } catch (Exception e) {
            log.error("添加实体异常,e={}", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            //删除实体
            if (entityId != null) {
                this.deleteEntity(entityId);
            }
            // 抛出全局异常
            return APIResponse.failure(-1, "添加实体失败，原因：" + e.getMessage());
        }
    }

    public String getDataSet() {
        return """
                {
                    "schema": [
                        {
                            "code": "systemPrompt",
                            "dataType": "STRING",
                            "name": "系统提示词",
                            "description": "系统提示词",
                            "ordinal": 0
                        },
                        {
                            "code": "nextStepPrompt",
                            "dataType": "STRING",
                            "name": "下一步提示词",
                            "description": "下一步提示词",
                            "ordinal": 1
                        },
                        {
                            "code": "vllmDatasource",
                            "dataType": "STRING",
                            "name": "VLLM数据源",
                            "description": "VLLM数据源",
                            "ordinal": 2
                        },
                        {
                            "code": "toolCodeArray",
                            "dataType": "JSON",
                            "name": "工具编码集合",
                            "description": "工具编码集合",
                            "ordinal": 3
                        }
                    ]
                }
                """;
    }

    public EntityAndRelationAddVo getEntityAndRelationAddVo(EntityAndRelationAddVo request) {
        if (null != request.getAgentType() && request.getAgentType() == 2) {
            request.setTwinId(softwareTwinId);
            request.setTwinCode(softwareTwinCode);
            request.setTwinName(softwareTwinName);
            request.setOrganizationId(softwareOrganizationId);
            if (StrUtil.isEmpty(request.getEntityCode())) {
                request.setEntityCode(softwareEntityCode + IdUtil.getSnowflakeNextIdStr());
            }
        } else {
            request.setTwinId(magicTwinId);
            request.setTwinCode(magicTwinCode);
            request.setTwinName(magicTwinName);
            request.setOrganizationId(magicOrganizationId);
            if (StrUtil.isEmpty(request.getEntityCode())) {
                request.setEntityCode(magicEntityCode + IdUtil.getSnowflakeNextIdStr());
            }

            JSONObject data0 = new JSONObject();
            if (StrUtil.isEmpty(request.getSystemPrompt())) {
                data0.put("systemPrompt", magicSystemPrompt);
            } else {
                data0.put("systemPrompt", request.getSystemPrompt());
            }
            if (StrUtil.isEmpty(request.getNextStepPrompt())) {
                data0.put("nextStepPrompt", nextStepPrompt);
            } else {
                data0.put("nextStepPrompt", request.getNextStepPrompt());
            }
            if (StrUtil.isEmpty(request.getVllmDatasource())) {
                data0.put("vllmDatasource", magicVLLMDatasource);
            } else {
                data0.put("vllmDatasource", request.getVllmDatasource());
            }
            if (StrUtil.isNotEmpty(request.getSettingInfo())) {
                JSONObject toolCodeArray = JSON.parseObject(request.getSettingInfo());
                data0.put("toolCodeArray", toolCodeArray);
            }
            JSONArray data = new JSONArray();
            data.add(data0);
            JSONObject dataSet = JSON.parseObject(getDataSet());
            dataSet.put("data", data);
            request.setSettingInfo(dataSet.toJSONString());
        }
        request.setAbilityCode(magicAbilityCode);

        request.setModelId(organizationModelId);
        request.setModelCode(organizationModelCode);
        request.setModelName(organizationModelName);
        request.setClientType(1);

        return request;
    }

    @Override
    public APIResponse addEntityAndRelationMagic(EntityAndRelationAddVo request) {
        getEntityAndRelationAddVo(request);
        return addEntityAndRelation(request);
    }

    @Override
    public APIResponse updateEntityAndRelationMagic(EntityAndRelationAddVo request) {
        getEntityAndRelationAddVo(request);
        return updateEntityAndRelation(request);
    }

    /**
     * 能力中心-实体管理-更新实体
     *
     * @param request
     * @return
     */
    @Override
    public APIResponse updateEntityAndRelation(EntityAndRelationAddVo request) {
        try {
            /**
             * 1.更新实体
             * {"abilityCode":"15535522299744","entityId":"d0be627e-3b61-4d34-b729-d343426fa053","entityName":"12641","entityCode":"jjiuu","entityType":2,"description":"","relationCode":"23ewrf","relationName":"efrgr","organizationId":"9ca68a1d-8084-4664-a2b0-c81956e530d3","twinCode":"DT_dabaozi"}
             */
            APIResponse addOrgEntityResponse = updateOrganizationEntity(request);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), addOrgEntityResponse.getCode())) {
                throw new GlobalException(addOrgEntityResponse.getMsg());
            }
            JSONObject addOrgEntityResponseObj = (JSONObject) addOrgEntityResponse.getData();
            // [{"message":"e6eb9a5a-126d-46a7-a126-967d6fe8b951","status":true}]
            JSONArray jsonArray = addOrgEntityResponseObj.getJSONArray("data");
            if (jsonArray != null && !jsonArray.isEmpty()) {
                JSONObject jsonObject = (JSONObject) jsonArray.get(0);
                if (jsonObject.containsKey("status")) {
                    if (!jsonObject.getBoolean("status")) {
                        throw new GlobalException(jsonObject.getString("message"));
                    }
                }
            }

            //2.重新构建孪生体
            APIResponse<TwinningDefinition> twinningDefinitionResp = modelInformationService.getModelInformationDefinitionDetailById(request.getTwinId());
            if (ResponseCode.SUCCESS.getCode().equals(twinningDefinitionResp.getCode())) {
                TwinningDefinition twinningDefinition = twinningDefinitionResp.getData();
                if (OriginType.UserDef.equals(twinningDefinition.getOriginType())) {
                    APIResponse<Object> respRelease = modelInformationService.release(request.getTwinId());
                    if (!ResponseCode.SUCCESS.getCode().equals(respRelease.getCode())) {
                        throw new GlobalException(respRelease.getMsg());
                    }
                }
            }
            /**
             * 3.更新实体别名
             * {"alias":[{"id":"","alias":"dsa"},{"id":"","alias":"dsa2"}],"entityCode":"jjiuu","entityName":"12641","entityId":"d0be627e-3b61-4d34-b729-d343426fa053"}
             */
            if (CollUtil.isNotEmpty(request.getAlias())) {
                EntityAlias entityAlias = new EntityAlias();
                entityAlias.setEntityId(request.getEntityId());
                entityAlias.setEntityCode(request.getEntityCode());
                entityAlias.setEntityName(request.getEntityName());
                entityAlias.setAlias(request.getAlias());
                APIResponse saveEntityAliasResponse = this.saveEntityAlias(entityAlias);
                if (!Objects.equals(ResponseCode.SUCCESS.getCode(), saveEntityAliasResponse.getCode())) {
                    throw new GlobalException(saveEntityAliasResponse.getMsg());
                }
            }
        } catch (Exception e) {
            log.error("更新实体异常,e={}", e);
        }
        return APIResponse.success();
    }

    /**
     * 新增实体
     * @param request
     * @param relationCode
     * @return
     */
    public APIResponse saveModelRelation(EntityAndRelationAddVo request, String relationCode) {
        //1.自动给组织孪生体和当前孪生体添加包含关系
        ModelRelationInsertVo modelRelationInsertVo = new ModelRelationInsertVo();
        modelRelationInsertVo.setCode(relationCode);
        modelRelationInsertVo.setName("包含");
        modelRelationInsertVo.setModelId(request.getModelId());
        modelRelationInsertVo.setModelCode(request.getModelCode());
        modelRelationInsertVo.setModelName(request.getModelName());
        modelRelationInsertVo.setRelationId(request.getTwinId());
        modelRelationInsertVo.setRelationCode(request.getTwinCode());
        modelRelationInsertVo.setRelationName(request.getTwinName());
        //一对多关系
        modelRelationInsertVo.setLinkType(LinkType.O2M);
        modelRelationInsertVo.setRelationType(RelationshipType.ASSOCIATION);
        //检查组织孪生体和当前孪生体是否已创建“包含”关系
        List<ModelRelation> modelRelationList = modelRelationMapper.checkRelation(modelRelationInsertVo);
        if (CollUtil.isEmpty(modelRelationList)) {
            APIResponse addModelRelationResponse = this.saveOrUpdateModelRelation(modelRelationInsertVo);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), addModelRelationResponse.getCode())) {
                return APIResponse.failure(-1, "添加实体时创建其和组织孪生体关系失败！");
            }
        } else {
            //如果之前组织孪生体和当前孪生体已建立过关系则取出直接用
            relationCode = modelRelationList.get(0).getCode();
        }
        return APIResponse.success(relationCode);
    }

    @Override
    public APIResponse manageCenterAddEntity(String abilityCode, String organizationIds, String entityIds, int entityType, String twinCode) {

        LambdaQueryWrapper<ModelInformation> modelMapper = new LambdaQueryWrapper<>();
        modelMapper.eq(ModelInformation::getCode, "DT_organization");
        ModelInformation modelInfo = informationService.getOne(modelMapper);
        if (modelInfo == null) {
            return APIResponse.failure(-1, "组织 孪生体模型不存在！");
        }
        EntityAndRelationAddVo vo = new EntityAndRelationAddVo();
        vo.setModelId(modelInfo.getId());
        vo.setModelCode(modelInfo.getCode());
        vo.setModelName(modelInfo.getName());

        modelMapper.clear();
        modelMapper.eq(ModelInformation::getCode, twinCode);
        ModelInformation modelTwin = informationService.getOne(modelMapper);
        if (modelTwin == null) {
            return APIResponse.failure(-1, twinCode + " 孪生体模型不存在！");
        }
        vo.setTwinId(modelTwin.getId());
        vo.setTwinCode(modelTwin.getCode());
        vo.setTwinName(modelTwin.getName());

        // 孪生体与组织关系
        String relationCode = null;
        String relationName = null;
//        if(entityType == 2){
//            relationName = "包含";
//            relationCode = modelRelation(vo, vo.getTwinCode());
//        }

        String[] entityIdArray = entityIds.split(",");
        for (String entityId : entityIdArray) {
            // 添加实体关系数据
            String url = gatewayURL + "/instanceTwin/manageCenterAddEntity?abilityCode=" + abilityCode + "&organizationIds=" + organizationIds + "&entityIds=" + entityId + "&entityType=" + entityType + "&relationCode=" + relationCode + "&relationName=" + relationName;
            String resultStr = HttpUtil.get(url);
            JSONObject jsonObject = JSON.parseObject(resultStr);
            if (jsonObject.getIntValue("code") != 100000) {
                return APIResponse.failure(-1, jsonObject.getString("msg"));
            }
        }
        return APIResponse.success();
    }

    @Override
    public IPage<ModelRelationVo2> listAllChildrenRelation(String parentId, String search, int current, int size) {

        List<ModelInformation> models = this.modelInformationService.listAllChildren(null, parentId, null);
        if (CollectionUtils.isEmpty(models)) {
            return new Page<>();
        }

        Set<String> modelCodes = models.stream().map(ModelInformation::getCode).filter(StringUtils::hasText)
                .collect(Collectors.toSet());

        List<ModelRelation> relations = this.list(new Page<>(current, size), new LambdaQueryWrapper<ModelRelation>()
                .in(ModelRelation::getModelCode, modelCodes)
                .or()
                .in(ModelRelation::getRelationCode, modelCodes));
        if (CollectionUtils.isEmpty(relations)) {
            return new Page<>();
        }

        ModelRelationVo2 vo;
        List<ModelRelationVo2> list = new ArrayList<>(relations.size());
        for (ModelRelation relation : relations) {
            vo = new ModelRelationVo2();
            BeanUtils.copyProperties(relation, vo);
            list.add(vo);
        }
        List<ModelRelationVo2> retList = new ArrayList<>();
        // 过滤
        if (StrUtil.isNotEmpty(search)) {
            for (ModelRelationVo2 ele : list) {
                if ((StrUtil.isNotEmpty(ele.getModelName()) && ele.getModelName().contains(search)) ||
                        (StrUtil.isNotEmpty(ele.getRelationName()) && ele.getRelationName().contains(search)) ||
                        (StrUtil.isNotEmpty(ele.getName()) && ele.getName().contains(search))) {
                    retList.add(ele);
                }
            }
        } else {
            retList = list;
        }

        return PageUtils.pageList(retList, (long) current, (long) size);
    }

    @Override
    public List<ModelRelationVo2> listRelationByStartEnd(String modelId, String relationId) {
        if (!StringUtils.hasText(modelId) || !StringUtils.hasText(relationId)) {
            throw new GlobalException("参数不能为空！");
        }

        List<ModelRelation> relations = this.list(new LambdaQueryWrapper<ModelRelation>()
                .eq(ModelRelation::getModelId, modelId)
                .eq(ModelRelation::getRelationId, relationId)
                .or()
                .eq(ModelRelation::getModelId, relationId)
                .eq(ModelRelation::getRelationId, modelId));

        ModelRelationVo2 vo;
        List<ModelRelationVo2> list = new ArrayList<>(relations.size());
        for (ModelRelation relation : relations) {
            vo = new ModelRelationVo2();
            BeanUtils.copyProperties(relation, vo);
            list.add(vo);
        }

        return list;
    }


    public String modelRelation(EntityAndRelationAddVo vo, String twinCode) {
        //默认的关系code：BH_孪生体名称全拼_两位随机数光宇
        String relationCode = "REF_BH_" + twinCode;
        //1.创建组织孪生体和当前孪生体的“包含”关系
        APIResponse saveModelRelationResponse = saveModelRelation(vo, relationCode);
        if (!Objects.equals(ResponseCode.SUCCESS.getCode(), saveModelRelationResponse.getCode())) {
            //return APIResponse.failure(-1, saveModelRelationResponse.getMsg());
            throw new GlobalException(saveModelRelationResponse.getMsg());
        }
        //如果之前组织孪生体和当前孪生体已建立过关系则取出直接用
        relationCode = String.valueOf(saveModelRelationResponse.getData());

        //2.重新构建孪生体
        APIResponse<Object> respRelease = modelInformationService.release(vo.getModelId());
        if (!ResponseCode.SUCCESS.getCode().equals(respRelease.getCode())) {
            throw new GlobalException(respRelease.getMsg());
        }
        return relationCode;
    }

    /**
     * 更新实体
     * @param request
     * @return
     */
    public APIResponse updateOrganizationEntity(EntityAndRelationAddVo request) {
        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("abilityCode", request.getAbilityCode());
        requestMap.put("description", request.getDescription());
        requestMap.put("entityId", request.getEntityId());
        requestMap.put("entityCode", request.getEntityCode());
        requestMap.put("entityName", request.getEntityName());
        requestMap.put("entityType", request.getEntityType());
        requestMap.put("organizationId", request.getOrganizationId());
        requestMap.put("relationCode", request.getRelationCode());
        requestMap.put("relationName", request.getRelationName());
        requestMap.put("twinCode", request.getTwinCode());
        if (StrUtil.isNotEmpty(request.getSettingInfo())) {
            requestMap.put("settingInfo", request.getSettingInfo());
        }
        if (StrUtil.isNotEmpty(request.getUserId())) {
            requestMap.put("userId", request.getUserId());
        }
        if (StrUtil.isNotEmpty(request.getUserName())) {
            requestMap.put("userName", request.getUserName());
        }

        //2.通过网关创建实体
        String url;
        if (StrUtil.isEmpty(request.getSettingInfo())) {
            url = gatewayURL + "/gateway/resource/DigitalTwinEntityService/service/updateOrganizationEntity";
        } else {
            requestMap.put("settingInfo", request.getSettingInfo());
            url = gatewayURL + "/gateway/" + request.getAbilityCode() + "/twin/" + request.getTwinCode() + "/entity/" + request.getEntityCode() + "/service/updateOrganizationEntity";
        }
        String resultStr = HttpUtil.post(url, com.alibaba.fastjson2.JSON.toJSONString(requestMap));
        log.info("updateOrganizationEntity resultStr = {}", resultStr);
        JSONObject gatewayResultJsonObj = JSON.parseObject(resultStr);
        if (gatewayResultJsonObj != null && gatewayResultJsonObj.containsKey("code") && gatewayResultJsonObj.get("code").equals(0)) {
            return APIResponse.success(gatewayResultJsonObj.get("data"));
        } else {
            return APIResponse.failure(-1, "通过网关调用引擎更新实体失败,原因：" + gatewayResultJsonObj);
        }
    }

    public APIResponse addOrganizationEntity(EntityAndRelationAddVo request) {
        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("entityName", request.getEntityName());
        requestMap.put("entityCode", request.getEntityCode());
        requestMap.put("description", request.getDescription());
        requestMap.put("organizationId", request.getOrganizationId());
        requestMap.put("relationOrigin", "2");
        requestMap.put("relationCode", "REF_org_include_entity");
        requestMap.put("relationName", "包含");
        requestMap.put("twinCode", request.getTwinCode());
        requestMap.put("twinName", request.getTwinName());
        requestMap.put("abilityCode", request.getAbilityCode());
        requestMap.put("entityType", "2");
        if (StrUtil.isNotEmpty(request.getSettingInfo())) {
            requestMap.put("settingInfo", request.getSettingInfo());
        }
        if (StrUtil.isNotEmpty(request.getUserId())) {
            requestMap.put("userId", request.getUserId());
        }
        if (StrUtil.isNotEmpty(request.getUserName())) {
            requestMap.put("userName", request.getUserName());
        }

        //2.通过网关创建实体
        String url;
        if ((request.getClientType() != null && request.getClientType() == 1) || StrUtil.isNotEmpty(request.getSettingInfo())) {
            if (StrUtil.isNotEmpty(request.getSettingInfo())) {
                requestMap.put("settingInfo", request.getSettingInfo());
            }
            url = gatewayURL + "/gateway/" + request.getAbilityCode() + "/twin/" + request.getTwinCode() + "/entity/" + request.getEntityCode() + "/service/addOrganizationEntity";
        } else {
            url = gatewayURL + "/gateway/resource/DigitalTwinEntityService/service/addOrganizationEntity";
        }

        String resultStr = HttpUtil.post(url, com.alibaba.fastjson2.JSON.toJSONString(requestMap));
        log.info("addOrganizationEntity resultStr = {}", resultStr);
        JSONObject gatewayResultJsonObj = JSON.parseObject(resultStr);
        if (gatewayResultJsonObj != null && gatewayResultJsonObj.containsKey("code") && gatewayResultJsonObj.get("code").equals(0)) {
            return APIResponse.success(gatewayResultJsonObj.get("data"));
        } else {
            return APIResponse.failure(-1, "通过网关调用引擎添加实体失败,原因：" + gatewayResultJsonObj);
        }
    }

    /**
     * 删除实体
     * @param entityId
     * @return
     */
    public APIResponse deleteEntity(String entityId) {
        //2.通过网关创建实体
        String url = gatewayURL + "/instanceTwin/deleteById?id=" + entityId;
        String resultStr = HttpUtil.get(url);
        JSONObject gatewayResultJsonObj = JSON.parseObject(resultStr);
        if (gatewayResultJsonObj != null && gatewayResultJsonObj.containsKey("code") && gatewayResultJsonObj.get("code").equals(0)) {
            return APIResponse.success(gatewayResultJsonObj.get("data"));
        } else {
            return APIResponse.failure(-1, "删除实体失败,原因：" + gatewayResultJsonObj);
        }
    }

    /**
     * 添加实体别名
     * @return
     */
    public APIResponse saveEntityAlias(EntityAlias entityAlias) {
        String url = gatewayURL + "/instanceTwin/saveEntityAlias";
        String resultStr = HttpUtil.post(url, JSON.toJSONString(entityAlias));
        JSONObject gatewayResultJsonObj = JSON.parseObject(resultStr);
        if (gatewayResultJsonObj != null && gatewayResultJsonObj.containsKey("code") && gatewayResultJsonObj.get("code").equals(100000)) {
            return APIResponse.success("添加实体别名成功！");
        } else {
            return APIResponse.failure(-1, String.valueOf(gatewayResultJsonObj.get("message")));
        }
    }
}
