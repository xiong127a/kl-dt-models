package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadInstanceEntity;
import com.zb.kl.busi.digital_thread.entity.InstanceEntity;
import com.zb.kl.busi.digital_thread.entity.TaskInstanceEntity;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadInstanceMapper;
import com.zb.kl.busi.digital_thread.mapper.TaskInstanceMapper;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadMapper;
import com.zb.kl.busi.digital_thread.service.IDataStatisticsService;
import com.zb.kl.busi.digital_thread.vo.InstanceStatisticsVo;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadStatisticsVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/1/25 11:46
 * @description: 数据统计 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataStatisticsServiceImpl implements IDataStatisticsService {

    private final DigitalThreadMapper digitalThreadMapper;

    private final DigitalThreadInstanceMapper digitalThreadInstanceMapper;

    private final TaskInstanceMapper taskInstanceMapper;

    @Override
    public DigitalThreadStatisticsVo getDigitalThreadStatistics(Long projectCode) {
        log.info("enter DataStatisticsServiceImpl.getDigitalThreadStatistics() projectCode = {}", projectCode);

        QueryWrapper<DigitalThreadEntity> wrapper = new QueryWrapper<>();
        wrapper.select("user_id, username, count(0) as digitalThreadNumber")
                .groupBy("user_id, username");

        if (!ObjectUtils.isEmpty(projectCode) && projectCode > 0) {
            wrapper.eq("project_code", projectCode);
        }

        List<DigitalThreadEntity> statistics = this.digitalThreadMapper.selectList(wrapper);

        int sum = 0;
        DigitalThreadStatisticsVo.DigitalThreadCount count;
        List<DigitalThreadStatisticsVo.DigitalThreadCount> counts = new ArrayList<>();
        for (DigitalThreadEntity statistic : statistics) {
            count = DigitalThreadStatisticsVo.DigitalThreadCount.builder()
                    .userId(statistic.getUserId())
                    .username(statistic.getUsername())
                    .count(statistic.getDigitalThreadNumber())
                    .build();
            counts.add(count);
            sum += count.getCount();
        }

        return DigitalThreadStatisticsVo.builder()
                .totalCount(sum)
                .totalList(counts)
                .build();
    }

    @Override
    public InstanceStatisticsVo getDigitalThreadInstanceStatistics(Long projectCode, String startTime, String endTime) {
        log.info("enter DataStatisticsServiceImpl.getDigitalThreadStatistics() projectCode = {} startTime = {} endTime = {}",
                projectCode, startTime, endTime);

        QueryWrapper<DigitalThreadInstanceEntity> wrapper = new QueryWrapper<>();

        this.buildQueryWrapper(wrapper, projectCode, startTime, endTime);

        List<DigitalThreadInstanceEntity> statistics = this.digitalThreadInstanceMapper.selectList(wrapper);

        return this.buildInstanceStatistics(statistics);
    }

    @Override
    public InstanceStatisticsVo getTaskInstanceStatistics(Long projectCode, String startTime, String endTime) {
        log.info("enter DataStatisticsServiceImpl.getTaskInstanceStatistics() projectCode = {} startTime = {} endTime = {}",
                projectCode, startTime, endTime);

        QueryWrapper<TaskInstanceEntity> wrapper = new QueryWrapper<>();

        this.buildQueryWrapper(wrapper, projectCode, startTime, endTime);

        List<TaskInstanceEntity> statistics = this.taskInstanceMapper.selectList(wrapper);

        return this.buildInstanceStatistics(statistics);
    }

    /**
     * 构建实例统计
     * @param list
     * @return
     */
    private InstanceStatisticsVo buildInstanceStatistics(List<? extends InstanceEntity> list) {
        int sum = 0;
        InstanceStatisticsVo.InstanceCount count;
        List<InstanceStatisticsVo.InstanceCount> counts = new ArrayList<>();
        for (InstanceEntity statistic : list) {
            count = InstanceStatisticsVo.InstanceCount.builder()
                    .state(statistic.getState())
                    .count(statistic.getInstanceNumber())
                    .build();
            counts.add(count);
            sum += count.getCount();
        }

        return InstanceStatisticsVo.builder()
                .totalCount(sum)
                .totalList(counts)
                .build();
    }

    /**
     * 构建查询参数
     * @param wrapper
     * @param projectCode
     * @param startTime
     * @param endTime
     */
    private void buildQueryWrapper(QueryWrapper<? extends InstanceEntity> wrapper, Long projectCode, String startTime, String endTime) {
        wrapper.select("state, count(0) as instanceNumber")
                .groupBy("state");

        if (!ObjectUtils.isEmpty(projectCode) && projectCode > 0) {
            wrapper.eq("project_code", projectCode);
        }

        if (StringUtils.hasText(startTime) && StringUtils.hasText(endTime)) {
            wrapper.ge("start_time", startTime)
                    .le("start_time", endTime);
        }
    }
}
