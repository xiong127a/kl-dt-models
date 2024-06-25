package com.zb.kl.busi.digital_thread.entity;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serial;

/**
 * @author: guo hao
 * @date: 2024/1/11 16:00
 * @description: relation entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class RelationEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1256446664130263171L;

    /**
     * 孪生能力中心 code
     */
    private Long projectCode;

    /**
     * 名称
     */
    private String name;

}
