package com.zb.kl.busi.abilityCenter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 能力中心
 * </p>
 *
 * @author gxc
 * @since 2024-01-31 11:16:28
 */
@Schema(title = "能力中心",description = "能力中心对象")
@Data
public class AbilityCenterVo {

    @Schema(description = "项目编码")
    private String code;


    @Schema(description = "项目描述")
    private String description;

    @Schema(description = "主键id")
    private String id;

    @Schema(description = "项目名称")
    private String name;

    @Schema(description = "创建时间")
    private String createTime;

    @Schema(description = "更新时间")
    private String updateTime;

    @Schema(description = "创建人id")
    private String userId;

    @Schema(description = "创建人名称")
    private String userName;

    @Schema(description = "数字线程定义数")
    private Integer threadCount;

    @Schema(description = "数字线程运行数")
    private Integer threadRunCount;

    @Schema(description = "任务定义数")
    private Integer taskCount;

    @Schema(description = "任务运行数")
    private Integer taskRunCount;

    @Schema(description = "孪生体定义数")
    private Integer twinCount;

    @Schema(description = "孪生体运行数")
    private Integer twinRunCount;

    private String fileUrl;

    private String imageUrl;
}
