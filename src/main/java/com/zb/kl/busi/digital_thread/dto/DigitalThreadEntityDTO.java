package com.zb.kl.busi.digital_thread.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.digital_thread.entity.DefinitionEntity;
import com.zb.kl.kldtcommons.enums.ExecutionTypeEnum;
import com.zb.kl.kldtcommons.enums.LineStateEnum;
import com.zb.kl.kldtcommons.enums.RunningStateEnum;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.util.List;

/**
 * @description: 数字线程 entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DigitalThreadEntityDTO extends DefinitionEntity {

    @Serial
    private static final long serialVersionUID = 9177979485039399713L;

    /**
     * 孪生体所属实体code
     */
    private String belongEntityCode;

    /**
     * 孪生体所属实体名称
     */
    @TableField(exist = false)
    private String belongEntityName;

    /**
     * 发布撤销状态 0: 撤销; 1: 发布
     */
    private LineStateEnum releaseState;

    /**
     * 运行状态 0: 暂停; 1: 运行中; 2: 成功; 3: 失败
     */
    private RunningStateEnum runningState;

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
     * 全局参数 list
     */
    private List<DigitalThreadGlobalParamDTO> globalParams;

    /**
     * 数字线程数量
     */
    @TableField(exist = false)
    private Integer digitalThreadNumber;

}
