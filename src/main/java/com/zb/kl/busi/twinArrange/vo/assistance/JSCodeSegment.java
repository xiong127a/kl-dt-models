package com.zb.kl.busi.twinArrange.vo.assistance;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 内置js辅助代码
 * @author gxc
 * @since 2024-02-01
 */
@Schema(title = "Js代码块对象", description = "Js代码块对象")
@Data
public class JSCodeSegment {

    @Schema(description = "方法的编码")
    private String code;

    @Schema(description = "方法名")
    private String name;

    @Schema(description = "方法块")
    private String segment;

    @Schema(description = "方法使用说明")
    private String sample;
}
