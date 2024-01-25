package com.zb.kl.busi.aspectmodel.service.impl;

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
import com.zb.kl.busi.aspectmodel.entity.DigitalTwinServiceInfo;
import com.zb.kl.busi.aspectmodel.vo.DigitalTwinServiceInfoVo;
import com.zb.kl.busi.aspectmodel.mapper.DigitalTwinServiceInfoMapper;
import com.zb.kl.busi.aspectmodel.service.IDigitalTwinServiceInfoService;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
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
 * 自定义模型中的模型定义表 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-01-23 10:58:16
 */
@Slf4j
@Service
public class DigitalTwinServiceInfoServiceImpl extends ServiceImpl<DigitalTwinServiceInfoMapper, DigitalTwinServiceInfo> implements IDigitalTwinServiceInfoService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<DigitalTwinServiceInfo>> getDigitalTwinServiceInfoList(DigitalTwinServiceInfo digitalTwinServiceInfo){
        APIResponse<List<DigitalTwinServiceInfo>> response=new APIResponse<>();
        try{
            log.info("DigitalTwinServiceInfoServiceImpl.getDigitalTwinServiceInfoList,自定义模型中的模型定义表查询列表的请求参数为:{}",JSONObject.toJSONString(digitalTwinServiceInfo));
            List<DigitalTwinServiceInfo> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(digitalTwinServiceInfo)){
                Map<String, Object> map = objectMapper.convertValue(digitalTwinServiceInfo, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("DigitalTwinServiceInfoServiceImpl.getDigitalTwinServiceInfoList,自定义模型中的模型定义表查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinServiceInfoServiceImpl.getDigitalTwinServiceInfoList,自定义模型中的模型定义表查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<DigitalTwinServiceInfo>> getDigitalTwinServiceInfoPageList(DigitalTwinServiceInfoVo digitalTwinServiceInfo){
        APIResponse<PageInfo<DigitalTwinServiceInfo>> response=new APIResponse<>();
        try{
            log.info("DigitalTwinServiceInfoServiceImpl.getDigitalTwinServiceInfoPageList,自定义模型中的模型定义表分页查询列表的请求参数为:{}",JSONObject.toJSONString(digitalTwinServiceInfo));
            if(ObjectUtil.isNotEmpty(digitalTwinServiceInfo)){
                QueryWrapper<DigitalTwinServiceInfo> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(digitalTwinServiceInfo, new TypeReference<Map<String, Object>>() {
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

                IPage<DigitalTwinServiceInfo> page = new Page<>(pageNo, pageSize);
                IPage<DigitalTwinServiceInfo> pageInfo = this.page(page, qw);
                PageInfo<DigitalTwinServiceInfo> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("DigitalTwinServiceInfoServiceImpl.getDigitalTwinServiceInfoPageList,自定义模型中的模型定义表分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinServiceInfoServiceImpl.getDigitalTwinServiceInfoPageList,自定义模型中的模型定义表分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse saveOrUpdateDigitalTwinServiceInfo(DigitalTwinServiceInfo digitalTwinServiceInfo){
        APIResponse response=new APIResponse();
        try{
            log.info("DigitalTwinServiceInfoServiceImpl.saveOrUpdateDigitalTwinServiceInfo,自定义模型中的模型定义表新增或者修改的请求参数为:{}",JSONObject.toJSONString(digitalTwinServiceInfo));
            if(StrUtil.isNotBlank(digitalTwinServiceInfo.getId())){
                boolean flag = this.saveOrUpdate(digitalTwinServiceInfo);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(digitalTwinServiceInfo);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("DigitalTwinServiceInfoServiceImpl.saveOrUpdateDigitalTwinServiceInfo,自定义模型中的模型定义表新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinServiceInfoServiceImpl.saveOrUpdateDigitalTwinServiceInfo,自定义模型中的模型定义表新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteDigitalTwinServiceInfo(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("DigitalTwinServiceInfoServiceImpl.deleteDigitalTwinServiceInfo,自定义模型中的模型定义表删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("DigitalTwinServiceInfoServiceImpl.deleteDigitalTwinServiceInfo,自定义模型中的模型定义表删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinServiceInfoServiceImpl.deleteDigitalTwinServiceInfo,自定义模型中的模型定义表删除异常:",e);
        }
        return response;
    }

  
}