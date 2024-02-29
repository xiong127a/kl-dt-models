package com.zb.kl.busi.abilityCenter.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.abilityCenter.service.IAbilityCenterService;
import com.zb.kl.busi.abilityCenter.vo.*;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.ability_center.AbilityCenterStatisticsRequestParam;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * <p>
 * 能力中心 服务实现类
 * </p>
 *
 * @author gxc
 * @since 2024-01-31 11:24:08
 */
@Slf4j
@Service
public class AbilityCenterServiceImpl implements IAbilityCenterService {


    @Value("${app.http.builder-find-project-page-url}")
    private String projectListUrl;
    @Value("${app.http.builder-save-project-url}")
    private String projectSaveUrl;
    @Value("${out.url.online-statistics-url}")
    private String onlineStatisticsUrl;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 调用外部接口
     *
     * @return Httpclient
     */
    private Httpclient httpclient() {
        Map<String, String> token = new HashMap<>();
        token.put("Cookie", "xxl_sso_sessionid=" + UserInfoUtil.getSessionId());
        return new Httpclient(token);
    }

    @Override
    public PageInfo<AbilityCenterVo> findAbilityCenterPage(QueryAbilityCenterVo query) {
        try {

            log.info("AbilityCenterServiceImpl.AbilityCenterPage,分页查询能力中心列表接口请求参数:{}", JSONObject.toJSONString(query));
            String url = projectListUrl;
            if (StringUtils.isEmpty(query.getProjectName())) {
                url = url + "?pageSize=" + query.getPageSize() + "&pageNo=" + query.getPageNo();
            } else {
                url = url + "?pageSize=" + query.getPageSize() + "&pageNo=" + query.getPageNo() + "&searchVal=" + query.getProjectName();

            }
            String result = httpclient().get(url);
            log.info("abilityCenterPage.result:{}", result);
            if (StrUtil.isNotBlank(result)) {
                JSONObject responseJson = JSONObject.parseObject(result);

                String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg");
                String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code");
                if (ObjectUtil.isEmpty(responseJson) || !Objects.equals(ResponseCode.SUCCESS.getCode().toString(), invokeResCode)) {
                    log.error("调用接口失败!响应码为:{},错误原因为:{}", invokeResCode, invokeResMsg);
                    throw new GlobalException("分页查询能力中心列表失败" + result);
                }

                return this.objectMapper.readValue(responseJson.getString("data"), new TypeReference<PageInfo<AbilityCenterVo>>() {
                });
            }
        } catch (Exception e) {
            log.error("查询能力中心列表失败!", e);
            throw new GlobalException("查询能力中心列表失败");
        }
        return null;

    }


    @Override
    public void saveAbilityCenter(SaveAbilityCenterVo abilityCenterVo) {

        try {
            log.info("AbilityCenterServiceImpl.saveAbilityCenter,保存能力中心接口请求参数:{}", JSONObject.toJSONString(abilityCenterVo));
            Map<String, Object> param = this.objectMapper.readValue(JSONObject.toJSONString(abilityCenterVo), new TypeReference<Map<String, Object>>() {
            });
            String result = httpclient().postJSON(projectSaveUrl, param);
            log.info("saveAbilityCenter.result:{}", result);
            if (StrUtil.isNotBlank(result)) {
                JSONObject responseJson = JSONObject.parseObject(result);

                String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg");
                String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code");
                if (ObjectUtil.isEmpty(responseJson) || !Objects.equals(ResponseCode.SUCCESS.getCode().toString(), invokeResCode)) {
                    log.error("调用接口失败!响应码为:{},错误原因为:{}", invokeResCode, invokeResMsg);
                    throw new GlobalException("保存失败");
                }
            }

        } catch (Exception e) {
            log.error("保存能力中心失败!", e);
            throw new GlobalException("保存能力中心失败！");
        }

    }

    @Override
    public List<Map<String, String>> listAbilityCenterByIds(Set<String> ids) {
        return null;
    }

    @Override
    public APIResponse<AbilityCenterDigitalTwinDbVo> digitalTwinStatistics(AbilityCenterStatisticsRequestParam request) {
        APIResponse<AbilityCenterDigitalTwinDbVo> response = new APIResponse<>();
        try {
            log.info("AbilityCenterServiceImpl.digitalTwinStatistics,孪生体库统计请求参数为:{}", JSONObject.toJSONString(request));
            AbilityCenterDigitalTwinDbVo dbVo = new AbilityCenterDigitalTwinDbVo();
            //TODO 此处需要调用新潮的方法
//            dbVo=getDigitalTwinDb(request);

            //TODO 此处调用需要调用刘成的接口
            Long onLineRunCount;  //在线运行统计数量
            Long onLineServiceCount; //在线服务统计数量
            Map<String, Object> map = objectMapper.convertValue(request, Map.class);
            String result = httpclient().postJSON(onlineStatisticsUrl, map);
            if (StrUtil.isNotBlank(result)) {
                JSONObject responseJson = JSONObject.parseObject(result);

                String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg"); //调用响应消息
                String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code"); //调用响应码

                if (ObjectUtil.isEmpty(responseJson) || !invokeResCode.equals("0")) {
                    log.error("调用接口失败!错误原因为:{}", invokeResMsg);
                } else {
                    JSONObject data = responseJson.getJSONObject("data");  //响应内容
                    if(ObjectUtil.isNotEmpty(data)){
                        onLineRunCount = data.getLong("onLineRunCount");  //在线运行统计数量
                        onLineServiceCount = data.getLong("onLineServiceCount"); //在线服务统计数量
                        dbVo.setOnLineRunCount(onLineRunCount);
                        dbVo.setOnLineServiceCount(onLineServiceCount);
                    }
                }
            }
            response = APIResponse.success(dbVo);
            log.info("AbilityCenterServiceImpl.digitalTwinStatistics,孪生体库统计响应参数为:{}", JSONObject.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            response = APIResponse.failure(1, e.getMessage());
            log.error("AbilityCenterServiceImpl.digitalTwinStatistics,孪生体库统计异常,异常信息为:{}", e);
        }
        return response;
    }
}
