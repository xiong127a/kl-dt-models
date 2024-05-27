package com.zb.kl.busi.digital_thread.vo;

import lombok.*;

import java.io.Serializable;

/**
 * @author: guo hao
 * @date: 2024/1/22 10:37
 * @description: 任务位置 vo
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TaskLocationVo implements Serializable {

    private static final long serialVersionUID = 2987968334257710759L;

    private Long taskCode;

    private Long x;

    private Long y;

}
