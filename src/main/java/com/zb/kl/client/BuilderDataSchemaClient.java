package com.zb.kl.client;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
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
 * @since 2024-09-25
 */
@Slf4j
@Component
public class BuilderDataSchemaClient {

    @Value("${app.http.builder-data-schema-release-url}")
    private String releaseUrl;
    @Value("${app.http.builder-data-schema-delete-url}")
    private String deleteUrl;
    @Value("${app.http.builder-data-schema-detail-url}")
    private String detailUrl;

    /**
     * 数据模型详情
     * @param id 数据模型id
     * @return 数据模型定义或null
     */
    public DataSchemaDefinition detail(String id) {
        log.info("BuilderDataSchemaClient.detail:数据模型详情的请求参数是:{}", id);
        String result = httpclient().get(detailUrl + "?id=" + id);
        log.info("BuilderDataSchemaClient.detail:数据模型详情的请求响应结果是:{}", result);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if (Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
                return jsonObject.getObject("data", DataSchemaDefinition.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 数据模型发布
     * @param text 数据模型定义
     * @return 就否成功
     */
    public Boolean release(String text) {
        log.info("BuilderDataSchemaClient.release.parameter:{}", text);
        String result = httpclient().postJSON(releaseUrl, JSON.parseObject(text));
        log.info("BuilderDataSchemaClient.release.result:{}", result);
        if (StringUtils.isNotEmpty(result)) {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if (Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
                return jsonObject.getBoolean("data");
            } else {
                throw new GlobalException(jsonObject.getString("msg"));
            }
        }
        return null;
    }

    /**
     * 数据模型删除
     * @param id 数据模型id
     * @return 是否成功
     */
    public boolean delete(String id) {
        log.info("BuilderDataSchemaClient.delete:parameter:{}", id);
        String result = httpclient().get(deleteUrl + "?id=" + id);
        log.info("BuilderDataSchemaClient.delete:result:{}", result);
        if (StringUtils.isEmpty(result)) {
            log.error("模型删除失败！");
            return false;
        }
        JSONObject jsonObject = JSON.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            log.error("模型删除失败！响应码异常！" + result);
            return false;
        }
        return true;
    }

    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }

}
