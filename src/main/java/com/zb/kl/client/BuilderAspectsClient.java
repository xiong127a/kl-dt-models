package com.zb.kl.client;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.metadata.AspectDefinition;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Objects;

/**
 * <p>
 * 构建服务孪生体客户端
 * </p>
 *
 * @author gxc
 * @since 2024-03-13 14:40:27
 */
@Slf4j
@Component
public class BuilderAspectsClient {

    @Value("${app.http.builder-aspect-ids-url}")
    private String aspectByIdsUrl;

    @Value("${app.http.builder-aspect-detail-url}")
    private String aspectDetailUrl;



    /**
     * 调用外部接口
     *
     * @return Httpclient
     */
    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }

    public JSONArray queryAspectsByIds(String aspectIdList) {
        String result = httpclient().get(aspectByIdsUrl + "?ids=" + aspectIdList);
        log.info("ArrangeDigitalTwinPropertyServiceImpl.queryAspectsByIds.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("查询数字模型列表失败");
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("查询数字模型列表失败" + result);
        }
        return jsonObject.getJSONArray("data");

    }

    /**
     * 查询构建后的孪生体详情
     *
     * @param twinId 编排孪生体id
     */
    public AspectDefinition findBuilderAspect(String twinId) {
        String result = httpclient().get(aspectDetailUrl + "?id=" + twinId);
        log.info("ArrangeDigitalTwinManageMenuServiceImpl.findBuilderAspect.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("孪生体查询失败");
        }
        JSONObject jsonObject = JSONObject.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("孪生体查询失败" + result);
        }

        return jsonObject.getObject("data", AspectDefinition.class);
    }
}
