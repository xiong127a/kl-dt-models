package com.zb.kl.busi.index.service;

import com.zb.kl.busi.index.vo.IndexVo;

import java.util.List;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/7/3 14:15
 * @description: index service
 */
public interface IndexService {

    /**
     * 统计数据
     * @return
     */
    IndexVo countData();

    /**
     * 统计数字模型数量
     * @return
     */
    Long countDigitalModelNumber();

    /**
     * 统计孪生体数量
     * @return
     */
    Long countTwinBodyNumber();

    /**
     * 统计数字线程数量
     * @return
     */
    Long countDigitalThreadNumber();

    /**
     * 统计任务数量
     * @return
     */
    Long countTaskNumber();

    /**
     * 统计数字模型分布概览
     * @return
     */
    Map<String, Object> countDigitalModelDistribution();

    /**
     * 统计当月实例运行趋势
     * @return
     */
    Map<String, Object> countCurrentMonthInstanceRunning();

    /**
     * 统计当月服务调用趋势
     * @return
     */
    Map<String, Object> countCurrentMonthServiceCall();

    /**
     * 能力分组分布
     * @param vo
     * @return
     */
    List<Map<String, Object>> countAbilityGroupingDistribution(IndexVo vo);

    /**
     * 统计今日服务调用次数 TOP 10
     * @return
     */
    List<Map<String, Object>> countTodayServiceCallTop();
}
