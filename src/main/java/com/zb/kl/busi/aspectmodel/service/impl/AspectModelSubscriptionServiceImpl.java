package com.zb.kl.busi.aspectmodel.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.zb.kl.busi.aspectmodel.entity.AspectModelProperty;
import com.zb.kl.busi.aspectmodel.entity.AspectModelSubscription;
import com.zb.kl.busi.aspectmodel.vo.AspectModelSubscriptionVo;
import com.zb.kl.busi.aspectmodel.mapper.AspectModelSubscriptionMapper;
import com.zb.kl.busi.aspectmodel.service.IAspectModelSubscriptionService;
import com.zb.kl.busi.model.entity.ModelSubscription;
import com.zb.kl.busi.twinArrange.enums.ExternalServiceState;
import com.zb.kl.common.api.DtBuilderApi;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.DigitalSystemDefinition;
import com.zb.kl.kldtmetadata.types.ProcessType;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.excelOperate.ExcelOperateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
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
 * 数字模型的事件订阅信息 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-04-22 14:14:11
 */
@Slf4j
@Service
public class AspectModelSubscriptionServiceImpl extends ServiceImpl<AspectModelSubscriptionMapper, AspectModelSubscription> implements IAspectModelSubscriptionService {

    @Autowired
    private ObjectMapper objectMapper;

    @Resource
    private DtBuilderApi dtBuilderApi;

    @Resource
    public CommonInterface commonInterface;

    @Override
    public APIResponse<List<AspectModelSubscription>> getAspectModelSubscriptionList(AspectModelSubscription aspectModelSubscription) {
        APIResponse<List<AspectModelSubscription>> response = new APIResponse<>();
        try {
            log.info("AspectModelSubscriptionServiceImpl.getAspectModelSubscriptionList,数字模型的事件订阅信息查询列表的请求参数为:{}", JSON.toJSONString(aspectModelSubscription));
            List<AspectModelSubscription> list = new ArrayList<>();
            if (ObjectUtil.isNotEmpty(aspectModelSubscription)) {
                Map<String, Object> map = objectMapper.convertValue(aspectModelSubscription, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);

                response = APIResponse.success(list);
            }
            log.info("AspectModelSubscriptionServiceImpl.getAspectModelSubscriptionList,数字模型的事件订阅信息查询列表的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelSubscriptionServiceImpl.getAspectModelSubscriptionList,数字模型的事件订阅信息查询列表异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<AspectModelSubscription>> getAspectModelSubscriptionPageList(AspectModelSubscriptionVo aspectModelSubscription) {
        APIResponse<PageInfo<AspectModelSubscription>> response = new APIResponse<>();
        try {
            log.info("AspectModelSubscriptionServiceImpl.getAspectModelSubscriptionPageList,数字模型的事件订阅信息分页查询列表的请求参数为:{}", JSON.toJSONString(aspectModelSubscription));
            if (ObjectUtil.isNotEmpty(aspectModelSubscription)) {
                QueryWrapper<AspectModelSubscription> qw = new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(aspectModelSubscription, new TypeReference<Map<String, Object>>() {
                });
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current = CharSequenceUtil.isNotBlank(current) ? current : Constent.PAGE_NO;
                String size = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_SIZE_KEY);
                size = CharSequenceUtil.isNotBlank(size) ? size : Constent.PAGE_SIZE;
                long pageNo = Long.parseLong(current); //开始页
                long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue()) && !v.getKey().equals(Constent.PAGE_NO_KEY) && !v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                for (Map.Entry<String, Object> mp : columnMap.entrySet()) {
                    String key = mp.getKey();
                    Object value = mp.getValue();
                    if (ObjectUtil.isNotEmpty(value)) {
                        qw.eq(key, value);
                    }
                }

                IPage<AspectModelSubscription> page = new Page<>(pageNo, pageSize);
                IPage<AspectModelSubscription> pageInfo = this.page(page, qw);

                /*获取数字系统-模型列表*/
                List<DigitalSystemDefinition> modelList = dtBuilderApi.getDigitalSystemModelList();
                if (!CollectionUtils.isEmpty(modelList)) {
                    Map<String, DigitalSystemDefinition> modelMap = modelList.stream().collect(Collectors.toMap(DigitalSystemDefinition::getId, v -> v));
                    pageInfo.getRecords().forEach(v -> {
                        DigitalSystemDefinition model = modelMap.get(v.getDigitalSystemCode());
                        if (ObjectUtil.isNotEmpty(model)) {
                            v.setSourceName(model.getName());
                            v.setSourceType(model.getModelType().name());
                        }
                    });
                }

                PageInfo<AspectModelSubscription> result = PageInfo.page(pageInfo);
                response = APIResponse.success(result);
            }
            log.info("AspectModelSubscriptionServiceImpl.getAspectModelSubscriptionPageList,数字模型的事件订阅信息分页查询列表的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelSubscriptionServiceImpl.getAspectModelSubscriptionPageList,数字模型的事件订阅信息分页查询列表的异常:", e);
        }
        return response;
    }

    @Override
    public APIResponse<AspectModelSubscription> getAspectModelSubscriptionDetailById(String id) {
        APIResponse<AspectModelSubscription> response = new APIResponse<>();
        try {
            log.info("AspectModelSubscriptionServiceImpl.getAspectModelSubscriptionDetailById,数字模型的事件订阅信息的详情的请求参数id为:{}", id);
            AspectModelSubscription aspectModelSubscription = new AspectModelSubscription();
            if (CharSequenceUtil.isNotBlank(id)) {
                aspectModelSubscription = this.getById(id);
            }
            response = APIResponse.success(aspectModelSubscription);
            log.info("AspectModelSubscriptionServiceImpl.getAspectModelSubscriptionDetailById,数字模型的事件订阅信息的详情的请求参数id为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelSubscriptionServiceImpl.getAspectModelSubscriptionDetailById,数字模型的事件订阅信息的详情的请求异常,异常信息为:{}", e);
            response = APIResponse.failure(1, e.getMessage());
        }
        return response;
    }


    @Override
    public APIResponse saveOrUpdateAspectModelSubscription(AspectModelSubscription aspectModelSubscription) {
        APIResponse response = new APIResponse();
        try {
            log.info("AspectModelSubscriptionServiceImpl.saveOrUpdateAspectModelSubscription,数字模型的事件订阅信息新增或者修改的请求参数为:{}", JSON.toJSONString(aspectModelSubscription));

            /*校验名称*/
            checkName(aspectModelSubscription);
            if (CharSequenceUtil.isEmpty(aspectModelSubscription.getProcessType())) {
                aspectModelSubscription.setProcessType(ProcessType.JS.name().toLowerCase());
            }
            aspectModelSubscription.setUpdateTime(LocalDateTime.now());
            aspectModelSubscription.setUpdateUserId(commonInterface.getUserId());
            if (CharSequenceUtil.isNotBlank(aspectModelSubscription.getId())) {
                boolean flag = this.updateById(aspectModelSubscription);
                if (flag) {
                    response = APIResponse.success(0, "更新成功!");
                } else {
                    response = APIResponse.failure(1, "更新失败!");
                }
            } else {
                aspectModelSubscription.setId(IdUtil.simpleUUID());
                aspectModelSubscription.setCreateTime(LocalDateTime.now());
                aspectModelSubscription.setCreateUserId(commonInterface.getUserId());
                boolean flag = this.save(aspectModelSubscription);
                if (flag) {
                    response = APIResponse.success(0, "新增成功!");
                } else {
                    response = APIResponse.failure(1, "新增失败!");
                }
            }
            log.info("AspectModelSubscriptionServiceImpl.saveOrUpdateAspectModelSubscription,数字模型的事件订阅信息新增或者修改的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelSubscriptionServiceImpl.saveOrUpdateAspectModelSubscription,数字模型的事件订阅信息新增或者修改的异常:", e);
        }
        return response;
    }

    private void checkName(AspectModelSubscription aspectModelSubscription) {
        if (CharSequenceUtil.isNotBlank(aspectModelSubscription.getId())) {
            LambdaQueryWrapper<AspectModelSubscription> qw = new LambdaQueryWrapper<>();
            qw.eq(AspectModelSubscription::getSubscriptionName, aspectModelSubscription.getSubscriptionName());
            List<AspectModelSubscription> aspectModelSubscriptions = this.list(qw);
            if (!CollectionUtils.isEmpty(aspectModelSubscriptions)) {
                AspectModelSubscription subscription = aspectModelSubscriptions.get(0);
                if (!subscription.getId().equals(aspectModelSubscription.getId())) {
                    throw new GlobalException("订阅名称已存在！");
                }
            }
        }
    }

    @Override
    public APIResponse deleteAspectModelSubscription(String ids) {
        APIResponse response = new APIResponse();
        try {
            log.info("AspectModelSubscriptionServiceImpl.deleteAspectModelSubscription,数字模型的事件订阅信息删除的请求参数为:{}", ids);
            if (CharSequenceUtil.isNotBlank(ids)) {
                List<String> idList = CharSequenceUtil.split(ids, ",");
                boolean flag = this.removeByIds(idList);
                if (flag) {
                    response = APIResponse.success(0, "删除成功!");
                } else {
                    response = APIResponse.failure(1, "删除失败!");

                }
            }
            log.info("AspectModelSubscriptionServiceImpl.deleteAspectModelSubscription,数字模型的事件订阅信息删除的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            log.error("AspectModelSubscriptionServiceImpl.deleteAspectModelSubscription,数字模型的事件订阅信息删除异常:", e);
        }
        return response;
    }

    @Override
    public List<AspectModelSubscription> listByModelId(String modelId) {
        LambdaQueryWrapper<AspectModelSubscription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AspectModelSubscription::getAmiId, modelId);
        return this.list(wrapper);
    }


}