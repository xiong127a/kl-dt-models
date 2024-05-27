package com.zb.kl.busi.digitaltwin.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.Map;


@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "服务连接信息",description = "服务连接信息")
@Data
public class ServerLinkInfoVo implements Serializable {

    @ApiModelProperty(value = "请求方式: POST、GET、DELETE、PUT",example = "POST")
    private String type;

    @ApiModelProperty("访问的url链接")
    private String url;

    @ApiModelProperty("请求参数对象")
    private Map<String,Object> params;

    @ApiModelProperty("请求头对象")
    private Map<String,Object> headers;
}
