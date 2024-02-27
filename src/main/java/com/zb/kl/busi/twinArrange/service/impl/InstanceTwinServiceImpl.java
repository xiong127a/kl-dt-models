package com.zb.kl.busi.twinArrange.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.twinArrange.service.IInstanceTwinService;
import com.zb.kl.busi.twinArrange.vo.InstanceTwinVo;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Objects;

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
public class InstanceTwinServiceImpl implements IInstanceTwinService {


    @Value("${app.http.builder-instance-twin-url}")
    private String instanceTwinPageUrl;


    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public PageInfo<InstanceTwinVo> findPage(Integer pageNo, Integer pageSize, String twinId, String name){
        try{

            String url = instanceTwinPageUrl;
            if(StringUtils.isEmpty(name)){
                url = url +"?pageSize="+pageSize+"&pageNo="+pageNo+"&twinId="+twinId;
            }else{
                url = url +"?pageSize="+pageSize+"&pageNo="+pageNo+"&twinId="+twinId+"&name="+name;

            }
            String result = new Httpclient().get(url);
            log.info("abilityCenterPage.result:{}", result);
            if (StrUtil.isNotBlank(result)) {
                JSONObject responseJson = JSONObject.parseObject(result);

                String invokeResMsg = GetDataByObjectUtill.getStringToObject(responseJson, "msg");
                String invokeResCode = GetDataByObjectUtill.getStringToObject(responseJson, "code");
                if (ObjectUtil.isEmpty(responseJson) || !Objects.equals(ResponseCode.SUCCESS.getCode().toString(),invokeResCode)) {
                    log.error("调用接口失败!响应码为:{},错误原因为:{}", invokeResCode, invokeResMsg);
                    throw new GlobalException("分页查询能力中心列表失败"+result);
                }

                return this.objectMapper.readValue(responseJson.getString("data"), new TypeReference<PageInfo<InstanceTwinVo>>() {});
            }
        }catch (Exception e){
            log.error("查询能力中心列表失败!", e);
            throw new GlobalException("查询能力中心列表失败");
        }
        return null;

    }
}
