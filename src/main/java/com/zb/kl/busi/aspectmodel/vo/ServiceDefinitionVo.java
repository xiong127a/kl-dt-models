package com.zb.kl.busi.aspectmodel.vo;

import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ServiceDefinitionVo extends ServiceDefinition {


    /**
     * 创建时间
     */

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */

    @Schema(description = "修改时间")
    private LocalDateTime updateTime;
}
