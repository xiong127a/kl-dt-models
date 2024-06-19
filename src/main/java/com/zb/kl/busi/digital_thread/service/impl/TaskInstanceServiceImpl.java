package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.busi.digital_thread.entity.TaskInstanceEntity;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateAbilityRelationEntity;
import com.zb.kl.busi.digital_thread.mapper.TwinCalculateAbilityRelationMapper;
import com.zb.kl.busi.digital_thread.vo.TaskInstanceRequest;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.ResponseEnum;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.enums.ExecutionStateEnum;
import com.zb.kl.busi.digital_thread.mapper.TaskInstanceMapper;
import com.zb.kl.busi.digital_thread.service.ITaskInstanceService;
import com.zb.kl.common.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author: guo hao
 * @date: 2024/1/24 17:32
 * @description: 任务实例 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaskInstanceServiceImpl extends ServiceImpl<TaskInstanceMapper, TaskInstanceEntity> implements ITaskInstanceService {

    private final TaskInstanceMapper taskInstanceMapper;

    private final TwinCalculateAbilityRelationMapper twinCalculateAbilityRelationMapper;

    private final RestTemplateBuilder restTemplateBuilder;

    private final ObjectMapper objectMapper;

    @Value("${app.http.list-task-instance-page}")
    private String listTaskInstancePageUrl;

    @Value("${app.dolphin.token}")
    private String dolphinToken;

    @Override
    public Object listTaskInstancePage(Long calculateCenterId, Integer currentPage, Integer pageSize, Long digitalThreadInstanceId,
                                                             String digitalThreadInstanceName, Long taskCode, String taskName,
                                                             String executorName, String host, ExecutionStateEnum state,
                                                             String startTime, String endTime) {
        log.info("enter TaskInstanceServiceImpl.listTaskInstancePage() calculateCenterId = {} currentPage = {} pageSize = {} " +
                "digitalThreadInstanceId = {} digitalThreadInstanceName = {} taskCode = {} taskName = {} executorName = {} " +
                        "host = {} state = {} startTime = {} endTime = {}", calculateCenterId, currentPage, pageSize, digitalThreadInstanceId,
                digitalThreadInstanceName, taskCode, taskName, executorName, host, state, startTime, endTime);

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

        TaskInstanceRequest request = TaskInstanceRequest.builder()
                .currentPage(currentPage)
                .pageSize(pageSize)
                .abilityCenterIds(ids)
                .searchVal(taskName)
                .executorName(executorName)
                .host(host)
                .digitalThreadInstanceId(digitalThreadInstanceId)
                .digitalThreadInstanceName(digitalThreadInstanceName)
                .taskCode(taskCode)
                .stateType(state)
                .startTime(startTime)
                .endTime(endTime)
                .build();

        RestTemplate restTemplate = this.buildRestTemplate();

        try {
            APIResponse response = restTemplate.postForObject(this.listTaskInstancePageUrl, request, APIResponse.class);
            if (ObjectUtils.isEmpty(response) || !response.getSuccess()) {
                throw new GlobalException(ResponseEnum.POST_DOLPHIN_LIST_TASK_INSTANCE_PAGE, this.listTaskInstancePageUrl);
            }
            return response.getData();
        } catch (GlobalException e) {
            throw e;
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.POST_DOLPHIN_LIST_TASK_INSTANCE_PAGE, this.listTaskInstancePageUrl);
        }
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
}
