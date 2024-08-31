package com.zb.kl.busi.abilityCenter.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 能力中心
 * </p>
 *
 * @author gxc
 * @since 2024-01-31 11:16:28
 */
@ApiModel(value = "能力中心",description = "能力中心对象")
@Data
public class AbilityCenterVo {

    @ApiModelProperty("项目编码")
    private String code;


    @ApiModelProperty("项目描述")
    private String description;

    @ApiModelProperty("主键id")
    private String id;

    @ApiModelProperty("项目名称")
    private String name;

    @ApiModelProperty("创建时间")
    private String createTime;

    @ApiModelProperty("更新时间")
    private String updateTime;

    @ApiModelProperty("创建人id")
    private String userId;

    @ApiModelProperty("创建人名称")
    private String userName;

    @ApiModelProperty("数字线程定义数")
    private Integer threadCount;

    @ApiModelProperty("数字线程运行数")
    private Integer threadRunCount;

    @ApiModelProperty("任务定义数")
    private Integer taskCount;

    @ApiModelProperty("任务运行数")
    private Integer taskRunCount;

    @ApiModelProperty("孪生体定义数")
    private Integer twinCount;

    @ApiModelProperty("孪生体运行数")
    private Integer twinRunCount;

    private String fileUrl;

    private String imageUrl;
}
