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
@TableName("digital_thread_task_relation_log")
public class DigitalThreadTaskRelationLogEntity extends DigitalThreadTaskRelationEntity {

    private static final long serialVersionUID = -6422539830273641692L;

    /**
     * 操作者用户 id
     */
    private Long operator;

    /**
     * 操作者用户名
     */
    private String modifyBy;

    /**
     * 操作时间
     */
    private Date operateTime;

    public DigitalThreadTaskRelationLogEntity(DigitalThreadTaskRelationEntity entity) {
        this.setProjectCode(entity.getProjectCode());
        this.setName(entity.getName());
        this.setDigitalThreadCode(entity.getDigitalThreadCode());
        this.setDigitalThreadVersion(entity.getDigitalThreadVersion());
        this.setPreTaskCode(entity.getPreTaskCode());
        this.setPreTaskVersion(entity.getPreTaskVersion());
        this.setPostTaskCode(entity.getPostTaskCode());
        this.setPostTaskVersion(entity.getPostTaskVersion());
        this.setConditionType(entity.getConditionType());
        this.setConditionParams(entity.getConditionParams());
    }
}
