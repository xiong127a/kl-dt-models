package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.model.entity.ModelService;
import com.zb.kl.busi.model.entity.ModelServiceInfo;
import com.zb.kl.busi.model.service.IModelServiceInfoService;
import com.zb.kl.busi.model.vo.ModelServiceExternalVo;
import com.zb.kl.busi.model.vo.ModelServiceInfoVo;
import com.zb.kl.busi.model.vo.ModelServiceVo;
import com.zb.kl.busi.model.mapper.ModelServiceMapper;
import com.zb.kl.busi.model.service.IModelServiceService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinService;
import com.zb.kl.busi.twinArrange.enums.ExternalServiceState;
import com.zb.kl.busi.twinArrange.enums.ProcessTypeEnum;
import com.zb.kl.busi.twinArrange.service.RuleService;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.util.UuidUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.APIResponse;

import javax.annotation.Resource;

/**
 * <p>
 * 服务（孪生体、数字模型等） 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-29 14:26:31
 */
@Slf4j
@Service
@Transactional
public class ModelServiceServiceImpl extends ServiceImpl<ModelServiceMapper, ModelService> implements IModelServiceService {

    @Autowired
    private  ObjectMapper objectMapper;
    @Resource
    private CommonInterface commonInterface;
    @Resource
    private RuleService ruleService;
    @Resource
    private IModelServiceInfoService modelServiceInfoService;

    @Override
    public APIResponse<List<ModelService>> getModelServiceList(ModelService modelService){
        APIResponse<List<ModelService>> response=new APIResponse<>();
        try{
            log.info("ModelServiceServiceImpl.getModelServiceList,服务（孪生体、数字模型等）查询列表的请求参数为:{}",JSONObject.toJSONString(modelService));
            List<ModelService> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelService)){
                Map<String, Object> map = objectMapper.convertValue(modelService, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelServiceServiceImpl.getModelServiceList,服务（孪生体、数字模型等）查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelServiceServiceImpl.getModelServiceList,服务（孪生体、数字模型等）查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<IPage<ModelService>> getModelServicePageList(String modelId, String search, OriginType originType, String processType, long current, long size){
        APIResponse<IPage<ModelService>> response=new APIResponse<>();
        try{
            log.info("ModelServiceServiceImpl.getModelServicePageList,服务（孪生体、数字模型等）分页查询列表的请求参数为: modelId:{}，search:{}，originType:{}，processType:{}，current:{}，size:{}", modelId, search, originType, processType, current, size);
            IPage<ModelService> page = null;
            LambdaQueryWrapper<ModelService> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelService::getModelId, modelId);
            if (StrUtil.isNotEmpty(search)) {
                wrapper.like(ModelService::getName, search).or();
                wrapper.like(ModelService::getCode, search).or();
                wrapper.like(ModelService::getDescription, search);

            }
            if (originType != null) {
                wrapper.eq(ModelService::getOriginType, originType);
            }
            if (StrUtil.isNotEmpty(processType)) {
                wrapper.eq(ModelService::getProcessType, processType);
            }
            page = this.page(new Page<>(current, size), wrapper);
            response = APIResponse.success(page);
            log.info("ModelServiceServiceImpl.getModelServicePageList,服务（孪生体、数字模型等）分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelServiceServiceImpl.getModelServicePageList,服务（孪生体、数字模型等）分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<ModelServiceVo> getModelServiceDetailById(String id) {
        APIResponse<ModelServiceVo> response = new APIResponse<>();
        try {
            log.info("ModelServiceServiceImpl.getModelServiceDetailById,服务（孪生体、数字模型等）的详情的请求参数id为:{}", id);
            ModelServiceVo modelServiceVo = new ModelServiceVo();
            if (StrUtil.isNotBlank(id)) {
                ModelService modelService = this.getById(id);
                if (modelService != null) {
//                    modelServiceVo = (ModelServiceVo) modelService; // cast error.
                    modelServiceVo = JSONObject.parseObject(JSONObject.toJSONString(modelService), ModelServiceVo.class);
                    LambdaQueryWrapper<ModelServiceInfo> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(ModelServiceInfo::getServiceId, id);
                    List<ModelServiceInfo> list = modelServiceInfoService.list(wrapper);
//                    List<ModelServiceInfoVo> listVo = list.stream().map(e -> (ModelServiceInfoVo) e).toList(); // cast error.
                    List<ModelServiceInfoVo> listVo = JSONObject.parseArray(JSONArray.toJSONString(list), ModelServiceInfoVo.class);
                            modelServiceVo.setServiceInfos(listVo);
                }
            }
            response = APIResponse.success(modelServiceVo);
            log.info("ModelServiceServiceImpl.getModelServiceDetailById,服务（孪生体、数字模型等）的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("ModelServiceServiceImpl.getModelServiceDetailById,服务（孪生体、数字模型等）的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse<Object> saveOrUpdateModelService(ModelServiceVo modelServiceVo){
        APIResponse<Object> response=new APIResponse<>();
        try{
            log.info("ModelServiceServiceImpl.saveOrUpdateModelService,服务（孪生体、数字模型等）新增或者修改的请求参数为:{}",JSONObject.toJSONString(modelServiceVo));
            APIResponse<Object> checkResponse = checkService(modelServiceVo);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), checkResponse.getCode())) {
                return checkResponse;
            }
//            ModelService modelService = JSONObject.parseObject(JSONObject.toJSONString(modelServiceVo), ModelService.class);
            ModelService modelService;
            modelService = modelServiceVo;
            if(StrUtil.isNotBlank(modelService.getId())){
                modelService.setUpdaterId(commonInterface.getUserId());
                modelService.setUpdateTime(LocalDateTime.now());
            } else {
                modelService.setId(IdUtil.simpleUUID());
                modelService.setDeleted(false);
                modelService.setCreatorId(commonInterface.getUserId());
                modelService.setUpdaterId(commonInterface.getUserId());
                modelService.setCreateTime(LocalDateTime.now());
                modelService.setUpdateTime(LocalDateTime.now());
                modelService.setOriginType(OriginType.UserDef);
                modelService.setOriginId(modelService.getModelId());
            }
            String processType = modelService.getProcessType();
            if (processType.equalsIgnoreCase(ProcessTypeEnum.DROOLS.getDesc())) {
                //生成规则drl内容
                String drl = ruleService.generateDrl(modelService);
                if (CharSequenceUtil.isEmpty(drl)){
                    return APIResponse.failure(1, "规则DRL内容生成失败！");
                }
                modelService.setSource(drl);
                modelService.setResponseName("result");
                modelService.setResponseType(DataType.NOTHING.friendlyName());
            }
            boolean flag = this.saveOrUpdate(modelServiceVo);
            if(flag){
                response=APIResponse.success(0,"成功!");
            }else {
                response=APIResponse.failure(1,"失败!");
            }
            List<ModelServiceInfoVo> modelServiceInfoList = modelServiceVo.getServiceInfos();
            LambdaQueryWrapper<ModelServiceInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ModelServiceInfo::getServiceId, modelService.getId());
            modelServiceInfoService.remove(wrapper);
            if(CollectionUtils.isNotEmpty(modelServiceInfoList)){
                modelServiceInfoList.forEach(service ->{
                    if(StringUtils.isEmpty(service.getId())){
                        service.setId(UuidUtil.getUuid());
                    }
                    service.setServiceId(modelService.getId());
                });
                List<ModelServiceInfo> infoList = new ArrayList<>();
                for (ModelServiceInfoVo vo : modelServiceInfoList) {
                    ModelServiceInfo info = (ModelServiceInfo) vo;
                    info.setUpdaterId(commonInterface.getUserId());
                    info.setCreatorId(commonInterface.getUserId());
                    info.setDeleted(false);
                    info.setCreateTime(LocalDateTime.now());
                    info.setUpdateTime(LocalDateTime.now());
                    infoList.add(info);
                }
                modelServiceInfoService.saveBatch(infoList);
            }

            log.info("ModelServiceServiceImpl.saveOrUpdateModelService,服务（孪生体、数字模型等）新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelServiceServiceImpl.saveOrUpdateModelService,服务（孪生体、数字模型等）新增或者修改的异常:",e);
        }
        return response;
    }

    private APIResponse<Object> checkService(ModelServiceVo modelServiceVo) {
        // 检查parentId是否填写
        if (StrUtil.isEmpty(modelServiceVo.getName())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，名称[name]缺失！");
        }
        // 检查code是否填写
        if (StrUtil.isEmpty(modelServiceVo.getCode())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]缺失！");
        }
        // 检查code是否重复
//        LambdaQueryWrapper<ModelService> wrapper = new LambdaQueryWrapper<>();
//        wrapper.eq(ModelService::getCode, modelServiceVo.getCode());
//        List<ModelService> list = this.list(wrapper);
//        if (!list.isEmpty()) {
//            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]已存在！");
//        }
        return APIResponse.success();
    }

    @Override
    public APIResponse<Object> deleteModelService(String ids) {
        APIResponse<Object> response=new APIResponse<>();
        try{
            log.info("ModelServiceServiceImpl.deleteModelService,服务（孪生体、数字模型等）删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                for (String serviceId : idList) {
                    LambdaQueryWrapper<ModelServiceInfo> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(ModelServiceInfo::getServiceId, serviceId);
                    modelServiceInfoService.remove(wrapper);
                }
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");
                }
            }
            log.info("ModelServiceServiceImpl.deleteModelService,服务（孪生体、数字模型等）删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelServiceServiceImpl.deleteModelService,服务（孪生体、数字模型等）删除异常:",e);
        }
        return response;
    }

    public APIResponse<Object> external(List<ModelServiceExternalVo> externalVoList) {
        log.info("ModelServiceServiceImpl.external,服务（孪生体、数字模型等）对外操作的请求参数为:{}",JSONObject.toJSONString(externalVoList));
        APIResponse<Object> response = null;
        if (CollectionUtils.isNotEmpty(externalVoList)) {
            try {
                for (ModelServiceExternalVo externalVo : externalVoList) {
                    LambdaUpdateWrapper<ModelService> wrapper = new LambdaUpdateWrapper<>();
                    wrapper.eq(ModelService::getId, externalVo.getId());
                    wrapper.set(ModelService::getExternal, externalVo.isExternal());
                    this.update(wrapper);
                }
                response = APIResponse.success(0, "成功!");
            } catch (Exception e) {
                log.error(e.getMessage());
                response = APIResponse.success(0, "失败!");
            }
        }
        log.info("ModelServiceServiceImpl.external,服务（孪生体、数字模型等）对外操作的响应结果为:{}",JSONObject.toJSONString(response));
        return APIResponse.success(0, "成功!");
    }
}