package com.zb.kl.busi.login;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.norinrd.gttoken.stp.StpUtil;
import com.zb.kl.common.APIResponse;
import com.zb.kl.util.RSAUtil;
import com.zb.kl.util.SaBase64Util;
import com.zb.kl.util.SignUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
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
 * @Description: 登录
 */
@Api(value = "登录", tags = "登录")
@RestController
public class LoginController {

    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    private static final String login_Url = "%s/rest/common/login";
    private static final String checkTokenUrl = "%s/rest/check";
    private static final String logout_Url = "%s/rest/logout";
    private static final String userInfo_Url = "%s/rest/userInfo";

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

    /**
     * 登录
     * @param username 用户名
     * @param password 密码
     */
    @ApiOperation(value = "登录", notes = "登录")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "username", value = "登录", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "password", value = "密码", dataType = "String", required = true)
    })
    @RequestMapping(value = "login", method = RequestMethod.POST)
    public APIResponse<Object> login(String username, String password) throws Exception {
        String p = SaBase64Util.encode(RSAUtil.encrypt(password,publicKey));
        long timestamp = System.currentTimeMillis();
        nonce = UUID.randomUUID().toString();
        String sign = SignUtil.getSign(servicecode, String.valueOf(timestamp), nonce, publicKey);

        String loginUrl = String.format(login_Url, serverUrl) + "?servicecode="+servicecode+"&tenantcode="+tenantcode+"&username="+username+"&password="+p+"&timestamp="+timestamp+"&nonce="+nonce+"&sign="+sign;
        log.info("登录地址：{}", loginUrl);
        JSONObject json = sooRequest(loginUrl);
        if(json == null){
            return APIResponse.failure();
        }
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

    /**
     * 校验token
     * @param params 请求参数
     */
    public boolean checkToken(String params){
        String checkToken = String.format(checkTokenUrl, serverUrl) + params;
        log.info("token校验地址：{}", checkToken);
        JSONObject json = sooRequest(checkToken);
        if(json == null){
            return true;
        }
        return json.getIntValue("code") != 200;
    }

    /**
     * 请求参数
     * @param token token
     */
    public String requestParam(String token){
        long timestamp = System.currentTimeMillis();
        String sign = SignUtil.getSign(servicecode, String.valueOf(timestamp), nonce, publicKey);
        return "?servicecode="+servicecode+"&token="+token+"&timestamp="+timestamp+"&nonce="+nonce+"&sign="+sign;
    }

    /**
     * sso请求
     * @param requestUrl 请求地址
     */
    public JSONObject sooRequest(String requestUrl){
        String result = HttpUtil.get(requestUrl);
        log.info("返回内容：{}", result);
        if(result == null || result.isEmpty()){
            return null;
        }
        return JSON.parseObject(result);
    }

    /**
     * 登出
     * @param token token
     */
    @ApiOperation(value = "登出", notes = "登出")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "token", value = "token", dataType = "String", required = true)
    })
    @RequestMapping(value = "logout", method = RequestMethod.POST)
    public APIResponse<Object> logout(String token) {
        String params = requestParam(token);
        if(checkToken(params)){
            return APIResponse.failure(300, "token is invalid");
        }
        String logoutUrl = String.format(logout_Url, serverUrl) + params;
        log.info("logoutUrl地址：{}", logoutUrl);
        JSONObject json = sooRequest(logoutUrl);
        if(json == null){
            return APIResponse.failure();
        }
        if(json.getIntValue("code") != 200){
            return APIResponse.failure(json.getIntValue("code"), json.getString("msg"));
        }
        return APIResponse.success();
    }

    /**
     * 获取用户信息
     * @param token token
     */
    @ApiOperation(value = "获取用户信息", notes = "获取用户信息")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "token", value = "token", dataType = "String", required = true)
    })
    @RequestMapping(value = "userInfo", method = RequestMethod.GET)
    public APIResponse<Object> getUserInfo(String token) {
        String params = requestParam(token);
        if(checkToken(params)){
            return APIResponse.failure(300, "token is invalid");
        }
        String userInfoUrl = String.format(userInfo_Url, serverUrl) + params;
        log.info("userInfo地址：{}", userInfoUrl);
        JSONObject json = sooRequest(userInfoUrl);
        if(json == null){
            return APIResponse.failure();
        }
        if(json.getIntValue("code") != 200){
            return APIResponse.failure(json.getIntValue("code"), json.getString("msg"));
        }
        return APIResponse.success(json.getJSONObject("data"));
    }
}
