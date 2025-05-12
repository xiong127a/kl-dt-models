package com.zb.kl.busi.twinArrange.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 孪生体编排表 请求参数对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:44:19
 */
@Schema(title = "孪生体编排表请求对象",description = "孪生体编排表请求对象")
@Data
public class ArrangeDigitalTwinManageMenuVo implements Serializable {

    @Schema(description = "当前页数")
    private Long pageNo;

    @Schema(description = "每页显示条数")
    private Long pageSize;

    @Schema(description = "菜单名称")
    private String name;

    @Schema(description = "能力中心id")
    private String abilityId;

   

}
