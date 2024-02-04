package com.zb.kl.busi.aspectmodel.vo;


import com.zb.kl.busi.aspectmodel.entity.DigitalTwinService;
import com.zb.kl.busi.aspectmodel.entity.DigitalTwinServiceInfo;
import com.zb.kl.busi.digitaltwin.vo.ServerLinkInfoVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "服务的响应对象",description = "服务的响应对象")
@Data
public class ServerInfoVo implements Serializable {

    @ApiModelProperty("服务的基本信息")
    private DigitalTwinService digitalTwinService;

    @ApiModelProperty("参数的基本信息，其中的key为requestType的类型，包括:请求参数类型: params:请求参数 headers:请求头 body:请求体")
    private Map<String, List<DigitalTwinServiceInfo>> paramList;

    @ApiModelProperty("连接信息")
    private ServerLinkInfoVo linkInfoVo;

    @ApiModelProperty("连接信息(字符串样式)")
    private String linkInfo;

}
