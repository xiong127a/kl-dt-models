package com.zb.kl.common.api;

import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.common.Constants;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class DtBuilderApi {

    @Resource
    Constants constants;

    /**
     * 删除构建孪生体
     */
    public String deleteTwins(String twinId, String abilityId) {
        JSONObject param = new JSONObject();
        param.put("id", twinId + "_" + abilityId);
        String path = constants.builderTwinningDelete;
        String result = HttpUtil.post(path, param);
        log.info("DtBuild‘删除构建孪生体’接口Url:{},返回结果:{}", path, result);
        return result;
    }

    /**
     * 模型-服务列表
     */
    public String getModelServer(String id) {
        String url = constants.modelServerUrl;
        String result = httpclient().get(url+"?id="+id);
        log.info("DtBuild‘模型-服务列表’接口Url:{},返回结果:{}", url, result);
        return result;
    }




    /**
     * 调用外部接口
     * @return
     */
    private Httpclient httpclient(){
        Map<String,String> token = new HashMap<String, String>();
        String id = UserInfoUtil.getSessionId();
        token.put("satoken",id);
        Httpclient http = new Httpclient(token);
        return http;
    }

}
