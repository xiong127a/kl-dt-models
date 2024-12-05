package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.model.entity.*;
import com.zb.kl.busi.model.service.IModelCommonService;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * .
 *
 * @author qianyue
 * @since 2024-10-11
 */
@Slf4j
@Component
@Transactional
public class ModelCommonServiceImpl<M extends BaseMapper<T>, T extends ModelBaseEntity> extends ServiceImpl<M, T> implements IModelCommonService<T> {

    @Resource
    protected IModelInformationService informationService;

    @Override
    public List<T> listByModelId(String modelId) {
        LambdaQueryWrapper<T> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(T::getModelId, modelId);
        return this.list(wrapper);
    }

    protected APIResponse<Object> check(T modelElementVo) {
        // 检查name是否填写
        if (StrUtil.isEmpty(modelElementVo.getName())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，名称[name]缺失！");
        }
        // 检查code是否填写
        if (StrUtil.isEmpty(modelElementVo.getCode())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code]缺失！");
        }
        // 检查modelId是否填写
        if (StrUtil.isEmpty(modelElementVo.getModelId())) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]缺失！");
        } else {
            ModelInformation modelInformation = informationService.getById(modelElementVo.getModelId());
            if (modelInformation == null) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]错误，对应模型不存在！");
            }
        }
        if (StrUtil.isEmpty(modelElementVo.getId())) {
            // 新增code不能重复
            LambdaQueryWrapper<T> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(T::getCode, modelElementVo.getCode());
            wrapper.eq(T::getModelId, modelElementVo.getModelId());
            List<T> list = this.list(wrapper);
            if (!list.isEmpty()) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code][" + modelElementVo.getCode() + "]已存在！");
            }
            // 新增name不能重复
            if (!(modelElementVo instanceof ModelRelation)) {
                LambdaQueryWrapper<T> wrapper2 = new LambdaQueryWrapper<>();
                wrapper2.eq(T::getName, modelElementVo.getName());
                wrapper2.eq(T::getModelId, modelElementVo.getModelId());
                List<T> list2 = this.list(wrapper2);
                if (!list2.isEmpty()) {
                    return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，名称[name][" + modelElementVo.getName() + "]已存在！");
                }
            }
        } else {
            LambdaQueryWrapper<T> idWrapper = new LambdaQueryWrapper<>();
            idWrapper.eq(T::getId, modelElementVo.getId());
            idWrapper.eq(T::getModelId, modelElementVo.getModelId());
            List<T> idList = this.list(idWrapper);
            if (idList.isEmpty()) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), String.format("保存失败，该id[%s]下无对应数据！", modelElementVo.getId()));
            }
            // 编辑code不能重复
            LambdaQueryWrapper<T> codeWrapper = new LambdaQueryWrapper<>();
            codeWrapper.eq(T::getCode, modelElementVo.getCode());
            codeWrapper.eq(T::getId, modelElementVo.getId());
            codeWrapper.eq(T::getModelId, modelElementVo.getModelId());
            List<T> codeList = this.list(codeWrapper);
            if (codeList.size() > 1) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，编码[code][" + modelElementVo.getCode() + "]已存在！");
            }
            // 编辑name不能重复
            if (!(modelElementVo instanceof ModelRelation)) {
                LambdaQueryWrapper<T> nameWrapper = new LambdaQueryWrapper<>();
                nameWrapper.eq(T::getName, modelElementVo.getName());
                nameWrapper.eq(T::getId, modelElementVo.getId());
                nameWrapper.eq(T::getModelId, modelElementVo.getModelId());
                List<T> nameList = this.list(nameWrapper);
                if (nameList.size() > 1) {
                    return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，名称[name][" + modelElementVo.getName() + "]已存在！");
                }
            }
        }
        return APIResponse.success();
    }

    @Override
    public boolean deleteByModelId(String modelId) {
        LambdaUpdateWrapper<T> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(T::getModelId, modelId);
        List<T> list = this.list(wrapper);
        List<String> idList = list.stream().map(T::getId).toList();
        if (!idList.isEmpty()) {
            APIResponse<Object> response = deleteModelEvent(String.join(",", idList));
            return ResponseCode.SUCCESS.getCode().equals(response.getCode());
        }
        return false;
    }

    public APIResponse<Object> deleteModelEvent(String ids) {
        APIResponse<Object> response = APIResponse.failure(1,"删除失败!");
        try{
            log.info("ModelCommonServiceImpl.deleteModelEvent,模型（孪生体）事件删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                HashSet<String> modelIdSet = new HashSet<>();
                for (String id : idList) {
                    T modelEvent = this.getById(id);
                    modelIdSet.add(modelEvent.getModelId());
                }
                if (modelIdSet.size() != 1) {
                    return APIResponse.failure(1,"删除失败！集合中包含不同模型事件！");
                }
//                for (String eventId : idList) {
//                    LambdaQueryWrapper<ModelEventField> wrapper = new LambdaQueryWrapper<>();
//                    wrapper.eq(ModelEventField::getEventId, eventId);
//                    eventParamService.remove(wrapper);
//                    // 删除事件支撑数据（能力相关）
//                    eventSupportService.deleteByEventId(eventId);
//                }
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response = APIResponse.success(0,"删除成功!", new ArrayList<>(modelIdSet).get(0));
                }
            }
            log.info("ModelCommonServiceImpl.deleteModelEvent,模型（孪生体）事件删除的响应参数为:{}", JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelCommonServiceImpl.deleteModelEvent,模型（孪生体）事件删除异常:{}", e.getMessage());
        }
        return response;
    }

}
