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
import com.zb.kl.busi.model.entity.ModelSubscriptionSupport;
import com.zb.kl.busi.model.vo.ModelSubscriptionSupportVo;
import com.zb.kl.busi.model.mapper.ModelSubscriptionSupportMapper;
import com.zb.kl.busi.model.service.IModelSubscriptionSupportService;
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
 * 模型（孪生体）订阅支撑 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-26 17:27:49
 */
@Slf4j
@Service
public class ModelSubscriptionSupportServiceImpl extends ServiceImpl<ModelSubscriptionSupportMapper, ModelSubscriptionSupport> implements IModelSubscriptionSupportService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<ModelSubscriptionSupport>> getModelSubscriptionSupportList(ModelSubscriptionSupport modelSubscriptionSupport){
        APIResponse<List<ModelSubscriptionSupport>> response=new APIResponse<>();
        try{
            log.info("ModelSubscriptionSupportServiceImpl.getModelSubscriptionSupportList,模型（孪生体）订阅支撑查询列表的请求参数为:{}",JSONObject.toJSONString(modelSubscriptionSupport));
            List<ModelSubscriptionSupport> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelSubscriptionSupport)){
                Map<String, Object> map = objectMapper.convertValue(modelSubscriptionSupport, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelSubscriptionSupportServiceImpl.getModelSubscriptionSupportList,模型（孪生体）订阅支撑查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelSubscriptionSupportServiceImpl.getModelSubscriptionSupportList,模型（孪生体）订阅支撑查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<ModelSubscriptionSupport>> getModelSubscriptionSupportPageList(ModelSubscriptionSupportVo modelSubscriptionSupport){
        APIResponse<PageInfo<ModelSubscriptionSupport>> response=new APIResponse<>();
        try{
            log.info("ModelSubscriptionSupportServiceImpl.getModelSubscriptionSupportPageList,模型（孪生体）订阅支撑分页查询列表的请求参数为:{}",JSONObject.toJSONString(modelSubscriptionSupport));
            if(ObjectUtil.isNotEmpty(modelSubscriptionSupport)){
                QueryWrapper<ModelSubscriptionSupport> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(modelSubscriptionSupport, new TypeReference<Map<String, Object>>() {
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

                IPage<ModelSubscriptionSupport> page = new Page<>(pageNo, pageSize);
                IPage<ModelSubscriptionSupport> pageInfo = this.page(page, qw);
                PageInfo<ModelSubscriptionSupport> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("ModelSubscriptionSupportServiceImpl.getModelSubscriptionSupportPageList,模型（孪生体）订阅支撑分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelSubscriptionSupportServiceImpl.getModelSubscriptionSupportPageList,模型（孪生体）订阅支撑分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<ModelSubscriptionSupport> getModelSubscriptionSupportDetailById(String id) {
        APIResponse<ModelSubscriptionSupport> response = new APIResponse<>();
        try {
            log.info("ModelSubscriptionSupportServiceImpl.getModelSubscriptionSupportDetailById,模型（孪生体）订阅支撑的详情的请求参数id为:{}", id);
            ModelSubscriptionSupport modelSubscriptionSupport = new ModelSubscriptionSupport();
            if (StrUtil.isNotBlank(id)) {
                modelSubscriptionSupport=this.getById(id);
            }
            response = APIResponse.success(modelSubscriptionSupport);
            log.info("ModelSubscriptionSupportServiceImpl.getModelSubscriptionSupportDetailById,模型（孪生体）订阅支撑的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ModelSubscriptionSupportServiceImpl.getModelSubscriptionSupportDetailById,模型（孪生体）订阅支撑的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateModelSubscriptionSupport(ModelSubscriptionSupport modelSubscriptionSupport){
        APIResponse response=new APIResponse();
        try{
            log.info("ModelSubscriptionSupportServiceImpl.saveOrUpdateModelSubscriptionSupport,模型（孪生体）订阅支撑新增或者修改的请求参数为:{}",JSONObject.toJSONString(modelSubscriptionSupport));
            if(StrUtil.isNotBlank(modelSubscriptionSupport.getId())){
                boolean flag = this.saveOrUpdate(modelSubscriptionSupport);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(modelSubscriptionSupport);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("ModelSubscriptionSupportServiceImpl.saveOrUpdateModelSubscriptionSupport,模型（孪生体）订阅支撑新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelSubscriptionSupportServiceImpl.saveOrUpdateModelSubscriptionSupport,模型（孪生体）订阅支撑新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteModelSubscriptionSupport(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("ModelSubscriptionSupportServiceImpl.deleteModelSubscriptionSupport,模型（孪生体）订阅支撑删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("ModelSubscriptionSupportServiceImpl.deleteModelSubscriptionSupport,模型（孪生体）订阅支撑删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelSubscriptionSupportServiceImpl.deleteModelSubscriptionSupport,模型（孪生体）订阅支撑删除异常:",e);
        }
        return response;
    }

    @Override
    public List<ModelSubscriptionSupport> listByCondition(String subscriptionId, String abilityCode) {
        LambdaQueryWrapper<ModelSubscriptionSupport> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotEmpty(subscriptionId)) {
            wrapper.eq(ModelSubscriptionSupport::getSubscriptionId, subscriptionId);
        }
        if (StrUtil.isNotEmpty(abilityCode)) {
            wrapper.eq(ModelSubscriptionSupport::getAbilityCode, abilityCode);
        }
        return this.list(wrapper);
    }

    @Override
    public boolean deleteBySubscriptionId(String eventId) {
        LambdaUpdateWrapper<ModelSubscriptionSupport> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ModelSubscriptionSupport::getSubscriptionId, eventId);
        return this.remove(wrapper);
    }
}