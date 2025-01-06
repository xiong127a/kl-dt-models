package com.zb.kl.busi.schema.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import com.norinrd.interfaces.api.CommonInterface;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.aspectmodel.entity.AspectModelType;
import com.zb.kl.busi.aspectmodel.service.IAspectModelTypeService;
import com.zb.kl.busi.schema.dto.SchemaModelCmd;
import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import com.zb.kl.busi.schema.mapper.SchemaModelInformationMapper;
import com.zb.kl.busi.schema.service.ISchemaModelInformationService;
import com.zb.kl.busi.schema.service.ISchemaModelPropertyService;
import com.zb.kl.busi.schema.vo.SchemaModelInformationVo;
import com.zb.kl.client.BuilderDataSchemaClient;
import com.zb.kl.common.*;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.PropertyDefinition;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtmetadata.types.collections.ExtraInfoCollection;
import com.zb.kl.kldtmetadata.types.constants.ExtraInfos;
import com.zb.kl.util.Const;
import com.zb.kl.util.HttpUtil;
import com.zb.kl.util.UuidUtil;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 自定义模型列表 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:22:05
 */
@Slf4j
@Service
@Transactional
public class SchemaModelInformationServiceImpl extends ServiceImpl<SchemaModelInformationMapper, SchemaModelInformation> implements ISchemaModelInformationService {

    @Autowired
    private ObjectMapper objectMapper;
    @Resource
    private ISchemaModelPropertyService propertyService;
    @Resource
    private HttpUtil httpUtil;

    @Resource
    private Constants constants;
    @Resource
    private BuilderDataSchemaClient dataSchemaClient;
    @Resource
    private CommonInterface commonInterface;
    @Resource
    private IAspectModelTypeService aspectModelTypeService;

    @Override
    public APIResponse<List<SchemaModelInformation>> getSchemaModelInformationList(SchemaModelInformation schemaModelInformation) {
        APIResponse<List<SchemaModelInformation>> response = new APIResponse<>();
        try {
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationList,自定义模型列表查询列表的请求参数为:{}", JSONObject.toJSONString(schemaModelInformation));
            List<SchemaModelInformation> list = new ArrayList<>();
            if (ObjectUtil.isNotEmpty(schemaModelInformation)) {
                Map<String, Object> map = objectMapper.convertValue(schemaModelInformation, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response = APIResponse.success(list);
            }
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationList,自定义模型列表查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("SchemaModelInformationServiceImpl.getSchemaModelInformationList,自定义模型列表查询列表异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<SchemaModelInformation>> getSchemaModelInformationPageList(SchemaModelInformationVo schemaModelInformation) {
        APIResponse<PageInfo<SchemaModelInformation>> response = new APIResponse<>();
        try {
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationPageList,自定义模型列表分页查询列表的请求参数为:{}", JSONObject.toJSONString(schemaModelInformation));
            if (ObjectUtil.isNotEmpty(schemaModelInformation)) {
                QueryWrapper<SchemaModelInformation> qw = new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(schemaModelInformation, new TypeReference<Map<String, Object>>() {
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
                        qw.eq(key, value);
                    }
                }
                qw.orderByDesc("create_time");
                IPage<SchemaModelInformation> page = new Page<>(pageNo, pageSize);
                IPage<SchemaModelInformation> pageInfo = this.page(page, qw);
                PageInfo<SchemaModelInformation> result = PageInfo.page(pageInfo);
                response = APIResponse.success(result);
            }
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationPageList,自定义模型列表分页查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("SchemaModelInformationServiceImpl.getSchemaModelInformationPageList,自定义模型列表分页查询列表的异常:{}", e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<SchemaModelCmd> getSchemaModelInformationDetailById(String id) {
        APIResponse<SchemaModelCmd> response = new APIResponse<>();
        try {
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationDetailById,自定义模型列表的详情的请求参数id为:{}", id);
            SchemaModelCmd schemaModelInformationVo = new SchemaModelCmd();
            if (StrUtil.isNotBlank(id)) {
                SchemaModelInformation schemaModelInformation = this.getById(id);
                schemaModelInformationVo = JSONObject.parseObject(JSONObject.toJSONString(schemaModelInformation), SchemaModelCmd.class);
                LambdaQueryWrapper<SchemaModelProperty> propWrapper = new LambdaQueryWrapper<>();
                propWrapper.eq(SchemaModelProperty::getModelId, schemaModelInformationVo.getId());
                List<SchemaModelProperty> list = propertyService.list(propWrapper);
                schemaModelInformationVo.setPropertyList(list);
                // 添加分类名称 用于回显
                if (StrUtil.isNotEmpty(schemaModelInformationVo.getCategoryId())) {
                    AspectModelType aspectModelType = aspectModelTypeService.getById(schemaModelInformationVo.getCategoryId());
                    schemaModelInformationVo.setCategoryName(aspectModelType.getName());
                }
            }
            response = APIResponse.success(schemaModelInformationVo);
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationDetailById,自定义模型列表的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("SchemaModelInformationServiceImpl.getSchemaModelInformationDetailById,自定义模型列表的详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse<Object> saveOrUpdateSchemaModelInformation(SchemaModelCmd cmd) {
        APIResponse<Object> response = APIResponse.failure();
        try {
            log.info("SchemaModelInformationServiceImpl.saveOrUpdateSchemaModelInformation,自定义模型列表新增或者修改的请求参数为:{}", JSONObject.toJSONString(cmd));
            if (cmd == null) {
                response = APIResponse.failure(ResponseCode.FAILED.getCode(), "DataSchema类型[dataSchema]不能为空！");
                throw new NullPointerException("DataSchema is null.");
            }
            SchemaModelInformation schemaModelInformation = null;
            schemaModelInformation = (SchemaModelInformation) cmd;
            if (!ModelType.DataSchema.equals(cmd.getModelType())) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "请传入正确的模型类型！");
            }
            if (ObjectUtil.isNotEmpty(schemaModelInformation)) {
                String modelId = schemaModelInformation.getId();
                if (StrUtil.isNotBlank(modelId)) {
                    String code = schemaModelInformation.getCode();
                    LambdaQueryWrapper<SchemaModelInformation> qw = new LambdaQueryWrapper<>();
                    qw.eq(SchemaModelInformation::getCode, code);
                    //判断编码是否重复
                    List<SchemaModelInformation> list = this.list(qw);
                    if (CollectionUtils.isEmpty(list)) {
                        response = APIResponse.failure(1, "数据模型唯一id[" + modelId + "]数据不存在!");
                    } else if (list.size() > 1) {
                        response = APIResponse.failure(1, "数据模型编码code[" + code + "]已经存在,请重新输入!!");
                    } else {
//                        schemaModelInformation.setId(IdUtil.simpleUUID());
                        schemaModelInformation.setUpdateTime(LocalDateTime.now());
                        if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                            schemaModelInformation.setUpdaterId(commonInterface.getUserId());
                        }

                        boolean flag = this.saveOrUpdate(schemaModelInformation);
                        if (flag) {
                            //操作属性的新增和修改
                            operateProperty2(cmd.getPropertyList(), modelId);
                            response = APIResponse.success(0, "更新成功!", schemaModelInformation.getId());
                            //保存时同步更新模型状态
                            APIResponse<Object> releaseResponse = modelPublishOperate(modelId);
                            if (!ResponseCode.SUCCESS.getCode().equals(releaseResponse.getCode())) {
                                throw new GlobalException(releaseResponse.getMsg());
                            }
                        } else {
                            response = APIResponse.failure(1, "更新失败!");
                        }
                    }
                } else {
                    String code = schemaModelInformation.getCode();
                    LambdaQueryWrapper<SchemaModelInformation> qw = new LambdaQueryWrapper<>();
                    qw.eq(SchemaModelInformation::getCode, code);
                    //判断编码是否重复
                    List<SchemaModelInformation> list = this.list(qw);
                    if (!CollectionUtils.isEmpty(list)) {
                        response = APIResponse.failure(1, "数据模型编码[" + code + "]已经存在,请重新输入!");
                    } else {
                        modelId = IdUtil.simpleUUID();
                        schemaModelInformation.setId(modelId);
                        schemaModelInformation.setCreateTime(LocalDateTime.now());
                        schemaModelInformation.setUpdateTime(LocalDateTime.now());
                        if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                            schemaModelInformation.setCreatorId(commonInterface.getUserId());
                            schemaModelInformation.setUpdaterId(commonInterface.getUserId());
                        }
                        boolean flag = this.saveOrUpdate(schemaModelInformation);
                        if (flag) {
                            //操作属性的新增和修改
                            operateProperty2(cmd.getPropertyList(), modelId);
                            response = APIResponse.success(0, "新增成功!", schemaModelInformation.getId());
                            //保存时同步更新模型状态
                            APIResponse<Object> releaseResponse = modelPublishOperate(modelId);
                            if (!ResponseCode.SUCCESS.getCode().equals(releaseResponse.getCode())) {
                                throw new GlobalException(releaseResponse.getMsg());
                            }
                        } else {
                            response = APIResponse.failure(1, "新增失败!");
                        }
                    }
                }
                log.info("SchemaModelInformationServiceImpl.saveOrUpdateSchemaModelInformation,自定义模型列表新增或者修改的响应参数为:{}", JSONObject.toJSONString(response));
            }
        } catch (Exception e) {
            log.error("SchemaModelInformationServiceImpl.saveOrUpdateSchemaModelInformation,自定义模型列表新增或者修改的异常:{}", e.getMessage());
            throw new GlobalException(e.getMessage());
        }
        return response;
    }

    public APIResponse<Object> operateProperty2(List<SchemaModelProperty> propertyList, String schemaId) {
        APIResponse<Object> response = new APIResponse<>();
        // 删除旧的数据模型属性项
        LambdaQueryWrapper<SchemaModelProperty> propWrapper = new LambdaQueryWrapper<>();
        propWrapper.eq(SchemaModelProperty::getModelId, schemaId);
        propertyService.remove(propWrapper);
        if(CollectionUtils.isNotEmpty(propertyList)){
            propertyList.forEach(prop ->{
                if(StringUtils.isEmpty(prop.getId())){
                    prop.setId(UuidUtil.getUuid());
                    prop.setCreateTime(LocalDateTime.now());
                    prop.setUpdateTime(LocalDateTime.now());
                    prop.setCreatorId(commonInterface.getUserId());
                    prop.setUpdaterId(commonInterface.getUserId());
                } else {
                    prop.setUpdateTime(LocalDateTime.now());
                    prop.setUpdaterId(commonInterface.getUserId());
                }
                prop.setModelId(schemaId);
            });
            boolean flag = propertyService.saveBatch(propertyList);
            if (flag) {
                response = APIResponse.success(0, "保存成功!", schemaId);
            } else {
                response = APIResponse.failure(1, "保存失败!");
            }
        }
        return response;
    }

    /**
     * 操作属性的新增和修改
     *
     * @param propertyList 模型属性
     * @param modelId 模型id
     */
    public APIResponse operateProperty(List<SchemaModelProperty> propertyList, String modelId) {
        APIResponse response = new APIResponse();
        //保存或者更新属性的信息
        if (!CollectionUtils.isEmpty(propertyList)) {
            List<SchemaModelProperty> list = propertyList.stream().map(schemaModelProperty -> {
                SchemaModelProperty amp = new SchemaModelProperty();
                String id = schemaModelProperty.getId();
                if (CharSequenceUtil.isNotBlank(id)) {
                    schemaModelProperty.setUpdateTime(LocalDateTime.now());
                    if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                        schemaModelProperty.setUpdaterId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                    }
                } else {
                    id = IdUtil.simpleUUID();
                    schemaModelProperty.setId(id);
                    schemaModelProperty.setModelId(modelId);
                    LocalDateTime localDateTime = LocalDateTime.now();
                    schemaModelProperty.setCreateTime(localDateTime);
                    schemaModelProperty.setUpdateTime(localDateTime);
                    if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                        schemaModelProperty.setCreatorId(commonInterface.getUserId());
                        schemaModelProperty.setUpdaterId(commonInterface.getUserId());
                    }
                }
                BeanUtils.copyProperties(schemaModelProperty, amp);
                return amp;
            }).collect(Collectors.toList());
            LambdaQueryWrapper<SchemaModelProperty> propertyWrapper = new LambdaQueryWrapper<>();
            propertyWrapper.eq(SchemaModelProperty::getModelId, modelId);
            List<SchemaModelProperty> oldPropertyList = propertyService.list(propertyWrapper);
            if (!org.springframework.util.CollectionUtils.isEmpty(list)) {
                List<String> oldPropIdList = oldPropertyList.stream().map(SchemaModelProperty::getId).toList();
                if (!oldPropIdList.isEmpty()) {
                    List<String> idList = list.stream().map(SchemaModelProperty::getId).toList();
                    List<String> collectIdList = oldPropIdList.stream().filter(e -> !idList.contains(e)).toList();
                    propertyService.removeBatchByIds(collectIdList);
                }
                boolean b = propertyService.saveOrUpdateBatch(list);
                if (b) {
                    response = APIResponse.success(0, "保存成功!", modelId);
                } else {
                    response = APIResponse.failure(1, "保存失败!");
                }
            }
        }

        return response;
    }

    @Override
    public APIResponse<Object> deleteSchemaModelInformation(String ids) {
        APIResponse<Object> response = new APIResponse<>();
        try {
            log.info("SchemaModelInformationServiceImpl.deleteSchemaModelInformation,自定义模型列表删除的请求参数为:{}", ids);
            if (StrUtil.isNotBlank(ids)) {
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if (flag) {
                    List<String> pIds = CharSequenceUtil.split(ids, ",");
                    LambdaUpdateWrapper<SchemaModelProperty> qw = new LambdaUpdateWrapper<>();
                    qw.in(SchemaModelProperty::getModelId, pIds);
                    propertyService.remove(qw); //批量删除属性信息
                    response = APIResponse.success(0, "删除成功!");
                    for (String dataSchemaId : idList) {
                        APIResponse<Object> deleteResponse = dataSchemaClient.delete(dataSchemaId);
                        if (!ResponseCode.SUCCESS.getCode().equals(deleteResponse.getCode())) {
                            throw new GlobalException(deleteResponse.getMsg());
                        }
                    }
                } else {
                    response = APIResponse.failure(1, "删除失败!");

                }
            }
            log.info("SchemaModelInformationServiceImpl.deleteSchemaModelInformation,自定义模型列表删除的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("SchemaModelInformationServiceImpl.deleteSchemaModelInformation,自定义模型列表删除异常:{}", e.getMessage());
            throw new GlobalException(e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<DataSchemaDefinition> definitionDetailById(String id) {
        APIResponse<DataSchemaDefinition> response = APIResponse.failure();
        try {
            DataSchemaDefinition dataSchemaDefinition = dataSchemaClient.detail(id);
            response = APIResponse.success(dataSchemaDefinition);
        } catch (Exception e) {
            throw new GlobalException(ResponseCode.FAILED.getCode(), e.getMessage());
        }
        return response;
    }

    public APIResponse<Object> modelPublishOperate(String ids) {
        APIResponse<Object> response = APIResponse.failure();
        try {
            log.info("SchemaModelInformationServiceImpl.modelPublishOperate,自定义模型列表发布或者撤回的请求参数ids为:{}", ids);
            if (CharSequenceUtil.isNotBlank(ids)) {
                List<DataSchemaDefinition> definitionList = new ArrayList<>();
                List<String> idList = CharSequenceUtil.split(ids, ",");

                for (String id : idList) {
                    DataSchemaDefinition dataSchemaDefinition = new DataSchemaDefinition();
                    //组合元数据的模型定义对象
                    dataSchemaDefinition = modelCombination(id);
                    if (ObjectUtil.isNotEmpty(dataSchemaDefinition)) {
                        definitionList.add(dataSchemaDefinition);
                    }
                }
                //调用模型定义的接口
                if (!CollectionUtils.isEmpty(definitionList)) {
                    DataSchemaDefinition v = definitionList.get(0);
                    //TODO 调用模型定义的接口 新接口开发中。。。
                    response = dataSchemaClient.release(JSON.toJSONString(v));
                    if (!ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
                        throw new GlobalException(response.getMsg());
                    }
                    log.info("SchemaModelInformationServiceImpl.modelPublishOperate,调用模型定义接口成功!!");
                    response = APIResponse.success();
                }
            }
            log.info("SchemaModelInformationServiceImpl.modelPublishOperate,自定义模型列表发布或者撤回的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            throw new GlobalException(e.getMessage());
        }
        return response;
    }


    /**
     * 模型组合
     *
     * @param id 模型定义的主键id
     * @return
     */
    public DataSchemaDefinition modelCombination(String id) {
        DataSchemaDefinition dataSchemaDefinition = new DataSchemaDefinition();
        if (CharSequenceUtil.isNotBlank(id)) {
            /*自定义模型基本信息*/
            getModelInformation(id, dataSchemaDefinition);
            /*自定义模型属性信息*/
            getModelProperty(id, dataSchemaDefinition);
        }

        return dataSchemaDefinition;
    }

    /**
     * 自定义模型基本信息
     */
    private void getModelInformation(String id, DataSchemaDefinition dataSchemaDefinition) {
        SchemaModelInformation information = this.getById(id);  //获取模型定义的基本信息

        if (ObjectUtil.isNotEmpty(information)) {
            dataSchemaDefinition.setId(id);
            dataSchemaDefinition.setCode(information.getCode()); // 编码
            dataSchemaDefinition.setName(information.getName());
            dataSchemaDefinition.setDescription(information.getDescription());
            dataSchemaDefinition.setModelType(ModelType.DataSchema);
            dataSchemaDefinition.setOriginType(OriginType.UserDef);

        }
    }

    /**
     * 自定义模型属性
     */
    private void getModelProperty(String id, DataSchemaDefinition dataSchemaDefinition) {
        LambdaQueryWrapper<SchemaModelProperty> qw = new LambdaQueryWrapper<>();
        qw.eq(SchemaModelProperty::getModelId, id);
        qw.orderByAsc(SchemaModelProperty::getOrdinal);
        List<SchemaModelProperty> list = propertyService.list(qw);   //获取属性定义的列表
        //属性定义列表
        if (!CollectionUtils.isEmpty(list)) {
            List<PropertyDefinition> fieldDefinitions = list.stream().filter(ObjectUtil::isNotEmpty).map(v -> {
                PropertyDefinition pro = new PropertyDefinition();
                String dataType = v.getDataType();
                pro.setCode(v.getCode());
                pro.setName(v.getName());
                pro.setDescription(v.getDescription());
                pro.setDataType(dataType);
                pro.setOrder(v.getOrdinal());
                pro.setIsLocalOnly(false);
                boolean isLogged = Const.ENABLED.equals(v.getStoreHistoricalData());
                pro.setIsLogged(isLogged);
                boolean isPersistent = Const.ENABLED.equals(v.getPersistence());
                pro.setIsPersistent(isPersistent);
                pro.setIsReadOnly(false);
                pro.setIsPrivate(false);

                //拓展信息的对象 去掉长度解析
                Map<String, Object> extraInfoMap = Maps.newHashMap();
                Object dataLength;
                if (null != (dataLength = (v.getDataLength())) && CharSequenceUtil.isNumeric(Convert.toStr(dataLength))) {
                    extraInfoMap.put("maxLength",Integer.parseInt(Convert.toStr(dataLength)));
                }
                if (StrUtil.isNotEmpty(v.getExtraInfo())) {
                    JSONObject extraInfoObj = JSONObject.parseObject(v.getExtraInfo());
                    if (DataType.ENUM.friendlyName().equals(v.getDataType()) || DataType.ENUM_ARRAY.friendlyName().equals(v.getDataType())) {
                        String enumOptions = extraInfoObj.getString(ExtraInfos.EXTRA_INFO_ENUMOPTIONS);
                        if (StrUtil.isNotEmpty(enumOptions)) {
                            extraInfoMap.put(ExtraInfos.EXTRA_INFO_ENUMOPTIONS, enumOptions);
                        }
                    }
                }

                pro.setExtraInfos(extraInfoMap);
                pro.setExtraInfoCollection(new ExtraInfoCollection());
                return pro;
            }).collect(Collectors.toList());

            dataSchemaDefinition.setProperties(fieldDefinitions); //设置属性定义列表
        }
    }

    /**
     * 调用模型定义的接口
     *
     * @param dataSchemaDefinition 模型定义的对象
     */
    private boolean invokeModelInterface(DataSchemaDefinition dataSchemaDefinition) {
        boolean modelFlag = false;
        try {
            log.info("最终提供给模型定义的json:{}", objectMapper.writeValueAsString(dataSchemaDefinition));
            Map<String, Object> param = this.objectMapper.convertValue(dataSchemaDefinition, Map.class);
            // 调用模型定义的接口
            String result = httpUtil.httpclient().postJSON(constants.modelDefinetionUrl, param);
            if (CharSequenceUtil.isNotBlank(result)) {
                JSONObject responseJson = JSON.parseObject(result);

                String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg"); //调用响应消息
                String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code"); //调用响应码
                if (ObjectUtil.isEmpty(responseJson) || !invokeResCode.equals("0")) {
                    modelFlag = false;
                    log.error("调用接口失败!返回标识为:{},响应码为:{},错误原因为:{}", modelFlag, invokeResCode, invokeResMsg);
                } else {
                    modelFlag = true;
                    log.info("调用模型定义的接口成功!返回标识为:{},响应码为:{},原因为:{}", modelFlag, invokeResCode, invokeResMsg);
                }
            }
        } catch (Exception e) {
            modelFlag = false;
            log.error("调用模型定义的接口失败，失败原因为:{}", e);
        }
        return modelFlag;
    }

}