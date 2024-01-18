package com.zb.kl.busi.digital_thread.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import lombok.experimental.SuperBuilder;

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

    private static final long serialVersionUID = 4025334442850855732L;

    /**
     * 名称
     */
    private String name;

    /**
     * 所属用户 id
     */
    private Long userId;

    /**
     * 描述
     */
    private String description;

}
