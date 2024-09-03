package com.zb.kl.client;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.zb.kl.busi.abilityCenter.vo.SaveAbilityCenterVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.EngineMethodInvokeParamDto;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtppp.entity.dto.AbilityCenterCreateDto;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;

/**
 * <p>
 * 网关gateway服务
 * </p>
 *
 */
@Slf4j
@Component
public class EngineClient {

    @Value("${app.http.engine-method-invoke-url}")
    private String engineMethodInvokeUrl;

    /**
     * 调用外部接口
     *
     * @return Httpclient
     */
    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }

    /**
     * 创建能力中心
     * @param saveAbilityCenterVo 能力中心保存对象
     * {
     *   "method": "kunlun/nebulaController/createAbilityCenter",
     *   "params": "{\"abilityCode\":\"test_0828140801\",\"abilityName\":\"能力中心test_0828140801\",\"description\":\"能力中心test_0828140801\"}",
     *   "port": "7667",
     *   "requestType": "POST"
     * }
     */
    public Response saveAbilityCenterInNebula(SaveAbilityCenterVo saveAbilityCenterVo) {
        try {
            saveAbilityCenterVo.setMultipartFile(null);
            log.info("EngineClient.saveAbilityCenterInNebula,创建能力中心接口请求参数:{}", JSON.toJSONString(saveAbilityCenterVo));
            String abilityCode = saveAbilityCenterVo.getCode();
            String abilityName = saveAbilityCenterVo.getProjectName();
            String description = saveAbilityCenterVo.getDescription();

            EngineMethodInvokeParamDto engineMethodInvokeParamDto = EngineMethodInvokeParamDto.builder()
                    .port("7667")
                    .method("kunlun/nebulaController/createAbilityCenter")
                    .requestType("POST")
                    .build();

            AbilityCenterCreateDto abilityCenterCreateDto = AbilityCenterCreateDto.builder()
                    .abilityCode(abilityCode)
                    .abilityName(abilityName)
                    .description(description)
                    .build();
            engineMethodInvokeParamDto.setParams(JSON.toJSONString(abilityCenterCreateDto));
            log.info("调用网关服务创建Nebula能力中心开始,url={},入参={}", engineMethodInvokeUrl, JSON.toJSON(engineMethodInvokeParamDto));
            String resultStr = HttpUtil.post(engineMethodInvokeUrl, JSON.toJSONString(engineMethodInvokeParamDto));
            if (CharSequenceUtil.isNotEmpty(resultStr)) {
                APIResponse apiResponse = JSON.parseObject(resultStr, APIResponse.class);
                if (apiResponse.getCode() != 0) {
                    return Response.failure("调用网关服务创建Nebula能力中心失败,原因：" + apiResponse.getMsg());
                }else{
                    Response engineResult = JSON.parseObject(apiResponse.getData().toString(), Response.class);
                    if (engineResult.getCode() != Response.COMMON_SUCCESS){
                        return Response.failure("调用网关服务创建Nebula能力中心失败,原因：" + engineResult.getMessage());
                    }
                }
            }
            return Response.success("调用网关服务创建Nebula能力中心成功");
        } catch (Exception e) {
            log.error("调用网关服务创建Nebula能力中心失败,入参={},e={}", JSON.toJSON(saveAbilityCenterVo), e);
            return Response.failure("调用网关服务创建Nebula能力中心失败,原因：" + e.getMessage());
        }
    }

    /**
     * 删除能力中心
     * @param abilityId
     */
    public Response deleteAbilityCenter(String abilityId) {
        try {
            log.info("EngineClient.deleteAbilityCenter,删除能力中心接口请求参数:{}", JSON.toJSONString(abilityId));

            EngineMethodInvokeParamDto engineMethodInvokeParamDto = EngineMethodInvokeParamDto.builder()
                    .port("7667")
                    .method("kunlun/nebulaController/deleteAbilityCenter")
                    .requestType("POST")
                    .build();

            AbilityCenterCreateDto abilityCenterCreateDto = AbilityCenterCreateDto.builder()
                    .abilityCode(abilityId)
                    .build();
            engineMethodInvokeParamDto.setParams(JSON.toJSONString(abilityCenterCreateDto));
            log.info("调用网关服务删除Nebula能力中心开始,url={},入参={}", engineMethodInvokeUrl, JSON.toJSON(engineMethodInvokeParamDto));
            String resultStr = HttpUtil.post(engineMethodInvokeUrl, JSON.toJSONString(engineMethodInvokeParamDto));
            if (CharSequenceUtil.isNotEmpty(resultStr)) {
                APIResponse apiResponse = JSON.parseObject(resultStr, APIResponse.class);
                if (apiResponse.getCode() != 0) {
                    return Response.failure("调用网关服务删除Nebula能力中心失败,原因：" + apiResponse.getMsg());
                }else{
                    Response engineResult = JSON.parseObject(apiResponse.getData().toString(), Response.class);
                    if (engineResult.getCode() != Response.COMMON_SUCCESS){
                        return Response.failure("调用网关服务删除Nebula能力中心失败,原因：" + engineResult.getMessage());
                    }
                }
            }
            return Response.success("调用网关服务创建Nebula能力中心成功");
        } catch (Exception e) {
            log.error("调用网关服务删除Nebula能力中心失败,入参={},e={}", abilityId, e);
            return Response.failure("调用网关服务删除Nebula能力中心失败,原因：" + e.getMessage());
        }
    }

}
