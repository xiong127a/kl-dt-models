package com.zb.kl.common.api;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.common.Constants;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.DigitalSystemDefinition;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class DtBuilderApi {

    @Resource
    Constants constants;


    /**
     * 调用外部接口
     *
     * @return
     */
    private Httpclient httpclient() {
        Map<String, String> token = new HashMap<String, String>();
        String id = UserInfoUtil.getSessionId();
        token.put("satoken", id);
        Httpclient http = new Httpclient(token);
        return http;
    }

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
        String result = httpclient().get(url + "?id=" + id);
        log.info("DtBuild‘模型-服务列表’接口Url:{},返回结果:{}", url, result);
        return result;
    }

    /**
     * 数字系统-模型列表
     */
    public String getDigitalSystemListModels() {
        String url = constants.digitalSystemListModels;
        String result = httpclient().postJSON(url, null);
        log.info("DtBuild‘获取数字系统列表’接口Url:{},返回结果:{}", url, result);
        return result;
    }

    /**
     * 数字系统-模型详情
     */
    public String getDigitalSystemModel(String id) {
        String url = constants.digitalSystemModel;
        String result = httpclient().get(url + "?id=" + id);
        log.info("DtBuild‘获取数字模型详情’接口Url:{},返回结果:{}", url, result);
        return result;
    }


    public List<DigitalSystemDefinition> getDigitalSystemModelList() {
        /*获取数字模型列表*/
        String listModels = getDigitalSystemListModels();

        if (CharSequenceUtil.isNotBlank(listModels)) {
            JSONObject ja = JSON.parseObject(listModels);
            if (!CollectionUtils.isEmpty(ja)) {
                String code = GetDataByObjectUtill.getStringToObject(ja, "code");
                String msg = GetDataByObjectUtill.getStringToObject(ja, "msg");
                if ("0".equals(code)) {
                    JSONArray data = ja.getJSONArray("data");
                    if (ObjectUtil.isNotEmpty(data)) {
                        return data.toJavaList(DigitalSystemDefinition.class);
                    }
                } else {
                    log.error("获取数字模型列表失败:" + msg);
                    throw new GlobalException(msg);
                }
            }
        }

        return new ArrayList<>();
    }
}
