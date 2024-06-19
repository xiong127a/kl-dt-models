package com.zb.kl.busi.abilityCenter.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 能力中心查询对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-31 11:16:28
 */
@ApiModel(value = "能力中心查询对象",description = "能力中心查询对象")
@Data
public class QueryAbilityCenterVo {

    @ApiModelProperty("查询条件")
    private String projectName;

    @ApiModelProperty("主键ids，多个用逗号拼接")
    private String ids;

    @ApiModelProperty("code，多个用逗号拼接")
    private String codes;

    @ApiModelProperty("当前页数")
    private Long pageNo;

    @ApiModelProperty("每页显示条数")
    private Long pageSize;
}
