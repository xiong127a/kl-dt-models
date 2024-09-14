package com.zb.kl.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class HttpUtil {

    /**
     * 调用外部接口
     *
     * @return
     */
    public Httpclient httpclient() {
        Map<String, String> token = new HashMap<String, String>();
        String id = UserInfoUtil.getSessionId();
        token.put("satoken", id);
        Httpclient http = new Httpclient(token);
        return http;
    }
}

