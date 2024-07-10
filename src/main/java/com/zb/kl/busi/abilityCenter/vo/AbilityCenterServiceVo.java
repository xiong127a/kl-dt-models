package com.zb.kl.busi.abilityCenter.vo;

import com.zb.kl.kldtmetadata.types.ModelType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import org.checkerframework.checker.units.qual.A;

import java.time.LocalDateTime;

/**
 * .
 *
 * @author qianyue
 * @since 2024-07-10
 */
@Setter
@Getter
@ApiModel("能力中心服务列表")
public class AbilityCenterServiceVo {

    @ApiModelProperty("id，类型为数字线程时是数字线程id；类型为孪生体服务时是孪生体服务id")
    private String id;

    @ApiModelProperty("编排后孪生体id，类型为数字线程时是null；类型为孪生体服务时是编排孪生体id")
    private String arrangeTwinId;

    @ApiModelProperty("code，类型为数字线程时是数字线程code；类型为孪生体服务时是孪生体服务code")
    private String code;

    @ApiModelProperty("服务名称")
    private String name;

    @ApiModelProperty("服务类型：数字线程服务、孪生体服务")
    private ModelType modelType;

    @ApiModelProperty("创建人")
    private String creator;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;
}
