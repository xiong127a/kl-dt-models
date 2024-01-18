package com.zb.kl.busi.digital_thread.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * @author: guo hao
 * @date: 2024/1/18 16:35
 * @description: 数字线程实例 entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("digital_thread_instance")
public class DigitalThreadInstanceEntity extends BaseEntity {

    private static final long serialVersionUID = 4523459870481737780L;

    private Long projectCode;

    private String name;

    private Long processDefinitionCode;

    private Integer processDefinitionVersion;

}
