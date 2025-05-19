package com.zb.kl.util;

import com.norinrd.gttoken.secure.SaSecureUtil;
import com.norinrd.gttoken.util.SaFoxUtil;

import java.util.Map;
import java.util.TreeMap;

public class SignUtil {
    private SignUtil() {
    }

    /**
     * 将所有参数按照字典顺序连接成一个字符串，形如：a=18b=28c=3
     *
     * @param paramsMap 参数列表
     * @return 拼接出的参数字符串
     */
    public static String joinParamsDictSort(Map<String, Object> paramsMap) {
        // 保证字段按照字典顺序排列
        if (paramsMap instanceof TreeMap == false) {
            paramsMap = new TreeMap<>(paramsMap);
        }

        // 拼接
        return joinParams(paramsMap);
    }

    /**
     * 将所有参数连接成一个字符串(不排序)，形如：b=28a=18c=3
     *
     * @param paramsMap 参数列表
     * @return 拼接出的参数字符串
     */
    public static String joinParams(Map<String, Object> paramsMap) {

        // 按照 k1=v1&k2=v2&k3=v3 排列
        StringBuilder sb = new StringBuilder();
        for (String key : paramsMap.keySet()) {
            Object value = paramsMap.get(key);
            if (SaFoxUtil.isEmpty(value) == false) {
                sb.append(key).append("=").append(value).append("&");
            }
        }

        // 删除最后一位 &
        if (sb.length() > 0) {
            sb.deleteCharAt(sb.length() - 1);
        }

        // .
        return sb.toString();
    }

    public static String createSign(Map<String, Object> paramsMap, String key) {
        String paramsStr = joinParamsDictSort(paramsMap);
        String fullStr = paramsStr + "&key=" + key;
        return SaSecureUtil.md5(fullStr);
    }

    public static String getSign(String servicecode, String timestamp, String nonce, String secretKey) {
        Map<String, Object> map = new TreeMap<>();
        map.put("servicecode", servicecode);
        map.put("timestamp", timestamp);
        map.put("nonce", nonce);
        return createSign(map, secretKey);
    }
}
