package com.zb.kl.util;

import cn.hutool.core.net.NetUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import org.springframework.stereotype.Component;

/**
 * 公共工具类
 */
@Component
public class CommonUtil {

    //当前机器IP
    public static String IP_ADDRESS = NetUtil.getLocalhostStr();

    /**
     * 转json value带null
     * @return
     */
    public static String toJsonWithNull(Object obj){
        return JSON.toJSONString(obj, SerializerFeature.WriteMapNullValue);
    }


}
