package com.zb.kl.busi.digitaltwin.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.aspectmodel.entity.AspectModelInformation;
import com.zb.kl.busi.aspectmodel.entity.AspectModelProperty;
import com.zb.kl.busi.aspectmodel.service.IAspectModelPropertyService;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinManageMenu;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinProperty2;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinPropertyDetailsVo;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinPropertyVo;
import com.zb.kl.busi.digitaltwin.mapper.DigitalTwinProperty2Mapper;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinPropertyService;
import com.zb.kl.common.api.DtBuilderApi;
import com.zb.kl.util.DateUtil;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;

/**
 * <p>
 * 孪生体属性和孪生体关系的表 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:34:35
 */
@Slf4j
@Service
public class DigitalTwinPropertyServiceImpl extends ServiceImpl<DigitalTwinProperty2Mapper, DigitalTwinProperty2> implements IDigitalTwinPropertyService {

    @Resource
    private  IAspectModelPropertyService propertyService;

    @Resource
    private  ObjectMapper objectMapper;
    @Resource
    DtBuilderApi dtBuilderApi;

    @Override
    public APIResponse<List<DigitalTwinProperty2>> getDigitalTwinPropertyList(DigitalTwinProperty2 digitalTwinProperty){
        APIResponse<List<DigitalTwinProperty2>> response=new APIResponse<>();
        try{
            log.info("DigitalTwinPropertyServiceImpl.getDigitalTwinPropertyList,孪生体属性和孪生体关系的表查询列表的请求参数为:{}", JSON.toJSONString(digitalTwinProperty));
            List<DigitalTwinProperty2> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(digitalTwinProperty)){
                Map<String, Object> map = objectMapper.convertValue(digitalTwinProperty, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("DigitalTwinPropertyServiceImpl.getDigitalTwinPropertyList,孪生体属性和孪生体关系的表查询列表的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinPropertyServiceImpl.getDigitalTwinPropertyList,孪生体属性和孪生体关系的表查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<DigitalTwinPropertyDetailsVo> getTwinPropertyDetailsById(String id) {
        APIResponse<DigitalTwinPropertyDetailsVo> response=new APIResponse<>();
        try{
            log.info("DigitalTwinPropertyServiceImpl.getTwinPropertyDetailsById,孪生体属性详情的请求参数id为:{}",id);
            DigitalTwinPropertyDetailsVo detailsVo=new DigitalTwinPropertyDetailsVo();
            if(CharSequenceUtil.isNotBlank(id)){
                DigitalTwinProperty2 property = this.baseMapper.getPropertyById(id);
                if(ObjectUtil.isNotEmpty(property)){
                    String aspectId = property.getAspectId();
                    if(CharSequenceUtil.isNotBlank(aspectId)){
                        LambdaQueryWrapper<AspectModelProperty> qw=new LambdaQueryWrapper<>();
                        qw.eq(AspectModelProperty::getAmiId,aspectId);
                        qw.orderByAsc(AspectModelProperty::getOrdinal);
                        List<AspectModelProperty> list = propertyService.list(qw);
                        detailsVo.setPropertyDefinitionList(list);
                        detailsVo.setProperty2(property);
                    }
                }
            }
            response=APIResponse.success(detailsVo);
            log.info("DigitalTwinPropertyServiceImpl.getTwinPropertyDetailsById,孪生体属性详情的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            response=APIResponse.failure(1,e.getMessage());
            log.error("DigitalTwinPropertyServiceImpl.getTwinPropertyDetailsById,孪生体属性详情的异常信息为:{}",e);

        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<DigitalTwinProperty2>> getDigitalTwinPropertyPageList(DigitalTwinPropertyVo digitalTwinProperty){
        APIResponse<PageInfo<DigitalTwinProperty2>> response=new APIResponse<>();
        try{
            log.info("DigitalTwinPropertyServiceImpl.getDigitalTwinPropertyPageList,孪生体属性和孪生体关系的表分页查询列表的请求参数为:{}",JSON.toJSONString(digitalTwinProperty));
            if(ObjectUtil.isNotEmpty(digitalTwinProperty)){
                Long pageNo = digitalTwinProperty.getPageNo(); //开始页
                Long pageSize = digitalTwinProperty.getPageSize();  //每页显示多少条
                IPage<DigitalTwinProperty2> page = new Page<>(pageNo, pageSize);
                IPage<DigitalTwinProperty2> list = this.baseMapper.getPropertyPageList(page, digitalTwinProperty);
                PageInfo<DigitalTwinProperty2> result = PageInfo.page(list);
                fillInternalData(result);
                response = APIResponse.success(result);
            }
            log.info("DigitalTwinPropertyServiceImpl.getDigitalTwinPropertyPageList,孪生体属性和孪生体关系的表分页查询列表的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinPropertyServiceImpl.getDigitalTwinPropertyPageList,孪生体属性和孪生体关系的表分页查询列表的异常:",e);
        }
        return response;
    }

    private void fillInternalData(PageInfo<DigitalTwinProperty2> result) {
        for (DigitalTwinProperty2 element : result.getTotalList()) {
            String internalDataResult = dtBuilderApi.getModelServer(element.getAspectId());
            JSONObject internalDataObj = JSON.parseObject(internalDataResult);
            int code = internalDataObj.getIntValue("code");
            if (code == 0) {
                JSONObject dataObj = internalDataObj.getJSONObject("data");
                if (Objects.nonNull(dataObj)) {
                    element.setModelName(dataObj.getString("name"));
                    element.setModelShowName(dataObj.getString("showName"));
                }
            }
        }
    }

    @Override
    public APIResponse saveOrUpdateDigitalTwinProperty(DigitalTwinProperty2 digitalTwinProperty){
        APIResponse response=new APIResponse();
        try{
            log.info("DigitalTwinPropertyServiceImpl.saveOrUpdateDigitalTwinProperty,孪生体属性和孪生体关系的表新增或者修改的请求参数为:{}",JSON.toJSONString(digitalTwinProperty));
            if(ObjectUtil.isNotEmpty(digitalTwinProperty)){
                String twinId = digitalTwinProperty.getId();
                if (CharSequenceUtil.isNotBlank(twinId)) {
                    String code = digitalTwinProperty.getCode();
                    LambdaQueryWrapper<DigitalTwinProperty2> qw=new LambdaQueryWrapper<>();
                    qw.eq(DigitalTwinProperty2::getCode,code);
                    qw.eq(DigitalTwinProperty2::getDtmmId,twinId);
                    List<DigitalTwinProperty2> list = this.list(qw);
                    List<DigitalTwinProperty2> result = list.stream().filter(v -> !v.getId().equals(digitalTwinProperty.getId())).collect(Collectors.toList());
                    if(result.size()>0){
                        response = APIResponse.failure(1, "孪生体属性编码已经存在,请重新输入!");
                    }else {
                        digitalTwinProperty.setUpdateTime(LocalDateTime.now());
                        if(ObjectUtil.isNotEmpty(UserInfoUtil.getUser())){
                            digitalTwinProperty.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                        }
                        boolean flag = this.saveOrUpdate(digitalTwinProperty);
                        if (flag) {
                            response = APIResponse.success(0, "更新成功!", twinId);
                        } else {
                            response = APIResponse.failure(1, "更新失败!");
                        }
                    }
                } else {
                    twinId = IdUtil.simpleUUID();
                    String code = digitalTwinProperty.getCode();
                    LambdaQueryWrapper<DigitalTwinProperty2> qw=new LambdaQueryWrapper<>();
                    qw.eq(DigitalTwinProperty2::getCode,code);
                    qw.eq(DigitalTwinProperty2::getDtmmId,twinId);
                    List<DigitalTwinProperty2> list = this.list(qw);

                    if(!CollectionUtils.isEmpty(list)){
                        response = APIResponse.failure(1, "孪生体属性名称已经存在,请重新输入!");
                    }else {
                        //此处后期需要调用刘成的接口获取版本号
                        digitalTwinProperty.setModel("2");
                        digitalTwinProperty.setId(twinId);
                        digitalTwinProperty.setCreateTime(LocalDateTime.now());
                        if(ObjectUtil.isNotEmpty(UserInfoUtil.getUser())){
                            digitalTwinProperty.setCreateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                        }
                        digitalTwinProperty.setDeleteFlag(Constent.DELETE_NO_FLAG);
                        boolean flag = this.saveOrUpdate(digitalTwinProperty);
                        if (flag) {
                            response = APIResponse.success(0, "新增成功!", twinId);
                        } else {
                            response = APIResponse.failure(1, "新增失败!");
                        }
                    }
                }
            }
            log.info("DigitalTwinPropertyServiceImpl.saveOrUpdateDigitalTwinProperty,孪生体属性和孪生体关系的表新增或者修改的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinPropertyServiceImpl.saveOrUpdateDigitalTwinProperty,孪生体属性和孪生体关系的表新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteDigitalTwinProperty(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("DigitalTwinPropertyServiceImpl.deleteDigitalTwinProperty,孪生体属性和孪生体关系的表删除的请求参数为:{}",ids);
            if(CharSequenceUtil.isNotBlank(ids)){
                List<String> idList = CharSequenceUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("DigitalTwinPropertyServiceImpl.deleteDigitalTwinProperty,孪生体属性和孪生体关系的表删除的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinPropertyServiceImpl.deleteDigitalTwinProperty,孪生体属性和孪生体关系的表删除异常:",e);
        }
        return response;
    }

  
}