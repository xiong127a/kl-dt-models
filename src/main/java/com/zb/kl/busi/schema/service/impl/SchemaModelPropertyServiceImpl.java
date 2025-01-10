package com.zb.kl.busi.schema.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.model.service.impl.ModelCommonServiceImpl;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import com.zb.kl.busi.schema.mapper.SchemaModelPropertyMapper;
import com.zb.kl.busi.schema.service.ISchemaModelPropertyService;
import com.zb.kl.busi.schema.vo.SchemaModelPropertyVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.types.constants.ExtraInfos;
import com.zb.kl.util.Const;
import com.zb.kl.util.PageUtils;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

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
    public APIResponse<Object> saveOrUpdateSchemaModelPropertyList(List<SchemaModelProperty> propertyList, String modelId) {
        APIResponse<Object> response = APIResponse.failure();
        try{
            log.info("SchemaModelPropertyServiceImpl.saveOrUpdateSchemaModelPropertyList,模型属性（DataSchema）列表新增或修改的请求参数为:{}",JSONObject.toJSONString(propertyList));
            if (CollectionUtil.isEmpty(propertyList)) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "数据模型属性不能为空！");
            }
            for (SchemaModelProperty property : propertyList) {
                if(StrUtil.isEmpty(property.getModelId())){
                    property.setModelId(modelId);
                }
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
            log.info("SchemaModelPropertyServiceImpl.saveOrUpdateSchemaModelPropertyList,模型属性（DataSchema）列表新增或修改的响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("SchemaModelPropertyServiceImpl.saveOrUpdateSchemaModelPropertyList,模型属性（DataSchema）列表新增或修改的异常:{}", e.getMessage());
            throw new GlobalException("模型属性（DataSchema）列表新增或修改失败！");
        }
        return response;
    }

    @Override
    public APIResponse<Object> saveOrUpdateSchemaModelProperty(SchemaModelProperty modelPropertyVo){
        APIResponse<Object> response = APIResponse.failure();
        try{
            log.info("SchemaModelPropertyServiceImpl.saveOrUpdateSchemaModelProperty,模型属性（DataSchema）新增或修改的请求参数为:{}",JSONObject.toJSONString(modelPropertyVo));
            APIResponse<Object> checkResponse = check(modelPropertyVo);
            if (!Objects.equals(ResponseCode.SUCCESS.getCode(), checkResponse.getCode())) {
                return checkResponse;
            }
            SchemaModelProperty data = operateProperty(modelPropertyVo);
            boolean flag = this.saveOrUpdate(data);
            if(flag){
                response=APIResponse.success(0,"成功!", modelPropertyVo.getModelId());
            }else {
                response=APIResponse.failure(1,"失败!");
            }
            log.info("SchemaModelPropertyServiceImpl.saveOrUpdateSchemaModelProperty,模型属性（DataSchema）新增或修改的响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("SchemaModelPropertyServiceImpl.saveOrUpdateSchemaModelProperty,模型属性（DataSchema）新增或修改的异常:{}", e.getMessage());
            throw new GlobalException("模型属性（DataSchema）新增或者修改失败！");
        }
        return response;
    }

    private SchemaModelProperty operateProperty(SchemaModelProperty property) {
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
        // 兼容，把属于扩展信息的属性（是否存储历史数据、是否持久化）合并转换成JSON存入扩展信息字段中
        JSONObject extraInfo = new JSONObject();
        if (StrUtil.isNotEmpty(property.getStoreHistoricalData())) {
            boolean isLogged = Const.ENABLED.equals(property.getStoreHistoricalData());
            extraInfo.put(ExtraInfos.EXTRA_INFO_ISLOGGED, isLogged);
        }
        if (StrUtil.isNotEmpty(property.getPersistence())) {
            boolean isPersistent = Const.ENABLED.equals(property.getPersistence());
            extraInfo.put(ExtraInfos.EXTRA_INFO_ISPERSISTENT, isPersistent);
        }
        if (!extraInfo.keySet().isEmpty()) {
            property.setExtraInfo(extraInfo.toJSONString());
        }
        return property;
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