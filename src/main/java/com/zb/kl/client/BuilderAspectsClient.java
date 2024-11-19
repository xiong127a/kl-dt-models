package com.zb.kl.client;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 构建服务数字模型客户端
 * </p>
 *
 * @author gxc
 * @since 2024-03-13 14:40:27
 */
@Slf4j
@Component
public class BuilderAspectsClient {

    @Resource
    private ObjectMapper objectMapper;


    @Value("${app.http.builder-aspect-ids-url}")
    private String aspectByIdsUrl;

    @Value("${app.http.builder-aspect-detail-url}")
    private String aspectDetailUrl;

    @Value("${app.http.builder-aspect-list-all-url}")
    private String aspectListAllUrl;
    @Value("${app.http.builder-aspect-unrelease-url}")
    private String aspectUnreleaseUrl;
    @Value("${app.http.builder-aspect-release-url}")
    private String releaseUrl;

    /**
     * 调用外部接口
     *
     * @return Httpclient
     */
    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }

    /**
     * 通过ids查询模型列表
     * @param aspectIdList 模型ids
     * @return 模型列表
     */
    public JSONArray queryAspectsByIds(String aspectIdList) {
        String result = httpclient().get(aspectByIdsUrl + "?ids=" + aspectIdList);
        log.info("BuilderAspectsClient.queryAspectsByIds.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("查询数字模型列表失败");
        }
        JSONObject jsonObject = JSON.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("查询数字模型列表失败" + result);
        }
        return jsonObject.getJSONArray("data");

    }

    /**
     * 查询构建后的模型详情
     *
     * @param aspectId 模型id
     */
    public AspectDefinition findBuilderAspect(String aspectId) {
        String result = httpclient().get(aspectDetailUrl + "?id=" + aspectId);
        log.info("BuilderAspectsClient.findBuilderAspect.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("模型查询失败");
        }
        JSONObject jsonObject = JSON.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("模型查询失败" + result);
        }

        return jsonObject.getObject("data", AspectDefinition.class);
    }

    /**
     * 查询数字模型列表（内置模型和自定义模型）
     *
     */
    public List<AspectDefinition> findAspectListAll() {
        String result = httpclient().get(aspectListAllUrl);
        log.info("BuilderAspectsClient.findAspectListAll.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("数字模型列表查询失败");
        }
        JSONObject jsonObject = JSON.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("数字模型列表查询失败" + result);
        }

        try {
            return objectMapper.readValue(jsonObject.getString("data"), new TypeReference<List<AspectDefinition>>() {});

        }catch (Exception e){
           log.error("解析数字模型列表失败", e);
        }
        return null;
    }

    /**
     * 调用构建模块数字模型撤销发布
     * @param aspectId 数字模型id
     * @return 撤销发布是否成功
     */
    public boolean aspectUnrelease(String aspectId) {
        try {
            String result = httpclient().get(aspectUnreleaseUrl + "?id=" + aspectId);
            log.info("BuilderAspectsClient.aspectUnrelease.result:{}", result);
            if (StringUtils.isEmpty(result)) {
                log.error("模型撤销发布失败！");
                return false;
            }
            JSONObject jsonObject = JSON.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
                log.error("模型撤销发布失败！响应码异常！" + result);
                return false;
            }
        } catch (Exception e) {
            log.error("调用构建服务删除数字模型失败！请检查构建服务状态！{}", e.getMessage());
            throw new GlobalException("调用构建服务删除数字模型失败！请检查构建服务状态！");
        }
        return true;
    }

    public APIResponse<Object> release(String twinJson) {
        String result = httpclient().postJSON(releaseUrl, JSON.parseObject(twinJson));
        log.info("BuilderAspectsClient.release.result:{}", result);
        try {
            if (StringUtils.isNotEmpty(result)) {
                return JSON.parseObject(result, APIResponse.class);
            }
        } catch (Exception e) {
            log.error("BuilderAspectsClient.release.Exception:{}", e.getMessage());
            throw new GlobalException("调用构建服务失败！");
        }
        return APIResponse.failure();
    }
}
