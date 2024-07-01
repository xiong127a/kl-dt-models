package com.zb.kl.busi.digitaltwin.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinService;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinServiceVo;
import com.zb.kl.busi.digitaltwin.mapper.DigitalTwinServiceMapper;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinServiceService;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;

/**
 * <p>
 * 孪生体服务的表 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-01-23 10:57:52
 */
@Slf4j
@Service
public class DigitalTwinServiceServiceImpl extends ServiceImpl<DigitalTwinServiceMapper, DigitalTwinService> implements IDigitalTwinServiceService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<DigitalTwinService>> getDigitalTwinServiceList(DigitalTwinService digitalTwinService){
        APIResponse<List<DigitalTwinService>> response=new APIResponse<>();
        try{
            log.info("DigitalTwinServiceServiceImpl.getDigitalTwinServiceList,孪生体服务的表查询列表的请求参数为:{}", JSON.toJSONString(digitalTwinService));
            List<DigitalTwinService> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(digitalTwinService)){
                Map<String, Object> map = objectMapper.convertValue(digitalTwinService, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("DigitalTwinServiceServiceImpl.getDigitalTwinServiceList,孪生体服务的表查询列表的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinServiceServiceImpl.getDigitalTwinServiceList,孪生体服务的表查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<DigitalTwinService>> getDigitalTwinServicePageList(DigitalTwinServiceVo digitalTwinService){
        APIResponse<PageInfo<DigitalTwinService>> response=new APIResponse<>();
        try{
            log.info("DigitalTwinServiceServiceImpl.getDigitalTwinServicePageList,孪生体服务的表分页查询列表的请求参数为:{}",JSON.toJSONString(digitalTwinService));
            if(ObjectUtil.isNotEmpty(digitalTwinService)){
                QueryWrapper<DigitalTwinService> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(digitalTwinService, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current= CharSequenceUtil.isNotBlank(current)?current: Constent.PAGE_NO;
                String size=GetDataByObjectUtill.getStringToObject(map,Constent.PAGE_SIZE_KEY);
                size=CharSequenceUtil.isNotBlank(size)?size:Constent.PAGE_SIZE;
                Long pageNo = Long.parseLong(current); //开始页
                Long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())&&!v.getKey().equals(Constent.PAGE_NO_KEY)&&!v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                for(Map.Entry<String,Object> mp:columnMap.entrySet()){
                    String key = mp.getKey();
                    Object value= mp.getValue();
                    if(ObjectUtil.isNotEmpty(value)){
                        qw.eq(key,value);
                    }
                }

                IPage<DigitalTwinService> page = new Page<>(pageNo, pageSize);
                IPage<DigitalTwinService> pageInfo = this.page(page, qw);
                PageInfo<DigitalTwinService> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("DigitalTwinServiceServiceImpl.getDigitalTwinServicePageList,孪生体服务的表分页查询列表的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinServiceServiceImpl.getDigitalTwinServicePageList,孪生体服务的表分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse saveOrUpdateDigitalTwinService(DigitalTwinService digitalTwinService){
        APIResponse response=new APIResponse();
        try{
            log.info("DigitalTwinServiceServiceImpl.saveOrUpdateDigitalTwinService,孪生体服务的表新增或者修改的请求参数为:{}",JSON.toJSONString(digitalTwinService));
            if(CharSequenceUtil.isNotBlank(digitalTwinService.getId())){
                boolean flag = this.saveOrUpdate(digitalTwinService);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(digitalTwinService);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("DigitalTwinServiceServiceImpl.saveOrUpdateDigitalTwinService,孪生体服务的表新增或者修改的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinServiceServiceImpl.saveOrUpdateDigitalTwinService,孪生体服务的表新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteDigitalTwinService(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("DigitalTwinServiceServiceImpl.deleteDigitalTwinService,孪生体服务的表删除的请求参数为:{}",ids);
            if(CharSequenceUtil.isNotBlank(ids)){
                List<String> idList = CharSequenceUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("DigitalTwinServiceServiceImpl.deleteDigitalTwinService,孪生体服务的表删除的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinServiceServiceImpl.deleteDigitalTwinService,孪生体服务的表删除异常:",e);
        }
        return response;
    }

  
}