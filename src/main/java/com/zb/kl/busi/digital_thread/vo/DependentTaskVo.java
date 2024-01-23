package com.zb.kl.busi.digital_thread.vo;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/1/23 16:59
 * @description: 依赖任务 vo
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DependentTaskVo implements Serializable {

    private static final long serialVersionUID = 3583238410132807700L;

    private Relation relation;

    private List<DependentItem> dependItemList;

    @Data
    @Builder
    @ToString
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DependentItem implements Serializable {

        private static final long serialVersionUID = -8038205330436928448L;

        private Long projectCode;

        private Long definitionCode;

        private Long depTaskCode;

        private String cycle;

        private String dateValue;

        private DependentResult dependResult;

        private Boolean parameterPassing;
    }

    enum Relation {
        AND, OR
    }

    enum DependentResult {

        /**
         * 0 success
         * 1 waiting
         * 2 failed
         * 3 non execution
         */
        SUCCESS, WAITING, FAILED, NON_EXEC
    }
}
