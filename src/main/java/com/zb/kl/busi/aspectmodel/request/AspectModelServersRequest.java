package com.zb.kl.busi.aspectmodel.request;

import com.zb.kl.busi.aspectmodel.vo.BasePageInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(title = "服务列表")
@Data
public class AspectModelServersRequest extends BasePageInfo {

    @Schema(description = "模型或者孪生体的主键id",required = true,example = "DigitalTwin")
    private String id;

//    @Schema(description = "自定义模型id")
//    private String amiId;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "数据类型")
    private String dataType;

    @Schema(description = "服务所属分类")
    private String serviceCategory;

    @Schema(description = "服务类型: AspectModel:模型定义对应的服务 DigitalTwin:孪生体对应的服务",required = true,example = "AspectModel")
    private String serviceType;


}
