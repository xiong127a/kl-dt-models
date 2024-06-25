package com.zb.kl.busi.digital_thread.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zb.kl.kldtcommons.enums.ConditionTypeEnum;
import com.zb.kl.util.StringDeserializer;
import com.zb.kl.util.StringSerializer;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serial;

/**
 * @author: guo hao
 * @date: 2024/1/11 15:59
 * @description: 数字线程任务关系 entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("digital_thread_task_relation")
public class DigitalThreadTaskRelationEntity extends RelationEntity {

    @Serial
    private static final long serialVersionUID = 7770480356143577127L;

    /**
     * 数字线程 code
     */
    private Long digitalThreadCode;

    /**
     * 数字线程版本
     */
    private Integer digitalThreadVersion;

    /**
     * 前驱任务 code
     */
    private Long preTaskCode;

    /**
     * 前驱任务版本
     */
    private Integer preTaskVersion;

    /**
     * 后继任务 code
     */
    private Long postTaskCode;

    /**
     * 后继任务版本
     */
    private Integer postTaskVersion;

    /**
     * 条件类型 0: 无; 1: ...; 2: 延时
     */
    private ConditionTypeEnum conditionType;

    /**
     * 条件参数
     */
    @JsonSerialize(using = StringSerializer.StringJsonToObjectSerializer.class)
    @JsonDeserialize(using = StringDeserializer.ObjectToStringDeserializer.class)
    private String conditionParams;

}
