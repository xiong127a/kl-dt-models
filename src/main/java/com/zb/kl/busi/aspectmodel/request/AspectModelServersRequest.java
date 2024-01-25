package com.zb.kl.busi.aspectmodel.request;

import com.zb.kl.busi.aspectmodel.vo.BasePageInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel("服务列表")
@Data
public class AspectModelServersRequest extends BasePageInfo {

    @ApiModelProperty(value = "模型类型的主键id",required = true,dataType = "String",example = "1e5f443fd27e46bc93569155613ffc60")
    private String id;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("显示名称")
    private String showName;

    @ApiModelProperty("数据类型")
    private String dataType;


}
