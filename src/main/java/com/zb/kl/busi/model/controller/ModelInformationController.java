package com.zb.kl.busi.model.controller;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.HashUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zb.kl.busi.digital_thread.service.IExecutorService;
import com.zb.kl.busi.model.entity.ModelBaseEntity;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.entity.ModelProperty;
import com.zb.kl.busi.model.entity.ModelPropertySetting;
import com.zb.kl.busi.model.service.IModelPropertyService;
import com.zb.kl.busi.model.vo.ModelInformationVo;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.busi.model.vo.ModelPropertyVo;
import com.zb.kl.busi.model.vo.full.*;
import com.zb.kl.busi.schema.dto.SchemaModelCmd;
import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import com.zb.kl.busi.schema.service.ISchemaModelInformationService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.AspectType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.util.tree.Node;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.StringToClassMapItem;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 模型（孪生体、数字模型）表控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-08-26 11:15:32
 */
@Slf4j
@Tag(name = "[MODEL] 模型（孪生体、数字模型）",description = "[MODEL] 模型（孪生体、数字模型）")
@RestController
@RequestMapping("/modelInformation")
public class ModelInformationController {

    @Value("${general.propertyCode:PROP_generalPropertyCode}")
    private String propertyCode;

    @Resource
    private IModelInformationService modelInformationService;
    @Resource
    private IExecutorService executorService;

    @Resource
    private IModelPropertyService propertyService;
    @Resource
    private ISchemaModelInformationService schemaModelInformationService;

    @Operation(
            summary = "查询列表（分页）",
            description = "模型（孪生体、数字模型）的分页查询列表",
            parameters = {
                    @Parameter(name = "parentId", description = "父孪生体id", required = false, example = "c0771e783a83473c9d2bf1b627c9cc99", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelInformationPageList")
    public APIResponse<IPage<ModelInformationVo>> getModelInformationPageList(String parentId, String search,
                                                                            @RequestParam(value = "current", defaultValue = "1") long current,
                                                                            @RequestParam(value = "size", defaultValue = "10") long size){
        log.info("ModelInformationController.getModelInformationPageList:模型（孪生体、数字模型）的分页查询列表请求参数为:{}，{}，{}", search, current, size);
        APIResponse<IPage<ModelInformationVo>> response=new APIResponse<>();
        response = modelInformationService.getModelInformationPageList(parentId, search, current, size, null);
        log.info("ModelInformationController.getModelInformationPageList:模型（孪生体、数字模型）的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "查询列表",description = "模型（孪生体、数字模型）的查询列表")
    @GetMapping(value = "/getModelInformationList")
    public APIResponse<List<ModelInformation>> getModelInformationList(ModelInformation modelInformation){
        log.info("ModelInformationController.getModelInformationList:模型（孪生体、数字模型）的查询列表请求参数为:{}", JSONObject.toJSONString(modelInformation));
        APIResponse<List<ModelInformation>> response=new APIResponse<>();
        response=modelInformationService.getModelInformationList(modelInformation);
        log.info("ModelInformationController.getModelInformationList:模型（孪生体、数字模型）的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "模型详情（id）",
            description = "根据id查询模型（孪生体、数字模型）的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailById")
    public APIResponse<ModelInformationVo> detailById(String id){
        log.info("ModelInformationController.detailById:根据id查询模型（孪生体、数字模型）的详情的请求参数id为:{}", id);
        APIResponse<ModelInformationVo> response=new APIResponse<>();
        response=modelInformationService.getModelInformationDetailById(id);
        log.info("ModelInformationController.detailById:根据id查询模型（孪生体、数字模型）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "模型定义详情（id）",
            description = "根据id查询模型（孪生体、数字模型）定义的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/definitionDetailById")
    public APIResponse<JSONObject> definitionDetailById(String id){
        log.info("ModelInformationController.definitionDetailById:根据id查询模型（孪生体、数字模型）的详情的请求参数id为:{}", id);
         APIResponse<JSONObject> response=new APIResponse<>();
        APIResponse<TwinningDefinition> response2 = modelInformationService.getModelInformationDefinitionDetailById(id);
         if(!APIResponse.success().getCode().equals(response2.getCode()) || response2.getData() == null) {
            return APIResponse.failure(response2.getCode(), response2.getMsg());
        }
        TwinningDefinition detail = response2.getData();
        String modelId = detail.getId();
        if(StrUtil.isBlank(modelId)){
            return APIResponse.failure();
        }
        LambdaQueryWrapper<ModelProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelProperty::getModelId,modelId);
        wrapper.orderByDesc(ModelBaseEntity::getCreateTime);
        List<ModelProperty> modelPropertyList = propertyService.list(wrapper);
        JSONObject data = JSONObject.parseObject( JSONObject.toJSONString(detail));
        if (CollUtil.isNotEmpty(modelPropertyList)) {
            Map<String, String> map = modelPropertyList.stream().filter(v -> StrUtil.isNotEmpty(v.getAspectId())).collect(Collectors.toMap(ModelProperty::getAspectId, ModelProperty::getAspectType));
            JSONArray propertyBindings = data.getJSONArray("propertyBindings");
            for (Object obj : propertyBindings) {
                JSONObject json = (JSONObject) obj;
                String aspectId = json.getString("aspectId");
                if (StrUtil.isNotEmpty(aspectId) && map.containsKey(aspectId)) {
                    ((JSONObject) obj).put("aspectType", map.get(aspectId));
                }
            }
        }
        log.info("ModelInformationController.definitionDetailById:根据id查询模型（孪生体、数字模型）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return APIResponse.success(data);
    }

    @Operation(
            summary = "模型定义详情（code）",
            description = "根据code查询模型（孪生体、数字模型）定义的详情",
            parameters = {
                    @Parameter(name = "code", description = "模型code", required = true, example = "DT_soldier", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/definitionDetailByCode")
    public APIResponse<TwinningDefinition> definitionDetailByCode(String code){
        log.info("ModelInformationController.definitionDetailByCode:根据code查询模型（孪生体、数字模型）的详情的请求参数code为:{}", code);
        APIResponse<TwinningDefinition> response = new APIResponse<>();
        response = modelInformationService.getModelInformationDefinitionDetailByCode(code);
        log.info("ModelInformationController.definitionDetailByCode:根据code查询模型（孪生体、数字模型）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "新增或保存",description = "模型（孪生体、数字模型）表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody ModelInformationVo modelInformationVo){
        log.info("ModelInformationController.saveOrUpdate:模型（孪生体、数字模型）表的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelInformationVo));
        APIResponse<Object> response = modelInformationService.saveOrUpdateModelInformation(modelInformationVo);
        log.info("ModelInformationController.saveOrUpdate:模型（孪生体、数字模型）表的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "新增或保存概述（MCP）",description = "模型概述（MCP）的新增或者保存接口", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            description = "模型信息，包括模型id和概述",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            type = "object",
                            requiredProperties = {"id", "note"},
                            properties = {
                                    @StringToClassMapItem(
                                            key = "id",
                                            value = String.class
                                    ),
                                    @StringToClassMapItem(
                                            key = "note",
                                            value = String.class
                                    )
                            }
                    )
            )
    ))
    @PostMapping(value = "/saveOrUpdateModel")
    public APIResponse<Object> saveOrUpdateModel(@RequestBody ModelInformation modelInformation){
        log.info("ModelInformationController.saveOrUpdateModel:模型概述（MCP）的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelInformation));
        APIResponse<Object> response = modelInformationService.saveOrUpdateModel(modelInformation);
        log.info("ModelInformationController.saveOrUpdateModel:模型概述（MCP）的新增或者保存接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "删除",
            description = "模型（孪生体、数字模型）表的删除接口",
            parameters = {
                    @Parameter(name = "ids", description = "主键id,多个之间用逗号分隔", required = true, example = "10,11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/delete")
    public APIResponse<List<String>> delete(String ids){
        log.info("ModelInformationController.delete:模型（孪生体、数字模型）表的删除接口请求参数为:{}", ids);
        APIResponse<List<String>> response = modelInformationService.deleteModelInformation(ids);
        log.info("ModelInformationController.delete:模型（孪生体、数字模型）表的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "树形菜单",description = "孪生体管理的树形菜单的加载")
    @GetMapping(value = "/getTreeNode")
    public APIResponse<List<Node>> getTreeNode(){
        log.info("ModelInformationController.getTreeNode:孪生体管理的树形菜单的加载请求参数,operationType为:{}", "");
        APIResponse<List<Node>> response=new APIResponse<>();
        response=modelInformationService.getTreeNode("");
        log.info("ModelInformationController.getTreeNode:孪生体管理的树形菜单的加载响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(summary = "本体树形菜单",description = "本体树形菜单的加载")
    @Parameters({
            @Parameter(name = "type", description = "本体树类型：org：组织结构树，other：非本体结构树，默认加载组织结构树，当为空串的时候也加载组织结构树, all：所有树形结构", required = false, example = "org", in = ParameterIn.QUERY)
    })
    @GetMapping(value = "/getOntologyTree")
    public APIResponse<JSONObject> getOntologyTree(@RequestParam("operationType") String operationType){
        log.info("ModelInformationController.getOntologyTree:孪生体管理的本体树形菜单的加载请求参数,operationType为:{}", "");
        APIResponse<JSONObject> response=new APIResponse<>();
        response=modelInformationService.getOntologyTree("",operationType);
        log.info("ModelInformationController.getOntologyTree:孪生体管理的本体树形菜单的加载响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "测试-模型发布",
            description = "模型（孪生体、数字模型）的发布接口",
            parameters = {
                    @Parameter(name = "id", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/release")
    public APIResponse<Object> release(String id){
        log.info("ModelInformationController.release:模型（孪生体、数字模型）的发布接口请求参数为:{}", id);
        APIResponse<Object> response = modelInformationService.release(id);
        ModelInformation modelInformation = modelInformationService.getById(id);
        //executorService.initTwinServiceByTwinCode(modelInformation.getCode());
        //改为调用builder
        executorService.initTwinServiceByTwinCodeV2(modelInformation.getCode());
        log.info("ModelInformationController.release:模型（孪生体、数字模型）的发布接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "测试-模型原始定义生成",
            description = "模型（孪生体、数字模型）的定义生成接口",
            parameters = {
                    @Parameter(name = "id", description = "模型id", required = true, example = "44d41970353849fd816352badbfc1017", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/definition")
    public APIResponse<TwinningDefinition> definition(String id){
        log.info("ModelInformationController.definition:模型（孪生体、数字模型）的定义接口请求参数为:{}", id);
        APIResponse<TwinningDefinition> response = APIResponse.success(modelInformationService.definition(id));
        log.info("ModelInformationController.definition:模型（孪生体、数字模型）的定义接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "获取全部孪生体",description = "获取全部孪生体")
    @GetMapping(value = "/getAllDigitalTwin")
    public APIResponse<List<ModelInformation>> getAllDigitalTwin(){
        return APIResponse.success(modelInformationService.getAllDigitalTwin());
    }

    @Operation(
            summary = "根据名称获取孪生体",
            description = "根据名称获取孪生体",
            parameters = {
                    @Parameter(name = "name", description = "孪生体名称", required = true, example = "组织", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getTwinByName")
    public APIResponse<ModelInformation> getTwinByName(String name){
        return APIResponse.success(modelInformationService.getTwinByName(name));
    }

    @Operation(summary = "面属性排序、显示设置信息",description = "面属性排序、显示设置信息")
    @PostMapping(value = "/saveModelPropertySetting")
    APIResponse<Object> saveModelPropertySetting(@RequestBody ModelPropertySetting setting){
        return modelInformationService.saveModelPropertySetting(setting);
    }

    @Operation(
            summary = "获取面属性设置",
            description = "获取面属性设置",
            parameters = {
                    @Parameter(name = "abilityCode", description = "能力code", required = true, example = "15523003548256", in = ParameterIn.QUERY),
                    @Parameter(name = "twinCode", description = "孪生体code", required = true, example = "DT_airport", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelPropertySetting")
    public APIResponse<ModelPropertySetting> getModelPropertySetting(String abilityCode, String twinCode){
        ModelPropertySetting setting = modelInformationService.getModelPropertySetting(abilityCode, twinCode);
        return APIResponse.success(setting);
    }

    @Operation(summary = "[精简] 新增（含属性）",description = "模型（孪生体）的新增接口")
    @PostMapping(value = "/saveOrUpdateAddS")
    public APIResponse<Object> saveOrUpdateAddS(@RequestBody FullModelInformationVo modelInformationVo){
        log.info("ModelInformationController.saveOrUpdateAddS:模型（孪生体）的新增接口请求参数为:{}", JSONObject.toJSONString(modelInformationVo));
        ModelInformationVo realModelInformation = new ModelInformationVo();
        realModelInformation.setId(modelInformationVo.getId());
        realModelInformation.setName(modelInformationVo.getName());
        if (StrUtil.isNotEmpty(modelInformationVo.getName())) {
            realModelInformation.setCode("DT_" + HashUtil.fnvHash(modelInformationVo.getName()));
        }
        realModelInformation.setDescription(modelInformationVo.getDescription());
        realModelInformation.setParentId(modelInformationVo.getParentId());
        APIResponse<Object> response = modelInformationService.saveOrUpdateModelInformation(realModelInformation);

        if (ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
            ModelPropertyVo prop = new ModelPropertyVo();
            prop.setName("基本信息");
            prop.setCode("PROP_generalPropertyCode");
            prop.setDescription("基本信息");
            prop.setAspectType(AspectType.DATA_SCHEMA.getName());
            prop.setModelId(response.getData() + "");
            prop.setPersonal(true);

            SchemaModelCmd schema = new SchemaModelCmd();
            schema.setName(modelInformationVo.getName());
            schema.setCode("DS_" + HashUtil.fnvHash(modelInformationVo.getName()));
            schema.setDescription(modelInformationVo.getDescription());

            List<SchemaModelProperty> propertyList = new ArrayList<>();
            if (modelInformationVo.getProperties() != null) {
                for (SimpleSchemaModelPropertyVo propertyVo : modelInformationVo.getProperties()) {
                    SchemaModelProperty tmpProperty = new SchemaModelProperty();
                    tmpProperty.setCode(propertyVo.getCode());
                    tmpProperty.setName(propertyVo.getName());
                    tmpProperty.setDescription(propertyVo.getDescription());
                    tmpProperty.setPersistence("1");
                    tmpProperty.setDataType(propertyVo.getDataType());
                    tmpProperty.setDescription(propertyVo.getDescription());
                    propertyList.add(tmpProperty);
                }
            }
            schema.setPropertyList(propertyList);
            prop.setDataSchemaVo(schema);
            response = propertyService.saveOrUpdateModelProperty(prop);
        }
        log.info("ModelInformationController.saveOrUpdateAddS:模型（孪生体）的新增接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(summary = "[精简] 修改（含属性）",description = "模型（孪生体）的修改接口")
    @PostMapping(value = "/saveOrUpdateEditS")
    public APIResponse<Object> saveOrUpdateEditS(@RequestBody FullModelInformationVo modelInformationVo){
        log.info("ModelInformationController.saveOrUpdateEditS:模型（孪生体）的修改接口请求参数为:{}", JSONObject.toJSONString(modelInformationVo));
        ModelInformationVo realModelInformation = new ModelInformationVo();
        if (StrUtil.isEmpty(modelInformationVo.getId())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "[参数错误] 缺少id!");
        }
        ModelInformation modelInformation = modelInformationService.getById(modelInformationVo.getId());
        if (!modelInformation.getCode().equals(modelInformationVo.getCode())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "[参数错误] code不正确!");
        }
        realModelInformation.setId(modelInformationVo.getId());
        realModelInformation.setName(modelInformationVo.getName());
        realModelInformation.setCode(modelInformation.getCode());
        realModelInformation.setDescription(modelInformationVo.getDescription());
        realModelInformation.setParentId(modelInformationVo.getParentId());
        APIResponse<Object> response = modelInformationService.saveOrUpdateModelInformation(realModelInformation);

        if (ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
            String modelId = response.getData() + "";
            ModelPropertyVo prop = new ModelPropertyVo();
            List<ModelProperty> modelPropertyList = propertyService.listByModelId(modelId);
            if (modelPropertyList != null && !modelPropertyList.isEmpty()) {
                prop = JSON.parseObject(JSON.toJSONString(modelPropertyList.get(0)), ModelPropertyVo.class);
            }
            prop.setName("基本信息");
            prop.setCode("PROP_generalPropertyCode");
            prop.setDescription("基本信息");
            prop.setAspectType(AspectType.DATA_SCHEMA.getName());
            prop.setModelId(response.getData() + "");
            prop.setPersonal(true);

            SchemaModelCmd schema = new SchemaModelCmd();
            SchemaModelInformation schemaModelInformation = schemaModelInformationService.getById(prop.getAspectId());
            if (schemaModelInformation == null) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "[参数错误] AspectId不正确!");
            }
            schema = JSON.parseObject(JSON.toJSONString(schemaModelInformation), SchemaModelCmd.class);
            schema.setName(modelInformationVo.getName());
            schema.setCode(schemaModelInformation.getCode());
            schema.setDescription(modelInformationVo.getDescription());

            List<SchemaModelProperty> propertyList = new ArrayList<>();
            if (modelInformationVo.getProperties() != null) {
                for (SimpleSchemaModelPropertyVo propertyVo : modelInformationVo.getProperties()) {
                    SchemaModelProperty tmpProperty = new SchemaModelProperty();
                    tmpProperty.setId(propertyVo.getId());
                    tmpProperty.setCode(propertyVo.getCode());
                    tmpProperty.setName(propertyVo.getName());
                    tmpProperty.setDescription(propertyVo.getDescription());
                    tmpProperty.setPersistence("1");
                    tmpProperty.setDataType(propertyVo.getDataType());
                    tmpProperty.setDescription(propertyVo.getDescription());
                    propertyList.add(tmpProperty);
                }
            }
            schema.setPropertyList(propertyList);
            prop.setDataSchemaVo(schema);
            response = propertyService.saveOrUpdateModelProperty(prop);
        }
        log.info("ModelInformationController.saveOrUpdateEditS:模型（孪生体）的修改接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @Operation(
            summary = "[精简] 详情（id）",
            description = "根据id查询模型（本体）的详情",
            parameters = {
                    @Parameter(name = "id", description = "主键id", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailByIdS")
    public APIResponse<FullModelInformationVo> detailByIdS(String id){
        log.info("ModelInformationController.detailByIdS:根据id查询模型（孪生体）的详情的请求参数id为:{}", id);
        APIResponse<FullModelInformationVo> retResp = APIResponse.failure();
        APIResponse<ModelInformationVo> response = modelInformationService.getModelInformationDetailById(id);
        if (ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
            FullModelInformationVo retVo = new FullModelInformationVo();
            ModelInformationVo data = response.getData();
            retVo.setId(data.getId());
            retVo.setCode(data.getCode());
            retVo.setName(data.getName());
            retVo.setDescription(data.getDescription());
            retVo.setParentId(data.getParentId());

            List<ModelProperty> modelPropertyList = propertyService.listByModelId(data.getId());
            if (modelPropertyList != null && !modelPropertyList.isEmpty()) {
                ModelProperty modelProperty = modelPropertyList.get(0);

                SimpleSchemaModelInformationVo simpleSchemaModelInformationVo = new SimpleSchemaModelInformationVo();
                APIResponse<SchemaModelCmd> schemaModelInformationResp = schemaModelInformationService.getSchemaModelInformationDetailById(modelProperty.getAspectId());
                if (ResponseCode.SUCCESS.getCode().equals(schemaModelInformationResp.getCode())) {
                    SchemaModelCmd schemaModelCmd = schemaModelInformationResp.getData();
                    simpleSchemaModelInformationVo.setId(schemaModelCmd.getId());
                    List<SimpleSchemaModelPropertyVo> schemaProperties = new ArrayList<>();
                    if (schemaModelCmd.getPropertyList() != null && !schemaModelCmd.getPropertyList().isEmpty()) {
                        for (SchemaModelProperty property : schemaModelCmd.getPropertyList()) {
                            SimpleSchemaModelPropertyVo simpleSchemaModelPropertyVo = new SimpleSchemaModelPropertyVo();
                            simpleSchemaModelPropertyVo.setId(property.getId());
                            simpleSchemaModelPropertyVo.setCode(property.getCode());
                            simpleSchemaModelPropertyVo.setName(property.getName());
                            simpleSchemaModelPropertyVo.setDescription(property.getDescription());
                            simpleSchemaModelPropertyVo.setDataType(property.getDataType());
                            schemaProperties.add(simpleSchemaModelPropertyVo);
                        }
                        retVo.setProperties(schemaProperties);
                    }
                }
            }
            retResp = APIResponse.success(retVo);
        }
        log.info("ModelInformationController.detailByIdS:根据id查询模型（孪生体）的详情的响应结果为:{}", JSONObject.toJSONString(retResp));
        return retResp;
    }

    @Operation(
            summary = "[精简] 详情（name）",
            description = "根据名称查询模型（本体）的详情",
            parameters = {
                    @Parameter(name = "name", description = "名称", required = true, example = "11", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/detailByNameS")
    public APIResponse<FullModelInformationVo> detailByNameS(String name){
        log.info("ModelInformationController.detailByNameS:根据名称查询模型的详情的请求参数name为:{}", name);
        APIResponse<FullModelInformationVo> retResp = APIResponse.failure();
        LambdaQueryWrapper<ModelInformation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelInformation::getName, name);
        List<ModelInformation> list = modelInformationService.list(wrapper);
        if (list == null) {
            return APIResponse.success(ResponseCode.SUCCESS.getCode(), "无数据!");
        }
        if (!list.isEmpty()) {
            if (list.size() > 1) {
                List<String> ids = list.stream().map(ModelInformation::getId).toList();
                log.error("ModelInformationController.detailByNameS:根据名称查询模型,出现同名的模型,id为:{}", JSONObject.toJSONString(ids));
            }
            ModelInformation modelInformation = list.get(0);
            return detailByIdS(modelInformation.getId());
        }
        log.info("ModelInformationController.detailByNameS:根据名称查询模型的详情的响应结果为:{}", JSONObject.toJSONString(retResp));
        return retResp;
    }

    @Operation(
            summary = "[精简] 列表（分页）",
            description = "模型（孪生体）的分页查询列表",
            parameters = {
                    @Parameter(name = "parentId", description = "父孪生体id", required = false, example = "c0771e783a83473c9d2bf1b627c9cc99", in = ParameterIn.QUERY),
                    @Parameter(name = "search", description = "搜索关键字（名称、编码、描述）", required = false, example = "小学", in = ParameterIn.QUERY),
                    @Parameter(name = "current", description = "当前页", required = true, example = "1", in = ParameterIn.QUERY),
                    @Parameter(name = "size", description = "页大小", required = true, example = "20", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = "/getModelInformationPageListS")
    public APIResponse<IPage<SimpleModelInformationVo>> getModelInformationPageListS(String parentId, String search,
                                                                                    @RequestParam(value = "current", defaultValue = "1") long current,
                                                                                    @RequestParam(value = "size", defaultValue = "10") long size){
        log.info("ModelInformationController.getModelInformationPageList:模型（孪生体、数字模型）的分页查询列表请求参数为:{}，{}，{}", search, current, size);
        APIResponse<IPage<SimpleModelInformationVo>> retResponse = APIResponse.failure();
        APIResponse<IPage<ModelInformationVo>> response = modelInformationService.getModelInformationPageList(parentId, search, current, size, OriginType.UserDef.name());
        IPage<ModelInformationVo> data = response.getData();
        if (data != null) {
            List<ModelInformationVo> list = data.getRecords();
            if (list != null && !list.isEmpty()) {
                List<SimpleModelInformationVo> simpleList = new ArrayList<>();
                for (ModelInformationVo vo : list) {
                    SimpleModelInformationVo realVo = new SimpleModelInformationVo();
                    realVo.setId(vo.getId());
                    realVo.setCode(vo.getCode());
                    realVo.setName(vo.getName());
                    realVo.setDescription(vo.getDescription());
                    realVo.setParentId(vo.getParentId());
                    simpleList.add(realVo);
                }
                IPage<SimpleModelInformationVo> page = new Page<>(data.getCurrent(), data.getSize(), data.getTotal());
                page.setRecords(simpleList);
                retResponse = APIResponse.success(page);
            }
        }
        log.info("ModelInformationController.getModelInformationPageList:模型（孪生体、数字模型）的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return retResponse;
    }
}
