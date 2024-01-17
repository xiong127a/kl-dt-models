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
import com.zb.kl.busi.aspectmodel.entity.AspectModelInformation;
import com.zb.kl.busi.aspectmodel.vo.AspectModelInformationVo;
import com.zb.kl.busi.aspectmodel.mapper.AspectModelInformationMapper;
import com.zb.kl.busi.aspectmodel.service.IAspectModelInformationService;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.excelOperate.ExcelOperateUtils;
import com.zb.util.response.Response;
import com.zb.util.response.ResponseUtil;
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
 * @author hhw
 * @since 2024-01-17 17:24:08
 */
@Slf4j
@Service
public class AspectModelInformationServiceImpl extends ServiceImpl<AspectModelInformationMapper, AspectModelInformation> implements IAspectModelInformationService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<AspectModelInformation>> getAspectModelInformationList(AspectModelInformation aspectModelInformation){
        APIResponse<List<AspectModelInformation>> response=new APIResponse<>();
        try{
            log.info("AspectModelInformationServiceImpl.getAspectModelInformationList,自定义模型列表查询列表的请求参数为:{}",JSONObject.toJSONString(aspectModelInformation));
            List<AspectModelInformation> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(aspectModelInformation)){
                Map<String, Object> map = objectMapper.convertValue(aspectModelInformation, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("AspectModelInformationServiceImpl.getAspectModelInformationList,自定义模型列表查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("AspectModelInformationServiceImpl.getAspectModelInformationList,自定义模型列表查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<AspectModelInformation>> getAspectModelInformationPageList(AspectModelInformationVo aspectModelInformation){
        APIResponse<PageInfo<AspectModelInformation>> response=new APIResponse<>();
        try{
            log.info("AspectModelInformationServiceImpl.getAspectModelInformationPageList,自定义模型列表分页查询列表的请求参数为:{}",JSONObject.toJSONString(aspectModelInformation));
            if(ObjectUtil.isNotEmpty(aspectModelInformation)){
                QueryWrapper<AspectModelInformation> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(aspectModelInformation, new TypeReference<Map<String, Object>>() {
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
                        qw.like(key,value);
                    }
                }

                IPage<AspectModelInformation> page = new Page<>(pageNo, pageSize);
                IPage<AspectModelInformation> pageInfo = this.page(page, qw);
                PageInfo<AspectModelInformation> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("AspectModelInformationServiceImpl.getAspectModelInformationPageList,自定义模型列表分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("AspectModelInformationServiceImpl.getAspectModelInformationPageList,自定义模型列表分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse saveOrUpdateAspectModelInformation(AspectModelInformation aspectModelInformation){
        APIResponse response=new APIResponse();
        try{
            log.info("AspectModelInformationServiceImpl.saveOrUpdateAspectModelInformation,自定义模型列表新增或者修改的请求参数为:{}",JSONObject.toJSONString(aspectModelInformation));
            if(StrUtil.isNotBlank(aspectModelInformation.getId())){
                boolean flag = this.saveOrUpdate(aspectModelInformation);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(aspectModelInformation);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("AspectModelInformationServiceImpl.saveOrUpdateAspectModelInformation,自定义模型列表新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("AspectModelInformationServiceImpl.saveOrUpdateAspectModelInformation,自定义模型列表新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteAspectModelInformation(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("AspectModelInformationServiceImpl.deleteAspectModelInformation,自定义模型列表删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("AspectModelInformationServiceImpl.deleteAspectModelInformation,自定义模型列表删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("AspectModelInformationServiceImpl.deleteAspectModelInformation,自定义模型列表删除异常:",e);
        }
        return response;
    }

  
}