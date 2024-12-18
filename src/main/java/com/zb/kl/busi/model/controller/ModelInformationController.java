package com.zb.kl.busi.model.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.digital_thread.service.IExecutorService;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.entity.ModelPropertySetting;
import com.zb.kl.busi.model.vo.ModelInformationVo;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.util.tree.Node;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.security.CodeSource;
import java.util.List;

/**
 * <p>
 * 模型（孪生体、数字模型）表控制器
 * </p>
 *
 * @author qianyue
 * @since 2024-08-26 11:15:32
 */
@Slf4j
@Api(value = "模型（孪生体、数字模型）",tags = "模型（孪生体、数字模型）")
@RestController
@RequestMapping("/modelInformation")
public class ModelInformationController {

    @Resource
    private IModelInformationService modelInformationService;
    @Resource
    private IExecutorService executorService;

    @ApiOperation(value = "查询列表（分页）",notes = "模型（孪生体、数字模型）的分页查询列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "parentId",value = "父孪生体id",dataType = "String",required = false,example = "c0771e783a83473c9d2bf1b627c9cc99"),
            @ApiImplicitParam(paramType = "query",name = "search",value = "搜索关键字（名称、编码、描述）",dataType = "String",required = false,example = "小学"),
            @ApiImplicitParam(paramType = "query",name = "current",value = "当前页",dataType = "Long",required = true,example = "1"),
            @ApiImplicitParam(paramType = "query",name = "size",value = "页大小",dataType = "Long",required = true,example = "20")
    })
    @GetMapping(value = "/getModelInformationPageList")
    public APIResponse<IPage<ModelInformationVo>> getModelInformationPageList(String parentId, String search,
                                                                            @RequestParam(value = "current", defaultValue = "0") long current,
                                                                            @RequestParam(value = "size", defaultValue = "20") long size){
        log.info("ModelInformationController.getModelInformationPageList:模型（孪生体、数字模型）的分页查询列表请求参数为:{}，{}，{}", search, current, size);
        APIResponse<IPage<ModelInformationVo>> response=new APIResponse<>();
        response = modelInformationService.getModelInformationPageList(parentId, search, current, size);
        log.info("ModelInformationController.getModelInformationPageList:模型（孪生体、数字模型）的分页查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "查询列表",notes = "模型（孪生体、数字模型）的查询列表")
    @GetMapping(value = "/getModelInformationList")
    public APIResponse<List<ModelInformation>> getModelInformationList(ModelInformation modelInformation){
        log.info("ModelInformationController.getModelInformationList:模型（孪生体、数字模型）的查询列表请求参数为:{}", JSONObject.toJSONString(modelInformation));
        APIResponse<List<ModelInformation>> response=new APIResponse<>();
        response=modelInformationService.getModelInformationList(modelInformation);
        log.info("ModelInformationController.getModelInformationList:模型（孪生体、数字模型）的查询列表响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型详情（id）",notes = "根据id查询模型（孪生体、数字模型）的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/detailById")
    public APIResponse<ModelInformation> detailById(String id){
        log.info("ModelInformationController.detailById:根据id查询模型（孪生体、数字模型）的详情的请求参数id为:{}", id);
        APIResponse<ModelInformation> response=new APIResponse<>();
        response=modelInformationService.getModelInformationDetailById(id);
        log.info("ModelInformationController.detailById:根据id查询模型（孪生体、数字模型）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型定义详情（id）",notes = "根据id查询模型（孪生体、数字模型）定义的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "主键id",dataType = "String",required = true,example = "11")
    })
    @GetMapping(value = "/definitionDetailById")
    public APIResponse<TwinningDefinition> definitionDetailById(String id){
        log.info("ModelInformationController.definitionDetailById:根据id查询模型（孪生体、数字模型）的详情的请求参数id为:{}", id);
        APIResponse<TwinningDefinition> response = new APIResponse<>();
        response = modelInformationService.getModelInformationDefinitionDetailById(id);
        log.info("ModelInformationController.definitionDetailById:根据id查询模型（孪生体、数字模型）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "模型定义详情（code）",notes = "根据code查询模型（孪生体、数字模型）定义的详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "code",value = "模型code",dataType = "String",required = true,example = "DT_soldier")
    })
    @GetMapping(value = "/definitionDetailByCode")
    public APIResponse<TwinningDefinition> definitionDetailByCode(String code){
        log.info("ModelInformationController.definitionDetailByCode:根据code查询模型（孪生体、数字模型）的详情的请求参数code为:{}", code);
        APIResponse<TwinningDefinition> response = new APIResponse<>();
        response = modelInformationService.getModelInformationDefinitionDetailByCode(code);
        log.info("ModelInformationController.definitionDetailByCode:根据code查询模型（孪生体、数字模型）的详情的响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "新增或保存",notes = "模型（孪生体、数字模型）表的新增或者保存接口")
    @PostMapping(value = "/saveOrUpdate")
    public APIResponse<Object> saveOrUpdate(@RequestBody ModelInformationVo modelInformationVo){
        log.info("ModelInformationController.saveOrUpdate:模型（孪生体、数字模型）表的新增或者保存接口请求参数为:{}", JSONObject.toJSONString(modelInformationVo));
        APIResponse<Object> response = modelInformationService.saveOrUpdateModelInformation(modelInformationVo);
        log.info("ModelInformationController.saveOrUpdate:模型（孪生体、数字模型）表的新增或者保存接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "删除",notes = "模型（孪生体、数字模型）表的删除接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "ids",value = "主键id,多个之间用逗号分隔",dataType = "String",required = true,example = "10,11")
    })
    @GetMapping(value = "/delete")
    public APIResponse<List<String>> delete(String ids){
        log.info("ModelInformationController.delete:模型（孪生体、数字模型）表的删除接口请求参数为:{}", ids);
        APIResponse<List<String>> response = modelInformationService.deleteModelInformation(ids);
        log.info("ModelInformationController.delete:模型（孪生体、数字模型）表的删除接口响应参数为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "树形菜单",notes = "孪生体管理的树形菜单的加载")
    @GetMapping(value = "/getTreeNode")
    public APIResponse<List<Node>> getTreeNode(){
        log.info("ModelInformationController.getTreeNode:孪生体管理的树形菜单的加载请求参数,operationType为:{}", "");
        APIResponse<List<Node>> response=new APIResponse<>();
        response=modelInformationService.getTreeNode("");
        log.info("ModelInformationController.getTreeNode:孪生体管理的树形菜单的加载响应参数为:{}", JSON.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "测试-模型发布",notes = "模型（孪生体、数字模型）的发布接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "模型id",dataType = "String",required = true,example = "44d41970353849fd816352badbfc1017")
    })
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

    @ApiOperation(value = "测试-模型原始定义生成",notes = "模型（孪生体、数字模型）的定义生成接口")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "id",value = "模型id",dataType = "String",required = true,example = "44d41970353849fd816352badbfc1017")
    })
    @GetMapping(value = "/definition")
    public APIResponse<TwinningDefinition> definition(String id){
        log.info("ModelInformationController.definition:模型（孪生体、数字模型）的定义接口请求参数为:{}", id);
        APIResponse<TwinningDefinition> response = APIResponse.success(modelInformationService.definition(id));
        log.info("ModelInformationController.definition:模型（孪生体、数字模型）的定义接口响应结果为:{}", JSONObject.toJSONString(response));
        return response;
    }

    @ApiOperation(value = "获取全部孪生体",notes = "获取全部孪生体")
    @GetMapping(value = "/getAllDigitalTwin")
    public APIResponse<List<ModelInformation>> getAllDigitalTwin(){
        return APIResponse.success(modelInformationService.getAllDigitalTwin());
    }

    @ApiOperation(value = "根据名称获取孪生体",notes = "根据名称获取孪生体")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "name",value = "孪生体名称",dataType = "String",required = true,example = "组织")
    })
    @GetMapping(value = "/getTwinByName")
    public APIResponse<ModelInformation> getTwinByName(String name){
        return APIResponse.success(modelInformationService.getTwinByName(name));
    }

    @ApiOperation(value = "面属性排序、显示设置信息",notes = "面属性排序、显示设置信息")
    @PostMapping(value = "/saveModelPropertySetting")
    APIResponse<Object> saveModelPropertySetting(@RequestBody ModelPropertySetting setting){
        return modelInformationService.saveModelPropertySetting(setting);
    }

    @ApiOperation(value = "获取面属性设置",notes = "获取面属性设置")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query",name = "abilityCode",value = "能力code",dataType = "String",required = true, example = "15523003548256"),
            @ApiImplicitParam(paramType = "query",name = "twinCode",value = "孪生体code",dataType = "String",required = true, example = "DT_airport"),
    })
    @GetMapping(value = "/getModelPropertySetting")
    public APIResponse<ModelPropertySetting> getModelPropertySetting(String abilityCode, String twinCode){
        ModelPropertySetting setting = modelInformationService.getModelPropertySetting(abilityCode, twinCode);
        if(setting != null){
            return APIResponse.success(setting);
        }
        return APIResponse.failure(7,"未找到对应的设置信息");
    }
}
