package com.zb.kl.busi.model.service.impl;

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
import com.zb.kl.busi.model.entity.ModelTag;
import com.zb.kl.busi.model.vo.ModelTagVo;
import com.zb.kl.busi.model.mapper.ModelTagMapper;
import com.zb.kl.busi.model.service.IModelTagService;
import com.zb.kl.common.ResponseCode;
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
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * 模型标签（别名） 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-11-26 17:29:33
 */
@Slf4j
@Service
@Transactional
public class ModelTagServiceImpl extends ServiceImpl<ModelTagMapper, ModelTag> implements IModelTagService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<ModelTag>> getModelTagList(ModelTag modelTag){
        APIResponse<List<ModelTag>> response=new APIResponse<>();
        try{
            log.info("ModelTagServiceImpl.getModelTagList,模型标签（别名）查询列表的请求参数为:{}",JSONObject.toJSONString(modelTag));
            List<ModelTag> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(modelTag)){
                Map<String, Object> map = objectMapper.convertValue(modelTag, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("ModelTagServiceImpl.getModelTagList,模型标签（别名）查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelTagServiceImpl.getModelTagList,模型标签（别名）查询列表异常:{}", e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<ModelTag>> getModelTagPageList(ModelTagVo modelTag){
        APIResponse<PageInfo<ModelTag>> response=new APIResponse<>();
        try{
            log.info("ModelTagServiceImpl.getModelTagPageList,模型标签（别名）分页查询列表的请求参数为:{}",JSONObject.toJSONString(modelTag));
            if(ObjectUtil.isNotEmpty(modelTag)){
                QueryWrapper<ModelTag> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(modelTag, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current=StrUtil.isNotBlank(current)?current: Constent.PAGE_NO;
                String size=GetDataByObjectUtill.getStringToObject(map,Constent.PAGE_SIZE_KEY);
                size=StrUtil.isNotBlank(size)?size:Constent.PAGE_SIZE;
                long pageNo = Long.parseLong(current); //开始页
                long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())&&!v.getKey().equals(Constent.PAGE_NO_KEY)&&!v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                for(Map.Entry<String,Object> mp:columnMap.entrySet()){
                    String key = mp.getKey();
                    Object value= mp.getValue();
                    if(ObjectUtil.isNotEmpty(value)){
                        qw.eq(key,value);
                    }
                }

                IPage<ModelTag> page = new Page<>(pageNo, pageSize);
                IPage<ModelTag> pageInfo = this.page(page, qw);
                PageInfo<ModelTag> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("ModelTagServiceImpl.getModelTagPageList,模型标签（别名）分页查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("ModelTagServiceImpl.getModelTagPageList,模型标签（别名）分页查询列表的异常:{}", e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<ModelTag> getModelTagDetailById(String id) {
        APIResponse<ModelTag> response = new APIResponse<>();
        try {
            log.info("ModelTagServiceImpl.getModelTagDetailById,模型标签（别名）的详情的请求参数id为:{}", id);
            ModelTag modelTag = new ModelTag();
            if (StrUtil.isNotBlank(id)) {
                modelTag=this.getById(id);
            }
            response = APIResponse.success(modelTag);
            log.info("ModelTagServiceImpl.getModelTagDetailById,模型标签（别名）的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ModelTagServiceImpl.getModelTagDetailById,模型标签（别名）的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse<Object> saveOrUpdateModelTag(ModelTag modelTag){
        APIResponse<Object> response = new APIResponse<>();
        try{
            log.info("ModelTagServiceImpl.saveOrUpdateModelTag,模型标签（别名）新增或者修改的请求参数为:{}", JSONObject.toJSONString(modelTag));
            APIResponse<Object> checkResp = check(modelTag);
            if (!ResponseCode.SUCCESS.getCode().equals(checkResp.getCode())) {
                return checkResp;
            }
            if(StrUtil.isNotBlank(modelTag.getId())){
                modelTag.setUpdateTime(LocalDateTime.now());
            }else {
                modelTag.setId(IdUtil.simpleUUID());
                modelTag.setDeleted(false);
//                modelTag.setCreatorId();
//                modelTag.setUpdaterId();
                modelTag.setCreateTime(LocalDateTime.now());
                modelTag.setUpdateTime(LocalDateTime.now());
            }
            boolean flag = this.saveOrUpdate(modelTag);
            if(flag){
                response=APIResponse.success(0,"成功!");
            }else {
                response=APIResponse.failure(1,"失败!");
            }
            log.info("ModelTagServiceImpl.saveOrUpdateModelTag,模型标签（别名）新增或者修改的响应参数为:{}", JSONObject.toJSONString(response));
        }catch (Exception e){
            response=APIResponse.failure(1,"更新失败!");
            log.error("ModelTagServiceImpl.saveOrUpdateModelTag,模型标签（别名）新增或者修改的异常:{}", e.getMessage());
        }
        return response;
    }

    private APIResponse<Object> check(ModelTag modelTag) {
        APIResponse<Object> resp = APIResponse.success();
        LambdaQueryWrapper<ModelTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelTag::getName, modelTag.getName());
        List<ModelTag> list = this.list(wrapper);
        if (!list.isEmpty()) {
            resp = APIResponse.failure(ResponseCode.FAILED.getCode(), "孪生体别名[" + modelTag.getName() + "]已存在，请更换！");
        }
        return resp;
    }

    @Override
    public APIResponse<Object> deleteModelTag(String ids) {
        APIResponse<Object> response=new APIResponse<>();
        try{
            log.info("ModelTagServiceImpl.deleteModelTag,模型标签（别名）删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");
                }
            }
            log.info("ModelTagServiceImpl.deleteModelTag,模型标签（别名）删除的响应参数为:{}", JSONObject.toJSONString(response));
        }catch (Exception e){
            response=APIResponse.failure(1,"删除失败!");
            log.error("ModelTagServiceImpl.deleteModelTag,模型标签（别名）删除异常:{}", e.getMessage());
        }
        return response;
    }

    @Override
    public boolean deleteByModelId(String modelId) {
        LambdaQueryWrapper<ModelTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelTag::getModelId, modelId);
        return this.remove(wrapper);
    }


}