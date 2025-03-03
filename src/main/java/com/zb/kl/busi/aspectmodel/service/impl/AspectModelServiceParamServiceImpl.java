package com.zb.kl.busi.aspectmodel.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.aspectmodel.entity.AspectModelServiceParam;
import com.zb.kl.busi.aspectmodel.mapper.AspectModelServiceInfoMapper;
import com.zb.kl.busi.aspectmodel.service.IAspectModelServiceParamService;
import com.zb.kl.busi.aspectmodel.vo.AspectModelServiceParamVo;
import com.zb.kl.busi.model.entity.ModelServiceInfo;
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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 数字模型输入（参数）实现类
 * </p>
 *
 * @author hhw
 * @since 2024-04-18 10:37:13
 */
@Slf4j
@Service
public class AspectModelServiceParamServiceImpl extends ServiceImpl<AspectModelServiceInfoMapper, AspectModelServiceParam> implements IAspectModelServiceParamService {

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public APIResponse<List<AspectModelServiceParam>> getAspectModelServiceInfoList(AspectModelServiceParam aspectModelServiceParam) {
        APIResponse<List<AspectModelServiceParam>> response = new APIResponse<>();
        try {
            log.info("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoList,数字模型的服务实现表查询列表的请求参数为:{}", JSON.toJSONString(aspectModelServiceParam));
            List<AspectModelServiceParam> list = new ArrayList<>();
            if (ObjectUtil.isNotEmpty(aspectModelServiceParam)) {
                Map<String, Object> map = objectMapper.convertValue(aspectModelServiceParam, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);

//                list.forEach(info -> {
//                    JSONObject jsonObject = JSON.parseObject(info.getExtraInfo());
//                    info.setExtraInfos(jsonObject);
//                });

                response = APIResponse.success(list);
            }
            log.info("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoList, 数字模型的服务实现表查询列表的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoList, 数字模型的服务实现表查询列表异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<AspectModelServiceParam>> getAspectModelServiceInfoPageList(AspectModelServiceParamVo aspectModelServiceInfo) {
        APIResponse<PageInfo<AspectModelServiceParam>> response = new APIResponse<>();
        try {
            log.info("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoPageList, 自 定义模型的服务实现表分页查询列表的请求参数为:{}", JSON.toJSONString(aspectModelServiceInfo));
            if (ObjectUtil.isNotEmpty(aspectModelServiceInfo)) {
                QueryWrapper<AspectModelServiceParam> qw = new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(aspectModelServiceInfo, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current = CharSequenceUtil.isNotBlank(current) ? current : Constent.PAGE_NO;
                String size = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_SIZE_KEY);
                size = CharSequenceUtil.isNotBlank(size) ? size : Constent.PAGE_SIZE;
                Long pageNo = Long.parseLong(current); //开始页
                Long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue()) && !v.getKey().equals(Constent.PAGE_NO_KEY) && !v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                for (Map.Entry<String, Object> mp : columnMap.entrySet()) {
                    String key = mp.getKey();
                    Object value = mp.getValue();
                    if (ObjectUtil.isNotEmpty(value)) {
                        qw.eq(key, value);
                    }
                }

                IPage<AspectModelServiceParam> page = new Page<>(pageNo, pageSize);
                IPage<AspectModelServiceParam> pageInfo = this.page(page, qw);
                PageInfo<AspectModelServiceParam> result = PageInfo.page(pageInfo);
                response = APIResponse.success(result);
            }
            log.info("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoPageList,数字模型的服务实现表分页查询列表的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoPageList,数字模型的服务实现表分页查询列表的异常:", e);
        }
        return response;
    }

    @Override
    public Map<String,List<AspectModelServiceParam>> getServiceInfoByServiceIds(List<String> serviceIds){
        if(CollectionUtils.isEmpty(serviceIds)){
            return null;
        }
        LambdaQueryWrapper<AspectModelServiceParam> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AspectModelServiceParam::getServiceId, serviceIds);
        return this.list(wrapper).stream().collect(Collectors.groupingBy(AspectModelServiceParam::getServiceId));
    }

    @Override
    public APIResponse<AspectModelServiceParam> getAspectModelServiceInfoDetailById(String id) {
        APIResponse<AspectModelServiceParam> response = new APIResponse<>();
        try {
            log.info("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoDetailById,数字模型的服务实现表的详情的请求参数id为:{}", id);
            AspectModelServiceParam aspectModelServiceParam = new AspectModelServiceParam();
            if (CharSequenceUtil.isNotBlank(id)) {
                aspectModelServiceParam = this.getById(id);
            }
            response = APIResponse.success(aspectModelServiceParam);
            log.info("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoDetailById,数字模型的服务实现表的详情的请求参数id为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelServiceInfoServiceImpl.getAspectModelServiceInfoDetailById,数字模型的服务实现表的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateAspectModelServiceInfo(AspectModelServiceParam aspectModelServiceParam) {
        APIResponse response = new APIResponse();
        try {
            log.info("AspectModelServiceInfoServiceImpl.saveOrUpdateAspectModelServiceInfo,数字模型的服务实现表新增或者修改的请求参数为:{}", JSON.toJSONString(aspectModelServiceParam));
            if (CharSequenceUtil.isNotBlank(aspectModelServiceParam.getId())) {
                boolean flag = this.saveOrUpdate(aspectModelServiceParam);
                if (flag) {
                    response = APIResponse.success(0, "更新成功!");
                } else {
                    response = APIResponse.failure(1, "更新失败!");
                }
            } else {
                boolean flag = this.saveOrUpdate(aspectModelServiceParam);
                if (flag) {
                    response = APIResponse.success(0, "新增成功!");
                } else {
                    response = APIResponse.failure(1, "新增失败!");
                }
            }
            log.info("AspectModelServiceInfoServiceImpl.saveOrUpdateAspectModelServiceInfo,数字模型的服务实现表新增或者修改的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelServiceInfoServiceImpl.saveOrUpdateAspectModelServiceInfo,数字模型的服务实现表新增或者修改的异常:", e);
        }
        return response;
    }

    @Override
    public void saveOrUpdateAspectModelServiceInfoList(List<AspectModelServiceParam> list, String serviceId) {
        LambdaQueryWrapper<AspectModelServiceParam> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AspectModelServiceParam::getServiceId, serviceId);
        this.remove(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        list.forEach(param -> {
            if (StringUtils.isEmpty(param.getId())) {
                param.setId(UuidUtil.getUuid());
            }
            // TODO 此处加code和name
            param.setCode(param.getName());
            param.setServiceId(serviceId);
            param.setCreateTime(LocalDateTime.now());
            param.setUpdateTime(LocalDateTime.now());
            param.setExtraInfo(param.getExtraInfo());
        });
        this.saveBatch(list);
    }

    @Override
    public APIResponse deleteAspectModelServiceInfo(String ids) {
        APIResponse response = new APIResponse();
        try {
            log.info("AspectModelServiceInfoServiceImpl.deleteAspectModelServiceInfo,数字模型的服务实现表删除的请求参数为:{}", ids);
            if (CharSequenceUtil.isNotBlank(ids)) {
                List<String> idList = CharSequenceUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if (flag) {
                    response = APIResponse.success(0, "删除成功!");
                } else {
                    response = APIResponse.failure(1, "删除失败!");

                }
            }
            log.info("AspectModelServiceInfoServiceImpl.deleteAspectModelServiceInfo,数字模型的服务实现表删除的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelServiceInfoServiceImpl.deleteAspectModelServiceInfo,数字模型的服务实现表删除异常:", e);
        }
        return response;
    }

    @Override
    public List<AspectModelServiceParam> listByServiceId(String serviceId) {
        LambdaQueryWrapper<AspectModelServiceParam> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AspectModelServiceParam::getServiceId, serviceId);
        wrapper.orderByAsc(AspectModelServiceParam::getCreateTime);
        return this.list(wrapper);
    }


}