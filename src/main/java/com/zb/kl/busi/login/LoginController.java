package com.zb.kl.busi.login;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.norinrd.gttoken.stp.StpUtil;
import com.zb.kl.common.APIResponse;
import com.zb.kl.util.RSAUtil;
import com.zb.kl.util.SaBase64Util;
import com.zb.kl.util.SignUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * @Author: wyt
 * @CreateTime: 2025-02-26  18:25
 * @Description: TODO
 */
@RestController
public class LoginController {

    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    private static final String url = "%s/rest/common/login";

    @Value("${sa-token.sso.server-url}")
    private String serverUrl;
    // 在认证中注册的应用编码
    @Value("${sa-token.sso.servicecode}")
    private String servicecode;
    // 在认证中注册的租户编码
    @Value("${sa-token.sso.tenantcode}")
    private String tenantcode;

    @Value("${sa-token.sso.public-key}")
    private String publicKey;
    // 盐值
    private String nonce = "1Q2W3EA7Z8C7A6D9VUA3";

    @RequestMapping(value = "login", method = RequestMethod.GET)
    public APIResponse<Object> login(String username, String password) throws Exception {
        String p = SaBase64Util.encode(RSAUtil.encrypt(password,publicKey));
        long timestamp = System.currentTimeMillis();
        nonce = UUID.randomUUID().toString();
        String sign = SignUtil.getSign(servicecode, String.valueOf(timestamp), nonce, publicKey);

        String loginUrl = String.format(url, serverUrl) + "?servicecode="+servicecode+"&tenantcode="+tenantcode+"&username="+username+"&password="+p+"&timestamp="+timestamp+"&nonce="+nonce+"&sign="+sign;
        log.info("登录地址：{}", loginUrl);
        String result = HttpUtil.get(loginUrl);
        log.info("返回内容：{}", result);
        if(result == null || result.isEmpty()){
            return APIResponse.failure();
        }
        JSONObject json = JSON.parseObject(result);
        if(json.getIntValue("code") != 200){
            return APIResponse.failure(json.getIntValue("code"), json.getString("msg"));
        }
        JSONObject data = json.getJSONObject("data");
        if(data == null){
            return APIResponse.failure(300, "data is null");
        }
        long userId = data.getLongValue("userId");
        StpUtil.login(userId);
        String token = StpUtil.getTokenValue();
        log.info("token:{}", token);
        return APIResponse.success(token);
    }
}
