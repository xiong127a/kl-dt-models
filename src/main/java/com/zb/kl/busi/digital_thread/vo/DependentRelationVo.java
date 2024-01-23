package com.zb.kl.busi.digital_thread.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.io.Serializable;

/**
 * @author: guo hao
 * @date: 2024/1/23 17:22
 * @description: 数字线程依赖关系 vo
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DependentRelationVo implements Serializable {

    private static final long serialVersionUID = 3403626067586725182L;

    @JsonProperty("sourceWorkFlowCode")
    private Long sourceDigitalThreadCode;

    @JsonProperty("targetWorkFlowCode")
    private Long targetDigitalThreadCode;

}
