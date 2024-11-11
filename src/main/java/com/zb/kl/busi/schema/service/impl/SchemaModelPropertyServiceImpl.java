package com.zb.kl.busi.schema.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import com.zb.kl.busi.schema.vo.SchemaModelPropertyVo;
import com.zb.kl.busi.schema.mapper.SchemaModelPropertyMapper;
import com.zb.kl.busi.schema.service.ISchemaModelPropertyService;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.*;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;

/**
 * <p>
 * 自定义模型中的模型定义表 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:26:44
 */
@Slf4j
@Service
public class SchemaModelPropertyServiceImpl extends ServiceImpl<SchemaModelPropertyMapper, SchemaModelProperty> implements ISchemaModelPropertyService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<SchemaModelProperty>> getSchemaModelPropertyList(SchemaModelProperty schemaModelProperty){
        APIResponse<List<SchemaModelProperty>> response=new APIResponse<>();
        try{
            log.info("SchemaModelPropertyServiceImpl.getSchemaModelPropertyList,自定义模型中的模型定义表查询列表的请求参数为:{}",JSONObject.toJSONString(schemaModelProperty));
            List<SchemaModelProperty> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(schemaModelProperty)){
                Map<String, Object> map = objectMapper.convertValue(schemaModelProperty, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("SchemaModelPropertyServiceImpl.getSchemaModelPropertyList,自定义模型中的模型定义表查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("SchemaModelPropertyServiceImpl.getSchemaModelPropertyList,自定义模型中的模型定义表查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<SchemaModelProperty>> getSchemaModelPropertyPageList(SchemaModelPropertyVo schemaModelProperty){
        APIResponse<PageInfo<SchemaModelProperty>> response=new APIResponse<>();
        try{
            log.info("SchemaModelPropertyServiceImpl.getSchemaModelPropertyPageList,自定义模型中的模型定义表分页查询列表的请求参数为:{}",JSONObject.toJSONString(schemaModelProperty));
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
            log.info("SchemaModelPropertyServiceImpl.getSchemaModelPropertyPageList,自定义模型中的模型定义表分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("SchemaModelPropertyServiceImpl.getSchemaModelPropertyPageList,自定义模型中的模型定义表分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<SchemaModelProperty> getSchemaModelPropertyDetailById(String id) {
        APIResponse<SchemaModelProperty> response = new APIResponse<>();
        try {
            log.info("SchemaModelPropertyServiceImpl.getSchemaModelPropertyDetailById,自定义模型中的模型定义表的详情的请求参数id为:{}", id);
            SchemaModelProperty schemaModelProperty = new SchemaModelProperty();
            if (StrUtil.isNotBlank(id)) {
                schemaModelProperty=this.getById(id);
            }
            response = APIResponse.success(schemaModelProperty);
            log.info("SchemaModelPropertyServiceImpl.getSchemaModelPropertyDetailById,自定义模型中的模型定义表的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("SchemaModelPropertyServiceImpl.getSchemaModelPropertyDetailById,自定义模型中的模型定义表的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateSchemaModelProperty(SchemaModelProperty schemaModelProperty){
        APIResponse response=new APIResponse();
        try{
            log.info("SchemaModelPropertyServiceImpl.saveOrUpdateSchemaModelProperty,自定义模型中的模型定义表新增或者修改的请求参数为:{}",JSONObject.toJSONString(schemaModelProperty));
            if(StrUtil.isNotBlank(schemaModelProperty.getId())){
                boolean flag = this.saveOrUpdate(schemaModelProperty);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(schemaModelProperty);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("SchemaModelPropertyServiceImpl.saveOrUpdateSchemaModelProperty,自定义模型中的模型定义表新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("SchemaModelPropertyServiceImpl.saveOrUpdateSchemaModelProperty,自定义模型中的模型定义表新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteSchemaModelProperty(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("SchemaModelPropertyServiceImpl.deleteSchemaModelProperty,自定义模型中的模型定义表删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("SchemaModelPropertyServiceImpl.deleteSchemaModelProperty,自定义模型中的模型定义表删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("SchemaModelPropertyServiceImpl.deleteSchemaModelProperty,自定义模型中的模型定义表删除异常:",e);
        }
        return response;
    }

  
}