package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.digital_thread.entity.DigitalSystemEntity;
import com.zb.kl.busi.digital_thread.mapper.DigitalSystemMapper;
import com.zb.kl.busi.digital_thread.service.IDigitalSystemService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.common.StringEnum;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtskeleton.digital_system.checker.DigitalSystemChecker;
import com.zb.kl.kldtskeleton.digital_system.checker.DigitalSystemCheckerProvider;
import com.zb.kl.kldtskeleton.digital_system.definition.ConnectionParam;
import com.zb.kl.kldtcommons.enums.DigitalSystemType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/22 17:19
 * @description: digital system service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DigitalSystemServiceImpl extends ServiceImpl<DigitalSystemMapper, DigitalSystemEntity> implements IDigitalSystemService {

    private final DigitalSystemMapper digitalSystemMapper;

    private final RestTemplateBuilder restTemplateBuilder;

    private final ObjectMapper objectMapper;

    @Value("${app.http.builder-digital-system-check-url}")
    private String digitalSystemCheckUrl;

    @Value("${app.http.builder-digital-system-test-connect-url}")
    private String digitalSystemTestConnectUrl;

    @Override
    public PageInfo<DigitalSystemEntity> listDigitalSystemPage(DigitalSystemEntity entity) {
        log.info("enter DigitalSystemServiceImpl.listDigitalSystemPage() params = {}", entity);

        IPage<DigitalSystemEntity> page = new Page<>(entity.getCurrentPage(), entity.getPageSize());
        LambdaQueryWrapper<DigitalSystemEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(entity.getSearchVal())) {
            wrapper.or(condition -> {
                wrapper.like(DigitalSystemEntity::getName, entity.getSearchVal())
                        .or()
                        .like(DigitalSystemEntity::getUsername, entity.getSearchVal())
                        .or()
                        .like(DigitalSystemEntity::getNote, entity.getSearchVal());
            });
        }

        IPage<DigitalSystemEntity> result = this.digitalSystemMapper.selectPage(page, wrapper);

        return PageInfo.page(result);
    }

    @Override
    public DigitalSystemEntity getDigitalSystem(Long id) {
        log.info("enter DigitalSystemServiceImpl.getDigitalSystem() params = {}", id);

        return this.checkDigitalSystem(id);
    }

    @Override
    public void addDigitalSystem(DigitalSystemEntity entity) {
        log.info("enter DigitalSystemServiceImpl.addDigitalSystem() params = {}", entity);

        // todo get user

        this.checkDigitalSystemName(entity.getName());

        String connectionParam = this.checkConnectionParam(entity);

        /*entity.setUserId(user.getUserId());
        entity.setUsername(user.getUsername());*/
        entity.setConnectionParams(connectionParam);

        this.digitalSystemMapper.insert(entity);
    }

    @Override
    public void deleteDigitalSystem(Long id) {
        log.info("enter DigitalSystemServiceImpl.deleteDigitalSystem() params = {}", id);

        this.checkDigitalSystem(id);

        this.digitalSystemMapper.deleteById(id);
    }

    @Override
    public void updateDigitalSystem(DigitalSystemEntity entity) {
        log.info("enter DigitalSystemServiceImpl.updateDigitalSystem() params = {}", entity);

        this.checkDigitalSystem(entity.getId());

        this.checkDigitalSystemName(entity.getName());

        String connectionParam = this.checkConnectionParam(entity);

        entity.setConnectionParams(connectionParam);

        this.digitalSystemMapper.updateById(entity);
    }

    @Override
    public Object testConnect(DigitalSystemEntity entity) {
        log.info("enter DigitalSystemServiceImpl.testConnect() params = {}", entity);

        if (DigitalSystemType.DATA_SOURCE.equals(entity.getDigitalSystemType())) {
            RestTemplate restTemplate;
            try {
                MultiValueMap<String, Object> params = new LinkedMultiValueMap<>();
                params.add(StringEnum.DIGITAL_SYSTEM_PARAM.getCode(), this.objectMapper.writeValueAsString(entity));

                restTemplate = this.restTemplateBuilder.build();

                APIResponse response = restTemplate.postForObject(this.digitalSystemTestConnectUrl, params, APIResponse.class);
                if (ObjectUtils.isEmpty(response) || !response.getSuccess()) {
                    throw new GlobalException(ResponseEnum.DIGITAL_SYSTEM_PARAM_IS_INVALID, entity);
                }

                return response.getData();
            } catch (Exception e) {
                throw new GlobalException(e);
            }
        } else {

            DigitalSystemEntity digitalSystem = this.checkDigitalSystem(entity.getId());

            DigitalSystemChecker checker = DigitalSystemCheckerProvider.getDigitalSystemChecker(entity.getType());

            return checker.checkConnect(this.buildConnectionParam(digitalSystem));
        }
    }

    /**
     * 校验连接参数
     * @param entity
     * @return
     */
    private String checkConnectionParam(DigitalSystemEntity entity) {

        String connectionParam;
        if (DigitalSystemType.DATA_SOURCE.equals(entity.getDigitalSystemType())) {
            RestTemplate restTemplate;
            try {
                MultiValueMap<String, Object> params = new LinkedMultiValueMap<>();
                params.add(StringEnum.DIGITAL_SYSTEM_PARAM.getCode(), this.objectMapper.writeValueAsString(entity));

                restTemplate = this.restTemplateBuilder.build();

                APIResponse response = restTemplate.postForObject(this.digitalSystemCheckUrl, params, APIResponse.class);
                if (ObjectUtils.isEmpty(response) || !response.getSuccess()) {
                    throw new GlobalException(ResponseEnum.DIGITAL_SYSTEM_PARAM_IS_INVALID, entity);
                }

                connectionParam = this.objectMapper.writeValueAsString(response.getData());
            } catch (Exception e) {
                throw new GlobalException(e);
            }
        } else {
            DigitalSystemChecker checker = DigitalSystemCheckerProvider.getDigitalSystemChecker(entity.getType());
            if (!checker.checkParam(this.buildConnectionParam(entity))) {
                throw new GlobalException(ResponseEnum.DIGITAL_SYSTEM_PARAM_IS_INVALID, entity);
            }

            Map<String, Object> connectParam = checker.generateConnectParam(this.buildConnectionParam(entity));
            try {
                connectionParam = this.objectMapper.writeValueAsString(connectParam);
            } catch (JsonProcessingException e) {
                throw new GlobalException(ResponseEnum.DIGITAL_SYSTEM_PARAM_IS_INVALID, connectParam);
            }
        }

        return connectionParam;
    }

    /**
     * 校验数字系统
     * @param id
     * @return
     */
    private DigitalSystemEntity checkDigitalSystem(Long id) {
        DigitalSystemEntity entity = this.digitalSystemMapper.selectById(id);
        if (ObjectUtils.isEmpty(entity)) {
            throw new GlobalException(ResponseEnum.DIGITAL_SYSTEM_NOT_EXIST, id);
        }

        return entity;
    }

    /**
     * 校验数字系统名称
     * @param name
     */
    private void checkDigitalSystemName(String name) {
        DigitalSystemEntity digitalSystem = this.digitalSystemMapper.selectOne(new LambdaQueryWrapper<DigitalSystemEntity>()
                .eq(DigitalSystemEntity::getName, name));
        if (!ObjectUtils.isEmpty(digitalSystem)) {
            throw new GlobalException(ResponseEnum.DIGITAL_SYSTEM_NAME_IS_ALREADY_EXIST, name);
        }
    }

    /**
     * 构建连接参数
     * @param entity
     * @return
     */
    private ConnectionParam buildConnectionParam(DigitalSystemEntity entity) {
        ConnectionParam connectionParam = new ConnectionParam();
        connectionParam.setName(entity.getName());
        connectionParam.setDbType(entity.getType());
        connectionParam.setHost(entity.getHost());
        connectionParam.setPort(entity.getPort());
        connectionParam.setUsername(entity.getUsername());
        connectionParam.setOther(entity.getOther());

//        return ConnectionParam.builder()
//                .name(entity.getName())
//                .dbType(entity.getType())
//                .host(entity.getHost())
//                .port(entity.getPort())
//                .username(entity.getUsername())
//                .other(entity.getOther())
//                .build();

        return connectionParam;
    }
}
