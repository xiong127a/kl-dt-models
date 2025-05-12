package com.zb.kl.busi.twinArrange.vo;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 孪生体编排版本启用请求对象
 * </p>
 *
 * @author gxc
 * @since 2024-02-27 14:39:59
 */
@Schema(title = "孪生体编排版本对象",description = "孪生体编排版本对象")
@Data
public class ArrangeTwinVersionEnableVo {


    @Schema(description = "主键id")
    private String id;

    @Schema(description = "孪生体模型id")
    private String tid;

    @Schema(description = "版本号")
    private String version;

    @Schema(description = "是否启用")
    private Boolean enabled;

    @Schema(description = "模型定义")
    private String data;

}
