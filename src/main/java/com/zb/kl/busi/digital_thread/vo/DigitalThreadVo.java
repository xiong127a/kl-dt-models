package com.zb.kl.busi.digital_thread.vo;

import lombok.*;

import java.io.Serializable;

/**
 * @author: guo hao
 * @date: 2024/1/17 17:49
 * @description: 数字线程 vo
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DigitalThreadVo implements Serializable {

    private static final long serialVersionUID = 5885632871353982717L;

    private Long id;

    private Long projectCode;

    private Long code;

    private String name;

}
