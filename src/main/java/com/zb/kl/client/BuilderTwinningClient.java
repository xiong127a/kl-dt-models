package com.zb.kl.client;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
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

    @Value("${app.http.builder-builtin-twinning-detail-url}")
    private String builtinDetailUrl;

    @Value("${app.http.builder-twinning-detail-by-code-url}")
    private String detailByCodeUrl;

    @Value("${app.http.builder-twinning-release-url}")
    private String releaseUrl;

    @Value("${app.http.builder-twinning-delete-url}")
    private String deleteUrl;

    @Value("${app.http.builder-twinning-tree-url}")
    private String treeUrl;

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
     * @param id 孪生体模型id
     */
    public TwinningDefinition builtinDetail(String id) {

        log.info("BuilderTwinningClient.builtinDetail:内置孪生体模型详情的请求参数是:{}", id);
        String result = httpclient().get(builtinDetailUrl + "?id=" + id);
        log.info("BuilderTwinningClient.builtinDetail:内置孪生体模型详情的请求响应结果是:{}", result);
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

    /**
     * 孪生体发布
     * @param twinJson 孪生体模型定义
     * @return 响应（data:版本号）
     */
    public APIResponse<Object> release(String twinJson) {// TODO
        String result = httpclient().postJSON(releaseUrl, JSON.parseObject(twinJson));
        log.info("BuilderTwinningClient.release.result:{}", result);
        APIResponse<Object> response = APIResponse.failure(ResponseCode.FAILED.getCode(), "调用构建服务发布孪生体模型失败！");
        try {
            if (StringUtils.isNotEmpty(result)) {
                response = JSON.parseObject(result, APIResponse.class);
            }
        } catch (Exception e) {
            log.error(response.getMsg() + e.getMessage());
            throw new GlobalException(e.getMessage());
        }
        return response;
    }

    public APIResponse<Object> delete(String twinId) {
        String result = httpclient().get(deleteUrl + "?id=" + twinId);
        log.info("BuilderTwinClient.delete::result::{}", result);
        APIResponse<Object> response = APIResponse.failure(ResponseCode.FAILED.getCode(), "调用构建服务删除孪生体模型失败！");
        try {
            if (StringUtils.isNotEmpty(result)) {
                response = JSON.parseObject(result, APIResponse.class);
            }
        } catch (Exception e) {
            log.error(response.getMsg() + e.getMessage());
            throw new GlobalException(e.getMessage());
        }
        return response;
    }

    public JSONArray twinningTree(String pid, Integer originType, boolean isChild) {

        log.info("BuilderTwinningClient.twinningTree:孪生体树的请求参数是:pid:{}, originType:{}, isChild:{}", pid, originType, isChild);
        String result = httpclient().get(treeUrl + "?pid=" + pid + "&originType=" + originType + "&isChild=" + isChild);
        log.info("BuilderTwinningClient.twinningTree:孪生体树的请求响应结果是:{}", result);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer respCode = jsonObject.getInteger("code");
            if (Objects.equals(respCode, ResponseCode.SUCCESS.getCode())) {
                return jsonObject.getJSONArray("data");
            }
        } catch (Exception e) {
            log.error("BuilderTwinningClient.twinningTree,孪生体树获取异常:{}", e.getMessage());
        }
        return null;
    }

    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }
}
