package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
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
import com.zb.kl.busi.model.entity.ModelEventSupport;
import com.zb.kl.busi.model.entity.ModelServiceSupport;
import com.zb.kl.busi.model.vo.ModelEventSupportVo;
import com.zb.kl.busi.model.mapper.ModelEventSupportMapper;
import com.zb.kl.busi.model.service.IModelEventSupportService;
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
 * 模型（孪生体）事件支撑 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-26 16:48:13
 */
@Slf4j
@Service
public class ModelEventSupportServiceImpl extends ServiceImpl<ModelEventSupportMapper, ModelEventSupport> implements IModelEventSupportService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<ModelEventSupport>> getModelEventSupportList(ModelEventSupport modelEventSupport){
        APIResponse<List<ModelEventSupport>> response=new APIResponse<>();
        try{
            log.info("ModelEventSupportServiceImpl.getModelEventSupportList,模型（孪生体）事件支撑查询列表的请求参数为:{}",JSONObject.toJSONString(modelEventSupport));
            List<ModelEventSupport> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelEventSupport)){
                Map<String, Object> map = objectMapper.convertValue(modelEventSupport, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelEventSupportServiceImpl.getModelEventSupportList,模型（孪生体）事件支撑查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelEventSupportServiceImpl.getModelEventSupportList,模型（孪生体）事件支撑查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<ModelEventSupport>> getModelEventSupportPageList(ModelEventSupportVo modelEventSupport){
        APIResponse<PageInfo<ModelEventSupport>> response=new APIResponse<>();
        try{
            log.info("ModelEventSupportServiceImpl.getModelEventSupportPageList,模型（孪生体）事件支撑分页查询列表的请求参数为:{}",JSONObject.toJSONString(modelEventSupport));
            if(ObjectUtil.isNotEmpty(modelEventSupport)){
                QueryWrapper<ModelEventSupport> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(modelEventSupport, new TypeReference<Map<String, Object>>() {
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

                IPage<ModelEventSupport> page = new Page<>(pageNo, pageSize);
                IPage<ModelEventSupport> pageInfo = this.page(page, qw);
                PageInfo<ModelEventSupport> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("ModelEventSupportServiceImpl.getModelEventSupportPageList,模型（孪生体）事件支撑分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelEventSupportServiceImpl.getModelEventSupportPageList,模型（孪生体）事件支撑分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<ModelEventSupport> getModelEventSupportDetailById(String id) {
        APIResponse<ModelEventSupport> response = new APIResponse<>();
        try {
            log.info("ModelEventSupportServiceImpl.getModelEventSupportDetailById,模型（孪生体）事件支撑的详情的请求参数id为:{}", id);
            ModelEventSupport modelEventSupport = new ModelEventSupport();
            if (StrUtil.isNotBlank(id)) {
                modelEventSupport=this.getById(id);
            }
            response = APIResponse.success(modelEventSupport);
            log.info("ModelEventSupportServiceImpl.getModelEventSupportDetailById,模型（孪生体）事件支撑的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ModelEventSupportServiceImpl.getModelEventSupportDetailById,模型（孪生体）事件支撑的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateModelEventSupport(ModelEventSupport modelEventSupport){
        APIResponse response=new APIResponse();
        try{
            log.info("ModelEventSupportServiceImpl.saveOrUpdateModelEventSupport,模型（孪生体）事件支撑新增或者修改的请求参数为:{}",JSONObject.toJSONString(modelEventSupport));
            if(StrUtil.isNotBlank(modelEventSupport.getId())){
                boolean flag = this.saveOrUpdate(modelEventSupport);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(modelEventSupport);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("ModelEventSupportServiceImpl.saveOrUpdateModelEventSupport,模型（孪生体）事件支撑新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelEventSupportServiceImpl.saveOrUpdateModelEventSupport,模型（孪生体）事件支撑新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteModelEventSupport(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("ModelEventSupportServiceImpl.deleteModelEventSupport,模型（孪生体）事件支撑删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("ModelEventSupportServiceImpl.deleteModelEventSupport,模型（孪生体）事件支撑删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelEventSupportServiceImpl.deleteModelEventSupport,模型（孪生体）事件支撑删除异常:",e);
        }
        return response;
    }

    @Override
    public List<ModelEventSupport> listByCondition(String eventId, String abilityCode) {
        LambdaQueryWrapper<ModelEventSupport> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotEmpty(eventId)) {
            wrapper.eq(ModelEventSupport::getEventId, eventId);
        }
        if (StrUtil.isNotEmpty(abilityCode)) {
            wrapper.eq(ModelEventSupport::getAbilityCode, abilityCode);
        }
        return this.list(wrapper);
    }

    @Override
    public boolean deleteByEventId(String eventId) {
        LambdaUpdateWrapper<ModelEventSupport> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ModelEventSupport::getEventId, eventId);
        return this.remove(wrapper);
    }
}