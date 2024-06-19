package com.zb.kl.busi.twinArrange.vo;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 孪生体编排版本对象
 * </p>
 *
 * @author gxc
 * @since 2024-02-27 14:39:59
 */
@ApiModel(value = "孪生体编排版本对象",description = "孪生体编排版本对象")
@Data
public class ArrangeTwinVersionVo {


    @ApiModelProperty("主键id")
    private String id;

    @ApiModelProperty("孪生体模型id")
    private String tid;

    @ApiModelProperty("版本号")
    private String version;

    @ApiModelProperty("是否启用")
    private Boolean enabled;

    @ApiModelProperty("模型定义")
    private String data;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;

}
