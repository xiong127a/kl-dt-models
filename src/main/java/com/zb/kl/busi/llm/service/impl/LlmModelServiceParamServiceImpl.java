package com.zb.kl.busi.llm.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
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
import com.zb.kl.busi.llm.entity.LlmModelServiceParam;
import com.zb.kl.busi.llm.vo.LlmModelServiceParamVo;
import com.zb.kl.busi.llm.mapper.LlmModelServiceParamMapper;
import com.zb.kl.busi.llm.service.ILlmModelServiceParamService;
import com.zb.kl.busi.table.entity.TableModelServiceParam;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.excelOperate.ExcelOperateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
 * LLM数字模型服务参数 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2025-03-05 16:59:33
 */
@Slf4j
@Service
@Transactional
public class LlmModelServiceParamServiceImpl extends ServiceImpl<LlmModelServiceParamMapper, LlmModelServiceParam> implements ILlmModelServiceParamService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<LlmModelServiceParam>> getList(LlmModelServiceParam llmModelServiceParam){
        APIResponse<List<LlmModelServiceParam>> response = APIResponse.failure();
        try{
            log.info("LlmModelServiceParamServiceImpl.getList, 列表接口请求参数为:{}",JSONObject.toJSONString(llmModelServiceParam));
            List<LlmModelServiceParam> list = new ArrayList<>();
            if(ObjectUtil.isNotEmpty(llmModelServiceParam)){
                Map<String, Object> map = objectMapper.convertValue(llmModelServiceParam, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response = APIResponse.success(list);
            }
            log.info("LlmModelServiceParamServiceImpl.getList, 列表接口响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("LlmModelServiceParamServiceImpl.getList, 列表接口异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<LlmModelServiceParam>> getPage(LlmModelServiceParamVo llmModelServiceParam){
        APIResponse<PageInfo<LlmModelServiceParam>> response=new APIResponse<>();
        try{
            log.info("LlmModelServiceParamServiceImpl.getPage, 列表（分页）接口请求参数为:{}",JSONObject.toJSONString(llmModelServiceParam));
            if(ObjectUtil.isNotEmpty(llmModelServiceParam)){
                QueryWrapper<LlmModelServiceParam> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(llmModelServiceParam, new TypeReference<Map<String, Object>>() {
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

                IPage<LlmModelServiceParam> page = new Page<>(pageNo, pageSize);
                IPage<LlmModelServiceParam> pageInfo = this.page(page, qw);
                PageInfo<LlmModelServiceParam> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("LlmModelServiceParamServiceImpl.getPage, 列表（分页）接口响应结果为:{}", JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("LlmModelServiceParamServiceImpl.getPage, 列表（分页）接口异常:{}", e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse<LlmModelServiceParam> getDetailById(String id) {
        APIResponse<LlmModelServiceParam> response = APIResponse.failure();
        try {
            log.info("LlmModelServiceParamServiceImpl.getDetailById, 详情接口请求参数id为:{}", id);
            LlmModelServiceParam llmModelServiceParam = new LlmModelServiceParam();
            if (StrUtil.isNotBlank(id)) {
                llmModelServiceParam=this.getById(id);
            }
            response = APIResponse.success(llmModelServiceParam);
            log.info("LlmModelServiceParamServiceImpl.getDetailById, 详情接口请求结果为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            log.error("LlmModelServiceParamServiceImpl.getDetailById, 详情接口异常,异常信息为:{}", e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse<Object> saveOrUpdate2(LlmModelServiceParam llmModelServiceParam){
        APIResponse<Object> response = new APIResponse<>();
        try{
            log.info("LlmModelServiceParamServiceImpl.saveOrUpdate2, 保存或更新接口请求参数为:{}",JSONObject.toJSONString(llmModelServiceParam));
            if(StrUtil.isNotBlank(llmModelServiceParam.getId())){
                boolean flag = this.saveOrUpdate(llmModelServiceParam);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(llmModelServiceParam);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("LlmModelServiceParamServiceImpl.saveOrUpdate2, 保存或更新接口响应结果为:{}", JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("LlmModelServiceParamServiceImpl.saveOrUpdate2, 保存或更新接口异常:{}", e.getMessage());
            throw new GlobalException("服务参数（LLM）保存或更新失败！");
        }
        return response;
    }

    @Override
    public APIResponse<Object> deleteByIds(String ids) {
        APIResponse<Object> response = APIResponse.failure();
        try{
            log.info("LlmModelServiceParamServiceImpl.deleteByIds, 删除接口请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("LlmModelServiceParamServiceImpl.deleteByIds, 删除接口响应结果为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            log.error("LlmModelServiceParamServiceImpl.deleteByIds, 删除接口异常:",e);
            throw new GlobalException("服务参数（LLM）删除失败！");
        }
        return response;
    }

    @Override
    public boolean deleteByServiceId(String serviceId) {
        String ownerId = "";
        LambdaUpdateWrapper<LlmModelServiceParam> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(LlmModelServiceParam::getServiceId, serviceId);
        return this.remove(wrapper);
    }

    @Override
    public List<LlmModelServiceParam> listByServiceId(String serviceId) {
        LambdaQueryWrapper<LlmModelServiceParam> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LlmModelServiceParam::getServiceId, serviceId);
        wrapper.orderByAsc(LlmModelServiceParam::getOrdinal);
        return this.list(wrapper);
    }
}