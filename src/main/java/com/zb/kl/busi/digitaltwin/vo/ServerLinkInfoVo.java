package com.zb.kl.busi.digitaltwin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;
import java.util.Map;


@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "服务连接信息",description = "服务连接信息")
@Data
public class ServerLinkInfoVo implements Serializable {

    @Schema(description = "请求方式: POST、GET、DELETE、PUT",example = "POST")
    private String type;

    @Schema(description = "访问的url链接")
    private String url;

    @Schema(description = "请求参数对象")
    private Map<String,Object> params;

    @Schema(description = "请求头对象")
    private Map<String,Object> headers;
}
