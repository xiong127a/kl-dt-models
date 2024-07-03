package com.zb.kl.busi.index.vo;

import io.swagger.annotations.ApiModelProperty;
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

    @ApiModelProperty("数字模型数量")
    private Integer digitalModelNumber;

    @ApiModelProperty("孪生体数量")
    private Integer twinBodyNumber;

    @ApiModelProperty("数字线程数量")
    private Integer digitalThreadNumber;

    @ApiModelProperty("任务数量")
    private Integer taskNumber;

    @ApiModelProperty("数字模型属性分布概览")
    private Map<String, Object> digitalModelDistribution;

    @ApiModelProperty("当月实例运行趋势")
    private Map<String, Object> currentMonthInstanceRunning;

    @ApiModelProperty("当月服务调用趋势")
    private Map<String, Object> currentMonthServiceCall;

    @ApiModelProperty("能力分组分布")
    private Map<String, Object> abilityGroupingDistribution;

    @ApiModelProperty("今日服务调用次数 TOP 10")
    private List<Map<String, Object>> todayServiceCallTop;

}
