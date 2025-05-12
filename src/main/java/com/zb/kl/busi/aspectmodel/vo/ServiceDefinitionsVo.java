package com.zb.kl.busi.aspectmodel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;
import java.util.List;

@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "服务的响应对象",description = "服务的响应对象")
@Data
public class ServiceDefinitionsVo implements Serializable {

    @Schema(description = "服务的基本信息")
    private DigitalTwinAspectModelServiceVo digitalTwinService;

    @Schema(description = "参数的基本信息，其中的key为requestType的类型，包括:请求参数类型: params:请求参数 headers:请求头 body:请求体")
    private List<DigitalTwinAspectModelServiceInfoVo> paramList;

}
