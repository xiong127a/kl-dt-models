package com.zb.kl.client;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Objects;

/**
 * .
 *
 * @author qianyue
 * @since 2024-09-03
 */
@Slf4j
@Component
public class BuilderTwinningClient {

    @Value("${app.http.builder-twinning-detail-url}")
    private String detailUrl;

    @Value("${app.http.builder-twinning-detail-by-code-url}")
    private String detailByCodeUrl;

    @Value("${app.http.builder-twinning-release-url}")
    private String releaseUrl;

    @Value("${app.http.builder-twinning-delete-url}")
    private String deleteUrl;

    /**
     * 查询构建后的孪生体模型详情
     * @param id 孪生体模型id
     */
    public TwinningDefinition detail(String id) {

        log.info("BuilderTwinningClient.detail:孪生体模型详情的请求参数是:{}", id);
        String result = httpclient().get(detailUrl + "?id=" + id);
        log.info("BuilderTwinningClient.detail:孪生体模型详情的请求响应结果是:{}", result);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if (Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
                return jsonObject.getObject("data", TwinningDefinition.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 查询构建后的孪生体模型详情
     * @param code 孪生体模型编码
     */
    public TwinningDefinition detailByCode(String code) {

        log.info("BuilderTwinningClient.detailByCode:孪生体模型详情的请求参数是:{}", code);
        String result = httpclient().get(detailByCodeUrl + "?code=" + code);
        log.info("BuilderTwinningClient.detailByCode:孪生体模型详情的请求响应结果是:{}", result);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer respCode = jsonObject.getInteger("code");
            if (Objects.equals(respCode, ResponseCode.SUCCESS.getCode())) {
                return jsonObject.getObject("data", TwinningDefinition.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String release(String twinJson) {
        String result = httpclient().postJSON(releaseUrl, JSON.parseObject(twinJson));
        log.info("BuilderTwinningClient.release.result:{}", result);
        if (StringUtils.isNotEmpty(result)) {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if (Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
                return jsonObject.getString("data");
            }
        }
        return null;
    }

    public APIResponse<Object> delete(String twinId) {
        String result = httpclient().get(deleteUrl + "?id=" + twinId);
        log.info("BuilderTwinClient.twinningUnrelease.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("孪生体删除失败");
        }
        return JSON.parseObject(result, APIResponse.class);
    }

    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }
}
