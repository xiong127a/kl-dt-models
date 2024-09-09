package com.zb.kl.busi.aspectmodel.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ServiceDefinitionVo extends ServiceDefinition {


    /**
     * 创建时间
     */

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */

    @ApiModelProperty("修改时间")
    private LocalDateTime updateTime;
}
