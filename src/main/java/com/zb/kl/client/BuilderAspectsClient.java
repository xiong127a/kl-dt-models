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
import com.zb.kl.kldtmetadata.metadata.DataTableDefinition;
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
    private String detailUrl;
    @Value("${app.http.builder-aspect-detail-by-code-url}")
    private String detailByCodeUrl;

    @Value("${app.http.builder-aspect-list-all-url}")
    private String aspectListAllUrl;
    @Value("${app.http.builder-aspect-unrelease-url}")
    private String deleteUrl;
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
     * @param ids 数字模型id集合
     * @return 模型列表
     */
    public JSONArray queryAspectsByIds(String ids) {
        String result = httpclient().get(aspectByIdsUrl + "?ids=" + ids);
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
     * 查询构建后的数字模型详情
     * @param aspectId 模型id
     * @return 数字模型定义
     */
    public AspectDefinition detail(String aspectId) {
        String result = httpclient().get(detailUrl + "?id=" + aspectId);
        log.info("BuilderAspectsClient.detail.result:{}", result);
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
     * 查询构建后的数字模型详情
     * @param code 数字模型编码
     */
    public AspectDefinition detailByCode(String code) {

        log.info("BuilderAspectsClient.detailByCode:数字模型详情的请求参数是:{}", code);
        String result = httpclient().get(detailByCodeUrl + "?code=" + code);
        log.info("BuilderAspectsClient.detailByCode:数字模型详情的请求响应结果是:{}", result);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer respCode = jsonObject.getInteger("code");
            if (Objects.equals(respCode, ResponseCode.SUCCESS.getCode())) {
                return jsonObject.getObject("data", AspectDefinition.class);
            }
        } catch (Exception e) {
            log.error("BuilderAspectsClient.detailByCode:数字模型详情的请求异常:{}", e.getMessage());
            throw new GlobalException("数字模型详情请求异常！请检查服务！");
        }
        return null;
    }

    /**
     * 查询数字模型列表（内置模型和自定义模型）
     * @return 数字模型定义集合
     */
    public List<AspectDefinition> listAll() {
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
     * 调用构建模块数字模型删除服务
     * @param id 数字模型id
     * @return 删除是否成功响应
     */
    public APIResponse<Object> delete(String id) {
        log.info("BuilderAspectsClient.delete:parameter:{}", id);
        String result = httpclient().get(deleteUrl + "?id=" + id);
        log.info("BuilderAspectsClient.delete:result:{}", result);
        APIResponse<Object> response = APIResponse.failure();
        if (StringUtils.isNotEmpty(result)) {
            try {
                response = JSON.parseObject(result, APIResponse.class);
            } catch (Exception e) {
                throw new GlobalException("删除失败！数字模型远程调用删除服务失败，请检查服务！");
            }
        }
        return response;
    }

    /**
     * 调用构建模块数字模型发布服务
     * @param text 模型定义字符串
     * @return 发布响应
     */
    public APIResponse<Object> release(String text) {
        log.info("BuilderAspectsClient.release.parameter:{}", text);
        String result = httpclient().postJSON(releaseUrl, JSON.parseObject(text));
        log.info("BuilderAspectsClient.release.result:{}", result);
        try {
            if (StringUtils.isNotEmpty(result)) {
                return JSON.parseObject(result, APIResponse.class);
            }
        } catch (Exception e) {
            log.error("BuilderAspectsClient.release.Exception:{}", e.getMessage());
            throw new GlobalException("发布失败！数字模型远程调用发布服务失败，请检查服务！");
        }
        return APIResponse.failure();
    }
}
