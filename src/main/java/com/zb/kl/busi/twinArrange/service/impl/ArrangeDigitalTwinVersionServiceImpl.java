package com.zb.kl.busi.twinArrange.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinVersionService;
import com.zb.kl.busi.twinArrange.vo.ArrangeTwinVersionEnableVo;
import com.zb.kl.busi.twinArrange.vo.ArrangeTwinVersionVo;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.util.http.Httpclient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;


/**
 * <p>
 * 孪生体编排发布版本表 服务实现类
 * </p>
 *
 * @author gxc
 * @since 2024-02-28 14:44:19
 */
@Slf4j
@Service
public class ArrangeDigitalTwinVersionServiceImpl implements IArrangeDigitalTwinVersionService {

    @Value("${app.http.builder-twinning-version-url}")
    private String twinningVersionUrl;


    @Autowired
    private IArrangeDigitalTwinManageMenuService arrangeDigitalTwinManageMenuService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 调用外部接口
     *
     * @return Httpclient
     */
    private Httpclient httpclient() {
        return new Httpclient(new HashMap<>());
    }

    @Override
    public List<ArrangeTwinVersionVo> twinVersion(String twinId, String abilityId) {
        if (StringUtils.isEmpty(twinId) || StringUtils.isEmpty(abilityId)) {
            return null;
        }
        ArrangeDigitalTwinManageMenu arrangeDigitalTwinManageMenu = arrangeDigitalTwinManageMenuService.findArrangeTwinByTwinId(twinId, abilityId);
        if (Objects.isNull(arrangeDigitalTwinManageMenu)) {
            return null;
        }
        return twinVersion(arrangeDigitalTwinManageMenu.getId());
    }

    /**
     * 查询构建后的孪生体详情
     *
     * @param id 编排孪生体id
     */
    private List<ArrangeTwinVersionVo> twinVersion(String id) {
        String result = httpclient().get(twinningVersionUrl + "?tid=" + id);
        log.info("ArrangeDigitalTwinManageMenuServiceImpl.twinVersion.result:{}", result);
        if (StringUtils.isEmpty(result)) {
            throw new GlobalException(ResponseEnum.TWIN_BODY_VERSION_GET_ERROR.getZhMsg());
        }
        JSONObject jsonObject = JSON.parseObject(result);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, ResponseCode.SUCCESS.getCode())) {
            throw new GlobalException(ResponseEnum.TWIN_BODY_VERSION_GET_ERROR.getZhMsg() + result);
        }
        try {
            return objectMapper.readValue(jsonObject.getString("data"), new TypeReference<List<ArrangeTwinVersionVo>>() {});
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.TWIN_BODY_VERSION_GET_ERROR.getZhMsg());
        }
    }

    @Override
    public void twinVersionEnable(@RequestBody ArrangeTwinVersionEnableVo versionEnableVo){

        if(Objects.isNull(versionEnableVo) || Objects.isNull(versionEnableVo.getData())){
            throw new GlobalException("启用失败，信息不全");
        }
        TwinningDefinition twinningDefinition = JSON.parseObject(versionEnableVo.getData(), TwinningDefinition.class);
        ArrangeDigitalTwinManageMenu twinManageMenu = ArrangeDigitalTwinManageMenu.fromTwinningDefinition(twinningDefinition);
        ArrangeDigitalTwinManageMenu manageMenu = arrangeDigitalTwinManageMenuService.getById(twinManageMenu.getId());
        twinManageMenu.setAbilityId(manageMenu.getAbilityId());
        twinManageMenu.setTwinId(manageMenu.getTwinId());
        //更新本地信息
        arrangeDigitalTwinManageMenuService.twinSaveOrUpdate(twinManageMenu);
        //发布版本
        arrangeDigitalTwinManageMenuService.publishArrangeTwin(manageMenu.getTwinId(), manageMenu.getAbilityId());
    }
}
