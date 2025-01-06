package com.zb.kl.busi.table.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.model.entity.ModelBaseEntity;
import com.zb.kl.busi.model.entity.ModelProperty;
import com.zb.kl.busi.model.service.impl.ModelCommonServiceImpl;
import com.zb.kl.busi.model.vo.ModelPropertyVo;
import com.zb.kl.busi.table.entity.TableModelInformation;
import com.zb.kl.busi.table.entity.TableModelProperty;
import com.zb.kl.busi.table.service.ITableModelInformationService;
import com.zb.kl.busi.table.vo.TableModelPropertyVo;
import com.zb.kl.busi.table.mapper.TableModelPropertyMapper;
import com.zb.kl.busi.table.service.ITableModelPropertyService;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.DataTableDefinition;
import com.zb.kl.kldtmetadata.metadata.PropertyBindingDefinition;
import com.zb.kl.kldtmetadata.metadata.PropertyDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.util.PageUtils;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;

/**
 * <p>
 * table_model_property 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:08:58
 */
@Slf4j
@Service
@Transactional
public class TableModelPropertyServiceImpl extends ModelCommonServiceImpl<TableModelPropertyMapper, TableModelProperty> implements ITableModelPropertyService {

    @Autowired
    private  ObjectMapper objectMapper;
    @Resource
    private CommonInterface commonInterface;
    @Resource
    private ITableModelInformationService informationService;

    @Override
    public APIResponse<List<TableModelProperty>> getTableModelPropertyList(TableModelProperty tableModelProperty){
        APIResponse<List<TableModelProperty>> response=new APIResponse<>();
        try{
            log.info("TableModelPropertyServiceImpl.getTableModelPropertyList,table_model_property查询列表的请求参数为:{}",JSONObject.toJSONString(tableModelProperty));
            List<TableModelProperty> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(tableModelProperty)){
                Map<String, Object> map = objectMapper.convertValue(tableModelProperty, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("TableModelPropertyServiceImpl.getTableModelPropertyList,table_model_property查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("TableModelPropertyServiceImpl.getTableModelPropertyList,table_model_property查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<TableModelProperty>> getTableModelPropertyPageList(TableModelPropertyVo tableModelProperty){
        APIResponse<PageInfo<TableModelProperty>> response=new APIResponse<>();
        try{
            log.info("TableModelPropertyServiceImpl.getTableModelPropertyPageList,table_model_property分页查询列表的请求参数为:{}",JSONObject.toJSONString(tableModelProperty));
            if(ObjectUtil.isNotEmpty(tableModelProperty)){
                LambdaQueryWrapper<TableModelProperty> qw = new LambdaQueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(tableModelProperty, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current=StrUtil.isNotBlank(current)?current: Constent.PAGE_NO;
                String size=GetDataByObjectUtill.getStringToObject(map,Constent.PAGE_SIZE_KEY);
                size=StrUtil.isNotBlank(size)?size:Constent.PAGE_SIZE;
                Long pageNo = Long.parseLong(current); //开始页
                Long pageSize = Long.parseLong(size);  //每页显示多少条
                if (StrUtil.isBlank(tableModelProperty.getModelId())){
                    response = APIResponse.failure(1, "所属数据表模型id不能为空！");
                }
                qw.eq(TableModelProperty::getModelId, tableModelProperty.getModelId());
                if (StrUtil.isNotBlank(tableModelProperty.getName())){
                    qw.and(lq -> lq.like(TableModelProperty::getName, tableModelProperty.getName())
                            .or().like(TableModelProperty::getCode, tableModelProperty.getName()));
                }

                IPage<TableModelProperty> page = new Page<>(pageNo, pageSize);
                IPage<TableModelProperty> pageInfo = this.page(page, qw);
                PageInfo<TableModelProperty> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("TableModelPropertyServiceImpl.getTableModelPropertyPageList,table_model_property分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("TableModelPropertyServiceImpl.getTableModelPropertyPageList,table_model_property分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<IPage<TableModelPropertyVo>> getModelPropertyFullPageList(String modelId, String search, long current, long size) {
        log.info("TableModelPropertyServiceImpl.getModelPropertyFullPageList, 属性（孪生体、数字模型等）查询构建后的完整分页列表的请求参数为:{},{},{},{}", modelId, search, current, size);
        APIResponse<List<TableModelPropertyVo>> response = getModelPropertyFullList(modelId, search);
        return APIResponse.success(PageUtils.pageList(response.getData(), current, size));
    }

    @Override
    public APIResponse<List<TableModelPropertyVo>> getModelPropertyFullList(String modelId, String search) {
        // 获取当前孪生体模型自定义服务（及服务实现）
        LambdaQueryWrapper<TableModelProperty> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TableModelProperty::getModelId, modelId);
        wrapper.orderByDesc(ModelBaseEntity::getCreateTime);
        List<TableModelProperty> modelPropertyList = this.list(wrapper);
        List<TableModelPropertyVo> retList = new ArrayList<>();
        for (TableModelProperty modelProperty : modelPropertyList) {
            TableModelPropertyVo modelPropertyVo = JSONObject.parseObject(JSONObject.toJSONString(modelProperty), TableModelPropertyVo.class);
            retList.add(modelPropertyVo);
        }
        // 搜索筛选
        retList = filtration(retList, search);
        return APIResponse.success(retList);
    }

    private List<TableModelPropertyVo> filtration(List<TableModelPropertyVo> list, String search) {
        if (StrUtil.isNotEmpty(search)) {
            list = list.stream().filter(e -> (e.getName() != null && e.getName().contains(search)) || (e.getCode() != null && e.getCode().contains(search)) || (e.getDescription() != null && e.getDescription().contains(search))).toList();
        }
        return list;
    }

    @Override
    public APIResponse<TableModelProperty> getTableModelPropertyDetailById(String id) {
        APIResponse<TableModelProperty> response = new APIResponse<>();
        try {
            log.info("TableModelPropertyServiceImpl.getTableModelPropertyDetailById,table_model_property的详情的请求参数id为:{}", id);
            TableModelProperty tableModelProperty = new TableModelProperty();
            if (StrUtil.isNotBlank(id)) {
                tableModelProperty=this.getById(id);
            }
            response = APIResponse.success(tableModelProperty);
            log.info("TableModelPropertyServiceImpl.getTableModelPropertyDetailById,table_model_property的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("TableModelPropertyServiceImpl.getTableModelPropertyDetailById,table_model_property的详情的请求异常,异常信息为:{}", e.getMessage());
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }

    @Override
    protected APIResponse<Object> check(TableModelProperty modelElementVo) {
        if (null == modelElementVo.getDataType()) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "保存失败，属性数据类型[dataType]缺失！");
        }
        if (StrUtil.isNotEmpty(modelElementVo.getModelId())) {
            TableModelInformation modelInformation = informationService.getById(modelElementVo.getModelId());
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
    public APIResponse<Object> saveOrUpdateTableModelProperty(TableModelPropertyVo modelPropertyVo){
        APIResponse<Object> response = APIResponse.failure();
        try{
            log.info("TableModelPropertyServiceImpl.saveOrUpdateTableModelProperty, 模型属性新增或编辑的请求参数为:{}",JSONObject.toJSONString(modelPropertyVo));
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
            log.info("TableModelPropertyServiceImpl.saveOrUpdateTableModelProperty, 模型属性新增或编辑的响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("TableModelPropertyServiceImpl.saveOrUpdateTableModelProperty, 模型属性新增或编辑的异常:{}", e.getMessage());
            throw new GlobalException("新增或编辑模型属性（数据表）失败！");
        }
        return response;
    }

    @Override
    public APIResponse<Object> deleteTableModelProperty(String ids) {
        APIResponse<Object> response = APIResponse.failure();
        try{
            log.info("TableModelPropertyServiceImpl.deleteTableModelProperty,table_model_property删除的请求参数为:{}",ids);
            response = super.deleteModelElement(ids);
            log.info("TableModelPropertyServiceImpl.deleteTableModelProperty,table_model_property删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("TableModelPropertyServiceImpl.deleteTableModelProperty,table_model_property删除异常:{}", e.getMessage());
            throw new GlobalException("删除模型属性（数据表）失败！");
        }
        return response;
    }

  
}