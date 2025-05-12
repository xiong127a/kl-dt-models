package com.zb.kl.busi.abilityCenter.vo;

import com.zb.kl.kldtmetadata.types.ModelType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * .
 *
 * @author qianyue
 * @since 2024-07-10
 */
@Setter
@Getter
@Schema(title = "能力中心服务列表")
public class AbilityCenterServiceVo {

    @Schema(description = "id，类型为数字线程时是数字线程id；类型为孪生体服务时是孪生体服务id")
    private String id;

    @Schema(description = "编排后孪生体id，类型为数字线程时是null；类型为孪生体服务时是编排孪生体id")
    private String arrangeTwinId;

    @Schema(description = "code，类型为数字线程时是数字线程code；类型为孪生体服务时是孪生体服务code")
    private String code;

    @Schema(description = "服务名称")
    private String name;

    @Schema(description = "服务类型：数字线程服务、孪生体服务")
    private ModelType modelType;

    @Schema(description = "创建人")
    private String creator;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
