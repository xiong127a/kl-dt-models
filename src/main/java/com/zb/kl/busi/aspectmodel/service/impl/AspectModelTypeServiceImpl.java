package com.zb.kl.busi.aspectmodel.service.impl;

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
import com.zb.kl.busi.aspectmodel.entity.AspectModelType;
import com.zb.kl.busi.aspectmodel.vo.AspectModelTypeVo;
import com.zb.kl.busi.aspectmodel.mapper.AspectModelTypeMapper;
import com.zb.kl.busi.aspectmodel.service.IAspectModelTypeService;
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
import java.time.LocalDateTime;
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
 * 自定义模型的树形菜单 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 14:34:00
 */
@Slf4j
@Service
public class AspectModelTypeServiceImpl extends ServiceImpl<AspectModelTypeMapper, AspectModelType> implements IAspectModelTypeService {

    @Autowired
    private  ObjectMapper objectMapper;

    public static int orderNum=0;

    @Override
    public APIResponse<List<AspectModelType>> getAspectModelTypeList(String name){
        APIResponse<List<AspectModelType>> response=new APIResponse<>();
        try{
            log.info("AspectModelTypeServiceImpl.getAspectModelTypeList,自定义模型的树形菜单查询列表的请求参数为:{}",name);
            List<AspectModelType> list=new ArrayList<>();
            LambdaQueryWrapper<AspectModelType> qw=new LambdaQueryWrapper<>();
            if(StrUtil.isNotEmpty(name)){
                qw.like(AspectModelType::getName,name);
            }
            qw.orderByAsc(AspectModelType::getOrderNum);
            list = this.list(qw);
            response=APIResponse.success(list);
            log.info("AspectModelTypeServiceImpl.getAspectModelTypeList,自定义模型的树形菜单查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("AspectModelTypeServiceImpl.getAspectModelTypeList,自定义模型的树形菜单查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse saveOrUpdateAspectModelType(AspectModelType aspectModelType){
        APIResponse response=new APIResponse();
        try{
            log.info("AspectModelTypeServiceImpl.saveOrUpdateAspectModelType,自定义模型的树形菜单新增或者修改的请求参数为:{}",JSONObject.toJSONString(aspectModelType));
            if(StrUtil.isNotBlank(aspectModelType.getId())){
                aspectModelType.setUpdateTime(LocalDateTime.now());
                aspectModelType.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                boolean flag = this.saveOrUpdate(aspectModelType);
                if(flag){
                    response= APIResponse.success(0,"更新成功!",aspectModelType.getId());
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                String id = IdUtil.simpleUUID();
                String order = aspectModelType.getOrderNum();
                int num=StrUtil.isNotBlank(order)?Integer.parseInt(order):orderNum++;
                aspectModelType.setModel(Constent.ASPECT_MODEL_TYPE);
                aspectModelType.setOrderNum(String.valueOf(num));
                aspectModelType.setId(id);
                aspectModelType.setCreateTime(LocalDateTime.now());
                aspectModelType.setCreateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                boolean flag = this.saveOrUpdate(aspectModelType);
                if(flag){
                    response=APIResponse.success(0,"新增成功!",id);
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("AspectModelTypeServiceImpl.saveOrUpdateAspectModelType,自定义模型的树形菜单新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("AspectModelTypeServiceImpl.saveOrUpdateAspectModelType,自定义模型的树形菜单新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteAspectModelType(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("AspectModelTypeServiceImpl.deleteAspectModelType,自定义模型的树形菜单删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("AspectModelTypeServiceImpl.deleteAspectModelType,自定义模型的树形菜单删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("AspectModelTypeServiceImpl.deleteAspectModelType,自定义模型的树形菜单删除异常:",e);
        }
        return response;
    }
}