package com.zb.kl.busi.twinArrange.vo.assistance;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 内置js辅助代码
 * @author gxc
 * @since 2024-02-01
 */
@ApiModel(value = "Js代码块对象",description = "Js代码块对象")
@Data
public class JSCodeSegment {

    @ApiModelProperty("方法的编码")
    private String code;

    @ApiModelProperty("方法名")
    private String name;

    @ApiModelProperty("方法块")
    private String segment;

    @ApiModelProperty("方法使用说明")
    private String sample;
}
