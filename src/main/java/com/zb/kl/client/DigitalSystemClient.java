package com.zb.kl.client;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Objects;

/**
 * <p>
 * 构建服务数字系统客户端
 * </p>
 *
 * @author gxc
 * @since 2024-03-13 14:40:27
 */
@Slf4j
@Component
public class DigitalSystemClient {


    @Value("${app.http.builder-digital-system-list-url}")
    private String digitalSystemListUrl;


    /**
     * 调用外部接口
     *
     * @return Httpclient
     */
    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }

    /**
     * 数字系统列表
     *
     * @param name 数字系统名称
     */
    public Object listDataSource(String name) {
        String url;
        if (StringUtils.isNotEmpty(name)) {
            url = digitalSystemListUrl + "?name=" + name;
        } else {
            url = digitalSystemListUrl + "?name=";
        }
        String result = httpclient().postJSON(url, null);
        log.info("DigitalSystemClient.listDataSource.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException("数字系统列表失败");
        }
        JSONObject jsonObject = JSON.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException("数字系统列表失败" + result);
        }

        return jsonObject.getJSONArray("data");
    }
}
