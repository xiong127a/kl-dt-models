package com.zb.kl.client;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.relation.RelationNode;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 关系客户端
 *
 * @author qianyue
 * @since 2025-02-17
 */
@Slf4j
@Component
public class RelationClient {

    @Value("${app.http.builder-relation-detail-refers-url}")
    private String detailRefersUrl;
    @Value("${app.http.builder-relation-detail-beRefers-url}")
    private String detailBeRefersUrl;
    @Value("${app.http.builder-relation-delete-url}")
    private String deleteUrl;
    @Value("${app.http.builder-relation-delete-by-code-url}")
    private String deleteByCodeUrl;

    private final String SCOPE_REFERS = "refers";
    private final String SCOPE_BE_REFERS = "beRefers";

    /**
     * 强制删除模型关系
     * @param modelType 模型类型
     * @param id 模型id
     * @return 响应
     */
    public APIResponse<Object> delete(ModelType modelType, String id) {
        log.info("RelationClient.delete:模型关系删除的请求参数是:: modelType:{}, id:{}", modelType, id);
//        Map<String, Object> param = new HashMap<>();
//        param.put("modelType", modelType);
//        param.put("id", id);
        String result = httpclient().get(String.format("%s?modelType=%s&id=%s", deleteUrl, modelType, id));
        log.info("RelationClient.delete:模型关系删除的响应结果是:: {}", result);
        try {
            return JSON.parseObject(result, APIResponse.class);
        } catch (Exception e) {
            log.error("RelationClient.delete:模型关系删除调用异常：{}", e.getMessage());
            throw new GlobalException(String.format("模型[modelType:%s, id:%s]关系删除失败！", modelType, id));
        }
    }

    /**
     * 根据code强制删除模型关系
     * @param modelType 模型类型
     * @param code 模型code
     * @return 响应
     */
    public APIResponse<Object> deleteByCode(ModelType modelType, String code) {
        log.info("RelationClient.deleteByCode:模型关系删除的请求参数是:: modelType:{}, code:{}", modelType, code);
//        Map<String, Object> param = new HashMap<>();
//        param.put("modelType", modelType);
//        param.put("code", code);
        String result = httpclient().get(String.format("%s?modelType=%s&code=%s", deleteByCodeUrl, modelType, code));
        log.info("RelationClient.deleteByCode:模型关系删除的响应结果是:: {}", result);
        try {
            return JSON.parseObject(result, APIResponse.class);
        } catch (Exception e) {
            log.error("RelationClient.deleteByCode:模型关系删除调用异常：{}", e.getMessage());
            throw new GlobalException(String.format("模型[modelType:%s, code:%s]关系删除失败！", modelType, code));
        }
    }

    /**
     * 详情（ByCode、引用区）
     * @param scope refers:引用区；beRefers:被引用区
     * @param code 模型编码
     * @param modelType 模型类型
     * @return 返回指定范围内的关系依赖模型
     */
    public List<RelationNode> detail(String scope, ModelType modelType, String code) {
        log.info("RelationClient.detail:模型关系详情的请求参数是:: modelType:{}, code:{}", modelType, code);
        List<RelationNode> retList = new ArrayList<>();
        String url;
        if (SCOPE_REFERS.equals(scope)) {
            url = String.format(detailRefersUrl, modelType, code);
        } else if (SCOPE_BE_REFERS.equals(scope)) {
            url = String.format(detailBeRefersUrl, modelType, code);
        } else {
            return retList;
        }
        log.info("RelationClient.detail::url: {}", url);
        String result = httpclient().get(url);
        log.info("RelationClient.detail:模型关系详情的响应结果是:: {}", result);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            Integer respCode = jsonObject.getInteger("code");
            if (Objects.equals(respCode, ResponseCode.SUCCESS.getCode())) {
                JSONObject dataObj = jsonObject.getJSONObject("data");
                retList = dataHandler(dataObj);
            }
        } catch (Exception e) {
            log.error("模型关系详情调用异常：{}", e.getMessage());
        }
        return retList;
    }

    public List<RelationNode> detailRefers(ModelType modelType, String code) {
        return detail(SCOPE_REFERS, modelType, code);
    }

    public List<RelationNode> detailBeRefers(ModelType modelType, String code) {
        return detail(SCOPE_BE_REFERS, modelType, code);
    }

    private List<RelationNode> dataHandler(JSONObject dataObj) {
        List<RelationNode> retList = new ArrayList<>();
        if (dataObj != null && !dataObj.isEmpty()) {
            for (String key : dataObj.keySet()) {
                String value = dataObj.getString(key);
                if (StrUtil.isNotEmpty(value)) {
                    RelationNode relationNode = JSON.parseObject(value, RelationNode.class);
                    retList.add(relationNode);
                }
            }
        }
        return retList;
    }

    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }
}
