package com.zb.kl.busi.digital_thread.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/1/25 11:32
 * @description: 数字线程统计 vo
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DigitalThreadStatisticsVo implements Serializable {

    private static final long serialVersionUID = -2701274113577964040L;

    @JsonProperty("count")
    private Integer totalCount;

    @JsonProperty("totalList")
    private List<DigitalThreadCount> totalList;

    @Data
    @Builder
    @ToString
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DigitalThreadCount implements Serializable {

        private static final long serialVersionUID = 1558297023858084606L;

        private Long userId;

        private String username;

        private Integer count;
    }

}
