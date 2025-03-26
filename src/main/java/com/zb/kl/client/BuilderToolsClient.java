package com.zb.kl.client;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtmetadata.metadata.AiToolsDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 构建模块工具客户端
 *
 * @author qianyue
 * @since 2025-03-20
 */
@Slf4j
@Component
public class BuilderToolsClient {

    @Value("${app.http.builder-tools-list-url}")
    private String listUrl;

    @Value("${app.http.builder-tools-full-list-url}")
    private String fullListUrl;
    @Value("${app.http.builder-tools-full-page-url}")
    private String fullPageUrl;

    @Value("${app.http.builder-tools-detail-url}")
    private String detailUrl;

    public List<ServiceDefinition> fullList(List<String> codes, String userId) {

        log.info("BuilderToolsClient.fullList:工具完整列表的请求参数; codes:{}, userId:{}", codes, userId);
//        Map<String, Object> params = new HashMap<>();
//        if (codes != null && !codes.isEmpty()) {
//            params.put("toolCodes", String.join(",", codes));
//        }
//        params.put("userId", userId);
        String params = "?toolCodes=" + (codes == null ? "" : String.join(",", codes)) + "&userId=" + userId;
        String result = httpclient().get(fullListUrl + params);
        log.info("BuilderToolsClient.fullList:工具完整列表的请求响应结果是:{}", result);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if (Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
                JSONArray data = jsonObject.getJSONArray("data");
                return data.toJavaList(ServiceDefinition.class);
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    public Object fullPage(List<String> codes, String userId, Long current, Long size) {

        log.info("BuilderToolsClient.fullPage:工具完整分页列表的请求参数; codes:{}, userId:{}, current:{}, size:{}", codes, userId, current, size);
        String params = "?toolCodes=" + (codes == null ? "" : String.join(",", codes)) + "&userId=" + userId + "&current=" + current + "&size=" + size;
        String result = httpclient().get(fullPageUrl + params);
        log.info("BuilderToolsClient.fullPage:工具完整分页列表的请求响应结果是:{}", result);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if (Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
                return jsonObject.getJSONObject("data");
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    public List<AiToolsDefinition> list() {

        log.info("BuilderToolsClient.list:工具列表的请求参数无");
        String result = httpclient().get(listUrl);
        log.info("BuilderToolsClient.list:工具列表的请求响应结果是:{}", result);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if (Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
                JSONArray data = jsonObject.getJSONArray("data");
                return data.toJavaList(AiToolsDefinition.class);
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    public AiToolsDefinition detail(String id) {

        log.info("BuilderToolsClient.detail:工具模型详情的请求参数是:{}", id);
        String result = httpclient().get(detailUrl + "?id=" + id);
        log.info("BuilderToolsClient.detail:工具模型详情的请求响应结果是:{}", result);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if (Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
                return jsonObject.getObject("data", AiToolsDefinition.class);
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }
}
