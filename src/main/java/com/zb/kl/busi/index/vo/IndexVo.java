package com.zb.kl.busi.index.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/7/3 11:44
 * @description: index vo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndexVo implements Serializable {

    @Serial
    private static final long serialVersionUID = -8314398327106113597L;

    @Schema(description = "数字模型数量")
    private Long digitalModelNumber;

    @Schema(description = "孪生体数量")
    private Long twinBodyNumber;

    @Schema(description = "数字线程数量")
    private Long digitalThreadNumber;

    @Schema(description = "任务数量")
    private Long taskNumber;

    @Schema(description = "数字模型属性分布概览")
    private Map<String, Object> digitalModelDistribution;

    @Schema(description = "当月实例运行趋势")
    private Map<String, Object> currentMonthInstanceRunning;

    @Schema(description = "当月服务调用趋势")
    private Map<String, Object> currentMonthServiceCall;

    @Schema(description = "能力分组分布")
    private List<Map<String, Object>> abilityGroupingDistribution;

    @Schema(description = "今日服务调用次数 TOP 10")
    private List<Map<String, Object>> todayServiceCallTop;

}
