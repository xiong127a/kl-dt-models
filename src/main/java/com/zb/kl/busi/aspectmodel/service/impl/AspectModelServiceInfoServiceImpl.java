package com.zb.kl.busi.aspectmodel.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.aspectmodel.entity.AspectModelServiceInfoEntity;
import com.zb.kl.busi.aspectmodel.mapper.AspectModelServiceInfoMapper;
import com.zb.kl.busi.aspectmodel.service.IAspectModelServiceInfoService;
import com.zb.kl.busi.aspectmodel.vo.AspectModelServiceInfoVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import com.zb.kl.util.UuidUtil;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 自定义模型的服务实现表 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-04-18 10:37:13
 */
@Slf4j
@Service
public class AspectModelServiceInfoServiceImpl extends ServiceImpl<AspectModelServiceInfoMapper, AspectModelServiceInfoEntity> implements IAspectModelServiceInfoService {

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public APIResponse<List<AspectModelServiceInfoEntity>> getAspectModelServiceInfoList(AspectModelServiceInfoEntity aspectModelServiceInfo) {
        APIResponse<List<AspectModelServiceInfoEntity>> response = new APIResponse<>();
        try {
            log.info("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoList,自定义模型的服务实现表查询列表的请求参数为:{}", JSONObject.toJSONString(aspectModelServiceInfo));
            List<AspectModelServiceInfoEntity> list = new ArrayList<>();
            if (ObjectUtil.isNotEmpty(aspectModelServiceInfo)) {
                Map<String, Object> map = objectMapper.convertValue(aspectModelServiceInfo, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);

                list.forEach(info -> {
                    JSONObject jsonObject = JSONObject.parseObject(info.getExtraInfo());
                    info.setExtraInfos(jsonObject);
                });

                response = APIResponse.success(list);
            }
            log.info("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoList,自定义模型的服务实现表查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoList,自定义模型的服务实现表查询列表异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<AspectModelServiceInfoEntity>> getAspectModelServiceInfoPageList(AspectModelServiceInfoVo aspectModelServiceInfo) {
        APIResponse<PageInfo<AspectModelServiceInfoEntity>> response = new APIResponse<>();
        try {
            log.info("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoPageList,自定义模型的服务实现表分页查询列表的请求参数为:{}", JSONObject.toJSONString(aspectModelServiceInfo));
            if (ObjectUtil.isNotEmpty(aspectModelServiceInfo)) {
                QueryWrapper<AspectModelServiceInfoEntity> qw = new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(aspectModelServiceInfo, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current = StrUtil.isNotBlank(current) ? current : Constent.PAGE_NO;
                String size = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_SIZE_KEY);
                size = StrUtil.isNotBlank(size) ? size : Constent.PAGE_SIZE;
                Long pageNo = Long.parseLong(current); //开始页
                Long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue()) && !v.getKey().equals(Constent.PAGE_NO_KEY) && !v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> StrUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                for (Map.Entry<String, Object> mp : columnMap.entrySet()) {
                    String key = mp.getKey();
                    Object value = mp.getValue();
                    if (ObjectUtil.isNotEmpty(value)) {
                        qw.eq(key, value);
                    }
                }

                IPage<AspectModelServiceInfoEntity> page = new Page<>(pageNo, pageSize);
                IPage<AspectModelServiceInfoEntity> pageInfo = this.page(page, qw);
                PageInfo<AspectModelServiceInfoEntity> result = PageInfo.page(pageInfo);
                response = APIResponse.success(result);
            }
            log.info("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoPageList,自定义模型的服务实现表分页查询列表的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoPageList,自定义模型的服务实现表分页查询列表的异常:", e);
        }
        return response;
    }

    @Override
    public Map<String,List<AspectModelServiceInfoEntity>> getServiceInfoByServiceIds(List<String> serviceIds){
        if(CollectionUtils.isEmpty(serviceIds)){
            return null;
        }
        LambdaQueryWrapper<AspectModelServiceInfoEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AspectModelServiceInfoEntity::getServiceId, serviceIds);
        return this.list(wrapper).stream().collect(Collectors.groupingBy(AspectModelServiceInfoEntity::getServiceId));
    }

    @Override
    public APIResponse<AspectModelServiceInfoEntity> getAspectModelServiceInfoDetailById(String id) {
        APIResponse<AspectModelServiceInfoEntity> response = new APIResponse<>();
        try {
            log.info("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoDetailById,自定义模型的服务实现表的详情的请求参数id为:{}", id);
            AspectModelServiceInfoEntity aspectModelServiceInfo = new AspectModelServiceInfoEntity();
            if (StrUtil.isNotBlank(id)) {
                aspectModelServiceInfo = this.getById(id);
            }
            response = APIResponse.success(aspectModelServiceInfo);
            log.info("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoDetailById,自定义模型的服务实现表的详情的请求参数id为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoDetailById,自定义模型的服务实现表的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateAspectModelServiceInfo(AspectModelServiceInfoEntity aspectModelServiceInfo) {
        APIResponse response = new APIResponse();
        try {
            log.info("AspectModelServiceInfoServiceImpl.saveOrUpdateAspectModelServiceInfo,自定义模型的服务实现表新增或者修改的请求参数为:{}", JSONObject.toJSONString(aspectModelServiceInfo));
            if (StrUtil.isNotBlank(aspectModelServiceInfo.getId())) {
                boolean flag = this.saveOrUpdate(aspectModelServiceInfo);
                if (flag) {
                    response = APIResponse.success(0, "更新成功!");
                } else {
                    response = APIResponse.failure(1, "更新失败!");
                }
            } else {
                boolean flag = this.saveOrUpdate(aspectModelServiceInfo);
                if (flag) {
                    response = APIResponse.success(0, "新增成功!");
                } else {
                    response = APIResponse.failure(1, "新增失败!");
                }
            }
            log.info("AspectModelServiceInfoServiceImpl.saveOrUpdateAspectModelServiceInfo,自定义模型的服务实现表新增或者修改的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelServiceInfoServiceImpl.saveOrUpdateAspectModelServiceInfo,自定义模型的服务实现表新增或者修改的异常:", e);
        }
        return response;
    }

    @Override
    public void saveOrUpdateAspectModelServiceInfoList(List<AspectModelServiceInfoEntity> list, String serviceId) {
        LambdaQueryWrapper<AspectModelServiceInfoEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AspectModelServiceInfoEntity::getServiceId, serviceId);
        this.remove(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        list.forEach(service -> {
            if (StringUtils.isEmpty(service.getId())) {
                service.setId(UuidUtil.getUuid());
            }
            service.setServiceId(serviceId);
            service.setExtraInfo(JSONObject.toJSONString(service.getExtraInfos()));
        });
        this.saveBatch(list);
    }

    @Override
    public APIResponse deleteAspectModelServiceInfo(String ids) {
        APIResponse response = new APIResponse();
        try {
            log.info("AspectModelServiceInfoServiceImpl.deleteAspectModelServiceInfo,自定义模型的服务实现表删除的请求参数为:{}", ids);
            if (StrUtil.isNotBlank(ids)) {
                List<String> idList = StrUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if (flag) {
                    response = APIResponse.success(0, "删除成功!");
                } else {
                    response = APIResponse.failure(1, "删除失败!");

                }
            }
            log.info("AspectModelServiceInfoServiceImpl.deleteAspectModelServiceInfo,自定义模型的服务实现表删除的响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelServiceInfoServiceImpl.deleteAspectModelServiceInfo,自定义模型的服务实现表删除异常:", e);
        }
        return response;
    }


}