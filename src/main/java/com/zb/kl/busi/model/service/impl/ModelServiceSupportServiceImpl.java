package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.model.entity.ModelPropertySupport;
import com.zb.kl.busi.model.entity.ModelServiceSupport;
import com.zb.kl.busi.model.vo.ModelServiceSupportVo;
import com.zb.kl.busi.model.mapper.ModelServiceSupportMapper;
import com.zb.kl.busi.model.service.IModelServiceSupportService;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.excelOperate.ExcelOperateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
 * 模型（孪生体、数字模型等）服务支撑表 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-20 16:11:28
 */
@Slf4j
@Service
@Transactional
public class ModelServiceSupportServiceImpl extends ServiceImpl<ModelServiceSupportMapper, ModelServiceSupport> implements IModelServiceSupportService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<ModelServiceSupport>> getModelServiceSupportList(ModelServiceSupport modelServiceSupport){
        APIResponse<List<ModelServiceSupport>> response=new APIResponse<>();
        try{
            log.info("ModelServiceSupportServiceImpl.getModelServiceSupportList,模型（孪生体、数字模型等）服务支撑表查询列表的请求参数为:{}",JSONObject.toJSONString(modelServiceSupport));
            List<ModelServiceSupport> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelServiceSupport)){
                Map<String, Object> map = objectMapper.convertValue(modelServiceSupport, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelServiceSupportServiceImpl.getModelServiceSupportList,模型（孪生体、数字模型等）服务支撑表查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelServiceSupportServiceImpl.getModelServiceSupportList,模型（孪生体、数字模型等）服务支撑表查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<ModelServiceSupport>> getModelServiceSupportPageList(ModelServiceSupportVo modelServiceSupport){
        APIResponse<PageInfo<ModelServiceSupport>> response=new APIResponse<>();
        try{
            log.info("ModelServiceSupportServiceImpl.getModelServiceSupportPageList,模型（孪生体、数字模型等）服务支撑表分页查询列表的请求参数为:{}",JSONObject.toJSONString(modelServiceSupport));
            if(ObjectUtil.isNotEmpty(modelServiceSupport)){
                QueryWrapper<ModelServiceSupport> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(modelServiceSupport, new TypeReference<Map<String, Object>>() {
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

                IPage<ModelServiceSupport> page = new Page<>(pageNo, pageSize);
                IPage<ModelServiceSupport> pageInfo = this.page(page, qw);
                PageInfo<ModelServiceSupport> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("ModelServiceSupportServiceImpl.getModelServiceSupportPageList,模型（孪生体、数字模型等）服务支撑表分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelServiceSupportServiceImpl.getModelServiceSupportPageList,模型（孪生体、数字模型等）服务支撑表分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<ModelServiceSupport> getModelServiceSupportDetailById(String id) {
        APIResponse<ModelServiceSupport> response = new APIResponse<>();
        try {
            log.info("ModelServiceSupportServiceImpl.getModelServiceSupportDetailById,模型（孪生体、数字模型等）服务支撑表的详情的请求参数id为:{}", id);
            ModelServiceSupport modelServiceSupport = new ModelServiceSupport();
            if (StrUtil.isNotBlank(id)) {
                modelServiceSupport=this.getById(id);
            }
            response = APIResponse.success(modelServiceSupport);
            log.info("ModelServiceSupportServiceImpl.getModelServiceSupportDetailById,模型（孪生体、数字模型等）服务支撑表的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ModelServiceSupportServiceImpl.getModelServiceSupportDetailById,模型（孪生体、数字模型等）服务支撑表的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }

    @Override
    public List<ModelServiceSupport> listByCondition(String serviceId, String abilityCode) {
        LambdaQueryWrapper<ModelServiceSupport> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotEmpty(serviceId)) {
            wrapper.eq(ModelServiceSupport::getServiceId, serviceId);
        }
        if (StrUtil.isNotEmpty(abilityCode)) {
            wrapper.eq(ModelServiceSupport::getAbilityCode, abilityCode);
        }
        return this.list(wrapper);
    }

    @Override
    public APIResponse saveOrUpdateModelServiceSupport(ModelServiceSupport modelServiceSupport){
        APIResponse response=new APIResponse();
        try{
            log.info("ModelServiceSupportServiceImpl.saveOrUpdateModelServiceSupport,模型（孪生体、数字模型等）服务支撑表新增或者修改的请求参数为:{}",JSONObject.toJSONString(modelServiceSupport));
            if(StrUtil.isNotBlank(modelServiceSupport.getId())){
                boolean flag = this.saveOrUpdate(modelServiceSupport);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(modelServiceSupport);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("ModelServiceSupportServiceImpl.saveOrUpdateModelServiceSupport,模型（孪生体、数字模型等）服务支撑表新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelServiceSupportServiceImpl.saveOrUpdateModelServiceSupport,模型（孪生体、数字模型等）服务支撑表新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteModelServiceSupport(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("ModelServiceSupportServiceImpl.deleteModelServiceSupport,模型（孪生体、数字模型等）服务支撑表删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("ModelServiceSupportServiceImpl.deleteModelServiceSupport,模型（孪生体、数字模型等）服务支撑表删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelServiceSupportServiceImpl.deleteModelServiceSupport,模型（孪生体、数字模型等）服务支撑表删除异常:",e);
        }
        return response;
    }

  
}