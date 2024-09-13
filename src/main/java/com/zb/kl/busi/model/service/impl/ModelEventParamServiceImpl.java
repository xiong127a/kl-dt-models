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
import com.zb.kl.busi.model.entity.ModelEventParam;
import com.zb.kl.busi.model.entity.ModelServiceInfo;
import com.zb.kl.busi.model.vo.ModelEventParamVo;
import com.zb.kl.busi.model.mapper.ModelEventParamMapper;
import com.zb.kl.busi.model.service.IModelEventParamService;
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
 * 模型（孪生体模型）事件参数 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:07:33
 */
@Slf4j
@Service
public class ModelEventParamServiceImpl extends ServiceImpl<ModelEventParamMapper, ModelEventParam> implements IModelEventParamService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<ModelEventParam>> getModelEventParamList(ModelEventParam modelEventParam){
        APIResponse<List<ModelEventParam>> response=new APIResponse<>();
        try{
            log.info("ModelEventParamServiceImpl.getModelEventParamList,模型（孪生体模型）事件参数查询列表的请求参数为:{}",JSONObject.toJSONString(modelEventParam));
            List<ModelEventParam> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelEventParam)){
                Map<String, Object> map = objectMapper.convertValue(modelEventParam, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelEventParamServiceImpl.getModelEventParamList,模型（孪生体模型）事件参数查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelEventParamServiceImpl.getModelEventParamList,模型（孪生体模型）事件参数查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<ModelEventParam>> getModelEventParamPageList(ModelEventParamVo modelEventParam){
        APIResponse<PageInfo<ModelEventParam>> response=new APIResponse<>();
        try{
            log.info("ModelEventParamServiceImpl.getModelEventParamPageList,模型（孪生体模型）事件参数分页查询列表的请求参数为:{}",JSONObject.toJSONString(modelEventParam));
            if(ObjectUtil.isNotEmpty(modelEventParam)){
                QueryWrapper<ModelEventParam> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(modelEventParam, new TypeReference<Map<String, Object>>() {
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

                IPage<ModelEventParam> page = new Page<>(pageNo, pageSize);
                IPage<ModelEventParam> pageInfo = this.page(page, qw);
                PageInfo<ModelEventParam> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("ModelEventParamServiceImpl.getModelEventParamPageList,模型（孪生体模型）事件参数分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelEventParamServiceImpl.getModelEventParamPageList,模型（孪生体模型）事件参数分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<ModelEventParam> getModelEventParamDetailById(String id) {
        APIResponse<ModelEventParam> response = new APIResponse<>();
        try {
            log.info("ModelEventParamServiceImpl.getModelEventParamDetailById,模型（孪生体模型）事件参数的详情的请求参数id为:{}", id);
            ModelEventParam modelEventParam = new ModelEventParam();
            if (StrUtil.isNotBlank(id)) {
                modelEventParam=this.getById(id);
            }
            response = APIResponse.success(modelEventParam);
            log.info("ModelEventParamServiceImpl.getModelEventParamDetailById,模型（孪生体模型）事件参数的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ModelEventParamServiceImpl.getModelEventParamDetailById,模型（孪生体模型）事件参数的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateModelEventParam(ModelEventParam modelEventParam){
        APIResponse response=new APIResponse();
        try{
            log.info("ModelEventParamServiceImpl.saveOrUpdateModelEventParam,模型（孪生体模型）事件参数新增或者修改的请求参数为:{}",JSONObject.toJSONString(modelEventParam));
            if(StrUtil.isNotBlank(modelEventParam.getId())){
                boolean flag = this.saveOrUpdate(modelEventParam);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(modelEventParam);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("ModelEventParamServiceImpl.saveOrUpdateModelEventParam,模型（孪生体模型）事件参数新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelEventParamServiceImpl.saveOrUpdateModelEventParam,模型（孪生体模型）事件参数新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteModelEventParam(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("ModelEventParamServiceImpl.deleteModelEventParam,模型（孪生体模型）事件参数删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("ModelEventParamServiceImpl.deleteModelEventParam,模型（孪生体模型）事件参数删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelEventParamServiceImpl.deleteModelEventParam,模型（孪生体模型）事件参数删除异常:",e);
        }
        return response;
    }

    @Override
    public List<ModelEventParam> listByEventId(String eventId) {
        LambdaQueryWrapper<ModelEventParam> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelEventParam::getEventId, eventId);
        wrapper.orderByAsc(ModelEventParam::getOrdinal);
        return this.list(wrapper);
    }

    @Override
    public boolean deleteByEventId(String eventId) {
        LambdaUpdateWrapper<ModelEventParam> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ModelEventParam::getEventId, eventId);
        return this.remove(wrapper);
    }


}