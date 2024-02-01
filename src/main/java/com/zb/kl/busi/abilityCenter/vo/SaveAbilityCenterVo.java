package com.zb.kl.busi.abilityCenter.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 保存能力中心 请求参数对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-31 11:16:28
 */
@ApiModel(value = "保存能力在中心请求对象",description = "保存能力中心对象")
@Data
public class SaveAbilityCenterVo {

    @ApiModelProperty("项目名称")
    private String projectName;

    @ApiModelProperty("项目描述")
    private String description;

    @ApiModelProperty("所属用户")
    private String userName;
}
