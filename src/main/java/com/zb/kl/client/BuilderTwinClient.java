package com.zb.kl.client;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
public class BuilderTwinClient {

    @Value("${out.url.twinServerUrl}")
    public String builtinTwinUrl;

    @Value("${app.http.builder-twinning-release-url}")
    private String twinningReleaseUrl;

    @Value("${app.http.builder-twinning-detail-url}")
    private String twinningDetailUrl;

    @Value("${app.http.builder-instance-twin-count-url}")
    private String instanceTwinCountUrl;

    @Value("${app.http.builder-twinning-unrelease-url}")
    private String twinningUnreleaseUrl;


    /**
     * 调用外部接口
     *
     * @return Httpclient
     */
    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }

    /**
     * 内置孪生体查询详情
     *
     * @param id 内置孪生体id
     * @return 内置孪生体
     */
    public TwinningDefinition builtinTwin(String id) {
        String url = builtinTwinUrl+"?id="+id;
        String result = httpclient().get(url);
        log.info("BuilderTwinClient.builtinTwin.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("内置孪生体查询失败");
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("孪生体实体数量查询失败" + jsonObject.getString("msg"));
        }

        return JSONObject.parseObject(jsonObject.getString("data"), TwinningDefinition.class);
    }

    /**
     * 查询构建后的孪生体详情
     *
     * @param arrangeTwinId 编排孪生体id
     */
    public TwinningDefinition findBuilderTwin(String arrangeTwinId) {
        String result = httpclient().get(twinningDetailUrl + "?id=" + arrangeTwinId);
        log.info("BuilderTwinClient.findBuilderTwin.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("孪生体查询失败");
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("孪生体查询失败" + result);
        }

        return jsonObject.getObject("data", TwinningDefinition.class);
    }

    /**
     * 查询数量列表
     *
     * @param arrangeTwinId 编排孪生体id列表
     */
    public Long instanceTwinCount(List<String> arrangeTwinId) {
        Map<String, Object> map = new HashMap<>();
        if (CollectionUtils.isEmpty(arrangeTwinId)) {
            map.put("twinIds", "");
        } else {
            map.put("twinIds", String.join(",", arrangeTwinId));

        }
        String result = httpclient().postJSON(instanceTwinCountUrl, map);
        log.info("BuilderTwinClient.instanceTwinCount.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("孪生体实体数量查询失败");
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("孪生体实体数量查询失败" + result);
        }

        return jsonObject.getLong("data");
    }

    /**
     * 孪生体发布
     * @param twin 孪生体详情
     * @return 发布后的版本
     */
    public String twinningRelease(String twin) {
        String result = httpclient().postJSON(twinningReleaseUrl, JSONObject.parseObject(twin));
        log.info("BuilderTwinClient.twinningRelease.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("孪生体发布构建失败");
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("孪生体发布构建失败！" + jsonObject.getString("msg"));
        }
        return jsonObject.getString("data");
    }

    public String twinningUnrelease(String twinId) {
        String result = httpclient().get(twinningUnreleaseUrl + "?id=" + twinId);
        log.info("BuilderTwinClient.twinningUnrelease.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("孪生体撤销发布失败");
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("孪生体撤销发布失败！" + jsonObject.getString("msg"));
        }
        return jsonObject.getString("data");
    }

}
