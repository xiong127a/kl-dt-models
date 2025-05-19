package com.zb.kl.busi.aspectmodel.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.aspectmodel.entity.AspectModelInformation;
import com.zb.kl.busi.aspectmodel.entity.AspectModelType;
import com.zb.kl.busi.aspectmodel.mapper.AspectModelTypeMapper;
import com.zb.kl.busi.aspectmodel.service.IAspectModelTypeService;
import com.zb.kl.busi.aspectmodel.vo.AspectModelTypeVo;
import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.service.ISchemaModelInformationService;
import com.zb.kl.busi.table.entity.TableModelInformation;
import com.zb.kl.busi.table.service.ITableModelInformationService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.types.AspectType;
import com.zb.kl.util.CodeGenerateUtil;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.util.collection.ListOperationUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.common.Constent;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import jakarta.annotation.Resource;

/**
 * <p>
 * 数字模型的树形菜单 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 14:34:00
 */
@Slf4j
@Service
@Transactional
public class AspectModelTypeServiceImpl extends ServiceImpl<AspectModelTypeMapper, AspectModelType> implements IAspectModelTypeService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Resource
    private AspectModelInformationServiceImpl aspectModelInformationService;
    @Resource
    private ISchemaModelInformationService schemaModelInformationService;
    @Resource
    private ITableModelInformationService tableModelInformationService;

    public static int orderNum=0;

    @Override
    public APIResponse<List<AspectModelType>> getAspectModelTypeList(String name, String aspectModelType){
        APIResponse<List<AspectModelType>> response = APIResponse.failure();
        try{
            log.info("AspectModelTypeServiceImpl.getAspectModelTypeList,数字模型的树形菜单查询列表的请求参数为:{}",name);
            List<AspectModelType> list=new ArrayList<>();
            LambdaQueryWrapper<AspectModelType> qw=new LambdaQueryWrapper<>();
            if(CharSequenceUtil.isNotEmpty(name)){
                qw.like(AspectModelType::getName,name);
            }
            if (CharSequenceUtil.isNotEmpty(aspectModelType)){
                qw.eq(AspectModelType::getAspectModelType,aspectModelType);
            }
            list = this.list(qw);
            List<AspectModelType> resultList = ListOperationUtil.sortedFieldOperate(list, "asc", "orderNum");
            response=APIResponse.success(resultList);
            log.info("AspectModelTypeServiceImpl.getAspectModelTypeList,数字模型的树形菜单查询列表的响应参数为:{}", JSON.toJSONString(response));
        }catch (Exception e){
            log.error("AspectModelTypeServiceImpl.getAspectModelTypeList,数字模型的树形菜单查询列表异常:{}", e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<AspectModelType> getAspectModelTypeDetailsById(String id) {
        APIResponse<AspectModelType> response = APIResponse.failure();
        try{
            log.info("AspectModelTypeServiceImpl.getAspectModelTypeDetailsById,数字模型的查看的请求参数id为:{}",id);
            AspectModelType modelType = this.getById(id);
            response=APIResponse.success(modelType);
            log.info("AspectModelTypeServiceImpl.getAspectModelTypeDetailsById,数字模型的查看的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            log.error("AspectModelTypeServiceImpl.getAspectModelTypeDetailsById,数字模型的查看的异常信息为:{}", e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<AspectModelType>> getAspectModelTypePageList(AspectModelTypeVo aspectModelType){
        APIResponse<PageInfo<AspectModelType>> response=new APIResponse<>();
        try{
            log.info("AspectModelTypeServiceImpl.getAspectModelTypePageList,数字模型的树形菜单分页查询列表的请求参数为:{}",JSON.toJSONString(aspectModelType));
            if(ObjectUtil.isNotEmpty(aspectModelType)){
                QueryWrapper<AspectModelType> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(aspectModelType, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current=CharSequenceUtil.isNotBlank(current)?current: Constent.PAGE_NO;
                String size=GetDataByObjectUtill.getStringToObject(map,Constent.PAGE_SIZE_KEY);
                size= CharSequenceUtil.isNotBlank(size)?size:Constent.PAGE_SIZE;
                long pageNo = Long.parseLong(current); //开始页
                long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())&&!v.getKey().equals(Constent.PAGE_NO_KEY)&&!v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                for(Map.Entry<String,Object> mp:columnMap.entrySet()){
                    String key = mp.getKey();
                    Object value= mp.getValue();
                    if(ObjectUtil.isNotEmpty(value)){
                        if (key.equals("aspectModelType")){
                            qw.eq(StrUtil.toUnderlineCase(key), value);
                        }else {
                            //qw.like(key,value);
                            qw.like("LOWER("+key+")", String.valueOf(value).toLowerCase());
                        }
                    }
                }
                //达梦中不能用下面写法，直接把字段改成Integer了
                //qw.orderByAsc("CAST(order_num AS SIGNED INTEGER)");
                qw.orderByAsc("order_num");

                IPage<AspectModelType> page = new Page<>(pageNo, pageSize);
                IPage<AspectModelType> pageInfo = this.page(page, qw);
                PageInfo<AspectModelType> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("AspectModelTypeServiceImpl.getAspectModelTypePageList,数字模型的树形菜单分页查询列表的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            log.error("AspectModelTypeServiceImpl.getAspectModelTypePageList,数字模型的树形菜单分页查询列表的异常:{}", e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse saveOrUpdateAspectModelType(AspectModelType aspectModelType){
        APIResponse response=new APIResponse();
        try{
            log.info("AspectModelTypeServiceImpl.saveOrUpdateAspectModelType,数字模型的树形菜单新增或者修改的请求参数为:{}",JSON.toJSONString(aspectModelType));
            if(CharSequenceUtil.isNotBlank(aspectModelType.getId())){
                String name = aspectModelType.getName();
                LambdaQueryWrapper<AspectModelType> qw=new LambdaQueryWrapper<>();
                qw.eq(AspectModelType::getAspectModelType, aspectModelType.getAspectModelType());
                qw.ne(AspectModelType::getId,aspectModelType.getId());
                qw.eq(AspectModelType::getName,name);
                List<AspectModelType> list = this.list(qw);
                List<AspectModelType> result = list.stream().filter(v -> !v.getId().equals(aspectModelType.getId())).collect(Collectors.toList());
                if(list.size()>0){
                    response = APIResponse.failure(1, "模型分类名称已经存在,请重新输入!");
                }else {
                    aspectModelType.setUpdateTime(LocalDateTime.now());
                    if(ObjectUtil.isNotEmpty(UserInfoUtil.getUser())){
                        aspectModelType.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                    }
                    boolean flag = this.saveOrUpdate(aspectModelType);
                    if(flag){
                        response= APIResponse.success(0,"更新成功!",aspectModelType.getId());
                    }else {
                        response=APIResponse.failure(1,"更新失败!");
                    }
                }
            }else {
                String name = aspectModelType.getName();
                LambdaQueryWrapper<AspectModelType> qw=new LambdaQueryWrapper<>();
                qw.eq(AspectModelType::getAspectModelType, aspectModelType.getAspectModelType());
                qw.eq(AspectModelType::getName,name);
                List<AspectModelType> list = this.list(qw);

                if(!CollectionUtils.isEmpty(list)){
                    response = APIResponse.failure(1, "模型分类名称已经存在,请重新输入!");
                }else {
                    String id = IdUtil.simpleUUID();
                    int num = this.determineOrderNumber(aspectModelType.getOrderNum());
                    aspectModelType.setModel(Constent.ASPECT_MODEL_TYPE);
                    aspectModelType.setOrderNum(num);
                    aspectModelType.setId(id);
                    aspectModelType.setCreateTime(LocalDateTime.now());
                    if(ObjectUtil.isNotEmpty(UserInfoUtil.getUser())){
                        aspectModelType.setCreateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                    }

                    if (ObjectUtils.isEmpty(aspectModelType.getCode())) {
                        aspectModelType.setCode(CodeGenerateUtil.getInstance().genCode());
                    }

                    boolean flag = this.saveOrUpdate(aspectModelType);
                    if(flag){
                        response=APIResponse.success(0,"新增成功!",id);
                    }else {
                        response=APIResponse.failure(1,"新增失败!");
                    }
                }
            }
            log.info("AspectModelTypeServiceImpl.saveOrUpdateAspectModelType,数字模型的树形菜单新增或者修改的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            log.error("AspectModelTypeServiceImpl.saveOrUpdateAspectModelType,数字模型的树形菜单新增或者修改的异常:{}", e.getMessage());
            throw new GlobalException("数字模型分类保存或更新失败！");
        }
        return response;
    }

    @Override
    public APIResponse<Object> deleteAspectModelType(String ids) {
        APIResponse<Object> response = new APIResponse<>();
        try{
            log.info("AspectModelTypeServiceImpl.deleteAspectModelType,数字模型分类删除请求参数为:{}",ids);
            if(CharSequenceUtil.isNotBlank(ids)){
                String msg = "数字模型分类[%s]内存在模型,请先删除模型后再删除分类!";
                List<String> idList = CharSequenceUtil.split(ids, ",");
                // 校验，被删除的数字模型分类下是否还存在模型
                for (String id : idList) {
                    AspectModelType aspectModelType = this.getById(id);
                    if (aspectModelType == null) {
                        return APIResponse.failure(1, String.format("删除失败！当前id[%s]对应的数字模型分类不存在！", id));
                    }
                    if (AspectType.DATA_TABLE.getName().equals(aspectModelType.getAspectModelType())) {
                        LambdaQueryWrapper<TableModelInformation> wrapper = new LambdaQueryWrapper<>();
                        wrapper.eq(TableModelInformation::getCategoryId, id);
                        List<TableModelInformation> tableList = tableModelInformationService.list(wrapper);
                        if (!tableList.isEmpty()) {
                            return APIResponse.failure(1, String.format(msg, aspectModelType.getName()));
                        }
                    } else if (AspectType.DATA_SCHEMA.getName().equals(aspectModelType.getAspectModelType())) {
                        LambdaQueryWrapper<SchemaModelInformation> wrapper = new LambdaQueryWrapper<>();
                        wrapper.eq(SchemaModelInformation::getCategoryId, id);
                        List<SchemaModelInformation> tableList = schemaModelInformationService.list(wrapper);
                        if (!tableList.isEmpty()) {
                            return APIResponse.failure(1, String.format(msg, aspectModelType.getName()));
                        }
                    } else {
                        LambdaQueryWrapper<AspectModelInformation> wrapper = new LambdaQueryWrapper<>();
                        wrapper.eq(AspectModelInformation::getModelTypeId, id);
                        List<AspectModelInformation> tableList = aspectModelInformationService.list(wrapper);
                        if (!tableList.isEmpty()) {
                            return APIResponse.failure(1, String.format(msg, aspectModelType.getName()));
                        }
                    }
                }
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");
                }
            }
            log.info("AspectModelTypeServiceImpl.deleteAspectModelType, 数字模型分类删除响应结果为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            log.error("AspectModelTypeServiceImpl.deleteAspectModelType, 数字模型分类删除异常:{}", e.getMessage());
            throw new GlobalException("数字模型分类删除失败！");
        }
        return response;
    }

    /**
     * determine order-number
     * @param order
     * @return
     */
    private synchronized int determineOrderNumber(Integer order) {
        return order != null ? order : orderNum++;
    }
}