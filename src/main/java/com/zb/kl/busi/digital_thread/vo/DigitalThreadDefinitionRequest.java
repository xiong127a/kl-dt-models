package com.zb.kl.busi.digital_thread.vo;

import com.zb.kl.kldtcommons.enums.ExecutionTypeEnum;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * @author: guo hao
 * @date: 2024/1/31 11:25
 * @description: digital thread definition request
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DigitalThreadDefinitionRequest extends DigitalThreadRequest {

    private static final long serialVersionUID = -6329064929052269702L;

    private String name;

    private String taskDefinitionJson;

    private String relationJson;

    private String locations;

    private ExecutionTypeEnum executionType;

    private String globalParams;

    private String otherParamsJson;

    private String description;

}
