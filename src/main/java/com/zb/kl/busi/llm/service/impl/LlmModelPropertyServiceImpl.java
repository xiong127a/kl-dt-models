package com.zb.kl.busi.llm.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.llm.entity.LlmModelInformation;
import com.zb.kl.busi.llm.entity.LlmModelProperty;
import com.zb.kl.busi.llm.service.ILlmModelInformationService;
import com.zb.kl.busi.llm.vo.LlmModelPropertyVo;
import com.zb.kl.busi.llm.mapper.LlmModelPropertyMapper;
import com.zb.kl.busi.llm.service.ILlmModelPropertyService;
import com.zb.kl.busi.model.entity.ModelBaseEntity;
import com.zb.kl.busi.model.service.impl.ModelCommonServiceImpl;
import com.zb.kl.busi.table.entity.TableModelInformation;
import com.zb.kl.busi.table.entity.TableModelProperty;
import com.zb.kl.busi.table.service.ITableModelInformationService;
import com.zb.kl.busi.table.vo.TableModelPropertyVo;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.util.PageUtils;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;

import jakarta.annotation.Resource;

/**
 * <p>
 * LLM数字模型属性 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:53:36
 */
@Slf4j
@Service
@Transactional
public class LlmModelPropertyServiceImpl extends ModelCommonServiceImpl<LlmModelPropertyMapper, LlmModelProperty> implements ILlmModelPropertyService {

    @Autowired
    private  ObjectMapper objectMapper;
    @Resource
    private CommonInterface commonInterface;
    @Resource
    private ILlmModelInformationService informationService;

    @Override
    public APIResponse<List<LlmModelProperty>> getList(LlmModelProperty llmModelProperty){
        APIResponse<List<LlmModelProperty>> response=new APIResponse<>();
        try{
            log.info("LlmModelPropertyServiceImpl.getLlmModelPropertyList,LLM数字模型属性查询列表的请求参数为:{}",JSONObject.toJSONString(llmModelProperty));
            List<LlmModelProperty> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(llmModelProperty)){
                Map<String, Object> map = objectMapper.convertValue(llmModelProperty, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("LlmModelPropertyServiceImpl.getLlmModelPropertyList,LLM数字模型属性查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("LlmModelPropertyServiceImpl.getLlmModelPropertyList,LLM数字模型属性查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<LlmModelProperty>> getPage(LlmModelPropertyVo llmModelProperty){
        APIResponse<PageInfo<LlmModelProperty>> response=new APIResponse<>();
        try{
            log.info("LlmModelPropertyServiceImpl.getLlmModelPropertyPageList,LLM数字模型属性分页查询列表的请求参数为:{}",JSONObject.toJSONString(llmModelProperty));
            if(ObjectUtil.isNotEmpty(llmModelProperty)){
                QueryWrapper<LlmModelProperty> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(llmModelProperty, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current=StrUtil.isNotBlank(current)?current: Constent.PAGE_NO;
                String size=GetDataByObjectUtill.getStringToObject(map,Constent.PAGE_SIZE_KEY);
                size=StrUtil.isNotBlank(size)?size:Constent.PAGE_SIZE;
                Long pageNo = Long.parseLong(current); //开始页
                Long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())&&!v.getKey().equals(Constent.PAGE_NO_KEY)&&!v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                for(Map.Entry<String,Object> mp:columnMap.entrySet()){
                    String key = mp.getKey();
                    Object value= mp.getValue();
                    if(ObjectUtil.isNotEmpty(value)){
                        qw.eq(key,value);
                    }
                }

                IPage<LlmModelProperty> page = new Page<>(pageNo, pageSize);
                IPage<LlmModelProperty> pageInfo = this.page(page, qw);
                PageInfo<LlmModelProperty> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("LlmModelPropertyServiceImpl.getLlmModelPropertyPageList,LLM数字模型属性分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("LlmModelPropertyServiceImpl.getLlmModelPropertyPageList,LLM数字模型属性分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<IPage<LlmModelPropertyVo>> fullPage(String modelId, String search, long current, long size) {
        log.info("TableModelPropertyServiceImpl.getModelPropertyFullPageList, 属性（孪生体、数字模型等）查询构建后的完整分页列表的请求参数为:{},{},{},{}", modelId, search, current, size);
        APIResponse<List<LlmModelPropertyVo>> response = fullList(modelId, search);
        return APIResponse.success(PageUtils.pageList(response.getData(), current, size));
    }

    @Override
    public APIResponse<List<LlmModelPropertyVo>> fullList(String modelId, String search) {
        // 获取当前孪生体模型自定义服务（及服务实现）
        LambdaQueryWrapper<LlmModelProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LlmModelProperty::getModelId, modelId);
        wrapper.orderByDesc(ModelBaseEntity::getCreateTime);
        List<LlmModelProperty> modelPropertyList = this.list(wrapper);
        List<LlmModelPropertyVo> retList = new ArrayList<>();
        for (LlmModelProperty modelProperty : modelPropertyList) {
            LlmModelPropertyVo modelPropertyVo = JSONObject.parseObject(JSONObject.toJSONString(modelProperty), LlmModelPropertyVo.class);
            retList.add(modelPropertyVo);
        }
        // 搜索筛选
        retList = filtration(retList, search);
        return APIResponse.success(retList);
    }

    private List<LlmModelPropertyVo> filtration(List<LlmModelPropertyVo> list, String search) {
        if (StrUtil.isNotEmpty(search)) {
            list = list.stream().filter(e -> (e.getName() != null && e.getName().contains(search)) || (e.getCode() != null && e.getCode().contains(search)) || (e.getDescription() != null && e.getDescription().contains(search))).toList();
        }
        return list;
    }

    @Override
    public APIResponse<LlmModelProperty> getDetailById(String id) {
        APIResponse<LlmModelProperty> response = new APIResponse<>();
        try {
            log.info("LlmModelPropertyServiceImpl.getLlmModelPropertyDetailById,LLM数字模型属性的详情的请求参数id为:{}", id);
            LlmModelProperty llmModelProperty = new LlmModelProperty();
            if (StrUtil.isNotBlank(id)) {
                llmModelProperty=this.getById(id);
            }
            response = APIResponse.success(llmModelProperty);
            log.info("LlmModelPropertyServiceImpl.getLlmModelPropertyDetailById,LLM数字模型属性的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("LlmModelPropertyServiceImpl.getLlmModelPropertyDetailById,LLM数字模型属性的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }

    @Override
    protected APIResponse<Object> check(LlmModelProperty modelElementVo) {
        if (null == modelElementVo.getDataType()) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，属性数据类型[dataType]缺失！");
        }
        if (StrUtil.isNotEmpty(modelElementVo.getModelId())) {
            LlmModelInformation modelInformation = informationService.getById(modelElementVo.getModelId());
            if (modelInformation == null) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，模型id[modelId]错误，对应模型不存在！");
            }
        }
        APIResponse<Object> check = super.check(modelElementVo);
        if (!Objects.equals(ResponseCode.SUCCESS.getCode(), check.getCode())) {
            return check;
        }
        return APIResponse.success();
    }

    @Override
    public APIResponse<Object> saveOrUpdateProperties(List<LlmModelProperty> propertyList) {
        APIResponse<Object> response = APIResponse.failure();
        try{
            log.info("LlmModelPropertyServiceImpl.saveOrUpdateProperties,模型（LLM）属性集合保存或更新接口请求参数为:{}",JSONObject.toJSONString(propertyList));
            if (CollectionUtil.isEmpty(propertyList)) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "数据模型属性不能为空！");
            }
            for (LlmModelProperty property : propertyList) {
                APIResponse<Object> checkResponse = check(property);
                if (!Objects.equals(ResponseCode.SUCCESS.getCode(), checkResponse.getCode())) {
                    return checkResponse;
                }
                operateProperty(property);
            }
            boolean flag = this.saveBatch(propertyList);
            if (flag) {
                response = APIResponse.success(0, "成功!", propertyList.get(0).getModelId());
            } else {
                response = APIResponse.failure(1, "失败!");
            }
            log.info("LlmModelPropertyServiceImpl.saveOrUpdateProperties,模型（LLM）属性集合保存或更新接口响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("LlmModelPropertyServiceImpl.saveOrUpdateProperties,模型（LLM）属性集合保存或更新接口异常:{}", e.getMessage());
            throw new GlobalException("模型（LLM）属性集合保存或更新失败！");
        }
        return response;
    }

    @Override
    public APIResponse<Object> saveOrUpdate2(LlmModelPropertyVo modelPropertyVo){
        APIResponse<Object> response = APIResponse.failure();
        try{
            log.info("LlmModelPropertyServiceImpl.saveOrUpdate2, 模型（LLM）属性保存或更新接口请求参数为:{}",JSONObject.toJSONString(modelPropertyVo));
            APIResponse<Object> checkResponse = check(modelPropertyVo);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), checkResponse.getCode())) {
                return checkResponse;
            }
            LlmModelProperty data = operateProperty(modelPropertyVo);
            boolean flag = this.saveOrUpdate(data);
            if(flag){
                response= APIResponse.success(0,"成功!", data.getModelId());
            }else {
                response=APIResponse.failure(1,"失败!");
            }
            log.info("LlmModelPropertyServiceImpl.saveOrUpdate2, 模型（LLM）属性保存或更新接口响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("LlmModelPropertyServiceImpl.saveOrUpdate2, 模型（LLM）属性保存或更新接口异常:{}", e.getMessage());
            throw new GlobalException("模型（LLM）属性保存或更新失败！");
        }
        return response;
    }

    @Override
    public APIResponse<Object> deleteByIds(String ids) {
        APIResponse<Object> response = APIResponse.failure(1,"删除失败!");
        try{
            log.info("LlmModelPropertyServiceImpl.deleteByIds, 删除接口请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }
            }
            log.info("LlmModelPropertyServiceImpl.deleteByIds, 删除接口响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("LlmModelPropertyServiceImpl.deleteByIds,删除接口异常:{}", e.getMessage());
            throw new GlobalException("模型（LLM）属性删除异常！");
        }
        return response;
    }

    @Override
    public List<LlmModelProperty> listByModelId(String modelId) {
        LambdaQueryWrapper<LlmModelProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LlmModelProperty::getModelId, modelId);
        return this.list(wrapper);
    }

    @Override
    public boolean deleteByModelId(String modelId) {
        LambdaUpdateWrapper<LlmModelProperty> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(LlmModelProperty::getModelId, modelId);
        List<LlmModelProperty> list = this.list(wrapper);
        List<String> idList = list.stream().map(LlmModelProperty::getId).toList();
        if (!idList.isEmpty()) {
            APIResponse<Object> response = deleteByIds(String.join(",", idList));
            return ResponseCode.SUCCESS.getCode().equals(response.getCode());
        }
        return false;
    }

    private LlmModelProperty operateProperty(LlmModelProperty property) {
        // 模型属性保存
        if(StrUtil.isNotBlank(property.getId())){
            property.setUpdaterId(commonInterface.getUserId());
            property.setUpdateTime(LocalDateTime.now());
        }else {
            property.setId(IdUtil.simpleUUID());
            property.setDeleted(false);
            property.setCreatorId(commonInterface.getUserId());
            property.setUpdaterId(commonInterface.getUserId());
            property.setCreateTime(LocalDateTime.now());
            property.setUpdateTime(LocalDateTime.now());
            property.setOrdinal(0);
        }
        return property;
    }
}