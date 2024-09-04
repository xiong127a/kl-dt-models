package com.zb.kl.busi.digitaltwin.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.digitaltwin.dto.TwinRelation;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinManageMenu;
import com.zb.kl.busi.digitaltwin.mapper.DigitalTwinRelationMapper;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinManageMenuService;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinRelationService;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinRelationVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.entity.DigitalTwinRelation;
import com.zb.kl.util.CodeGenerateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 孪生体关系的表 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:35:15
 */
@Slf4j
@Service
public class DigitalTwinRelationServiceImpl extends ServiceImpl<DigitalTwinRelationMapper, DigitalTwinRelation> implements IDigitalTwinRelationService {

    @Resource
    private IDigitalTwinManageMenuService menuService;

    @Resource
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<DigitalTwinRelation>> getDigitalTwinRelationList(String twinId){
        APIResponse<List<DigitalTwinRelation>> response=new APIResponse<>();
        try{
            log.info("DigitalTwinRelationServiceImpl.getDigitalTwinRelationList,孪生体关系的表查询列表的请求参数twinId为:{}",twinId);
            List<DigitalTwinRelation> list=new ArrayList<>();
            if(CharSequenceUtil.isNotBlank(twinId)){
                list=this.baseMapper.getRelationalGraphList(twinId);
                response=APIResponse.success(list);
            }
            log.info("DigitalTwinRelationServiceImpl.getDigitalTwinRelationList,孪生体关系的表查询列表的响应参数为:{}", JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinRelationServiceImpl.getDigitalTwinRelationList,孪生体关系的表查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<DigitalTwinRelation> getRelationDetailById(String id) {
        APIResponse<DigitalTwinRelation> response=new APIResponse<>();
        try{
            log.info("DigitalTwinRelationServiceImpl.getRelationDetailById,孪生体关系的查看的请求参数id为:{}",id);
            DigitalTwinRelation relation = this.baseMapper.getRelationDetailById(id);
            response=APIResponse.success(relation);
            log.info("DigitalTwinRelationServiceImpl.getRelationDetailById,孪生体关系的查看的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            response=APIResponse.failure(1,e.getMessage());
            log.error("DigitalTwinRelationServiceImpl.getRelationDetailById,孪生体关系的查看异常:{}",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<DigitalTwinRelation>> getDigitalTwinRelationPageList(DigitalTwinRelationVo digitalTwinRelation){
        APIResponse<PageInfo<DigitalTwinRelation>> response=new APIResponse<>();
        try{
            log.info("DigitalTwinRelationServiceImpl.getDigitalTwinRelationPageList,孪生体关系的表分页查询列表的请求参数为:{}",JSON.toJSONString(digitalTwinRelation));
            if(ObjectUtil.isNotEmpty(digitalTwinRelation)){
                Long pageNo = digitalTwinRelation.getPageNo(); //开始页
                Long pageSize = digitalTwinRelation.getPageSize();  //每页显示多少条
                IPage<DigitalTwinRelation> page = new Page<>(pageNo, pageSize);
                String twinRelation = digitalTwinRelation.getTwinRelation();
                if(CharSequenceUtil.isNotBlank(twinRelation)){
                    String twinName="";
                    String twinShowName="";
                    if(twinRelation.contains("-")){
                        List<String> list = CharSequenceUtil.split(twinRelation, "-");
                        if(list.size()==1){
                            twinName=list.get(0);
                            twinShowName=list.get(0);

                        }else if(list.size()==2){
                            twinName=list.get(0);
                            twinShowName=list.get(1);
                        }

                    }else {
                        twinName=twinRelation;
                        twinShowName=twinRelation;
                    }
                    digitalTwinRelation.setTwinName(twinName);
                    digitalTwinRelation.setTwinShowName(twinShowName);
                }
                IPage<DigitalTwinRelation> list = this.baseMapper.getRelationPageList(page, digitalTwinRelation);
                PageInfo<DigitalTwinRelation> result = PageInfo.page(list);
                response = APIResponse.success(result);
            }
            log.info("DigitalTwinRelationServiceImpl.getDigitalTwinRelationPageList,孪生体关系的表分页查询列表的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinRelationServiceImpl.getDigitalTwinRelationPageList,孪生体关系的表分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse saveOrUpdateDigitalTwinRelation(DigitalTwinRelation digitalTwinRelation){
        APIResponse response=new APIResponse();
        try{
            log.info("DigitalTwinRelationServiceImpl.saveOrUpdateDigitalTwinRelation,孪生体关系的表新增或者修改的请求参数为:{}",JSON.toJSONString(digitalTwinRelation));
            if(ObjectUtil.isNotEmpty(digitalTwinRelation)){
                String twinId = digitalTwinRelation.getId();
                //如果名称为空则将相关孪生体的名称和显示名称组合起来赋值
                String name = digitalTwinRelation.getName();
                if(CharSequenceUtil.isBlank(name)){
                    String twinRelationId = digitalTwinRelation.getTwinRelationId();
                    if(CharSequenceUtil.isNotBlank(twinRelationId)){
                        DigitalTwinManageMenu twinManageMenu = menuService.getById(twinRelationId);
                        if(ObjectUtil.isNotEmpty(twinManageMenu)){
                            name=twinManageMenu.getCode()+"-"+twinManageMenu.getName();
                        }
                    }
                }

                if (ObjectUtil.isEmpty(digitalTwinRelation.getCode())) {
                    digitalTwinRelation.setCode(String.valueOf(CodeGenerateUtil.getInstance().genCode()));
                }

                if (CharSequenceUtil.isNotBlank(twinId)) {
                    LambdaQueryWrapper<DigitalTwinRelation> qw=new LambdaQueryWrapper<>();
                    qw.eq(DigitalTwinRelation::getName,name);
                    List<DigitalTwinRelation> list = this.list(qw);
                    List<DigitalTwinRelation> result = list.stream().filter(v -> !v.getId().equals(digitalTwinRelation.getId())).collect(Collectors.toList());
                    if(result.size()>0){
                        response = APIResponse.failure(1, "孪生体关系名称已经存在,请重新输入!");
                    }else {
                        digitalTwinRelation.setName(name);
                        digitalTwinRelation.setUpdateTime(LocalDateTime.now());
                        if(ObjectUtil.isNotEmpty(UserInfoUtil.getUser())){
                            digitalTwinRelation.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                        }
                        boolean flag = this.saveOrUpdate(digitalTwinRelation);
                        if (flag) {
                            response = APIResponse.success(0, "更新成功!", twinId);
                        } else {
                            response = APIResponse.failure(1, "更新失败!");
                        }
                    }
                } else {
                    LambdaQueryWrapper<DigitalTwinRelation> qw=new LambdaQueryWrapper<>();
                    qw.eq(DigitalTwinRelation::getName,name);
                    List<DigitalTwinRelation> list = this.list(qw);

                    if(!CollectionUtils.isEmpty(list)){
                        response = APIResponse.failure(1, "孪生体关系名称已经存在,请重新输入!");
                    }else {
                        twinId = IdUtil.simpleUUID();
                        digitalTwinRelation.setName(name);
                        digitalTwinRelation.setId(twinId);
                        digitalTwinRelation.setCreateTime(LocalDateTime.now());
                        if(ObjectUtil.isNotEmpty(UserInfoUtil.getUser())){
                            digitalTwinRelation.setCreateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                        }
                        boolean flag = this.saveOrUpdate(digitalTwinRelation);
                        if (flag) {
                            response = APIResponse.success(0, "新增成功!", twinId);
                        } else {
                            response = APIResponse.failure(1, "新增失败!");
                        }
                    }
                }
            }
            log.info("DigitalTwinRelationServiceImpl.saveOrUpdateDigitalTwinRelation,孪生体关系的表新增或者修改的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            response = APIResponse.failure(1, e.getMessage());
            log.error("DigitalTwinRelationServiceImpl.saveOrUpdateDigitalTwinRelation,孪生体关系的表新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteDigitalTwinRelation(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("DigitalTwinRelationServiceImpl.deleteDigitalTwinRelation,孪生体关系的表删除的请求参数为:{}",ids);
            if(CharSequenceUtil.isNotBlank(ids)){
                List<String> idList = CharSequenceUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("DigitalTwinRelationServiceImpl.deleteDigitalTwinRelation,孪生体关系的表删除的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinRelationServiceImpl.deleteDigitalTwinRelation,孪生体关系的表删除异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<List<DigitalTwinRelation>> getDigitalTwinRelationByTwinId(String twinId) {
        List<DigitalTwinRelation> twinRelations = list(Wrappers.lambdaQuery(DigitalTwinRelation.class).eq(DigitalTwinRelation::getTwinId, twinId));

        return APIResponse.success(twinRelations);
    }

    @Override
    public List<TwinRelation> getOrganizationRelation(String twinCode, String twinRelationCode) {
        LambdaQueryWrapper<DigitalTwinRelation> qw = new LambdaQueryWrapper<>();
        qw.eq(DigitalTwinRelation::getTwinCode, twinCode).eq(DigitalTwinRelation::getTwinRelationCode, twinRelationCode);
        List<DigitalTwinRelation> list = this.list(qw);
        if(list.isEmpty()){
            return null;
        }
        List<TwinRelation> result = new ArrayList<>();
        for(DigitalTwinRelation dtr : list){
            TwinRelation tr = new TwinRelation();
            tr.setId(dtr.getId());
            tr.setCode(dtr.getCode());
            tr.setName(dtr.getName());
            result.add(tr);
        }
        return result;
    }

    @Override
    public List<TwinRelation> getRelationTwin(String twinCode) {
        LambdaQueryWrapper<DigitalTwinRelation> qw = new LambdaQueryWrapper<>();
        qw.eq(DigitalTwinRelation::getTwinCode, twinCode);
        List<DigitalTwinRelation> list = this.list(qw);
        if(list.isEmpty()){
            return null;
        }
        List<TwinRelation> result = new ArrayList<>();
        for(DigitalTwinRelation dtr : list){
            if("上级组织".equals(dtr.getName()) || "下级组织".equals(dtr.getName())){
                continue;
            }
            TwinRelation tr = new TwinRelation();
            tr.setId(dtr.getTwinRelationId());
            tr.setCode(dtr.getTwinRelationName());
            DigitalTwinManageMenu twinManageMenu = menuService.getById(dtr.getTwinRelationId());
            if(twinManageMenu != null){
                tr.setName(twinManageMenu.getName());
            }
            result.add(tr);
        }
        return result;
    }


}