package com.zb.kl.busi.twinArrange.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Schema(title = "孪生体树形结构",description = "孪生体树形结构对象")
@Data
@Builder
public class TwinTreeVo {


    @Schema(description = "id")
    private String id;


    @Schema(description = "名称")
    private String name;


    @Schema(description = "子菜单")
    private List<TwinTreeVo> children;
}
