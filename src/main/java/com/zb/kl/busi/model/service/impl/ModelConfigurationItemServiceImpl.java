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
import com.zb.kl.busi.model.entity.ModelConfigurationItem;
import com.zb.kl.busi.model.vo.ModelConfigurationItemVo;
import com.zb.kl.busi.model.mapper.ModelConfigurationItemMapper;
import com.zb.kl.busi.model.service.IModelConfigurationItemService;
import com.zb.kl.busi.table.entity.TableModelServiceParam;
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
 * 模型（孪生体模型）配置项 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2025-03-23 16:53:05
 */
@Slf4j
@Service
public class ModelConfigurationItemServiceImpl extends ServiceImpl<ModelConfigurationItemMapper, ModelConfigurationItem> implements IModelConfigurationItemService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<ModelConfigurationItem>> getModelConfigurationItemList(ModelConfigurationItem modelConfigurationItem){
        APIResponse<List<ModelConfigurationItem>> response=new APIResponse<>();
        try{
            log.info("ModelConfigurationItemServiceImpl.getModelConfigurationItemList,模型（孪生体模型）配置项查询列表的请求参数为:{}",JSONObject.toJSONString(modelConfigurationItem));
            List<ModelConfigurationItem> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelConfigurationItem)){
                Map<String, Object> map = objectMapper.convertValue(modelConfigurationItem, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelConfigurationItemServiceImpl.getModelConfigurationItemList,模型（孪生体模型）配置项查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelConfigurationItemServiceImpl.getModelConfigurationItemList,模型（孪生体模型）配置项查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<ModelConfigurationItem>> getModelConfigurationItemPageList(ModelConfigurationItemVo modelConfigurationItem){
        APIResponse<PageInfo<ModelConfigurationItem>> response=new APIResponse<>();
        try{
            log.info("ModelConfigurationItemServiceImpl.getModelConfigurationItemPageList,模型（孪生体模型）配置项分页查询列表的请求参数为:{}",JSONObject.toJSONString(modelConfigurationItem));
            if(ObjectUtil.isNotEmpty(modelConfigurationItem)){
                QueryWrapper<ModelConfigurationItem> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(modelConfigurationItem, new TypeReference<Map<String, Object>>() {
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

                IPage<ModelConfigurationItem> page = new Page<>(pageNo, pageSize);
                IPage<ModelConfigurationItem> pageInfo = this.page(page, qw);
                PageInfo<ModelConfigurationItem> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("ModelConfigurationItemServiceImpl.getModelConfigurationItemPageList,模型（孪生体模型）配置项分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelConfigurationItemServiceImpl.getModelConfigurationItemPageList,模型（孪生体模型）配置项分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<ModelConfigurationItem> getModelConfigurationItemDetailById(String id) {
        APIResponse<ModelConfigurationItem> response = new APIResponse<>();
        try {
            log.info("ModelConfigurationItemServiceImpl.getModelConfigurationItemDetailById,模型（孪生体模型）配置项的详情的请求参数id为:{}", id);
            ModelConfigurationItem modelConfigurationItem = new ModelConfigurationItem();
            if (StrUtil.isNotBlank(id)) {
                modelConfigurationItem=this.getById(id);
            }
            response = APIResponse.success(modelConfigurationItem);
            log.info("ModelConfigurationItemServiceImpl.getModelConfigurationItemDetailById,模型（孪生体模型）配置项的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ModelConfigurationItemServiceImpl.getModelConfigurationItemDetailById,模型（孪生体模型）配置项的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateModelConfigurationItem(ModelConfigurationItem modelConfigurationItem){
        APIResponse response=new APIResponse();
        try{
            log.info("ModelConfigurationItemServiceImpl.saveOrUpdateModelConfigurationItem,模型（孪生体模型）配置项新增或者修改的请求参数为:{}",JSONObject.toJSONString(modelConfigurationItem));
            if(StrUtil.isNotBlank(modelConfigurationItem.getId())){
                boolean flag = this.saveOrUpdate(modelConfigurationItem);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(modelConfigurationItem);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("ModelConfigurationItemServiceImpl.saveOrUpdateModelConfigurationItem,模型（孪生体模型）配置项新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelConfigurationItemServiceImpl.saveOrUpdateModelConfigurationItem,模型（孪生体模型）配置项新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteModelConfigurationItem(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("ModelConfigurationItemServiceImpl.deleteModelConfigurationItem,模型（孪生体模型）配置项删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("ModelConfigurationItemServiceImpl.deleteModelConfigurationItem,模型（孪生体模型）配置项删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("ModelConfigurationItemServiceImpl.deleteModelConfigurationItem,模型（孪生体模型）配置项删除异常:",e);
        }
        return response;
    }

    @Override
    public boolean deleteByFid(String fid) {
        LambdaUpdateWrapper<ModelConfigurationItem> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ModelConfigurationItem::getFid, fid);
        return this.remove(wrapper);
    }

    @Override
    public List<ModelConfigurationItem> listByFid(String fid) {
        LambdaQueryWrapper<ModelConfigurationItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelConfigurationItem::getFid, fid);
        wrapper.orderByAsc(ModelConfigurationItem::getOrdinal);
        return this.list(wrapper);
    }


}