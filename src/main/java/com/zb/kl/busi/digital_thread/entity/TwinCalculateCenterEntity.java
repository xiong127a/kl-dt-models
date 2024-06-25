package com.zb.kl.busi.digital_thread.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author: guo hao
 * @date: 2024/1/18 17:32
 * @description: 孪生计算中心 entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("twin_calculate_center")
public class TwinCalculateCenterEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 4025334442850855732L;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String name;

    /**
     * 所属用户 id
     */
    @ApiModelProperty("创建人 id")
    private Long userId;

    /**
     * 所属用户名
     */
    @ApiModelProperty("创建人姓名")
    private String username;

    /**
     * 描述
     */
    @ApiModelProperty("描述")
    private String description;

    /**
     * 数字线程实例数
     */
    @ApiModelProperty("数字线程实例数")
    @TableField(exist = false)
    private Integer digitalThreadInstanceTotal;

    /**
     * 任务实例数
     */
    @ApiModelProperty("任务实例数")
    @TableField(exist = false)
    private Integer taskInstanceTotal;

    /**
     * cpu 使用率
     */
    @ApiModelProperty("cpu 使用率")
    @TableField(exist = false)
    private Integer cpuUsageRate;

    /**
     * gpu 使用率
     */
    @ApiModelProperty("gpu 使用率")
    @TableField(exist = false)
    private Integer gpuUsageRate;

    /**
     * 内存使用率
     */
    @ApiModelProperty("内存使用率")
    @TableField(exist = false)
    private Integer memoryUsageRate;

    /**
     * 网络使用率
     */
    @ApiModelProperty("网络使用率")
    @TableField(exist = false)
    private Integer networkUsageRate;

    /**
     * 孪生能力中心 codes
     */
    @ApiModelProperty("服务对象 codes")
    @TableField(exist = false)
    private Set<String> twinAbilityCenterCodes;

    /**
     * 孪生能力中心列表
     */
    @ApiModelProperty("孪生能力中心列表")
    @TableField(exist = false)
    private List<Map<String, String>> twinAbilityCenters;

}
