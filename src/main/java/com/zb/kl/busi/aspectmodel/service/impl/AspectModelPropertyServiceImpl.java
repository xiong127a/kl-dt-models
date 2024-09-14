package com.zb.kl.busi.aspectmodel.service.impl;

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
import com.zb.kl.busi.aspectmodel.entity.AspectModelProperty;
import com.zb.kl.busi.aspectmodel.vo.AspectModelPropertyVo;
import com.zb.kl.busi.aspectmodel.mapper.AspectModelPropertyMapper;
import com.zb.kl.busi.aspectmodel.service.IAspectModelPropertyService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.common.Constent;

/**
 * <p>
 * 数字模型中的属性定义表 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 17:40:45
 */
@Slf4j
@Service
public class AspectModelPropertyServiceImpl extends ServiceImpl<AspectModelPropertyMapper, AspectModelProperty> implements IAspectModelPropertyService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<AspectModelProperty>> getAspectModelPropertyList(AspectModelProperty aspectModelProperty){
        APIResponse<List<AspectModelProperty>> response=new APIResponse<>();
        try{
            log.info("AspectModelPropertyServiceImpl.getAspectModelPropertyList,数字模型中的属性定义表查询列表的请求参数为:{}", JSON.toJSONString(aspectModelProperty));
            List<AspectModelProperty> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(aspectModelProperty)){
                Map<String, Object> map = objectMapper.convertValue(aspectModelProperty, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("AspectModelPropertyServiceImpl.getAspectModelPropertyList,数字模型中的属性定义表查询列表的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("AspectModelPropertyServiceImpl.getAspectModelPropertyList,数字模型中的属性定义表查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<AspectModelProperty>> getAspectModelPropertyPageList(AspectModelPropertyVo aspectModelProperty) {
        APIResponse<PageInfo<AspectModelProperty>> response = new APIResponse<>();
        try {
            log.info("AspectModelPropertyServiceImpl.getAspectModelPropertyPageList,数字模型中的属性定义表分页查询列表的请求参数为:{}", JSON.toJSONString(aspectModelProperty));
            if (ObjectUtil.isNotEmpty(aspectModelProperty)) {
                LambdaQueryWrapper<AspectModelProperty> qw = new LambdaQueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(aspectModelProperty, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current = CharSequenceUtil.isNotBlank(current) ? current : Constent.PAGE_NO;
                String size = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_SIZE_KEY);
                size = CharSequenceUtil.isNotBlank(size) ? size : Constent.PAGE_SIZE;
                Long pageNo = Long.parseLong(current); //开始页
                Long pageSize = Long.parseLong(size);  //每页显示多少条
                if (StrUtil.isBlank(aspectModelProperty.getAmiId())){
                    response = APIResponse.failure(1, "数字模型id不能为空");
                }
                qw.eq(AspectModelProperty::getAmiId, aspectModelProperty.getAmiId());
                if (StrUtil.isNotBlank(aspectModelProperty.getName())){
                    qw.and(lq -> lq.like(AspectModelProperty::getName, aspectModelProperty.getName())
                            .or().like(AspectModelProperty::getCode, aspectModelProperty.getName()));
//                    qw.like(AspectModelProperty::getName, aspectModelProperty.getName());
//                    qw.or().like(AspectModelProperty::getCode, aspectModelProperty.getName());
                }

                IPage<AspectModelProperty> page = new Page<>(pageNo, pageSize);
                IPage<AspectModelProperty> pageInfo = this.page(page, qw);
                PageInfo<AspectModelProperty> result = PageInfo.page(pageInfo);
                response = APIResponse.success(result);
            }
            log.info("AspectModelPropertyServiceImpl.getAspectModelPropertyPageList,数字模型中的属性定义表分页查询列表的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelPropertyServiceImpl.getAspectModelPropertyPageList,数字模型中的属性定义表分页查询列表的异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse saveOrUpdateAspectModelProperty(AspectModelProperty aspectModelProperty){
        APIResponse response=new APIResponse();
        try{
            log.info("AspectModelPropertyServiceImpl.saveOrUpdateAspectModelProperty,数字模型中的属性定义表新增或者修改的请求参数为:{}",JSON.toJSONString(aspectModelProperty));
            String id=aspectModelProperty.getId();
            if(CharSequenceUtil.isNotBlank(id)){
                aspectModelProperty.setUpdateTime(LocalDateTime.now());
                if(ObjectUtil.isNotEmpty(UserInfoUtil.getUser())){
                    aspectModelProperty.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                }
                boolean flag = this.saveOrUpdate(aspectModelProperty);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                id= IdUtil.simpleUUID();
                aspectModelProperty.setId(id);
                aspectModelProperty.setCreateTime(LocalDateTime.now());
                if(ObjectUtil.isNotEmpty(UserInfoUtil.getUser())){
                    aspectModelProperty.setCreateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                }
                boolean flag = this.saveOrUpdate(aspectModelProperty);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("AspectModelPropertyServiceImpl.saveOrUpdateAspectModelProperty,数字模型中的属性定义表新增或者修改的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("AspectModelPropertyServiceImpl.saveOrUpdateAspectModelProperty,数字模型中的属性定义表新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteAspectModelProperty(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("AspectModelPropertyServiceImpl.deleteAspectModelProperty,数字模型中的属性定义表删除的请求参数为:{}",ids);
            if(CharSequenceUtil.isNotBlank(ids)){
                List<String> idList = CharSequenceUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("AspectModelPropertyServiceImpl.deleteAspectModelProperty,数字模型中的属性定义表删除的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("AspectModelPropertyServiceImpl.deleteAspectModelProperty,数字模型中的属性定义表删除异常:",e);
        }
        return response;
    }

  
}