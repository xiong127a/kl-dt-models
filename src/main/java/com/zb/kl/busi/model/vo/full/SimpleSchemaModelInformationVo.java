package com.zb.kl.busi.model.vo.full;

import lombok.Data;

import java.util.List;

/**
 * .
 *
 * @author qianyue
 * @since 2025-09-15
 */
@Data
public class SimpleSchemaModelInformationVo {

    private String id;
    private List<SimpleSchemaModelPropertyVo> properties;
}
