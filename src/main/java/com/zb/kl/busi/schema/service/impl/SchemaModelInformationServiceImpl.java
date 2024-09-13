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
import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.vo.SchemaModelInformationVo;
import com.zb.kl.busi.schema.mapper.SchemaModelInformationMapper;
import com.zb.kl.busi.schema.service.ISchemaModelInformationService;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.excelOperate.ExcelOperateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;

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
public class SchemaModelInformationServiceImpl extends ServiceImpl<SchemaModelInformationMapper, SchemaModelInformation> implements ISchemaModelInformationService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<SchemaModelInformation>> getSchemaModelInformationList(SchemaModelInformation schemaModelInformation){
        APIResponse<List<SchemaModelInformation>> response=new APIResponse<>();
        try{
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationList,自定义模型列表查询列表的请求参数为:{}",JSONObject.toJSONString(schemaModelInformation));
            List<SchemaModelInformation> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(schemaModelInformation)){
                Map<String, Object> map = objectMapper.convertValue(schemaModelInformation, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationList,自定义模型列表查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("SchemaModelInformationServiceImpl.getSchemaModelInformationList,自定义模型列表查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<SchemaModelInformation>> getSchemaModelInformationPageList(SchemaModelInformationVo schemaModelInformation){
        APIResponse<PageInfo<SchemaModelInformation>> response=new APIResponse<>();
        try{
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationPageList,自定义模型列表分页查询列表的请求参数为:{}",JSONObject.toJSONString(schemaModelInformation));
            if(ObjectUtil.isNotEmpty(schemaModelInformation)){
                QueryWrapper<SchemaModelInformation> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(schemaModelInformation, new TypeReference<Map<String, Object>>() {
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

                IPage<SchemaModelInformation> page = new Page<>(pageNo, pageSize);
                IPage<SchemaModelInformation> pageInfo = this.page(page, qw);
                PageInfo<SchemaModelInformation> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationPageList,自定义模型列表分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("SchemaModelInformationServiceImpl.getSchemaModelInformationPageList,自定义模型列表分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<SchemaModelInformation> getSchemaModelInformationDetailById(String id) {
        APIResponse<SchemaModelInformation> response = new APIResponse<>();
        try {
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationDetailById,自定义模型列表的详情的请求参数id为:{}", id);
            SchemaModelInformation schemaModelInformation = new SchemaModelInformation();
            if (StrUtil.isNotBlank(id)) {
                schemaModelInformation=this.getById(id);
            }
            response = APIResponse.success(schemaModelInformation);
            log.info("SchemaModelInformationServiceImpl.getSchemaModelInformationDetailById,自定义模型列表的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("SchemaModelInformationServiceImpl.getSchemaModelInformationDetailById,自定义模型列表的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateSchemaModelInformation(SchemaModelInformation schemaModelInformation){
        APIResponse response=new APIResponse();
        try{
            log.info("SchemaModelInformationServiceImpl.saveOrUpdateSchemaModelInformation,自定义模型列表新增或者修改的请求参数为:{}",JSONObject.toJSONString(schemaModelInformation));
            if(StrUtil.isNotBlank(schemaModelInformation.getId())){
                boolean flag = this.saveOrUpdate(schemaModelInformation);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(schemaModelInformation);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("SchemaModelInformationServiceImpl.saveOrUpdateSchemaModelInformation,自定义模型列表新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("SchemaModelInformationServiceImpl.saveOrUpdateSchemaModelInformation,自定义模型列表新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteSchemaModelInformation(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("SchemaModelInformationServiceImpl.deleteSchemaModelInformation,自定义模型列表删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("SchemaModelInformationServiceImpl.deleteSchemaModelInformation,自定义模型列表删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("SchemaModelInformationServiceImpl.deleteSchemaModelInformation,自定义模型列表删除异常:",e);
        }
        return response;
    }

  
}