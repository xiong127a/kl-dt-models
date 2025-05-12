package com.zb.kl.busi.twinArrange.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.http.HttpUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.twinArrange.service.IDigitalTwinEntityService;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 孪生体实体 服务实现类
 * </p>
 *
 * @author gxc
 * @since 2024-02-27 11:24:08
 */
@Slf4j
@Service
public class DigitalTwinEntityServiceImpl implements IDigitalTwinEntityService {
    @Resource
    private ObjectMapper objectMapper;

    @Value("${app.http.gateway-count-entity-url}")
    private String twinEntityCountUrl;

    @Override
    public Long instanceTwinCount(List<String> arrangeTwinIdList) {
        try {
            String response = HttpUtil.post(twinEntityCountUrl, objectMapper.writeValueAsString(arrangeTwinIdList));

            try {
                Map<String, Object> responseMap = objectMapper.readValue(response, new TypeReference<>() {
                });

                String dataFlag = "data";
                Object data;
                if (null == (data = responseMap.get(dataFlag))){
                    return 0L;
                }

                return Long.parseLong(Convert.toStr(data));
            } catch (Exception e) {
                log.error("Request gateway error. Please check response data.", e);

                throw CommonException.error("Request gateway error. Please check response data.", e);
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
