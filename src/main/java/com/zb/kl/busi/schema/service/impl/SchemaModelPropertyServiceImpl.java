package com.zb.kl.busi.schema.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.model.service.impl.ModelCommonServiceImpl;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import com.zb.kl.busi.schema.vo.SchemaModelPropertyVo;
import com.zb.kl.busi.schema.mapper.SchemaModelPropertyMapper;
import com.zb.kl.busi.schema.service.ISchemaModelPropertyService;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.util.PageUtils;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * <p>
 * 模型属性（DataSchema） 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:26:44
 */
@Slf4j
@Service
@Transactional
public class SchemaModelPropertyServiceImpl extends ModelCommonServiceImpl<SchemaModelPropertyMapper, SchemaModelProperty> implements ISchemaModelPropertyService {

    @Autowired
    private  ObjectMapper objectMapper;
    @Resource
    private CommonInterface commonInterface;

    @Override
    public APIResponse<List<SchemaModelProperty>> getSchemaModelPropertyList(SchemaModelProperty schemaModelProperty){
        APIResponse<List<SchemaModelProperty>> response=new APIResponse<>();
        try{
            log.info("SchemaModelPropertyServiceImpl.getSchemaModelPropertyList,模型属性（DataSchema）查询列表的请求参数为:{}",JSONObject.toJSONString(schemaModelProperty));
            List<SchemaModelProperty> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(schemaModelProperty)){
                Map<String, Object> map = objectMapper.convertValue(schemaModelProperty, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("SchemaModelPropertyServiceImpl.getSchemaModelPropertyList,模型属性（DataSchema）查询列表的响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("SchemaModelPropertyServiceImpl.getSchemaModelPropertyList,模型属性（DataSchema）查询列表异常:{}", e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<SchemaModelProperty>> getSchemaModelPropertyPageList(SchemaModelPropertyVo schemaModelProperty){
        APIResponse<PageInfo<SchemaModelProperty>> response=new APIResponse<>();
        try{
            log.info("SchemaModelPropertyServiceImpl.getSchemaModelPropertyPageList,模型属性（DataSchema）分页查询列表的请求参数为:{}",JSONObject.toJSONString(schemaModelProperty));
            if(ObjectUtil.isNotEmpty(schemaModelProperty)){
                QueryWrapper<SchemaModelProperty> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(schemaModelProperty, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current=StrUtil.isNotBlank(current)?current: Constent.PAGE_NO;
                String size=GetDataByObjectUtill.getStringToObject(map,Constent.PAGE_SIZE_KEY);
                size=StrUtil.isNotBlank(size)?size:Constent.PAGE_SIZE;
                Long pageNo = Long.parseLong(current); //开始页
                Long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue()) && !v.getKey().equals(Constent.PAGE_NO_KEY) && !v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                String search = null;
                for(Map.Entry<String,Object> mp:columnMap.entrySet()){
                    String key = mp.getKey();
                    Object value= mp.getValue();
                    if(ObjectUtil.isNotEmpty(value)){
                        if ("name".equals(key) || "code".equals(key)) {
                            if ("name".equals(key)) {
                                search = String.valueOf(value);
                            }
                        } else {
                            qw.eq(key,value);
                        }
                    }
                }
                if (StrUtil.isNotEmpty(search)) {
                    String finalSearch = search;
                    qw.and(w -> {
                        w.like("name", finalSearch).or();
                        w.like("code", finalSearch);
                    });
                }

                IPage<SchemaModelProperty> page = new Page<>(pageNo, pageSize);
                IPage<SchemaModelProperty> pageInfo = this.page(page, qw);
                PageInfo<SchemaModelProperty> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("SchemaModelPropertyServiceImpl.getSchemaModelPropertyPageList,模型属性（DataSchema）分页查询列表的响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("SchemaModelPropertyServiceImpl.getSchemaModelPropertyPageList,模型属性（DataSchema）分页查询列表的异常:{}", e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<IPage<SchemaModelPropertyVo>> getModelPropertyFullPageList(String modelId, String search, long current, long size) {
        log.info("TableModelPropertyServiceImpl.getModelPropertyFullPageList, 模型属性（DataSchema）查询构建后的完整分页列表的请求参数为:{},{},{},{}", modelId, search, current, size);
        APIResponse<List<SchemaModelPropertyVo>> response = getModelPropertyFullList(modelId, search);
        return APIResponse.success(PageUtils.pageList(response.getData(), current, size));
    }

    @Override
    public APIResponse<List<SchemaModelPropertyVo>> getModelPropertyFullList(String modelId, String search) {
        // 获取当前孪生体模型自定义服务（及服务实现）
        LambdaQueryWrapper<SchemaModelProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SchemaModelProperty::getModelId, modelId);
        wrapper.orderByDesc(SchemaModelProperty::getCreateTime);
        List<SchemaModelProperty> modelPropertyList = this.list(wrapper);
        List<SchemaModelPropertyVo> retList = new ArrayList<>();
        for (SchemaModelProperty modelProperty : modelPropertyList) {
            SchemaModelPropertyVo modelPropertyVo = JSONObject.parseObject(JSONObject.toJSONString(modelProperty), SchemaModelPropertyVo.class);
            retList.add(modelPropertyVo);
        }
        // 搜索筛选
        retList = filtration(retList, search);
        return APIResponse.success(retList);
    }

    private List<SchemaModelPropertyVo> filtration(List<SchemaModelPropertyVo> list, String search) {
        if (StrUtil.isNotEmpty(search)) {
            list = list.stream().filter(e -> (e.getName() != null && e.getName().contains(search)) || (e.getCode() != null && e.getCode().contains(search)) || (e.getDescription() != null && e.getDescription().contains(search))).toList();
        }
        return list;
    }

    @Override
    public APIResponse<SchemaModelProperty> getSchemaModelPropertyDetailById(String id) {
        APIResponse<SchemaModelProperty> response = new APIResponse<>();
        try {
            log.info("SchemaModelPropertyServiceImpl.getSchemaModelPropertyDetailById,模型属性（DataSchema）的详情的请求参数id为:{}", id);
            SchemaModelProperty schemaModelProperty = new SchemaModelProperty();
            if (StrUtil.isNotBlank(id)) {
                schemaModelProperty=this.getById(id);
            }
            response = APIResponse.success(schemaModelProperty);
            log.info("SchemaModelPropertyServiceImpl.getSchemaModelPropertyDetailById,模型属性（DataSchema）的详情的请求结果为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("SchemaModelPropertyServiceImpl.getSchemaModelPropertyDetailById,模型属性（DataSchema）的详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse<Object> saveOrUpdateSchemaModelProperty(SchemaModelProperty modelPropertyVo){
        APIResponse<Object> response = APIResponse.failure();
        try{
            log.info("SchemaModelPropertyServiceImpl.saveOrUpdateSchemaModelProperty,模型属性（DataSchema）新增或者修改的请求参数为:{}",JSONObject.toJSONString(modelPropertyVo));
            APIResponse<Object> checkResponse = check(modelPropertyVo);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), checkResponse.getCode())) {
                return checkResponse;
            }
            // 模型属性保存
            if(StrUtil.isNotBlank(modelPropertyVo.getId())){
                modelPropertyVo.setUpdaterId(commonInterface.getUserId());
                modelPropertyVo.setUpdateTime(LocalDateTime.now());
                boolean flag = this.saveOrUpdate(modelPropertyVo);
                if(flag){
                    response= APIResponse.success(0,"更新成功!", modelPropertyVo.getModelId());
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                modelPropertyVo.setId(IdUtil.simpleUUID());
                modelPropertyVo.setDeleted(false);
                modelPropertyVo.setCreatorId(commonInterface.getUserId());
                modelPropertyVo.setUpdaterId(commonInterface.getUserId());
                modelPropertyVo.setCreateTime(LocalDateTime.now());
                modelPropertyVo.setUpdateTime(LocalDateTime.now());
                modelPropertyVo.setOrdinal(0);
                boolean flag = this.saveOrUpdate(modelPropertyVo);
                if(flag){
                    response=APIResponse.success(0,"新增成功!", modelPropertyVo.getModelId());
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("SchemaModelPropertyServiceImpl.saveOrUpdateSchemaModelProperty,模型属性（DataSchema）新增或者修改的响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("SchemaModelPropertyServiceImpl.saveOrUpdateSchemaModelProperty,模型属性（DataSchema）新增或者修改的异常:{}", e.getMessage());
            throw new GlobalException("模型属性（DataSchema）新增或者修改失败！");
        }
        return response;
    }

    @Override
    public APIResponse<Object> deleteSchemaModelProperty(String ids) {
        APIResponse<Object> response = APIResponse.failure();
        try{
            log.info("SchemaModelPropertyServiceImpl.deleteSchemaModelProperty,模型属性（DataSchema）删除的请求参数为:{}",ids);
            response = super.deleteModelElement(ids);
            log.info("SchemaModelPropertyServiceImpl.deleteSchemaModelProperty,模型属性（DataSchema）删除的响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("SchemaModelPropertyServiceImpl.deleteSchemaModelProperty,模型属性（DataSchema）删除异常:{}", e.getMessage());
            throw new GlobalException("");
        }
        return response;
    }

  
}