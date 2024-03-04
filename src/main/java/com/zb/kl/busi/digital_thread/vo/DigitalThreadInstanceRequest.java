package com.zb.kl.busi.digital_thread.vo;

import com.zb.kl.kldtcommons.enums.ExecutionStateEnum;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * @author: guo hao
 * @date: 2024/3/4 10:25
 * @description: digital thread instance request vo
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DigitalThreadInstanceRequest extends InstanceRequest {

    private static final long serialVersionUID = -1861714804102323193L;

    private Long digitalThreadCode;

    private ExecutionStateEnum stateType;

}
