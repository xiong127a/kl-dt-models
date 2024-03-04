package com.zb.kl.busi.digital_thread.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.Set;

/**
 * @author: guo hao
 * @date: 2024/3/4 10:24
 * @description: instance request vo
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InstanceRequest implements Serializable {

    private static final long serialVersionUID = 5143028604641833445L;

    private Integer currentPage;

    private Integer pageSize;

    private Set<Long> abilityCenterIds;

    private String searchVal;

    private String executorName;

    private String host;

    private String startTime;

    private String endTime;

}
