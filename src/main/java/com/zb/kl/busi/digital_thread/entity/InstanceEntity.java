package com.zb.kl.busi.digital_thread.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.kldtcommons.enums.ExecutionStateEnum;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.util.Date;

/**
 * @author: guo hao
 * @date: 2024/1/24 17:08
 * @description: 实例 entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class InstanceEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 4756987602924246489L;

    /**
     * 孪生能力中心 code
     */
    private Long projectCode;

    /**
     * 执行用户 id
     */
    private Long executorId;

    /**
     * 执行用户名
     */
    private String executorName;

    /**
     * 实例名称
     */
    private String name;

    /**
     * 状态
     */
    private ExecutionStateEnum state;

    /**
     * 开始时间
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * ip
     */
    private String host;

    /**
     * worker 分组
     */
    private String workerGroup;

    /**
     * 环境 code
     */
    private Long environmentCode;

    /**
     * 测试标识 0: 否; 1: 是
     */
    private Integer testFlag;

    /**
     * 空跑标识 0: 否; 1: 是
     */
    private Integer dryRun;

    /**
     * 实例数量
     */
    @TableField(exist = false)
    private Integer instanceNumber;

}
