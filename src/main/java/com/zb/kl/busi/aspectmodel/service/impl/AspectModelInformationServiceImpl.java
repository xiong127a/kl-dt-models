package com.zb.kl.busi.aspectmodel.service.impl;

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
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.aspectmodel.entity.AspectModelInformation;
import com.zb.kl.busi.aspectmodel.entity.AspectModelProperty;
import com.zb.kl.busi.aspectmodel.entity.AspectModelType;
import com.zb.kl.busi.aspectmodel.request.AspectModelInformationRequest;
import com.zb.kl.busi.aspectmodel.service.IAspectModelPropertyService;
import com.zb.kl.busi.aspectmodel.service.IAspectModelTypeService;
import com.zb.kl.busi.aspectmodel.vo.AspectModelInformationVo;
import com.zb.kl.busi.aspectmodel.mapper.AspectModelInformationMapper;
import com.zb.kl.busi.aspectmodel.service.IAspectModelInformationService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
import com.zb.kl.util.DateUtil;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.Constent;
import org.springframework.util.CollectionUtils;

/**
 * <p>
 * 自定义模型列表 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 17:24:08
 */
@RequiredArgsConstructor
@Slf4j
@Service
public class AspectModelInformationServiceImpl extends ServiceImpl<AspectModelInformationMapper, AspectModelInformation> implements IAspectModelInformationService {


    private final IAspectModelPropertyService propertyService;

    private final IAspectModelTypeService modelTypeService;

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<AspectModelInformationRequest> getModelAndPropertyDetailById(String id){
        APIResponse<AspectModelInformationRequest> response=new APIResponse<>();
        try{
            log.info("AspectModelInformationServiceImpl.getAspectModelInformationList,自定义模型列表查询列表的请求参数为:{}",id);
            AspectModelInformationRequest request = null;
            if(StrUtil.isNotBlank(id)){
                AspectModelInformation information = this.baseMapper.getModelInformationList(id);  //模型定义的基本信息
                LambdaQueryWrapper<AspectModelProperty> qw=new LambdaQueryWrapper<>();
                qw.eq(AspectModelProperty::getAmiId,id);
                List<AspectModelProperty> list=propertyService.list(qw);  //属性列表
                request=AspectModelInformationRequest.builder()
                        .modelInformation(information)
                        .propertyList(list).build();

            }
            response=APIResponse.success(request);
            log.info("AspectModelInformationServiceImpl.getAspectModelInformationList,自定义模型列表查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("AspectModelInformationServiceImpl.getAspectModelInformationList,自定义模型列表查询列表异常:",e);
            response=APIResponse.failure(1,e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<AspectModelInformation>> getAspectModelInformationPageList(AspectModelInformationVo aspectModelInformation){
        APIResponse<PageInfo<AspectModelInformation>> response=new APIResponse<>();
        try{
            log.info("AspectModelInformationServiceImpl.getAspectModelInformationPageList,自定义模型列表分页查询列表的请求参数为:{}",JSONObject.toJSONString(aspectModelInformation));
            if(ObjectUtil.isNotEmpty(aspectModelInformation)){

                Long pageNo = aspectModelInformation.getPageNo(); //开始页
                Long pageSize =aspectModelInformation.getPageSize();  //每页显示多少条
                IPage<AspectModelInformation> page = new Page<>(pageNo, pageSize);
                IPage<AspectModelInformation> list = this.baseMapper.getModelInformationPageList(page, aspectModelInformation);
                PageInfo<AspectModelInformation> result = PageInfo.page(list);
                response=APIResponse.success(result);
            }
            log.info("AspectModelInformationServiceImpl.getAspectModelInformationPageList,自定义模型列表分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("AspectModelInformationServiceImpl.getAspectModelInformationPageList,自定义模型列表分页查询列表的异常:",e);
            response=APIResponse.failure(1,e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse saveOrUpdateAspectModelInformation(AspectModelInformationRequest aspectModelInformation){
        APIResponse response=new APIResponse();
        try{
            log.info("AspectModelInformationServiceImpl.saveOrUpdateAspectModelInformation,自定义模型列表新增或者修改的请求参数为:{}",JSONObject.toJSONString(aspectModelInformation));
           if(ObjectUtil.isNotEmpty(aspectModelInformation)){
               AspectModelInformation modelInformation = aspectModelInformation.getModelInformation();  //模型的基本信息
               List<AspectModelProperty> propertyList = aspectModelInformation.getPropertyList(); //属性定义的基本信息
               //保存或者更新基本信息
               if(ObjectUtil.isNotEmpty(modelInformation)) {
                   String modelId = modelInformation.getId();
                   if (StrUtil.isNotBlank(modelId)) {
                       modelInformation.setLastModifiedTimestamp(DateUtil.dateToTimestamp(new Date()));
                       modelInformation.setUpdateTime(LocalDateTime.now());
                       modelInformation.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                       boolean flag = this.saveOrUpdate(modelInformation);
                       if (flag) {
                           operateProperty(propertyList,modelId); //更新属性信息
                           response = APIResponse.success(0, "更新成功!", modelId);
                       } else {
                           response = APIResponse.failure(1, "更新失败!");
                       }
                   } else {
                       modelId = IdUtil.simpleUUID();
                       //此处后期需要调用刘成的接口获取版本号
                       modelInformation.setLastModifiedTimestamp(DateUtil.dateToTimestamp(new Date()));
                       modelInformation.setVersion(Constent.ASPECT_MODEL_VERSION);
                       modelInformation.setCategory(Constent.CATEGORY);
                       modelInformation.setOriginType(Constent.ORIGIN_TYPE);
                       modelInformation.setModelType(Constent.ASPECT_MODEL);
                       modelInformation.setId(modelId);
                       modelInformation.setCreateTime(LocalDateTime.now());
                       modelInformation.setCreateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                       boolean flag = this.saveOrUpdate(modelInformation);
                       if (flag) {
                           operateProperty(propertyList,modelId); //新增属性信息
                           response = APIResponse.success(0, "新增成功!", modelId);
                       } else {
                           response = APIResponse.failure(1, "新增失败!");
                       }
                   }

               }
           }

            log.info("AspectModelInformationServiceImpl.saveOrUpdateAspectModelInformation,自定义模型列表新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("AspectModelInformationServiceImpl.saveOrUpdateAspectModelInformation,自定义模型列表新增或者修改的异常:",e);
            response=APIResponse.failure(1,e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse modelInformationPublishOrRevocation(String id,String operateType) {
        APIResponse response=new APIResponse();
        try{
            log.info("AspectModelInformationServiceImpl.saveOrUpdateAspectModelInformation,自定义模型列表发布或者撤回的请求参数id为:{},操作类型:{}",id,operateType);
            if(StrUtil.isNotBlank(id)){

                if(Constent.PUBLISH.equals(operateType)){   //模型定义发布

                }else if(Constent.REVOCATION.equals(operateType)){    //模型定义撤回

                }
            }
            log.info("AspectModelInformationServiceImpl.saveOrUpdateAspectModelInformation,自定义模型列表发布或者撤回的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
        }
        return response;
    }

    /**
     * 操作属性的新增和修改
     * @param propertyList
     * @param modelId
     */
    private void operateProperty(List<AspectModelProperty> propertyList,String modelId){
        //保存或者更新属性的信息
        if(!CollectionUtils.isEmpty(propertyList)){
            List<AspectModelProperty> list = propertyList.stream().filter(v->v.getSaveFlag()==true).map(aspectModelProperty -> {
                AspectModelProperty amp = new AspectModelProperty();
                String id = aspectModelProperty.getId();
                if (StrUtil.isNotBlank(id)) {
                    aspectModelProperty.setUpdateTime(LocalDateTime.now());
                    aspectModelProperty.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                } else {
                    id = IdUtil.simpleUUID();
                    aspectModelProperty.setId(id);
                    aspectModelProperty.setAmiId(modelId);
                    aspectModelProperty.setCreateTime(LocalDateTime.now());
                    aspectModelProperty.setCreateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                }
                BeanUtils.copyProperties(aspectModelProperty, amp);
                return amp;
            }).collect(Collectors.toList());
            propertyService.saveOrUpdateBatch(list);
        }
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
                    List<String> pIds = StrUtil.split(ids, ",");
                    LambdaUpdateWrapper<AspectModelProperty> qw=new LambdaUpdateWrapper<>();
                    qw.in(AspectModelProperty::getAmiId, pIds);
                    propertyService.remove(qw); //批量删除属性信息
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("AspectModelInformationServiceImpl.deleteAspectModelInformation,自定义模型列表删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("AspectModelInformationServiceImpl.deleteAspectModelInformation,自定义模型列表删除异常:",e);
            response=APIResponse.failure(1,e.getMessage());
        }
        return response;
    }

  
}