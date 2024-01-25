package com.zb.kl.busi.aspectmodel.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;


@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "拓展信息的对象",description = "拓展信息的对象")
@Data
public class ExtraInfo implements Serializable {

    @ApiModelProperty("最大长度")
    private Integer maxLength;

    @ApiModelProperty("最大值")
    private Integer maxValue;

    @ApiModelProperty("最小值")
    private String minValue;

    @ApiModelProperty("默认值")
    private String defaultValue;
}
