package com.zb.kl.busi.aspectmodel.request;

import com.zb.kl.busi.aspectmodel.vo.BasePageInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel("服务列表")
@Data
public class AspectModelServersRequest extends BasePageInfo {

    @ApiModelProperty(value = "模型或者孪生体的主键id",required = true,dataType = "String",example = "DigitalTwin")
    private String id;

//    @ApiModelProperty("自定义模型id")
//    private String amiId;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("编码")
    private String code;

    @ApiModelProperty("数据类型")
    private String dataType;

    @ApiModelProperty("服务所属分类")
    private String serviceCategory;

    @ApiModelProperty(value = "服务类型: AspectModel:模型定义对应的服务 DigitalTwin:孪生体对应的服务",required = true,example = "AspectModel")
    private String serviceType;


}
