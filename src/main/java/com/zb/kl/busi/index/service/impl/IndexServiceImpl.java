package com.zb.kl.busi.index.service.impl;

import com.zb.kl.busi.aspectmodel.mapper.AspectModelInformationMapper;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadMapper;
import com.zb.kl.busi.digitaltwin.mapper.DigitalTwinManageMenuMapper;
import com.zb.kl.busi.index.service.IndexService;
import com.zb.kl.busi.index.vo.IndexVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/7/3 14:24
 * @description: index service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IndexServiceImpl implements IndexService {

    private final AspectModelInformationMapper aspectModelInformationMapper;

    private final DigitalTwinManageMenuMapper digitalTwinManageMenuMapper;

    private final DigitalThreadMapper digitalThreadMapper;

    @Override
    public IndexVo countData() {

        IndexVo vo = new IndexVo();

        try {
            vo.setDigitalModelNumber(this.countDigitalModelNumber());
        } catch (Exception e) {
            log.error("统计数字模型数量异常！", e);
        }

        try {
            vo.setTwinBodyNumber(this.countTwinBodyNumber());
        } catch (Exception e) {
            log.error("统计孪生体数量异常！", e);
        }

        try {
            vo.setDigitalThreadNumber(this.countDigitalThreadNumber());
        } catch (Exception e) {
            log.error("统计数字线程数量异常！", e);
        }

        try {
            vo.setTaskNumber(this.countTaskNumber());
        } catch (Exception e) {
            log.error("统计任务数量异常！", e);
        }

        try {
            vo.setDigitalModelDistribution(this.countDigitalModelDistribution());
        } catch (Exception e) {
            log.error("统计数字模型分布概览异常！", e);
        }

        try {
            vo.setCurrentMonthInstanceRunning(this.countCurrentMonthInstanceRunning());
        } catch (Exception e) {
            log.error("统计当月实例运行趋势异常！", e);
        }

        try {
            vo.setCurrentMonthServiceCall(this.countCurrentMonthServiceCall());
        } catch (Exception e) {
            log.error("统计当月服务调用趋势异常！", e);
        }

        try {
            vo.setAbilityGroupingDistribution(this.countAbilityGroupingDistribution());
        } catch (Exception e) {
            log.error("统计能力分组分布异常！", e);
        }

        try {
            vo.setTodayServiceCallTop(this.countTodayServiceCallTop());
        } catch (Exception e) {
            log.error("统计今日服务调用次数 TOP 10 异常！", e);
        }

        return vo;
    }

    @Override
    public Integer countDigitalModelNumber() {
        return null;
    }

    @Override
    public Integer countTwinBodyNumber() {
        return null;
    }

    @Override
    public Integer countDigitalThreadNumber() {
        return null;
    }

    @Override
    public Integer countTaskNumber() {
        return null;
    }

    @Override
    public Map<String, Object> countDigitalModelDistribution() {
        return null;
    }

    @Override
    public Map<String, Object> countCurrentMonthInstanceRunning() {
        return null;
    }

    @Override
    public Map<String, Object> countCurrentMonthServiceCall() {
        return null;
    }

    @Override
    public Map<String, Object> countAbilityGroupingDistribution() {
        return null;
    }

    @Override
    public List<Map<String, Object>> countTodayServiceCallTop() {
        return null;
    }
}
