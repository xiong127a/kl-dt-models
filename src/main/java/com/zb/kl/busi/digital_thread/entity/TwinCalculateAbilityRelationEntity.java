package com.zb.kl.busi.digital_thread.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * @author: guo hao
 * @date: 2024/1/18 17:36
 * @description: 孪生计算中心能力关系 entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("twin_calculate_ability_relation")
public class TwinCalculateAbilityRelationEntity extends BaseEntity {

    private static final long serialVersionUID = 7791592150785013160L;

    /**
     * 孪生计算中心 id
     */
    private Long calculateCenterId;

    /**
     * 孪生能力中心 id
     */
    private String abilityCenterId;

}
