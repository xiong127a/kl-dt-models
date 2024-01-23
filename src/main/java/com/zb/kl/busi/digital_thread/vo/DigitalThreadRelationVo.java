package com.zb.kl.busi.digital_thread.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.io.Serializable;
import java.util.Date;

/**
 * @author: guo hao
 * @date: 2024/1/23 15:28
 * @description: 数字线程关系 vo
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DigitalThreadRelationVo implements Serializable {

    private static final long serialVersionUID = 4242104610673443362L;

    @JsonProperty("workFlowCode")
    private Long digitalThreadCode;

    @JsonProperty("workFlowName")
    private String digitalThreadName;

    @JsonProperty("workFlowPublishStatus")
    private Integer digitalThreadReleaseState;

    @JsonProperty("sourceWorkFlowCode")
    private String dependenceDigitalThreadCodes;

    private Date scheduleStartTime;

    private Date scheduleEndTime;

    @JsonProperty("schedulePublishStatus")
    private Integer scheduleReleaseState;

    private String crontab;

}
