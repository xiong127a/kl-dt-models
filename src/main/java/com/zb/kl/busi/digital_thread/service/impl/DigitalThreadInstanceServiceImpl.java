package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxl.sso.core.user.XxlSsoUser;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadInstanceEntity;
import com.zb.kl.busi.digital_thread.entity.TaskInstanceEntity;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateAbilityRelationEntity;
import com.zb.kl.busi.digital_thread.mapper.TwinCalculateAbilityRelationMapper;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadInstanceRequest;
import com.zb.kl.common.*;
import com.zb.kl.kldtcommons.enums.ExecutionStateEnum;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadInstanceMapper;
import com.zb.kl.busi.digital_thread.mapper.TaskInstanceMapper;
import com.zb.kl.busi.digital_thread.service.IDigitalThreadInstanceService;
import com.zb.kl.exception.GlobalException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author: guo hao
 * @date: 2024/1/24 15:03
 * @description: 数字线程实例 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DigitalThreadInstanceServiceImpl extends ServiceImpl<DigitalThreadInstanceMapper, DigitalThreadInstanceEntity>
        implements IDigitalThreadInstanceService {

    private final DigitalThreadInstanceMapper digitalThreadInstanceMapper;

    private final TaskInstanceMapper taskInstanceMapper;

    private final TwinCalculateAbilityRelationMapper twinCalculateAbilityRelationMapper;

    private final RestTemplateBuilder restTemplateBuilder;

    private final ObjectMapper objectMapper;

    @Value("${app.http.list-digital-thread-instance-page}")
    private String listDigitalThreadInstancePageUrl;

    @Value("${app.dolphin.token}")
    private String dolphinToken;

    @Override
    public Object listDigitalThreadInstancePage(Long calculateCenterId, Integer currentPage, Integer pageSize,
                                                                               Long digitalThreadCode, String digitalThreadInstanceName,
                                                                               String executorName, String host, ExecutionStateEnum state,
                                                                               String startTime, String endTime) {
        log.info("enter DigitalThreadInstanceServiceImpl.listDigitalThreadInstancePage() calculateCenterId = {} currentPage = {} " +
                "pageSize = {} digitalThreadCode = {} digitalThreadInstanceName = {} executorName = {} host = {} state = {} startTime = {} " +
                "endTime = {}", calculateCenterId, currentPage, pageSize, digitalThreadCode, digitalThreadInstanceName,
                executorName, host, state, startTime, endTime);

        if (ObjectUtils.isEmpty(calculateCenterId)) {
            throw new GlobalException(ResponseEnum.REQUEST_PARAMETER_INVALID, calculateCenterId);
        }

        List<TwinCalculateAbilityRelationEntity> relations = this.twinCalculateAbilityRelationMapper
                .selectList(new LambdaQueryWrapper<TwinCalculateAbilityRelationEntity>()
                .eq(TwinCalculateAbilityRelationEntity::getCalculateCenterId, calculateCenterId));

        Set<String> abilityCenterIds = relations.stream().map(TwinCalculateAbilityRelationEntity::getAbilityCenterId).collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(abilityCenterIds)) {
            return PageInfo.page();
        }

        Set<Long> ids = this.objectMapper.convertValue(abilityCenterIds, new TypeReference<Set<Long>>() {});

        DigitalThreadInstanceRequest request = DigitalThreadInstanceRequest.builder()
                .currentPage(currentPage)
                .pageSize(pageSize)
                .abilityCenterIds(ids)
                .digitalThreadCode(digitalThreadCode)
                .searchVal(digitalThreadInstanceName)
                .executorName(executorName)
                .host(host)
                .stateType(state)
                .startTime(startTime)
                .endTime(endTime)
                .build();

        RestTemplate restTemplate = this.buildRestTemplate();

        try {
            APIResponse response = restTemplate.postForObject(this.listDigitalThreadInstancePageUrl, request, APIResponse.class);
            if (ObjectUtils.isEmpty(response) || !response.getSuccess()) {
                throw new GlobalException(ResponseEnum.POST_DOLPHIN_LIST_DIGITAL_THREAD_INSTANCE_PAGE, this.listDigitalThreadInstancePageUrl);
            }
            return response.getData();
        } catch (GlobalException e) {
            throw e;
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.POST_DOLPHIN_LIST_DIGITAL_THREAD_INSTANCE_PAGE, this.listDigitalThreadInstancePageUrl);
        }
    }

    @Override
    @Transactional
    public void deleteDigitalThreadInstance(Long projectCode, Long id) {
        log.info("enter DigitalThreadInstance.deleteDigitalThreadInstance() projectCode = {} id = {}", projectCode, id);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 校验孪生中心权限（...）

        DigitalThreadInstanceEntity entity = this.checkDigitalThreadInstance(id);

        if (!entity.getState().isFinished()) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_INSTANCE_INCOMPLETE, entity.getName());
        }

        this.digitalThreadInstanceMapper.deleteById(id);

        this.taskInstanceMapper.delete(new LambdaQueryWrapper<TaskInstanceEntity>()
                .eq(TaskInstanceEntity::getDigitalThreadInstanceId, id));
    }

    @Override
    @Transactional
    public void batchDeleteDigitalThreadInstance(Long projectCode, String ids) {
        log.info("enter DigitalThreadInstance.batchDeleteDigitalThreadInstance() projectCode = {} ids = {}", projectCode, ids);

        XxlSsoUser user = UserInfoUtil.getUser();

        // todo 校验孪生中心权限（...）

        String[] strings;
        if (!StringUtils.hasText(ids) || ObjectUtils.isEmpty(strings = ids.split(StringEnum.SIGN_0.getCode()))) {
            throw new GlobalException(ResponseEnum.DATA_INVALID, ids);
        }

        Set<Long> digitalThreadInstanceIds = Arrays.stream(strings).map(Long::parseLong).collect(Collectors.toSet());
        List<DigitalThreadInstanceEntity> instances = this.digitalThreadInstanceMapper.selectBatchIds(digitalThreadInstanceIds);
        for (DigitalThreadInstanceEntity instance : instances) {
            if (!instance.getState().isFinished()) {
                throw new GlobalException(ResponseEnum.DIGITAL_THREAD_INSTANCE_INCOMPLETE, instance.getName());
            }
        }

        this.digitalThreadInstanceMapper.deleteBatchIds(digitalThreadInstanceIds);

        this.taskInstanceMapper.delete(new LambdaQueryWrapper<TaskInstanceEntity>()
                .in(TaskInstanceEntity::getDigitalThreadInstanceId, digitalThreadInstanceIds));
    }

    /**
     * build rest template
     * @return
     */
    private RestTemplate buildRestTemplate() {
        RestTemplate restTemplate = this.restTemplateBuilder.build();
        restTemplate.getClientHttpRequestInitializers().add(request -> {
            HttpHeaders headers = request.getHeaders();
            headers.add(Constent.DOLPHIN_TOKEN, this.dolphinToken);
        });
        return restTemplate;
    }

    /**
     * 校验数字线程实例
     * @param id
     * @return
     */
    private DigitalThreadInstanceEntity checkDigitalThreadInstance(Long id) {
        DigitalThreadInstanceEntity entity = this.digitalThreadInstanceMapper.selectById(id);
        if (ObjectUtils.isEmpty(entity)) {
            throw new GlobalException(ResponseEnum.DIGITAL_THREAD_INSTANCE_NOT_EXIST, id);
        }

        return entity;
    }
}
