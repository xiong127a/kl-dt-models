package com.zb.kl.busi.digital_thread.vo;

import com.zb.kl.kldtcommons.enums.ExecutionStateEnum;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * @author: guo hao
 * @date: 2024/3/4 10:26
 * @description: task instance request vo
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class TaskInstanceRequest extends InstanceRequest {

    private static final long serialVersionUID = -2690165148275020872L;

    private Long digitalThreadInstanceId;

    private String digitalThreadInstanceName;

    private Long taskCode;

    private ExecutionStateEnum stateType;

}
