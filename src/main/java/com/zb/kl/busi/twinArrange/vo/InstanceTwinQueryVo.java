package com.zb.kl.busi.twinArrange.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 孪生体实体-对象
 * </p>
 *
 * @author guoxinchao
 * @since 2024-01-26 16:57:49
 */
@Data
@Schema(title = "孪生体实体查询对象", description = "孪生体实体查询对象")
public class InstanceTwinQueryVo implements Serializable {


    @Schema(description = "孪生体实体名称")
    private String name;

    @Schema(description = "能力中心Code")
    private String abilityCode;


    @Schema(description = "孪生体id")
    private String twinId;

    @Schema(description = "编排孪生体id")
    private String arrangeTwinId;

    @Schema(description = "当前页数")
    private Long pageNo;

    @Schema(description = "每页显示条数")
    private Long pageSize;


}