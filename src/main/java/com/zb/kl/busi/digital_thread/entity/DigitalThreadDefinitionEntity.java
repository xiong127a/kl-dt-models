package com.zb.kl.busi.digital_thread.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.busi.digital_thread.enums.ExecutionTypeEnum;
import com.zb.kl.busi.digital_thread.enums.FlagEnum;
import com.zb.kl.busi.digital_thread.enums.LineStateEnum;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * @author: guo hao
 * @date: 2024/1/10 11:24
 * @description: 数字线程定义 entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("digital_thread_definition")
public class DigitalThreadDefinitionEntity extends BaseEntity {

    private static final long serialVersionUID = 9177979485039399713L;

    /**
     * 项目 code
     */
    private Long projectCode;

    /**
     * 创建者用户 id
     */
    private Long userId;

    /**
     * code
     */
    private Long code;

    /**
     * 名称
     */
    private String name;

    /**
     * 当前版本
     */
    private Integer version;

    /**
     * 可用标志 0: 不可用; 1: 可用
     */
    private FlagEnum flag;

    /**
     * 上线状态 0: 下线; 1: 上线
     */
    private LineStateEnum releaseState;

    /**
     * 执行类型 0: 并行; 1: 串行等待; 2: 串行抛弃; 3: 串行优先
     */
    private ExecutionTypeEnum executionType;

    /**
     * 告警组 id
     */
    private Integer warningGroupId;

    /**
     * 超时时间 单位：分钟
     */
    private Integer timeout;

    /**
     * 节点位置信息
     */
    private String locations;

    /**
     * 全局参数
     */
    private String globalParams;

    /**
     * 描述
     */
    private String description;

}
