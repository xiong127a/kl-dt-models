package com.zb.kl.common.api;

import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;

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

}
