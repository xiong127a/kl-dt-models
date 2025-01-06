package com.zb.kl.busi.table.service.impl;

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
import com.zb.kl.busi.model.entity.ModelServiceInfo;
import com.zb.kl.busi.table.entity.TableModelServiceParam;
import com.zb.kl.busi.table.vo.TableModelServiceParamVo;
import com.zb.kl.busi.table.mapper.TableModelServiceParamMapper;
import com.zb.kl.busi.table.service.ITableModelServiceParamService;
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
 * table_model_service_param 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:10:07
 */
@Slf4j
@Service
@Transactional
public class TableModelServiceParamServiceImpl extends ServiceImpl<TableModelServiceParamMapper, TableModelServiceParam> implements ITableModelServiceParamService {

    @Autowired
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<TableModelServiceParam>> getTableModelServiceParamList(TableModelServiceParam tableModelServiceParam){
        APIResponse<List<TableModelServiceParam>> response=new APIResponse<>();
        try{
            log.info("TableModelServiceParamServiceImpl.getTableModelServiceParamList,table_model_service_param查询列表的请求参数为:{}",JSONObject.toJSONString(tableModelServiceParam));
            List<TableModelServiceParam> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(tableModelServiceParam)){
                Map<String, Object> map = objectMapper.convertValue(tableModelServiceParam, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("TableModelServiceParamServiceImpl.getTableModelServiceParamList,table_model_service_param查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("TableModelServiceParamServiceImpl.getTableModelServiceParamList,table_model_service_param查询列表异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<TableModelServiceParam>> getTableModelServiceParamPageList(TableModelServiceParamVo tableModelServiceParam){
        APIResponse<PageInfo<TableModelServiceParam>> response=new APIResponse<>();
        try{
            log.info("TableModelServiceParamServiceImpl.getTableModelServiceParamPageList,table_model_service_param分页查询列表的请求参数为:{}",JSONObject.toJSONString(tableModelServiceParam));
            if(ObjectUtil.isNotEmpty(tableModelServiceParam)){
                QueryWrapper<TableModelServiceParam> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(tableModelServiceParam, new TypeReference<Map<String, Object>>() {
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

                IPage<TableModelServiceParam> page = new Page<>(pageNo, pageSize);
                IPage<TableModelServiceParam> pageInfo = this.page(page, qw);
                PageInfo<TableModelServiceParam> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("TableModelServiceParamServiceImpl.getTableModelServiceParamPageList,table_model_service_param分页查询列表的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("TableModelServiceParamServiceImpl.getTableModelServiceParamPageList,table_model_service_param分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<TableModelServiceParam> getTableModelServiceParamDetailById(String id) {
        APIResponse<TableModelServiceParam> response = new APIResponse<>();
        try {
            log.info("TableModelServiceParamServiceImpl.getTableModelServiceParamDetailById,table_model_service_param的详情的请求参数id为:{}", id);
            TableModelServiceParam tableModelServiceParam = new TableModelServiceParam();
            if (StrUtil.isNotBlank(id)) {
                tableModelServiceParam=this.getById(id);
            }
            response = APIResponse.success(tableModelServiceParam);
            log.info("TableModelServiceParamServiceImpl.getTableModelServiceParamDetailById,table_model_service_param的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("TableModelServiceParamServiceImpl.getTableModelServiceParamDetailById,table_model_service_param的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateTableModelServiceParam(TableModelServiceParam tableModelServiceParam){
        APIResponse response=new APIResponse();
        try{
            log.info("TableModelServiceParamServiceImpl.saveOrUpdateTableModelServiceParam,table_model_service_param新增或者修改的请求参数为:{}",JSONObject.toJSONString(tableModelServiceParam));
            if(StrUtil.isNotBlank(tableModelServiceParam.getId())){
                boolean flag = this.saveOrUpdate(tableModelServiceParam);
                if(flag){
                    response= APIResponse.success(0,"更新成功!");
                }else {
                    response=APIResponse.failure(1,"更新失败!");
                }
            }else {
                boolean flag = this.saveOrUpdate(tableModelServiceParam);
                if(flag){
                    response=APIResponse.success(0,"新增成功!");
                }else {
                    response=APIResponse.failure(1,"新增失败!");
                }
            }
            log.info("TableModelServiceParamServiceImpl.saveOrUpdateTableModelServiceParam,table_model_service_param新增或者修改的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("TableModelServiceParamServiceImpl.saveOrUpdateTableModelServiceParam,table_model_service_param新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteTableModelServiceParam(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("TableModelServiceParamServiceImpl.deleteTableModelServiceParam,table_model_service_param删除的请求参数为:{}",ids);
            if(StrUtil.isNotBlank(ids)){
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if(flag){
                    response=APIResponse.success(0,"删除成功!");
                }else {
                    response=APIResponse.failure(1,"删除失败!");

                }
            }
            log.info("TableModelServiceParamServiceImpl.deleteTableModelServiceParam,table_model_service_param删除的响应参数为:{}",JSONObject.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("TableModelServiceParamServiceImpl.deleteTableModelServiceParam,table_model_service_param删除异常:",e);
        }
        return response;
    }

    @Override
    public boolean deleteByServiceId(String serviceId) {
        String ownerId = "";
        LambdaUpdateWrapper<TableModelServiceParam> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(TableModelServiceParam::getServiceId, serviceId);
        return this.remove(wrapper);
    }

    public List<TableModelServiceParam> listByServiceId(String serviceId) {
        LambdaQueryWrapper<TableModelServiceParam> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TableModelServiceParam::getServiceId, serviceId);
        wrapper.orderByAsc(TableModelServiceParam::getOrdinal);
        return this.list(wrapper);
    }
}