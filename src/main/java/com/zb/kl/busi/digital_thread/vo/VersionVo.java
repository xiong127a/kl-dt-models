package com.zb.kl.busi.digital_thread.vo;

import lombok.*;

import java.io.Serializable;
import java.util.Date;

/**
 * @author: guo hao
 * @date: 2024/1/22 15:10
 * @description: 版本 vo
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class VersionVo implements Serializable {

    private static final long serialVersionUID = -5068825095695627773L;

    private Long code;

    private Integer version;

    private String description;

    private Date createTime;

}
