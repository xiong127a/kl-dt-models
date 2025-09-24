package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.aspectmodel.entity.AspectModelInformation;
import com.zb.kl.busi.aspectmodel.entity.AspectModelType;
import com.zb.kl.busi.aspectmodel.service.IAspectModelInformationService;
import com.zb.kl.busi.aspectmodel.service.IAspectModelTypeService;
import com.zb.kl.busi.digital_thread.service.IExecutorService;
import com.zb.kl.busi.model.entity.*;
import com.zb.kl.busi.model.mapper.ModelInformationMapper;
import com.zb.kl.busi.model.service.*;
import com.zb.kl.busi.model.vo.ModelInformationVo;
import com.zb.kl.busi.model.vo.ModelServiceVo;
import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.service.ISchemaModelInformationService;
import com.zb.kl.busi.table.entity.TableModelInformation;
import com.zb.kl.busi.table.service.ITableModelInformationService;
import com.zb.kl.busi.twinArrange.service.RuleTextObjectService;
import com.zb.kl.busi.twinArrange.service.RuleTextService;
import com.zb.kl.client.BuilderAspectsClient;
import com.zb.kl.client.BuilderTwinningClient;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.config.MinioComponent;
import com.zb.kl.config.MinioConfig;
import com.zb.kl.enumerate.TwinningStatus;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.rule.RuleText;
import com.zb.kl.kldtcommons.rule.RuleTextObject;
import com.zb.kl.kldtcommons.utils.SnowflakeIdWorker;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.constants.ExtraInfos;
import com.zb.kl.util.ImageUtil;
import com.zb.kl.util.PageUtils;
import com.zb.kl.util.tree.Node;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MimeTypeUtils;

import jakarta.annotation.Resource;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 模型（孪生体、数字模型）表 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-26 11:15:32
 */
@Slf4j
@Service
@Transactional
public class ModelInformationServiceImpl extends ServiceImpl<ModelInformationMapper, ModelInformation> implements IModelInformationService {

    @Autowired
    private ObjectMapper objectMapper;
    @Resource
    private MinioComponent minioComponent;
    @Resource
    private MinioConfig minioConfig;
    @Resource
    private BuilderTwinningClient twinningClient;
    @Resource
    private BuilderAspectsClient aspectsClient;
    @Resource
    private IModelPropertyService propertyService;
    @Resource
    private IModelServiceService serviceService;
    @Resource
    private IModelServiceInfoService serviceInfoService;
    @Resource
    private IModelServiceSourceService serviceSourceService;
    @Resource
    private IModelRelationService relationService;
    @Resource
    private IModelRelationPropertyService relationPropertyService;
    @Resource
    private IModelEventService eventService;
    @Resource
    private IModelEventFieldService eventParamService;
    @Resource
    private IModelSubscriptionService subscriptionService;
    @Resource
    private RuleTextService ruleTextService;
    @Resource
    private RuleTextObjectService ruleTextObjectService;
    @Resource
    private IExecutorService executorService;
    @Resource
    private IModelTagService tagService;
    @Resource
    private IAspectModelTypeService aspectModelTypeService;
    @Resource
    private IModelPropertySettingService propertySettingService;
    @Resource
    private CommonInterface commonInterface;
    @Resource
    private IAspectModelInformationService aspectModelInformationService;
    @Resource
    private ISchemaModelInformationService schemaModelInformationService;
    @Resource
    private ITableModelInformationService tableModelInformationService;
    @Resource
    private ModelConfigurationServiceImpl configurationService;
    @Resource
    private IModelConfigurationItemService configurationItemService;

    private final SnowflakeIdWorker sfw = new SnowflakeIdWorker(0, 1);

    @Override
    public APIResponse<List<ModelInformation>> getModelInformationList(ModelInformation modelInformation) {
        APIResponse<List<ModelInformation>> response = new APIResponse<>();
        try {
            log.info("ModelInformationServiceImpl.getModelInformationList,模型（孪生体、数字模型）表查询列表的请求参数为:{}", JSONObject.toJSONString(modelInformation));
            List<ModelInformation> list = new ArrayList<>();
            if (ObjectUtil.isNotEmpty(modelInformation)) {
                Map<String, Object> map = objectMapper.convertValue(modelInformation, new TypeReference<>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response = APIResponse.success(list);
            }
            log.info("ModelInformationServiceImpl.getModelInformationList,模型（孪生体、数字模型）表查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ModelInformationServiceImpl.getModelInformationList,模型（孪生体、数字模型）表查询列表异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<IPage<ModelInformationVo>> getModelInformationPageList(String parentId, String search, long current, long size, String originType) {
        APIResponse<IPage<ModelInformationVo>> response = new APIResponse<>();
        try {
            log.info("ModelInformationServiceImpl.getModelInformationPageList,模型（孪生体、数字模型）表分页查询列表的请求参数为:{}，{}，{}", search, current, size);
//            List<ModelInformationVo> listBuiltinVo = new ArrayList<>();
//            JSONArray treeArr = twinningClient.twinningTree(parentId, 0, false);
//            if (treeArr != null && !treeArr.isEmpty()) {
//                for (int i = 0; i < treeArr.size(); i++) {
//                    JSONObject object = treeArr.getJSONObject(i);
//                    String code = object.getString("code");
//                    TwinningDefinition detail = twinningClient.detail(code);
//                    if (detail != null) {
//                        if (StrUtil.isNotEmpty(search) && !detail.getName().contains(search) && !detail.getCode().contains(search) && !detail.getDescription().contains(search)) {
//                            continue;
//                        }
//                        ModelInformation modelInformation = toModelInformation(detail);
//                        ModelInformationVo modelInformationVo = JSON.parseObject(JSON.toJSONString(modelInformation), ModelInformationVo.class);
//                        listBuiltinVo.add(modelInformationVo);
//                    }
//                }
//            }
            LambdaQueryWrapper<ModelInformation> wrapper = new LambdaQueryWrapper<>();
            if (StrUtil.isNotEmpty(search)) {
                wrapper.and(w -> {
                    w.like(ModelInformation::getName, search).or();
                    w.like(ModelInformation::getCode, search).or();
                    w.like(ModelInformation::getDescription, search);
                });
            }
            if (StrUtil.isNotEmpty(originType)) {
                wrapper.eq(ModelInformation::getOriginType, originType);
            }
            wrapper.eq(ModelInformation::getParentId, parentId);
            wrapper.orderByAsc(ModelInformation::getOrdinal);
            wrapper.orderByDesc(ModelInformation::getCreateTime);
            List<ModelInformation> list = this.list(wrapper);
            List<ModelInformationVo> listVo = new ArrayList<>();
            list.forEach(entity -> {
                ModelInformationVo vo = JSON.parseObject(JSON.toJSONString(entity), ModelInformationVo.class);
                ModelTag tag = new ModelTag();
                tag.setModelId(vo.getId());
                APIResponse<List<ModelTag>> modelTagList = tagService.getModelTagList(tag);
                vo.setTags(modelTagList.getData());
                listVo.add(vo);
            });
//            if (!listBuiltinVo.isEmpty()) {
//                listVo.addAll(0, listBuiltinVo);
//            }
            IPage<ModelInformationVo> page2 = PageUtils.pageList(listVo, current, size);
            List<ModelInformationVo> records = page2.getRecords();
            for (ModelInformationVo modelInformationVo : records) {
                APIResponse<TwinningDefinition> defResp = this.getModelInformationDefinitionDetailById(modelInformationVo.getId());
                if (ResponseCode.SUCCESS.getCode().equals(defResp.getCode())) {
                    TwinningDefinition def = defResp.getData();
                    if (def != null) {
                        modelInformationVo.setIsConf(def.getLineages().startsWith("DigitalTwin->AIAgent"));
                    }
                }
            }
            response = APIResponse.success(page2);
            log.info("ModelInformationServiceImpl.getModelInformationPageList,模型（孪生体、数字模型）表分页查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelInformationServiceImpl.getModelInformationPageList,模型（孪生体、数字模型）表分页查询列表的异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<TwinningDefinition> getModelInformationDefinitionDetailById(String id) {
        APIResponse<TwinningDefinition> response = new APIResponse<>();
        try {
            log.info("ModelInformationServiceImpl.getModelInformationBuildDetailById,模型（孪生体、数字模型）的构建定义详情的请求参数id为:{}", id);
            TwinningDefinition detail = twinningClient.detail(id);
            response = APIResponse.success(detail);
            log.info("ModelInformationServiceImpl.getModelInformationBuildDetailById,模型（孪生体、数字模型）的构建定义详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelInformationServiceImpl.getModelInformationBuildDetailById,模型（孪生体、数字模型）的构建定义详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, "获取模型定义详情失败！");
        }
        return response;
    }

    @Override
    public APIResponse<TwinningDefinition> getModelInformationDefinitionDetailByCode(String code) {
        APIResponse<TwinningDefinition> response = new APIResponse<>();
        try {
            log.info("ModelInformationServiceImpl.getModelInformationDefinitionDetailByCode,模型（孪生体、数字模型）的构建定义详情的请求参数code为:{}", code);
            TwinningDefinition detail = twinningClient.detailByCode(code);
            response = APIResponse.success(detail);
            log.info("ModelInformationServiceImpl.getModelInformationDefinitionDetailByCode,模型（孪生体、数字模型）的构建定义详情的请求参数code为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelInformationServiceImpl.getModelInformationDefinitionDetailByCode,模型（孪生体、数字模型）的构建定义详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, "获取模型定义详情失败！");
        }
        return response;
    }

    @Override
    public APIResponse<ModelInformationVo> getModelInformationDetailById(String id) {
        APIResponse<ModelInformationVo> response = new APIResponse<>();
        try {
            log.info("ModelInformationServiceImpl.getModelInformationDetailById,模型（孪生体、数字模型）表的详情的请求参数id为:{}", id);
            ModelInformationVo vo = new ModelInformationVo();
            ModelInformation modelInformation = new ModelInformation();
            if (StrUtil.isNotBlank(id)) {
                modelInformation = this.getById(id);
                if (modelInformation != null) {
                    vo = JSON.parseObject(JSON.toJSONString(modelInformation), ModelInformationVo.class);
                    ModelTag tag = new ModelTag();
                    tag.setModelId(vo.getId());
                    APIResponse<List<ModelTag>> modelTagList = tagService.getModelTagList(tag);
                    vo.setTags(modelTagList.getData());
                } else {
                    TwinningDefinition detail = twinningClient.detail(id);
                    if (detail != null) {
                        modelInformation = toModelInformation(detail);
                        vo = JSON.parseObject(JSON.toJSONString(modelInformation), ModelInformationVo.class);
                    }
                }
                APIResponse<TwinningDefinition> defResp = this.getModelInformationDefinitionDetailById(modelInformation.getId());
                if (ResponseCode.SUCCESS.getCode().equals(defResp.getCode())) {
                    TwinningDefinition def = defResp.getData();
                    if (def != null) {
                        vo.setIsConf(def.getLineages().startsWith("DigitalTwin->AIAgent"));
                    }
                }
            }
            response = APIResponse.success(vo);
            log.info("ModelInformationServiceImpl.getModelInformationDetailById,模型（孪生体、数字模型）表的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelInformationServiceImpl.getModelInformationDetailById,模型（孪生体、数字模型）表的详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse<Object> saveOrUpdateModelInformation(ModelInformationVo modelInformationVo) {
        APIResponse<Object> response = new APIResponse<>();
        try {
            log.info("ModelInformationServiceImpl.saveOrUpdateModelInformation,模型（孪生体、数字模型）表新增或者修改的请求参数为:{}", JSONObject.toJSONString(modelInformationVo));
            APIResponse<Object> checkResponse = checkModelInformation(modelInformationVo);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), checkResponse.getCode())) {
                return checkResponse;
            }
            //保存图片到MinIO
            ModelInformation modelInformation = new ModelInformation();
            if (StrUtil.isNotEmpty(modelInformationVo.getId())) {
                modelInformation = this.getById(modelInformationVo.getId());
                modelInformation.setName(modelInformationVo.getName());
                modelInformation.setCode(modelInformationVo.getCode());
                modelInformation.setDescription(modelInformationVo.getDescription());
                modelInformation.setParentId(modelInformationVo.getParentId());
                modelInformation.setStatus(TwinningStatus.SAVE.getCode() + "");
                modelInformation.setOrdinal(modelInformationVo.getOrdinal());
                modelInformation.setUpdaterId("");
                modelInformation.setUpdateTime(LocalDateTime.now());
                // 重新保存时删除MinIO图片
                minioComponent.removeObject(minioConfig.getBucketName(), modelInformation.getIcon());
            } else {
                modelInformation.setId(IdUtil.simpleUUID());
                modelInformation.setName(modelInformationVo.getName());
                modelInformation.setCode(modelInformationVo.getCode());
                modelInformation.setDescription(modelInformationVo.getDescription());
                modelInformation.setParentId(modelInformationVo.getParentId());
                modelInformation.setStatus(TwinningStatus.SAVE.getCode() + "");
                modelInformation.setUrl(modelInformationVo.getUrl());
                modelInformation.setIcon(IdUtil.simpleUUID() + ".png");
                modelInformation.setOrdinal(modelInformationVo.getOrdinal());
                modelInformation.setModelType(ModelType.DigitalTwin.name());
                modelInformation.setOriginType(OriginType.UserDef.name());
                modelInformation.setDeleted(false);
                modelInformation.setCreatorId("");
                modelInformation.setUpdaterId("");
                modelInformation.setCreateTime(LocalDateTime.now());
                modelInformation.setUpdateTime(LocalDateTime.now());
            }
            String iconStr = modelInformationVo.getIconStr();
//            if (StrUtil.isEmpty(iconStr)) {
//                // 添加孪生体默认图片
//                iconStr = DefaultImageConst.DEFAULT_IMG_TWINNING;
//            }
            if (StrUtil.isNotEmpty(iconStr)) {
                if (StrUtil.isNotEmpty(modelInformation.getIcon())) {
                    // 重新保存时删除MinIO图片
                    minioComponent.removeObject(minioConfig.getBucketName(), modelInformation.getIcon());
                }
                minioComponent.putObject(minioConfig.getBucketName(), modelInformation.getIcon(), ImageUtil.toInputStream(iconStr), MimeTypeUtils.IMAGE_PNG_VALUE);
                String iconUrl = minioComponent.getObjectURL(minioConfig.getBucketName(), modelInformation.getIcon());
                modelInformation.setUrl(iconUrl);
            }
            // 保存标签（别名）
            List<ModelTag> tags = modelInformationVo.getTags();
            tagService.deleteByModelId(modelInformation.getId());
            if (tags != null && !tags.isEmpty()) {
                for (ModelTag tag : tags) {
                    if (StrUtil.isEmpty(tag.getName())) {
                        throw new GlobalException("孪生体别名为空，请补充！");
                    }
                    if (tag.getName().equals(modelInformation.getName())) {
                        throw new GlobalException(String.format("孪生体名称[%s]不能和别名[%s]相同，请调整！", modelInformation.getName(), tag.getName()));
                    }
                    tag.setModelId(modelInformation.getId());
                    APIResponse<Object> tagResp = tagService.saveOrUpdateModelTag(tag);
                    if (!ResponseCode.SUCCESS.getCode().equals(tagResp.getCode())) {
                        throw new GlobalException(tagResp.getMsg());
                    }
                }
            }
            boolean flag = this.saveOrUpdate(modelInformation);
            if (flag) {
                response = APIResponse.success(0, "成功!", modelInformation.getId());
            } else {
                response = APIResponse.failure(1, "失败!");
            }
            log.info("ModelInformationServiceImpl.saveOrUpdateModelInformation,模型（孪生体、数字模型）表新增或者修改的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelInformationServiceImpl.saveOrUpdateModelInformation,模型（孪生体、数字模型）表新增或者修改的异常:", e);
            throw new GlobalException(e.getMessage());
        }
        return response;
    }

    private APIResponse<Object> checkModelInformation(ModelInformationVo modelInformationVo) {
        // 检查parentId是否填写
        if (StrUtil.isEmpty(modelInformationVo.getParentId())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，上位孪生体[parentId]缺失！");
        }
        // 检查code是否填写
        if (StrUtil.isEmpty(modelInformationVo.getCode())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]缺失！");
        }
        if (StrUtil.isEmpty(modelInformationVo.getId())) {
            // 检查code是否重复
            LambdaQueryWrapper<ModelInformation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelInformation::getCode, modelInformationVo.getCode());
            List<ModelInformation> list = this.list(wrapper);
            if (!list.isEmpty()) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code:" + modelInformationVo.getCode() + "]已存在！");
            }
            // 检查名称是否重复
            LambdaQueryWrapper<ModelInformation> nameWrapper = new LambdaQueryWrapper<>();
            nameWrapper.eq(ModelInformation::getName, modelInformationVo.getName());
            List<ModelInformation> nameList = this.list(nameWrapper);
            if (StrUtil.isEmpty(modelInformationVo.getId()) && !nameList.isEmpty()) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，名称[name:" + modelInformationVo.getName() + "]已存在！");
            }
        } else {
            LambdaQueryWrapper<ModelInformation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelInformation::getId, modelInformationVo.getId());
            List<ModelInformation> list = this.list(wrapper);
            if (list.isEmpty()) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，该孪生体[id:" + modelInformationVo.getId() + "]不存在！");
            }
            // 检查code是否重复
            LambdaQueryWrapper<ModelInformation> codeWrapper = new LambdaQueryWrapper<>();
            codeWrapper.eq(ModelInformation::getCode, modelInformationVo.getCode());
            List<ModelInformation> codeList = this.list(codeWrapper);
            if (codeList.size() > 1) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code:" + modelInformationVo.getCode() + "]已存在！");
            }
            // 检查名称是否重复
            LambdaQueryWrapper<ModelInformation> nameWrapper = new LambdaQueryWrapper<>();
            nameWrapper.eq(ModelInformation::getName, modelInformationVo.getName());
            List<ModelInformation> nameList = this.list(nameWrapper);
            if (nameList.size() > 1) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，名称[name:" + modelInformationVo.getName() + "]已存在！");
            }
        }
        // 检查默认图片
//        if (StrUtil.isEmpty(modelInformationVo.getIconStr())) {
//            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，图片[iconStr]缺失！");
//        }
        return APIResponse.success();
    }

    @Override
    public APIResponse<List<String>> deleteModelInformation(String ids) {
        APIResponse<List<String>> response = APIResponse.failure(1, "删除失败!");
        try {
            log.info("ModelInformationServiceImpl.deleteModelInformation,模型（孪生体、数字模型）表删除的请求参数为:{}", ids);
            if (StrUtil.isNotBlank(ids)) {
                List<String> idList = StrUtil.split(ids, ",");
                // 需要删除属性、服务、订阅、事件、关系等，且需调用构建服务删除孪生体
                List<String> codeList = new ArrayList<>();
                for (String modelId : idList) {
                    if (StrUtil.isNotEmpty(modelId)) {
                        ModelInformation modelInformation = this.getById(modelId);
                        if (modelInformation == null) {
                            throw new GlobalException("当前模型id[" + modelId + "]不存在对应的孪生体模型！请检查！");
                        }
                        codeList.add(modelInformation.getCode());
                        // 删除模型属性
                        propertyService.deleteByModelId(modelId);
                        // 删除模型服务
                        serviceService.deleteByModelId(modelId);
                        // 删除模型关系
                        relationService.deleteByModelId(modelId);
                        // 删除模型事件
                        eventService.deleteByModelId(modelId);
                        // 删除模型订阅
                        subscriptionService.deleteByModelId(modelId);
                        // 删除模型标签（别名）
                        tagService.deleteByModelId(modelId);
                    }
                }

                // 调用构建服务删除
                for (String id : idList) {
                    APIResponse<Object> deleteResp = twinningClient.delete(id);
                    if (!ResponseCode.SUCCESS.getCode().equals(deleteResp.getCode())) {
                        throw new GlobalException(deleteResp.getMsg());
                    }
                }

                // 调用引擎接口删除可执行孪生体
                for (String code : codeList) {
                    executorService.destroyTwinServiceByTwinCode(code);
                }
                // 删除模型基本信息
                boolean flag = this.removeByIds(idList);
                if (flag) {
                    response = APIResponse.success(0, "删除成功!", idList);
                }
            }
            log.info("ModelInformationServiceImpl.deleteModelInformation,模型（孪生体、数字模型）表删除的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelInformationServiceImpl.deleteModelInformation,模型（孪生体、数字模型）表删除异常:{}", e.getMessage());
            throw new GlobalException(e.getMessage());
        }
        return response;
    }

    private List<Node> getTreeNode2(String id) {
        LambdaQueryWrapper<ModelInformation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelInformation::getParentId, id);
//        wrapper.orderByAsc(ModelInformation::getOrdinal);
//        wrapper.orderByAsc(ModelInformation::getOriginType);

        List<SFunction<ModelInformation, ?>> orderByFields = Arrays.asList(
                ModelInformation::getOrdinal,
                ModelInformation::getOriginType
        );
        wrapper.orderByAsc(true, orderByFields);
        wrapper.orderByDesc(ModelInformation::getCreateTime);

        List<ModelInformation> modelInformationList = this.list(wrapper);
        List<Node> nodeList = modelInformationList.stream().map(e -> Node.builder()
                .id(e.getId())
                .label(e.getName())
                .name(e.getName())
                .code(e.getCode())
                .parentNodeId(e.getParentId())
                .orderNum(e.getOrdinal())
                .checked(true)
                .originType(e.getOriginType())
                .build()).toList();
        for (Node node : nodeList) {
            List<Node> tempNodeList = getTreeNode2(node.getId());
            node.setChildren(tempNodeList);
        }
        return nodeList;
    }

    private List<Node> getTreeNodeList(String id) {
        List<Node> list = getTreeNode2(id);
        if(CollUtil.isEmpty(list)){
            return new ArrayList<>();
        }
        for (Node node : list) {
            if (OriginType.Builtin.name().equals(node.getOriginType()) || ModelType.DigitalTwin.name().equals(node.getCode())) {
                // 添加内置
                JSONArray array = twinningClient.twinningTree(node.getCode(), 0, true);
                List<Node> tmpNodeList = new ArrayList<>();
                toNode(tmpNodeList, array);
                List<Node> children = new ArrayList<>(node.getChildren());
                tmpNodeList.addAll(children);
                node.setChildren(tmpNodeList);
            }
        }
        return list;
    }

    @Override
    public APIResponse<List<Node>> getTreeNode(String id) {
        APIResponse<List<Node>> response = new APIResponse<>();
        try{
            log.info("ModelInformationServiceImpl.getTreeNode,孪生体管理的树形菜单加载的请求参数id为:{}", id);
//            if (StrUtil.isEmpty(id)) {
//                id = "c0771e783a83473c9d2bf1b627c9cc99";
//            }
            List<Node> list = getTreeNode2(id);
//            for (Node node : list) {
//                if (OriginType.Builtin.name().equals(node.getOriginType()) || ModelType.DigitalTwin.name().equals(node.getCode())) {
//                    // 添加内置
//                    JSONArray array = twinningClient.twinningTree(node.getCode(), 0, true);
//                    List<Node> tmpNodeList = new ArrayList<>();
//                    toNode(tmpNodeList, array);
//                    List<Node> children = new ArrayList<>(node.getChildren());
//                    tmpNodeList.addAll(children);
//                    node.setChildren(tmpNodeList);
//                }
//            }
            response = APIResponse.success(list);
            log.info("ModelInformationServiceImpl.getTreeNode,孪生体管理的树形菜单加载的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            response = APIResponse.failure(1, "失败！");
            log.error("ModelInformationServiceImpl.getTreeNode,孪生体管理的树形菜单加载异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<JSONObject> getOntologyTree(String id, String type) {
        APIResponse<JSONObject> response = new APIResponse<>();
        try {
            log.info("ModelInformationServiceImpl.getOntologyTree,孪生体管理的组织或者非组织树的加载的请求参数id为:{}，type为:{}", id, type);
            JSONObject jsonObject = new JSONObject();
            List<Node> resultList=new ArrayList<>();
            List<Node> list = getTreeNodeList(id);
            List<Node> result=list.stream()
                    .map(Node::getChildren)
                    .filter(Objects::nonNull)
                    .flatMap(List::stream)
                    .collect(Collectors.toList());
            switch (type){
                case "org":
                    Optional<Node> first = result.stream()
                            .filter(k -> "DT_organization".equals(k.getCode()))
                            .findFirst();
                    first.ifPresent(resultList::add);
                    jsonObject.put("org",resultList);
                    jsonObject.put("other",new ArrayList<>());
                    break;
                case "other":
                    resultList.addAll(result.stream()
                            .filter(k->!"DT_organization".equals(k.getCode()))
                            .toList());
                    jsonObject.put("org",new ArrayList<>());
                    jsonObject.put("other",resultList);
                    break;
                case "all":
                    Optional<Node> optional = result.stream()
                            .filter(k -> "DT_organization".equals(k.getCode()))
                            .findFirst();
                    optional.ifPresent(resultList::add);
                    List<Node> otherList = result.stream()
                            .filter(k -> !"DT_organization".equals(k.getCode()))
                            .toList();
                    jsonObject.put("org",resultList);
                    jsonObject.put("other",otherList);
                    break;
                default:
                    Optional<Node> firstNode = result.stream()
                            .filter(k -> "DT_organization".equals(k.getCode()))
                            .findFirst();
                    firstNode.ifPresent(resultList::add);
                    jsonObject.put("org",resultList);
                    jsonObject.put("other",new ArrayList<>());
                    break;
            }
            response = APIResponse.success(jsonObject);
            log.info("ModelInformationServiceImpl.getOntologyTree,孪生体管理的组织或者非组织树的加载的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            response = APIResponse.failure(1, "失败！");
            log.error("ModelInformationServiceImpl.getOntologyTree,孪生体管理的组织或者非组织树加载异常:", e);
        }
        return response;
    }


    public static void main(String[] args) {
        String s = "[\n" +
                "    {\n" +
                "      \"originType\": \"Builtin\",\n" +
                "      \"code\": \"通用智能体\",\n" +
                "      \"children\": [\n" +
                "        {\n" +
                "          \"originType\": \"Builtin\",\n" +
                "          \"code\": \"MagicAIAgent\",\n" +
                "          \"name\": \"MagicAIAgent\",\n" +
                "          \"description\": \"MagicAIAgent\",\n" +
                "          \"label\": \"MagicAIAgent\",\n" +
                "          \"id\": \"MagicAIAgent\",\n" +
                "          \"parentId\": \"通用智能体\"\n" +
                "        }\n" +
                "      ],\n" +
                "      \"name\": \"通用智能体\",\n" +
                "      \"description\": \"通用智能体\",\n" +
                "      \"label\": \"通用智能体\",\n" +
                "      \"id\": \"通用智能体\",\n" +
                "      \"parentId\": \"DigitalTwin\"\n" +
                "    }\n" +
                "  ]";
        JSONArray array = JSON.parseArray(s);
        List<Node> nodeList = new ArrayList<>();
        new ModelInformationServiceImpl().toNode(nodeList, array);
        System.out.println(JSON.toJSONString(nodeList, true));
    }

    private void toNode(List<Node> nodeList, JSONArray array) {
        if (array == null || array.isEmpty()) {
            return;
        }
        for (Object o : array) {
            JSONObject jsonObject = (JSONObject) o;
            Node childNode = Node.builder()
                    .id(jsonObject.getString("id"))
                    .label(jsonObject.getString("name"))
                    .name(jsonObject.getString("name"))
                    .code(jsonObject.getString("code"))
                    .parentNodeId(jsonObject.getString("parentId"))
                    .originType(jsonObject.getString("originType"))
                    .orderNum(-1).build();
            JSONArray childrenArr = jsonObject.getJSONArray("children");
            if (childNode.getChildren() == null) {
                childNode.setChildren(new ArrayList<>());
            }
            if (childrenArr != null) {
                toNode(childNode.getChildren(), childrenArr);
            }
            if (OriginType.Builtin.name().equals(childNode.getOriginType())) {
                List<Node> treeNode2 = getTreeNode2(childNode.getId());
                if (treeNode2 != null) {
                    childNode.getChildren().addAll(treeNode2);
                }
            }
            nodeList.add(childNode);
        }
    }

    @Override
    public APIResponse<Object> release(String id) {
        // ---孪生体模型发布---
        log.info("ModelInformationServiceImpl.release:孪生体模型发布:id:{}", id);
        if (StrUtil.isEmpty(id)) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "[发布失败] 模型id不能为空！");
        }
        if (ModelType.DigitalTwin.name().equals(id)) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "[发布失败] 根模型（DigitalTwin）不能发布！");
        }
        TwinningDefinition definition = this.definition(id);
        if (definition == null) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "[发布失败] 当前模型（或其父）不存在！");
        }
        String modelJson = JSON.toJSONString(definition, SerializerFeature.DisableCircularReferenceDetect);
        log.info("ModelInformationServiceImpl.release:孪生体模型完整定义发布:modelJson:{}", modelJson);
        APIResponse<Object> releaseResp = twinningClient.release(modelJson);
        String version = null;
        if (!ResponseCode.SUCCESS.getCode().equals(releaseResp.getCode())) {
            String msg = "The parent twin does not exist!";
            if (msg.equals(releaseResp.getMsg())) {
                releaseResp.setMsg("[发布失败] 该孪生体的父孪生体未发布！请先发布父孪生体！");
            }
            return releaseResp;
        }
        version = (String) releaseResp.getData();
        log.info("ModelInformationServiceImpl.release:孪生体模型发布结果:version:{}", version);
        return APIResponse.success(version);
    }

    public TwinningDefinition definitionGen(String code) {
        LambdaQueryWrapper<ModelInformation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelInformation::getCode, code);
        List<ModelInformation> list = this.list(wrapper);
        if (list.size() != 1) {
            log.error("孪生体生成原始定义时code不唯一（重复）！");
            return null;
        }
        ModelInformation modelInformation = list.get(0);
        return definition(modelInformation.getId());
    }

    public JSONObject definitionGenOriginalByCode(String code) {
        LambdaQueryWrapper<ModelInformation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelInformation::getCode, code);
        ModelInformation m = this.getOne(wrapper);
        return m == null ? null : definitionGenOriginal(m.getId());
    }

    public JSONObject definitionGenOriginal(String id) {
        // ---孪生体模型发布---
        log.info("ModelInformationServiceImpl.definitionGenOriginal:孪生体模型原始定义:id:{}", id);
        JSONObject modelObj = new JSONObject();
        // 孪生体模型基础信息
        ModelInformation modelInformation = this.getById(id);
        if (modelInformation == null) {
            return null;
        }
        String modelInformationStr = JSON.toJSONString(modelInformation);
        ModelInformation tempModelInformation = JSON.parseObject(modelInformationStr, ModelInformation.class);
        // 把导出的孪生体模型的父id变更为父code（导入时使用）
        if (StrUtil.isNotEmpty(tempModelInformation.getParentId())) {
            ModelInformation parentModelInformation = this.getById(tempModelInformation.getParentId());
            tempModelInformation.setParentId(parentModelInformation.getCode());
        }
        // 模型基础信息
        modelObj.put("base", tempModelInformation);

        // 孪生体模型属性、孪生体模型属性绑定
        List<ModelProperty> propertyList = propertyService.listByModelId(modelInformation.getId());
        String propertyListStr = JSON.toJSONString(propertyList);
        List<ModelProperty> tempPropertyList = JSON.parseArray(propertyListStr, ModelProperty.class);
        tempPropertyList.forEach(e -> {
            /* 把分类id换成对应的name，数字模型id换成对应的code（在解析的时候需要替换成新的分类id或数字模型id） */
            if (StrUtil.isNotEmpty(e.getCategoryId())) {
                AspectModelType aspectModelType = aspectModelTypeService.getById(e.getCategoryId());
                e.setCategoryId(aspectModelType.getName());
            }
            if (StrUtil.isNotEmpty(e.getAspectId())) {
                if (AspectType.DATA_SCHEMA.getName().equals(e.getAspectType())) {
                    SchemaModelInformation modelInfo = schemaModelInformationService.getById(e.getAspectId());
                    e.setAspectId(modelInfo.getCode());
                } else if (AspectType.DATA_TABLE.getName().equals(e.getAspectType())) {
                    TableModelInformation modelInfo = tableModelInformationService.getById(e.getAspectId());
                    e.setAspectId(modelInfo.getCode());
                } else {
                    AspectModelInformation modelInfo = aspectModelInformationService.getById(e.getAspectId());
                    e.setAspectId(modelInfo.getCode());
                }
            }
        });
        modelObj.put("properties", tempPropertyList);

        // 孪生体模型服务、孪生体模型服务实现
        List<ModelService> modelServiceList = serviceService.listByModelId(modelInformation.getId());
        JSONArray serviceArr = new JSONArray();
        for (ModelService modelService : modelServiceList) {
            // 服务
            JSONObject serviceObj = new JSONObject();
            serviceObj.put("base", modelService);
            // 参数
            List<ModelServiceInfo> modelServiceInfoList = serviceInfoService.listByServiceId(modelService.getId());
            serviceObj.put("params", modelServiceInfoList);
            // 规则文本
            List<RuleText> ruleTextList = ruleTextService.listByServiceId(modelService.getId());
            serviceObj.put("ruleText", ruleTextList);
            // 规则文本对象
            List<RuleTextObject> ruleTextObjectList = ruleTextObjectService.listByServiceId(modelService.getId());
            serviceObj.put("ruleTextObject", ruleTextObjectList);
            serviceArr.add(serviceObj);
        }
        modelObj.put("services", serviceArr);

        // 孪生体模型关系
        List<ModelRelation> relationList = relationService.listByModelId(modelInformation.getId());
        JSONArray relationArr = new JSONArray();
        for (ModelRelation modelRelation : relationList) {
            // 关系
            JSONObject relationObj = new JSONObject();
            relationObj.put("base", modelRelation);
            // 关系属性
            List<ModelRelationProperty> modelRelationPropertyList = relationPropertyService.listByRelationId(modelRelation.getId(), true);
            relationObj.put("properties", modelRelationPropertyList);
            relationArr.add(relationObj);
        }
        modelObj.put("relations", relationArr);

        // 孪生体模型事件
        List<ModelEvent> modelEventList = eventService.listByModelId(modelInformation.getId());
        JSONArray eventArr = new JSONArray();
        for (ModelEvent modelEvent : modelEventList) {
            JSONObject eventObj = new JSONObject();
            eventObj.put("base", modelEvent);
            // 事件字段
            List<ModelEventField> eventParamList = eventParamService.listByEventId(modelEvent.getId());
            eventObj.put("fields", eventParamList);
            eventArr.add(eventObj);
        }
        modelObj.put("events", eventArr);

        // 孪生体模型订阅
        List<ModelSubscription> modelSubscriptionList = subscriptionService.listByModelId(modelInformation.getId());
        modelObj.put("subscriptions", modelSubscriptionList);

        return modelObj;
    }

    private ModelBaseEntity privatization(ModelBaseEntity modelBaseEntity) {
        if (StrUtil.isNotEmpty(modelBaseEntity.getCreatorId())) {
            modelBaseEntity.setCreatorId(commonInterface.getUserId());
        }
        if (StrUtil.isNotEmpty(modelBaseEntity.getUpdaterId())) {
            modelBaseEntity.setUpdaterId(commonInterface.getUserId());
        }
        if (modelBaseEntity.getCreateTime() != null) {
            modelBaseEntity.setCreateTime(LocalDateTime.now());
        }
        if (modelBaseEntity.getUpdateTime() != null) {
            modelBaseEntity.setUpdateTime(LocalDateTime.now());
        }
        return modelBaseEntity;
    }

    /**
     * 自定义的原始模型定义的解析方法
     *
     * @param modelContent 自定义的原始模型定义
     * @return 模型
     */
    public ModelInformation definitionGenOriginalResolve(String modelContent) {
        // ---解析自定义的原始模型定义---
        log.info("ModelInformationServiceImpl.definitionGenOriginalResolve:孪生体模型内容::modelContent::{}", modelContent);
        JSONObject customDefinitionObj = JSON.parseObject(modelContent);
        JSONObject baseObj = customDefinitionObj.getJSONObject("base");
        ModelInformation tempModelInformation = baseObj.toJavaObject(ModelInformation.class);
        JSONObject originalDefObj = this.definitionGenOriginalByCode(tempModelInformation.getCode());
        if (originalDefObj == null) {
            // 保存模型主体
//            String tempModelId = IdUtil.simpleUUID();
            tempModelInformation.setCreateTime(LocalDateTime.now());
            tempModelInformation.setUpdateTime(LocalDateTime.now());
//            tempModelInformation.setId(tempModelId);
            // 孪生体父id（此处parentId属性内存的是父code）替换成新添加的(父孪生体模型导入时会添加)或已有的父孪生体模型id
            if (StrUtil.isNotEmpty(tempModelInformation.getParentId())) {
                LambdaQueryWrapper<ModelInformation> modelWrapper = new LambdaQueryWrapper<>();
                modelWrapper.eq(ModelInformation::getCode, tempModelInformation.getParentId());
                List<ModelInformation> parentModelList = this.list(modelWrapper);
                if (!parentModelList.isEmpty()) {
                    tempModelInformation.setParentId(parentModelList.get(0).getId());
                }
            }
            this.save(tempModelInformation);
            // 保存模型属性
            JSONArray propertiesArr = customDefinitionObj.getJSONArray("properties");
            List<ModelProperty> tempModelProperty = propertiesArr.toJavaList(ModelProperty.class);
            tempModelProperty.forEach(e -> {
                ModelProperty modelProperty = (ModelProperty) privatization(e);
//                modelProperty.setModelId(tempModelId);

                /* 把分类id（categoryId）属性里面存的分类name替换成新添加的(数字模型导入时会添加)或已有的分类id */
                if (StrUtil.isNotEmpty(modelProperty.getCategoryId())) {
                    LambdaQueryWrapper<AspectModelType> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(AspectModelType::getName, modelProperty.getCategoryId());
                    wrapper.eq(AspectModelType::getAspectModelType, modelProperty.getAspectType());
                    List<AspectModelType> aspectModelTypeList = aspectModelTypeService.list(wrapper);
                    AspectModelType realAspectModelType = null;
                    if (!aspectModelTypeList.isEmpty()) {
                        realAspectModelType = aspectModelTypeList.get(0);
                        modelProperty.setCategoryId(realAspectModelType.getId());
                    }
                }
                /* 把数字模型id（aspectId）属性里面存的code替换成新添加的或已有的数字模型id */
                if (StrUtil.isNotEmpty(modelProperty.getAspectId())) {
                    if (AspectType.DATA_SCHEMA.getName().equals(modelProperty.getAspectType())) {
                        LambdaQueryWrapper<SchemaModelInformation> wrapper = new LambdaQueryWrapper<>();
                        wrapper.eq(SchemaModelInformation::getCode, modelProperty.getAspectId());
                        List<SchemaModelInformation> list = schemaModelInformationService.list(wrapper);
                        if (!list.isEmpty()) {
                            modelProperty.setAspectId(list.get(0).getId());
                        }
                    } else if (AspectType.DATA_TABLE.getName().equals(modelProperty.getAspectType())) {
                        LambdaQueryWrapper<TableModelInformation> wrapper = new LambdaQueryWrapper<>();
                        wrapper.eq(TableModelInformation::getCode, modelProperty.getAspectId());
                        List<TableModelInformation> list = tableModelInformationService.list(wrapper);
                        if (!list.isEmpty()) {
                            modelProperty.setAspectId(list.get(0).getId());
                        }
                    } else {
                        LambdaQueryWrapper<AspectModelInformation> wrapper = new LambdaQueryWrapper<>();
                        wrapper.eq(AspectModelInformation::getCode, modelProperty.getAspectId());
                        List<AspectModelInformation> list = aspectModelInformationService.list(wrapper);
                        if (!list.isEmpty()) {
                            modelProperty.setAspectId(list.get(0).getId());
                        }
                    }
                }
                propertyService.save(modelProperty);
            });
            // 保存模型服务
            JSONArray servicesArr = customDefinitionObj.getJSONArray("services");
            for (int i = 0; i < servicesArr.size(); i++) {
                JSONObject eleObj = servicesArr.getJSONObject(i);
                // 服务
                JSONObject serviceObj = eleObj.getJSONObject("base");
                ModelService tempModelService = serviceObj.toJavaObject(ModelService.class);
//                String tempServiceId = IdUtil.simpleUUID();
                ModelService modelService = (ModelService) privatization(tempModelService);
//                modelService.setId(tempServiceId);
//                modelService.setModelId(tempModelId);
                serviceService.save(modelService);
                // 参数
                JSONArray serviceParamsArr = eleObj.getJSONArray("params");
                List<ModelServiceInfo> tempModelServiceParamList = serviceParamsArr.toJavaList(ModelServiceInfo.class);
                tempModelServiceParamList.forEach(e -> {
//                    e.setId(IdUtil.simpleUUID());
                    e.setCreatorId(commonInterface.getUserId());
                    e.setUpdaterId(commonInterface.getUserId());
                    e.setCreateTime(LocalDateTime.now());
                    e.setUpdateTime(LocalDateTime.now());
//                    e.setServiceId(tempServiceId);
                    serviceInfoService.save(e);
                });
                // 规则
                JSONArray ruleTextArr = eleObj.getJSONArray("ruleText");
                List<RuleText> tempRuleTextList = ruleTextArr.toJavaList(RuleText.class);
                tempRuleTextList.forEach(e -> {
                    Date currDate = new Date();
                    e.setCreateTime(currDate);
                    e.setUpdateTime(currDate);
//                    e.setServiceId(tempServiceId);
                    ruleTextService.save(e);
                });
                JSONArray ruleTextObjectArr = eleObj.getJSONArray("ruleTextObject");
                List<RuleTextObject> tempRuleTextObjectList = ruleTextObjectArr.toJavaList(RuleTextObject.class);
                tempRuleTextObjectList.forEach(e -> {
                    Date currDate = new Date();
                    e.setCreateTime(currDate);
                    e.setUpdateTime(currDate);
//                    e.setServiceId(tempServiceId);
                    ruleTextObjectService.save(e);
                });
            }
            // 保存模型订阅
            JSONArray subscriptionsArr = customDefinitionObj.getJSONArray("subscriptions");
            List<ModelSubscription> tempModelSubscriptionList = subscriptionsArr.toJavaList(ModelSubscription.class);
            tempModelSubscriptionList.forEach(e -> {
                ModelSubscription tempModelSubscription = (ModelSubscription) privatization(e);
//                tempModelSubscription.setModelId(tempModelId);
                subscriptionService.save(tempModelSubscription);
            });
            // 保存模型事件
            JSONArray eventsArr = customDefinitionObj.getJSONArray("events");
            for (int i = 0; i < eventsArr.size(); i++) {
                JSONObject eleObj = eventsArr.getJSONObject(i);
                JSONObject eventObj = eleObj.getJSONObject("base");
                ModelEvent tempModelEvent = eventObj.toJavaObject(ModelEvent.class);
                eventService.save((ModelEvent) privatization(tempModelEvent));
                JSONArray fieldsArr = eleObj.getJSONArray("fields");
                List<ModelEventField> tempModelEventFieldList = fieldsArr.toJavaList(ModelEventField.class);
                tempModelEventFieldList.forEach(e -> {
                    e.setCreatorId(commonInterface.getUserId());
                    e.setUpdaterId(commonInterface.getUserId());
                    e.setCreateTime(LocalDateTime.now());
                    e.setUpdateTime(LocalDateTime.now());
                    eventParamService.save(e);
                });
            }
            // 保存模型关系
            JSONArray relationsArr = customDefinitionObj.getJSONArray("relations");
            if (relationsArr != null) {
                for (int i = 0; i < relationsArr.size(); i++) {
                    JSONObject eleObj = relationsArr.getJSONObject(i);
                    JSONObject relationObj = eleObj.getJSONObject("base");
                    ModelRelation tempModelRelation = relationObj.toJavaObject(ModelRelation.class);
                    relationService.save(tempModelRelation);
                    JSONArray relationPropertyArr = eleObj.getJSONArray("properties");
                    List<ModelRelationProperty> tempModelRelationPropertyList = relationPropertyArr.toJavaList(ModelRelationProperty.class);
                    tempModelRelationPropertyList.forEach(e -> {
                        e.setCreatorId(commonInterface.getUserId());
                        e.setUpdaterId(commonInterface.getUserId());
                        e.setCreateTime(LocalDateTime.now());
                        e.setUpdateTime(LocalDateTime.now());
                        relationPropertyService.save(e);
                    });
                }
            }
        }
        return tempModelInformation;
    }

    public TwinningDefinition definition(String id) {
        // ---孪生体模型发布---
        log.info("ModelInformationServiceImpl.definition:孪生体模型定义:id:{}", id);
        TwinningDefinition definition = new TwinningDefinition();
        // 孪生体模型基础信息
        ModelInformation modelInformation = this.getById(id);
        if (modelInformation == null || ModelType.DigitalTwin.name().equals(modelInformation.getId())) {
            return null;
        }
        definition.setId(modelInformation.getId());
        definition.setName(modelInformation.getName());
        definition.setCode(modelInformation.getCode());
        definition.setDescription(modelInformation.getDescription());
        definition.setModelType(ModelType.DigitalTwin);
        definition.setOriginType(OriginType.valueOf(modelInformation.getOriginType()));
        definition.setIconUrl(modelInformation.getUrl());
        definition.setCreateTime(modelInformation.getCreateTime());
        definition.setUpdateTime(modelInformation.getUpdateTime());
        String parentId = modelInformation.getParentId();
        TwinningDefinition parentDefinition = twinningClient.detail(parentId);
        if (parentDefinition == null) {
            return null;
        }
        definition.setParentId(parentDefinition.getId());
        // 孪生体模型属性、孪生体模型属性绑定
        List<PropertyDefinition> propertyDefinitionList = new ArrayList<>();
        List<PropertyBindingDefinition> propertyBindingDefinitionList = new ArrayList<>();
        List<ModelProperty> propertyList = propertyService.listByModelId(modelInformation.getId());
        for (ModelProperty modelProperty : propertyList) {
            PropertyDefinition propertyDefinition = new PropertyDefinition();
            propertyDefinition.setId(modelProperty.getId());
            propertyDefinition.setName(modelProperty.getName());
            propertyDefinition.setCode(modelProperty.getCode());
            propertyDefinition.setDescription(modelProperty.getDescription());
            propertyDefinition.setCreateTime(modelProperty.getCreateTime());
            propertyDefinition.setUpdateTime(modelProperty.getUpdateTime());
            propertyDefinition.setSourceType(modelProperty.getSourceType());
            propertyDefinition.setSourceCode(modelProperty.getSourceCode());
            propertyDefinition.setSourceName(modelInformation.getName());
            propertyDefinition.setDataType(DataType.ASPECT.name());
            if (StrUtil.isNotEmpty(modelProperty.getExtraInfo())) {
                JSONObject extraObj = JSON.parseObject(modelProperty.getExtraInfo());
                Boolean isLogged = extraObj.getBoolean(ExtraInfos.EXTRA_INFO_ISLOGGED);
                if (isLogged != null) {
                    propertyDefinition.setIsLogged(isLogged);
                }
            }
//            propertyDefinition.setOrder(modelProperty.getO);
            propertyDefinitionList.add(propertyDefinition);
            PropertyBindingDefinition propertyBindingDefinition = getPropertyBindingDefinition(modelProperty);
            propertyBindingDefinitionList.add(propertyBindingDefinition);
        }
        definition.setProperties(propertyDefinitionList);
        definition.setPropertyBindings(propertyBindingDefinitionList);
        // 孪生体模型服务、孪生体模型服务实现
        List<ServiceDefinition> serviceDefinitionList = new ArrayList<>();
        List<ServiceImplementationDefinition> serviceImplementationDefinitionList = new ArrayList<>();
        List<ModelService> modelServiceList = serviceService.listByModelId(modelInformation.getId());
        List<ModelServiceVo> modelServiceVoList = new ArrayList<>();
        for (ModelService modelService : modelServiceList) {
            LambdaQueryWrapper<ModelServiceSource> sourceWrapper = new LambdaQueryWrapper<>();
            sourceWrapper.eq(ModelServiceSource::getServiceId, modelService.getId());
            sourceWrapper.eq(ModelServiceSource::getModelId, modelInformation.getId());
            ModelServiceSource modelServiceSource = serviceSourceService.getOne(sourceWrapper);
            if (modelServiceSource == null) {
                continue;
            }
            ModelServiceVo modelServiceVo = serviceService.mergeService(modelService, modelServiceSource);
            modelServiceVoList.add(modelServiceVo);
        }
        for (ModelServiceVo modelService : modelServiceVoList) {
            // 服务
            ServiceDefinition serviceDefinition = new ServiceDefinition();
            serviceDefinition.setId(modelService.getId());
            serviceDefinition.setName(modelService.getName());
            serviceDefinition.setCode(modelService.getCode());
            serviceDefinition.setDescription(modelService.getDescription());
            serviceDefinition.setCategory(modelService.getCategory() == null ? CategoryType.UNKNOWN : modelService.getCategory());
            serviceDefinition.setCreateTime(modelService.getCreateTime());
            serviceDefinition.setUpdateTime(modelService.getUpdateTime());
            Map<String, Object> extraInfoMap = JSON.parseObject(modelService.getExtraInfo(), Map.class);
            if (extraInfoMap == null) {
                extraInfoMap = new HashMap<>();
            }
            extraInfoMap.put(ExtraInfos.EXTRA_INFO_ISEXTERNALMCP, modelService.getExternalMcp() != null && modelService.getExternalMcp());
            serviceDefinition.setExtraInfos(extraInfoMap);
            serviceDefinition.setSourceType(modelService.getSourceType());
            serviceDefinition.setSourceCode(modelService.getSourceCode());
            // parameter
            List<ModelServiceInfo> modelServiceInfoList = serviceInfoService.listByServiceId(modelService.getId());
            List<FieldDefinition> fieldDefinitionList = modelServiceInfoList.stream().map(e -> {
                FieldDefinition field = new FieldDefinition();
                field.setName(e.getName());
                field.setCode(e.getCode());
                field.setDescription(e.getDescription());
                field.setCreateTime(e.getCreateTime());
                field.setUpdateTime(e.getUpdateTime());
                field.setDataType(e.getDataType());
                field.setExtraInfos(JSON.parseObject(e.getExtraInfo(), Map.class));
                return field;
            }).collect(Collectors.toList());
            serviceDefinition.setParameters(fieldDefinitionList);
            // result
            FieldDefinition result = new FieldDefinition();
            result.setCode(modelService.getResponseName());
            result.setName(modelService.getResponseName());
            result.setDescription(modelService.getResponseDescription());
            result.setCreateTime(modelService.getCreateTime());
            result.setUpdateTime(modelService.getUpdateTime());
            result.setDataType(modelService.getResponseType());
            serviceDefinition.setResult(result);
            serviceDefinitionList.add(serviceDefinition);
            // 服务实现
            ServiceImplementationDefinition serviceImplementationDefinition = new ServiceImplementationDefinition();
            serviceImplementationDefinition.setName(modelService.getName());
            serviceImplementationDefinition.setCode(modelService.getCode());
            serviceImplementationDefinition.setCreateTime(modelService.getCreateTime());
            serviceImplementationDefinition.setUpdateTime(modelService.getUpdateTime());
            serviceImplementationDefinition.setProcessType(modelService.getProcessType());
            Map<String, Object> map = new HashMap<>();
            map.put("source", modelService.getSource());
            //drools规则时，将规则用到的属性放到drools_rule_text_obj,规则执行时用
            if (ProcessType.DROOLS.name().equalsIgnoreCase(modelService.getProcessType()) && !CharSequenceUtil.isEmpty(modelService.getExtraInfo())) {
                map.put("drools_rule_text_obj", modelService.getExtraInfo());
            }
            serviceImplementationDefinition.setExtraInfos(map);
            serviceImplementationDefinitionList.add(serviceImplementationDefinition);
        }
        definition.setServices(serviceDefinitionList);
        definition.setServiceImplementations(serviceImplementationDefinitionList);
        // 孪生体模型关系
        definition.setEntityReferences(getEntityReferences(modelInformation.getId()));
        // 孪生体模型事件
        List<EventDefinition> eventDefinitionList = new ArrayList<>();
        List<ModelEvent> modelEventList = eventService.listByModelId(modelInformation.getId());
        for (ModelEvent modelEvent : modelEventList) {
            EventDefinition eventDefinition = new EventDefinition();
            eventDefinition.setId(modelEvent.getId());
            eventDefinition.setName(modelEvent.getName());
            eventDefinition.setCode(modelEvent.getCode());
            eventDefinition.setDescription(modelEvent.getDescription());
            eventDefinition.setCreateTime(modelEvent.getCreateTime());
            eventDefinition.setUpdateTime(modelEvent.getUpdateTime());
            eventDefinition.setCategory(modelEvent.getCategory());
            eventDefinition.setEventType(modelEvent.getEventType());
            eventDefinition.setOriginType(modelEvent.getOriginType());
            eventDefinition.setSourceType(modelEvent.getSourceType());
            eventDefinition.setSourceCode(modelEvent.getSourceCode());
            // 事件字段
            List<ModelEventField> eventParamList = eventParamService.listByEventId(modelEvent.getId());
            List<FieldDefinition> fieldDefinitionList = new ArrayList<>();
            for (ModelEventField eventField : eventParamList) {
                FieldDefinition fieldDefinition = new FieldDefinition();
                fieldDefinition.setId(eventField.getId());
                fieldDefinition.setName(eventField.getName());

                fieldDefinition.setCode(eventField.getCode());
                fieldDefinition.setDescription(eventField.getDescription());
                fieldDefinition.setCreateTime(eventField.getCreateTime());
                fieldDefinition.setUpdateTime(eventField.getUpdateTime());
                fieldDefinition.setOrder(eventField.getOrdinal());
                fieldDefinition.setDataType(eventField.getDataType());
                if (StrUtil.isNotEmpty(eventField.getExtraInfo())) {
                    fieldDefinition.setExtraInfos(JSON.parseObject(eventField.getExtraInfo(), Map.class));
                }
                fieldDefinitionList.add(fieldDefinition);
            }
            eventDefinition.setFields(fieldDefinitionList);
            eventDefinitionList.add(eventDefinition);
        }
        definition.setEvents(eventDefinitionList);
        // 孪生体模型订阅
        List<SubscriptionDefinition> subscriptionDefinitionList = new ArrayList<>();
        List<ModelSubscription> modelSubscriptionList = subscriptionService.listByModelId(modelInformation.getId());
        for (ModelSubscription subscription : modelSubscriptionList) {
            SubscriptionDefinition subscriptionDefinition = new SubscriptionDefinition();
            subscriptionDefinition.setId(subscription.getId());
            subscriptionDefinition.setCode(subscription.getCode());
            subscriptionDefinition.setName(subscription.getName());
            subscriptionDefinition.setCreateTime(subscription.getCreateTime());
            subscriptionDefinition.setUpdateTime(subscription.getUpdateTime());
            subscriptionDefinition.setEventCode(subscription.getEventCode());
            subscriptionDefinition.setEventName(subscription.getEventName());
            subscriptionDefinition.setEnabled(subscription.getEnable());
            subscriptionDefinition.setAsync(subscription.getAsync());
            SubscriptionDefinition.Trigger trigger = new SubscriptionDefinition.Trigger();
            trigger.setTriggerCode(subscription.getTriggerCode());
            trigger.setTriggerType(subscription.getTriggerType());
            trigger.setEntitySetType(subscription.getTriggerEntitySetType());
//            trigger.setEntitySet(JSON.parseArray(subscription.getTriggerEntitySet(), String.class));
            trigger.setEntitySet(subscription.getTriggerEntitySet());
            trigger.setEntityRuleCode(subscription.getTriggerEntityRuleCode());
            trigger.setEntityRelationCode(subscription.getTriggerEntityRelationCode());
            trigger.setMemberCode(subscription.getTriggerMemberCode());
            subscriptionDefinition.setTrigger(trigger);
            SubscriptionDefinition.Subscriber subscriber = new SubscriptionDefinition.Subscriber();
            subscriber.setEntitySetType(subscription.getSubscriberEntitySetType());
//            subscriber.setEntitySet(JSON.parseArray(subscription.getSubscriberEntitySet(), String.class));
            subscriber.setEntitySet(subscription.getSubscriberEntitySet());
            subscriber.setEntityRuleCode(subscription.getSubscriberEntityRuleCode());
            subscriptionDefinition.setSubscriber(subscriber);
            SubscriptionDefinition.Callback callback = new SubscriptionDefinition.Callback();
            callback.setProcessType(subscription.getCallbackProcessType());
            callback.setProcessCode(subscription.getCallbackProcessCode());
            subscriptionDefinition.setCallback(callback);
            subscriptionDefinitionList.add(subscriptionDefinition);
        }
        definition.setSubscriptions(subscriptionDefinitionList);
        // 孪生体配置
        definition.setConfigurationTables(getConfigurationTableDefinitionList(modelInformation.getId()));
        return definition;
    }

    private List<ConfigurationTableDefinition> getConfigurationTableDefinitionList(String modelId) {
        List<ConfigurationTableDefinition> configurationTableDefinitionList = new ArrayList<>();
        List<ModelConfiguration> modelConfigurationTableList = configurationService.listByModelId(modelId);
        for (ModelConfiguration modelConfigurationTable : modelConfigurationTableList) {
            ConfigurationTableDefinition configurationTableDefinition = new ConfigurationTableDefinition();
            configurationTableDefinition.setId(modelConfigurationTable.getId());
            configurationTableDefinition.setName(modelConfigurationTable.getName());
            configurationTableDefinition.setCode(modelConfigurationTable.getCode());
            configurationTableDefinition.setDescription(modelConfigurationTable.getDescription());
            configurationTableDefinition.setMultiRow(modelConfigurationTable.getMultiRow());
            configurationTableDefinition.setOrder(0);
            configurationTableDefinition.setHidden(false);
            configurationTableDefinition.setCreateTime(modelConfigurationTable.getCreateTime());
            configurationTableDefinition.setUpdateTime(modelConfigurationTable.getUpdateTime());
            configurationTableDefinition.setSourceType(modelConfigurationTable.getSourceType());
            configurationTableDefinition.setSourceCode(modelConfigurationTable.getSourceCode());
            // item
            List<FieldDefinition> itemDefinitionList = new ArrayList<>();
            List<ModelConfigurationItem> modelConfigurationItemList = configurationItemService.listByFid(modelConfigurationTable.getId());
            for (ModelConfigurationItem item : modelConfigurationItemList) {
                FieldDefinition fieldDefinition = new FieldDefinition();
                fieldDefinition.setId(item.getId());
                fieldDefinition.setCode(item.getCode());
                fieldDefinition.setName(item.getName());
                fieldDefinition.setDescription(item.getDescription());
                fieldDefinition.setDataType(item.getDataType());
                fieldDefinition.setCreateTime(item.getCreateTime());
                fieldDefinition.setUpdateTime(item.getUpdateTime());
                fieldDefinition.setOrder(item.getOrdinal() == null ? 0 : item.getOrdinal());
                fieldDefinition.setExtraInfos(JSON.parseObject(item.getExtraInfo(), Map.class));
                itemDefinitionList.add(fieldDefinition);
            }
            configurationTableDefinition.setItems(itemDefinitionList);
            configurationTableDefinitionList.add(configurationTableDefinition);
        }
        return configurationTableDefinitionList;
    }

    private PropertyBindingDefinition getPropertyBindingDefinition(ModelProperty modelProperty) {
        PropertyBindingDefinition propertyBindingDefinition = new PropertyBindingDefinition();
//        if (AspectType.DATA_SCHEMA.getName().equals(modelProperty.getAspectType())) {
//            propertyBindingDefinition.setDataSchemaId(modelProperty.getAspectId());
//        } else {
        propertyBindingDefinition.setAspectId(modelProperty.getAspectId());
//        }
        propertyBindingDefinition.setId(modelProperty.getId());
        propertyBindingDefinition.setName(modelProperty.getName());
        propertyBindingDefinition.setCode(modelProperty.getCode());
        propertyBindingDefinition.setDescription(modelProperty.getDescription());
        propertyBindingDefinition.setCreateTime(modelProperty.getCreateTime());
        propertyBindingDefinition.setUpdateTime(modelProperty.getUpdateTime());
        return propertyBindingDefinition;
    }

    @Override
    public ModelInformation getTwinByName(String name) {
        LambdaQueryWrapper<ModelInformation> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ModelInformation::getName, name);
        lqw.eq(ModelInformation::getModelType, ModelType.DigitalTwin);
        List<ModelInformation> list = this.list(lqw);
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    @Override
    public List<ModelInformation> getAllDigitalTwin() {
        LambdaQueryWrapper<ModelInformation> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ModelInformation::getModelType, ModelType.DigitalTwin);
        return this.list(lqw);
    }

    @Override
    public APIResponse<Object> saveModelPropertySetting(ModelPropertySetting setting) {
        boolean flag;
        Date date = new Date();
        if (StrUtil.isEmpty(setting.getId())) {
            LambdaQueryWrapper<ModelPropertySetting> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelPropertySetting::getAbilityCode, setting.getAbilityCode());
            wrapper.eq(ModelPropertySetting::getTwinCode, setting.getTwinCode());
            if (propertySettingService.count(wrapper) > 0) {
                return APIResponse.failure(7, "已存在属性设置信息，请勿重复添加");
            }
            setting.setId(sfw.nextId() + "");
            setting.setCreateTime(date);
            setting.setUpdateTime(date);
            flag = propertySettingService.save(setting);
        } else {
            setting.setUpdateTime(date);
            flag = propertySettingService.updateById(setting);
        }
        if (!flag) {
            return APIResponse.failure(7, "保存属性设置信息失败");
        }
        return APIResponse.success();
    }

    @Override
    public ModelPropertySetting getModelPropertySetting(String abilityCode, String twinCode) {
        LambdaQueryWrapper<ModelPropertySetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelPropertySetting::getAbilityCode, abilityCode);
        wrapper.eq(ModelPropertySetting::getTwinCode, twinCode);
        ModelPropertySetting setting = propertySettingService.getOne(wrapper);
        if (setting != null && StrUtil.isNotEmpty(setting.getAttributeSetting())) {
            try {
                setting.setAttributeSettingObj(objectMapper.readTree(setting.getAttributeSetting()));
                setting.setAttributeSetting(null);
            } catch (JsonProcessingException e) {
                log.error("JSON序列化异常", e);
            }
        }
        return setting;
    }

    @Override
    public APIResponse<Object> saveOrUpdateModel(ModelInformation modelInformation) {
        boolean b = this.saveOrUpdate(modelInformation);
        return b ? APIResponse.success(modelInformation.getId()) : APIResponse.failure();
    }

    @Override
    public List<ModelInformation> listAllChildren(String twinCode, String parentId, String search) {

        LambdaQueryWrapper<ModelInformation> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(search), ModelInformation::getName, search);

        List<ModelInformation> list = this.list(wrapper);
        if (org.springframework.util.CollectionUtils.isEmpty(list)) {
            return list;
        }

        if (!StringUtils.hasText(parentId)) {
            List<ModelInformation> parentNode = list.stream().filter(item -> twinCode.equals(item.getCode())).toList();
            if (org.springframework.util.CollectionUtils.isEmpty(parentNode)) {
                throw new GlobalException(String.format("指定孪生体【%S】不存在！", twinCode));
            }

            parentId = parentNode.get(0).getId();
        }

        List<ModelInformation> children = new ArrayList<>();
        this.retrieveChildren(list, parentId, children);

        return children;
    }

    /**
     * 检索指定父节点的子节点
     * @param list
     * @param parentId
     * @param children
     */
    private void retrieveChildren(List<ModelInformation> list, String parentId, List<ModelInformation> children) {
        for (ModelInformation information : list) {
            if (!StringUtils.hasText(information.getParentId()) || !information.getParentId().equals(parentId)) {
                continue;
            }

            children.add(information);
            this.retrieveChildren(list, information.getParentId(), children);
        }
    }

    public ModelInformation toModelInformation(TwinningDefinition twinningDefinition) {
        ModelInformation modelInformation = new ModelInformation();
        modelInformation.setId(twinningDefinition.getId());
        modelInformation.setCode(twinningDefinition.getCode());
        modelInformation.setName(twinningDefinition.getName());
        modelInformation.setDescription(twinningDefinition.getDescription());
        modelInformation.setModelType(twinningDefinition.getModelType().name());
        modelInformation.setOriginType(twinningDefinition.getOriginType().name());
        modelInformation.setParentId(twinningDefinition.getParentId());
        modelInformation.setUrl(twinningDefinition.getIconUrl());
        modelInformation.setOrdinal(-1);
        modelInformation.setCreateTime(twinningDefinition.getCreateTime());
        modelInformation.setUpdateTime(twinningDefinition.getUpdateTime());
        return modelInformation;
    }

    private EntityReferencesDefinition getEntityReferences(String modelId) {
        EntityReferencesDefinition referencesDefinition = new EntityReferencesDefinition();
        List<RelationshipDefinition> list = new ArrayList<>();
        //绑定属性关系
        List<ModelProperty> propertyList = propertyService.listByModelId(modelId);
//        List<String> aspectIdList = propertyList.stream().map(ModelProperty::getAspectId).distinct().collect(Collectors.toList());
//        Map<String, String> aspectMap= new HashMap<>();
//        if(CollectionUtils.isNotEmpty(aspectIdList)){
//            JSONArray jsonArray = aspectsClient.queryAspectsByIds(String.join(",", aspectIdList));
//            jsonArray.forEach(json ->{
//                JSONObject jsonObject = (JSONObject) json;
//                aspectMap.put(jsonObject.getString("id"), jsonObject.getString("code"));
//            });
//        }
        Set<String> set = new HashSet<>();
        for (ModelProperty property : propertyList) {
            if (set.contains(property.getAspectId())) {
                continue;
            }
            RelationshipDefinition definition = new RelationshipDefinition();
            definition.setCreateTime(property.getCreateTime());
            definition.setUpdateTime(property.getUpdateTime());
            definition.setModelId(property.getAspectId());
            definition.setRelationshipType(RelationshipType.DEPENDENCY);
            definition.setMemberType(MemberType.Property);
            if (ModelType.AspectModel.equals(property.getModelType())) {
                set.add(property.getAspectId());
                AspectDefinition aspect = aspectsClient.detail(property.getAspectId());
                if (aspect == null) {
                    throw new GlobalException("属性[" + property.getCode() + "]绑定的数字模型[AspectModel:" + property.getAspectId() + "]不存在！");
                }
                definition.setModelCode(aspect.getCode());
                definition.setModelType(ModelType.AspectModel);
//            } else if (ModelType.DataSchema.equals(property.getModelType())) {
//                set.add(property.getDataSchemaId());
//                DataSchemaDefinition detail = dataSchemaClient.detail(property.getDataSchemaId());
//                if (detail == null) {
//                    throw new GlobalException("属性[" + property.getCode() + "]绑定的数据模型[DataSchema:" + property.getDataSchemaId() + "]不存在！");
//                }
//                definition.setModelCode(detail.getCode());
//                definition.setModelType(ModelType.DataSchema);
            } else {
                throw new GlobalException("属性[" + property.getCode() + "]未绑定模型！");
            }
            list.add(definition);
        }

//        if (CollectionUtils.isNotEmpty(propertyList)) {
//            list.addAll(propertyList.stream().map(property -> {
//                RelationshipDefinition definition = new RelationshipDefinition();
//                definition.setCreateTime(property.getCreateTime());
//                definition.setUpdateTime(property.getUpdateTime());
//                definition.setModelId(property.getAspectId());
//                definition.setModelCode(aspectMap.get(property.getAspectId()));
//                definition.setModelType(ModelType.AspectModel);
//                definition.setRelationshipType(RelationshipType.DEPENDENCY);
//                definition.setMemberType(MemberType.Property);
//                return definition;
//            }).toList());
//        }
        // 绑定孪生体关系
        List<ModelRelation> relationList = relationService.listByModelId(modelId);
        if (CollectionUtils.isNotEmpty(relationList)) {
            list.addAll(relationList.stream().map(relation -> {
                RelationshipDefinition definition = new RelationshipDefinition();
                definition.setId(relation.getId());
                definition.setName(relation.getName());
                definition.setCode(relation.getCode());
                definition.setDescription(relation.getDescription());
                definition.setCreateTime(relation.getCreateTime());
                definition.setUpdateTime(relation.getUpdateTime());
                definition.setModelId(relation.getRelationId());
                definition.setModelCode(relation.getRelationCode());
                definition.setModelName(relation.getRelationName());
                definition.setMemberName(relation.getName());
                definition.setModelType(ModelType.DigitalTwin);
                definition.setRelationshipType(relation.getRelationType());
                definition.setMemberType(MemberType.Relation);
                definition.setLinkType(relation.getLinkType());
                definition.setVisible(relation.getVisible());
                definition.setSourceType(relation.getSourceType());
                definition.setSourceCode(relation.getSourceCode());
                return definition;
            }).toList());

        }
        referencesDefinition.setReferences(list);
        return referencesDefinition;
    }


    public APIResponse<Object> testGetById(String id) {
        ModelInformation setting = this.getById(id);
        setting.setParentId("1111111111111111");
        ModelInformation setting2 = this.getById(id);
        setting.setParentId("22222");
        return APIResponse.success(setting2);
    }
}