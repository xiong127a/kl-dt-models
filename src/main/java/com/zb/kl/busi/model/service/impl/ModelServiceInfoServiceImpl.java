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
import com.zb.kl.busi.model.entity.ModelServiceInfo;
import com.zb.kl.busi.model.vo.ModelServiceInfoVo;
import com.zb.kl.busi.model.mapper.ModelServiceInfoMapper;
import com.zb.kl.busi.model.service.IModelServiceInfoService;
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
 * 模型（孪生体、数字模型等）服务参数（输入） 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-08-29 14:27:47
 */
@Slf4j
@Service
public class ModelServiceInfoServiceImpl extends ServiceImpl<ModelServiceInfoMapper, ModelServiceInfo> implements IModelServiceInfoService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<ModelServiceInfo>> getModelServiceInfoList(ModelServiceInfo modelServiceInfo){
        APIResponse<List<ModelServiceInfo>> response=new APIResponse<>();
        try{
            log.info("ModelServiceInfoServiceImpl.getModelServiceInfoList,模型（孪生体、数字模型等）服务参数（输入）查询列表的请求参数为:{}",JSONObject.toJSONString(modelServiceInfo));
            List<ModelServiceInfo> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelServiceInfo)){
                Map<String, Object> map = objectMapper.convertValue(modelServiceInfo, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelServiceInfoServiceImpl.getModelServiceInfoList,模型（孪生体、数字模型等）服务参数（输入）查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelServiceInfoServiceImpl.getModelServiceInfoList,模型（孪生体、数字模型等）服务参数（输入）查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<ModelServiceInfo>> getModelServiceInfoPageList(ModelServiceInfoVo modelServiceInfo){
        APIResponse<PageInfo<ModelServiceInfo>> response=new APIResponse<>();
        try{
            log.info("ModelServiceInfoServiceImpl.getModelServiceInfoPageList,模型（孪生体、数字模型等）服务参数（输入）分页查询列表的请求参数为:{}",JSONObject.toJSONString(modelServiceInfo));
            if(ObjectUtil.isNotEmpty(modelServiceInfo)){
                QueryWrapper<ModelServiceInfo> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(modelServiceInfo, new TypeReference<Map<String, Object>>() {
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

                IPage<ModelServiceInfo> page = new Page<>(pageNo, pageSize);
                IPage<ModelServiceInfo> pageInfo = this.page(page, qw);
                PageInfo<ModelServiceInfo> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("ModelServiceInfoServiceImpl.getModelServiceInfoPageList,模型（孪生体、数字模型等）服务参数（输入）分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelServiceInfoServiceImpl.getModelServiceInfoPageList,模型（孪生体、数字模型等）服务参数（输入）分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<ModelServiceInfo> getModelServiceInfoDetailById(String id) {
        APIResponse<ModelServiceInfo> response = new APIResponse<>();
        try {
            log.info("ModelServiceInfoServiceImpl.getModelServiceInfoDetailById,模型（孪生体、数字模型等）服务参数（输入）的详情的请求参数id为:{}", id);
            ModelServiceInfo modelServiceInfo = new ModelServiceInfo();
            if (StrUtil.isNotBlank(id)) {
                modelServiceInfo=this.getById(id);
            }
            response = APIResponse.success(modelServiceInfo);
            log.info("ModelServiceInfoServiceImpl.getModelServiceInfoDetailById,模型（孪生体、数字模型等）服务参数（输入）的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ModelServiceInfoServiceImpl.getModelServiceInfoDetailById,模型（孪生体、数字模型等）服务参数（输入）的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateModelServiceInfo(ModelServiceInfo modelServiceInfo){
        APIResponse response=new APIResponse();
        try{
            log.info("ModelServiceInfoServiceImpl.saveOrUpdateModelServiceInfo,模型（孪生体、数字模型等）服务参数（输入）新增或者修改的请求参数为:{}",JSONObject.toJSONString(modelServiceInfo));
            if(StrUtil.isNotBlank(modelServiceInfo.getId())){
                boolean flag = this.saveOrUpdate(modelServiceInfo);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(modelServiceInfo);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("ModelServiceInfoServiceImpl.saveOrUpdateModelServiceInfo,模型（孪生体、数字模型等）服务参数（输入）新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelServiceInfoServiceImpl.saveOrUpdateModelServiceInfo,模型（孪生体、数字模型等）服务参数（输入）新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteModelServiceInfo(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("ModelServiceInfoServiceImpl.deleteModelServiceInfo,模型（孪生体、数字模型等）服务参数（输入）删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("ModelServiceInfoServiceImpl.deleteModelServiceInfo,模型（孪生体、数字模型等）服务参数（输入）删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelServiceInfoServiceImpl.deleteModelServiceInfo,模型（孪生体、数字模型等）服务参数（输入）删除异常:",e);
        }
        return response;
    }

    @Override
    public boolean deleteByServiceId(String serviceId) {
        LambdaUpdateWrapper<ModelServiceInfo> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ModelServiceInfo::getServiceId, serviceId);
        return this.remove(wrapper);
    }

    public List<ModelServiceInfo> listByServiceId(String serviceId) {
        LambdaQueryWrapper<ModelServiceInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelServiceInfo::getServiceId, serviceId);
        wrapper.orderByAsc(ModelServiceInfo::getOrdinal);
        return this.list(wrapper);
    }
}