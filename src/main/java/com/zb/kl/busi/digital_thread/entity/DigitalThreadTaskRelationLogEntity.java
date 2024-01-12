package com.zb.kl.busi.digital_thread.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Date;

/**
 * @author: guo hao
 * @date: 2024/1/12 9:27
 * @description: 数字线程任务关系日志 entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("digital_thread_task_definition_log")
public class DigitalThreadTaskRelationLogEntity extends DigitalThreadTaskRelationEntity {

    private static final long serialVersionUID = -6422539830273641692L;

    /**
     * 操作者用户 id
     */
    private Long operator;

    /**
     * 操作时间
     */
    private Date operateTime;

}
