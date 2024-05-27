package com.zb.kl.busi.digital_thread.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

/**
 * @author: guo hao
 * @date: 2024/1/31 11:24
 * @description: digital thread request
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class DigitalThreadRequest implements Serializable {

    private static final long serialVersionUID = -8765621966930760874L;

    private Long userId;

    private String username;

    private Long projectCode;

    private Long digitalThreadCode;

    private Integer digitalThreadVersion;

    private Integer timeout;

}
