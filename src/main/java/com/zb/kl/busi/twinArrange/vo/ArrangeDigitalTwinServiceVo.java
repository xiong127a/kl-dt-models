package com.zb.kl.busi.twinArrange.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


/**
 * <p>
 * 孪生体编排服务表 请求参数对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:39:59
 */
@ApiModel(value = "孪生体编排服务表请求对象",description = "孪生体编排服务表请求对象")
@Data
public class ArrangeDigitalTwinServiceVo implements Serializable {

    @ApiModelProperty("当前页数")
    private Long pageNo;

    @ApiModelProperty("每页显示条数")
    private Long pageSize;

    @ApiModelProperty("所属孪生体(arrange_digital_twin_manage_menu)")
    private String arrangeTwinId;

    @ApiModelProperty("孪生体的id(arrange_digital_twin_manage_menu的twin_id)")
    private String twinId;

    @ApiModelProperty("能力中心id")
    private String abilityId;

    @ApiModelProperty("服务类型")
    private String processType;

    @ApiModelProperty("名称")
    private String name;

}
