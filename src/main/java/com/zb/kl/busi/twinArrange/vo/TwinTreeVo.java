package com.zb.kl.busi.twinArrange.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@ApiModel(value = "孪生体树形结构",description = "孪生体树形结构对象")
@Data
@Builder
public class TwinTreeVo {


    @ApiModelProperty("id")
    private String id;


    @ApiModelProperty("名称")
    private String name;


    @ApiModelProperty("子菜单")
    private List<TwinTreeVo> children;
}
