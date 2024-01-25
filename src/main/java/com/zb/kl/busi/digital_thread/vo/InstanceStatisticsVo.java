package com.zb.kl.busi.digital_thread.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zb.kl.busi.digital_thread.enums.ExecutionStateEnum;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/1/25 14:50
 * @description: 数字线程实例统计 vo
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class InstanceStatisticsVo implements Serializable {

    private static final long serialVersionUID = 4201210495077613661L;

    private Integer totalCount;

    @JsonProperty("taskCountDtos")
    private List<InstanceCount> totalList;

    @Data
    @Builder
    @ToString
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InstanceCount implements Serializable {

        private static final long serialVersionUID = 5089214321300992359L;

        @JsonProperty("taskStateType")
        private ExecutionStateEnum state;

        private Integer count;
    }
}
