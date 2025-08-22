package com.zb.kl.busi.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 服务对外状态
 *
 * @author qianyue
 * @since 2024-08-31
 */
@Data
public class ModelServiceExternalVo implements Serializable {

    private String id;
    private String modelId;
    private boolean external;
}
