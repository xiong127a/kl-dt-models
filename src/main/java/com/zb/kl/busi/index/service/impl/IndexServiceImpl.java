package com.zb.kl.busi.index.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zb.kl.busi.aspectmodel.entity.AspectModelInformation;
import com.zb.kl.busi.aspectmodel.mapper.AspectModelInformationMapper;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import com.zb.kl.busi.digital_thread.mapper.DigitalThreadMapper;
import com.zb.kl.busi.digital_thread.mapper.TaskDefinitionMapper;
import com.zb.kl.busi.digitaltwin.mapper.DigitalTwinManageMenuMapper;
import com.zb.kl.busi.index.service.IndexService;
import com.zb.kl.busi.index.vo.IndexVo;
import com.zb.kl.kldtcommons.enums.ReleaseState;
import com.zb.kl.kldtcommons.enums.RunningStateEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.*;

/**
 * @author: guo hao
 * @date: 2024/7/3 14:24
 * @description: index service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IndexServiceImpl implements IndexService {

    private static final Set<Long> DIGITAL_MODEL_DISTRIBUTION_Y = new HashSet<>(Arrays.asList(0L, 100L, 200L, 300L, 400L));

    private final AspectModelInformationMapper aspectModelInformationMapper;

    private final DigitalTwinManageMenuMapper digitalTwinManageMenuMapper;

    private final DigitalThreadMapper digitalThreadMapper;

    private final TaskDefinitionMapper taskDefinitionMapper;

    @Override
    public IndexVo countData() {

        IndexVo vo = new IndexVo();

        try {
            vo.setDigitalModelNumber(this.countDigitalModelNumber());
            vo.setTwinBodyNumber(this.countTwinBodyNumber());
            vo.setDigitalThreadNumber(this.countDigitalThreadNumber());
        } catch (Exception e) {
            log.error("统计数据异常！", e);
        }

        try {
            vo.setTaskNumber(this.countTaskNumber());
        } catch (Exception e) {
            log.error("统计任务数量异常！", e);
        }

        vo.setDigitalModelDistribution(this.countDigitalModelDistribution());
        vo.setAbilityGroupingDistribution(this.countAbilityGroupingDistribution(vo));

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
            vo.setTodayServiceCallTop(this.countTodayServiceCallTop());
        } catch (Exception e) {
            log.error("统计今日服务调用次数 TOP 10 异常！", e);
        }

        return vo;
    }

    @Override
    public Long countDigitalModelNumber() {
        return this.aspectModelInformationMapper.selectCount(new LambdaQueryWrapper<>());
    }

    @Override
    public Long countTwinBodyNumber() {
        return this.digitalTwinManageMenuMapper.selectCount(new LambdaQueryWrapper<>());
    }

    @Override
    public Long countDigitalThreadNumber() {
        LambdaQueryWrapper<DigitalThreadEntity> wrapper = new LambdaQueryWrapper<>();
        //已上线的数字线程
        wrapper.eq(DigitalThreadEntity::getRunningState, RunningStateEnum.RUNNING);
        wrapper.eq(DigitalThreadEntity::getReleaseState, ReleaseState.ONLINE);
        Long digitalThreadNumber = digitalThreadMapper.selectCount(wrapper);

        return digitalThreadNumber;
    }

    @Override
    public Long countTaskNumber() {
        Long taskNumber = taskDefinitionMapper.countTaskNumber();
        return taskNumber;
    }

    @Override
    public Map<String, Object> countDigitalModelDistribution() {

        Map<String, Object> result = new HashMap<>();

        QueryWrapper<AspectModelInformation> wrapper = new QueryWrapper<>();
        wrapper.select("count(*) as modelNumber, category")
                .groupBy("category");

        List<AspectModelInformation> list;
        try {
            list = this.aspectModelInformationMapper.selectList(wrapper);
        } catch (Exception e) {
            log.error("统计数字模型分布概览异常！", e);
            return result;
        }

        String category;
        Long modelNumber;
        Set<String> x = new HashSet<>();
        Set<Long> data = new HashSet<>();
        for (AspectModelInformation information : list) {
            if (!StringUtils.hasText(category = information.getCategory())) {
                continue;
            }

            if (ObjectUtils.isEmpty(modelNumber = information.getModelNumber())) {
                modelNumber = 0L;
            }

            x.add(category);
            data.add(modelNumber);
        }

        result.put("x", x);
        result.put("y", DIGITAL_MODEL_DISTRIBUTION_Y);
        result.put("data", data);

        return result;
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
    public List<Map<String, Object>> countAbilityGroupingDistribution(IndexVo vo) {

        List<Map<String, Object>> result = new ArrayList<>();
        Map<String, Object> digitalThread = new HashMap<>(2);
        digitalThread.put("name", "数字线程");
        digitalThread.put("value", vo.getDigitalThreadNumber());

        Map<String, Object> twinBody = new HashMap<>(2);
        twinBody.put("name", "孪生体");
        twinBody.put("value", vo.getTwinBodyNumber());

        Map<String, Object> task = new HashMap<>(2);
        task.put("name", "任务");
        task.put("value", vo.getTaskNumber());

        result.add(digitalThread);
        result.add(twinBody);
        result.add(task);

        return result;
    }

    @Override
    public List<Map<String, Object>> countTodayServiceCallTop() {
        return null;
    }
}
