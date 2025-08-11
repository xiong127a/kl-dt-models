package com.zb.kl.client;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.norinrd.gttoken.stp.StpUtil;
import com.xxl.sso.core.util.UserInfoUtil;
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
import java.util.Map;
import java.util.Objects;

/**
 * .
 *
 * @author qianyue
 * @since 2025-08-05
 */
@Slf4j
@Component
public class AssemblyClient {

    @Value("${app.http.assembly-sync-url}")
    private String syncUrl;
    @Value("${app.http.assembly-cancel-url}")
    private String cancelUrl;
    @Value("${app.http.assembly-detail-url}")
    private String detailUrl;

    public APIResponse<Object> sync(Map<String, Object> paramsMap, boolean formflag) {

        log.info("应用中心组件详情的请求参数是, paramsMap:{}, formflag:{}", JSONObject.toJSONString(paramsMap), formflag);
//        String result = httpclient().post(syncUrl, paramsMap, formflag);
        // 使用 Hutool 构造 multipart 请求
        HttpRequest request = HttpRequest.post(syncUrl);

        // 添加表单参数
        if (paramsMap != null) {
            for (Map.Entry<String, Object> entry : paramsMap.entrySet()) {
                request.form(entry.getKey(), entry.getValue());
            }
        }
        request.header("Satoken", StpUtil.getTokenValue());
        // 发送请求
        String result;
        try (HttpResponse response = request.execute()) {
            result = response.body();
        }
        log.info("应用中心组件详情的响应结果是:{}", result);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if (Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
                return APIResponse.success(code, "同步成功！");
            }
        } catch (Exception e) {
            log.info("调用应用中心组件同步异常！" + e.getMessage());
        }
        return APIResponse.failure(ResponseCode.FAILED.getCode(), "同步失败！");
    }

    public APIResponse<Object> detail(String id) {

        log.info("应用中心组件详情的请求参数是:{}", id);
        String result = httpclient().get(String.format(detailUrl, id));
//        HttpRequest request = HttpRequest.get(String.format(detailUrl, id));
//        String result;
//        try (HttpResponse response = request.execute()) {
//            result = response.body();
//        }
        log.info("应用中心组件详情的响应结果是:{}", result);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if (Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
                JSONObject dataObj = jsonObject.getJSONObject("data");
                String msg = jsonObject.getString("msg");
                return APIResponse.success(code, msg, dataObj);
            }
        } catch (Exception e) {
            log.info("调用应用中心查询组件详情异常！" + e.getMessage());
        }
        return APIResponse.failure(ResponseCode.FAILED.getCode(), "调用应用中心查询组件详情失败！");
    }

    public APIResponse<Object> cancel(String id) {
        log.info("应用中心组件取消的请求参数是:{}", id);
        String result = httpclient().delete(String.format(cancelUrl, id), null);
//        HttpRequest request = HttpRequest.delete(String.format(cancelUrl, id));
//        request.header("Satoken", );
//        String result;
//        try (HttpResponse response = request.execute()) {
//            result = response.body();
//        }
        log.info("应用中心组件取消的响应结果是:{}", result);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if (Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
                Object dataObj = jsonObject.get("data");
                String msg = jsonObject.getString("msg");
                return APIResponse.success(code, msg, "取消成功！");
            }
        } catch (Exception e) {
            log.info("调用应用中心组件取消异常！" + e.getMessage());
        }
        return APIResponse.failure(ResponseCode.FAILED.getCode(), "调用应用中心组件取消失败！");
    }

    private Httpclient httpclient() {
        Map<String, String> tokens = new HashMap<>();
//        String id = UserInfoUtil.getSessionId();
        String token = StpUtil.getTokenValue();
        tokens.put("satoken", token);
        System.out.println("===token===:"+token);
        return new Httpclient(tokens);
    }
}
