package com.zb.kl.client;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.DataTableDefinition;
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
public class BuilderDataTableClient {

    @Value("${app.http.builder-data-table-release-url}")
    private String releaseUrl;
    @Value("${app.http.builder-data-table-delete-url}")
    private String deleteUrl;
    @Value("${app.http.builder-data-table-detail-url}")
    private String detailUrl;
    @Value("${app.http.builder-data-table-detail-by-code-url}")
    private String detailByCodeUrl;

    /**
     * 数据表模型详情
     * @param id 数据表模型id
     * @return 数据表模型定义或null
     */
    public DataTableDefinition detail(String id) {
        log.info("BuilderDataTableClient.detail:数据表模型详情的请求参数是:{}", id);
        String result = httpclient().get(detailUrl + "?id=" + id);
        log.info("BuilderDataTableClient.detail:数据表模型详情的请求响应结果是:{}", result);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if (Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
                return jsonObject.getObject("data", DataTableDefinition.class);
            }
        } catch (Exception e) {
            log.error("BuilderDataTableClient.detail:数据表模型详情的请求异常:{}", e.getMessage());
        }
        return null;
    }

    /**
     * 查询构建后的孪生体模型详情
     * @param code 孪生体模型编码
     */
    public DataTableDefinition detailByCode(String code) {

        log.info("BuilderDataTableClient.detailByCode:数据表模型详情的请求参数是:{}", code);
        String result = httpclient().get(detailByCodeUrl + "?code=" + code);
        log.info("BuilderDataTableClient.detailByCode:数据表模型详情的请求响应结果是:{}", result);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer respCode = jsonObject.getInteger("code");
            if (Objects.equals(respCode, ResponseCode.SUCCESS.getCode())) {
                return jsonObject.getObject("data", DataTableDefinition.class);
            }
        } catch (Exception e) {
            log.error("BuilderDataTableClient.detailByCode:数据表模型详情的请求异常:{}", e.getMessage());
        }
        return null;
    }

    /**
     * 数据表模型发布
     * @param text 数据表模型定义
     * @return 响应
     */
    public APIResponse<Object> release(String text) {
        log.info("BuilderDataTableClient.release.parameter:{}", text);
        String result = httpclient().postJSON(releaseUrl, JSON.parseObject(text));
        log.info("BuilderDataTableClient.release.result:{}", result);
        APIResponse<Object> response = APIResponse.failure();
        if (StringUtils.isNotEmpty(result)) {
            try {
                response = JSON.parseObject(result, APIResponse.class);
            } catch (Exception e) {
                response = APIResponse.failure(ResponseCode.FAILED.getCode(), "发布失败！DataTable模型调用发布失败，请检查服务！");
            }
        }
        return response;
    }

    /**
     * 数据表模型删除
     * @param id 数据表模型id
     * @return 响应
     */
    public APIResponse<Object> delete(String id) {
        log.info("BuilderDataTableClient.delete:parameter:{}", id);
        String result = httpclient().get(deleteUrl + "?id=" + id);
        log.info("BuilderDataTableClient.delete:result:{}", result);
        APIResponse<Object> response = APIResponse.failure();
        if (StringUtils.isNotEmpty(result)) {
            try {
                response = JSON.parseObject(result, APIResponse.class);
            } catch (Exception e) {
                response = APIResponse.failure(ResponseCode.FAILED.getCode(), "删除失败！DataTable模型调用删除失败，请检查服务！");
            }
        }
        return response;
    }

    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }

}
