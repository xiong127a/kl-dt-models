package com.zb.kl.busi.aspectmodel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;


@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "拓展信息的对象",description = "拓展信息的对象")
@Data
public class ExtraInfo implements Serializable {

    @Schema(description = "最大长度")
    private Integer maxLength;

    @Schema(description = "最大值")
    private Integer maxValue;

    @Schema(description = "最小值")
    private String minValue;

    @Schema(description = "默认值")
    private String defaultValue;
}
