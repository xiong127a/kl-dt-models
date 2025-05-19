package com.zb.kl.busi.digitaltwin.vo;

import com.zb.kl.busi.aspectmodel.entity.AspectModelProperty;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinProperty2;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 * <p>
 * 孪生体属性和孪生体关系的表 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:34:35
 */
@Schema(title = "孪生体属性详情的响应对象",description = "孪生体属性详情的响应对象")
@Data
public class DigitalTwinPropertyDetailsVo implements Serializable {

    @Schema(description = "孪生体属性详情对象")
    private DigitalTwinProperty2 property2;


    @Schema(description = "属性定义列表")
    private List<AspectModelProperty> propertyDefinitionList;

}
