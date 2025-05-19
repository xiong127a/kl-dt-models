package com.zb.kl.busi.twinArrange.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;


/**
 * <p>
 * 孪生体编排性属性表 请求参数对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:40:46
 */
@Schema(title = "孪生体编排属性表请求对象",description = "孪生体编排属性表请求对象")
@Data
public class ArrangeDigitalTwinPropertyVo implements Serializable {

    @Schema(description = "孪生体的属性的id")
    private String twinPropertyId;

    @Schema(description = "名称、关系名称")
    private String name;

    @Schema(description = "所属孪生体(arrange_digital_twin_manage_menu)")
    private String arrangeTwinId;

    @Schema(description = "所属孪生体(digital_twin_manage_menu表的id)")
    private String dtmmId;

    @Schema(description = "(数字模型的ID)对应模型的基本信息的id(aspect_model_information表的主键id)")
    private String aspectId;

    @Schema(description = "类型: 1:自定义 2:模型引用")
    private String model;

    @Schema(description = "能力中心id")
    private String abilityId;

   

}
