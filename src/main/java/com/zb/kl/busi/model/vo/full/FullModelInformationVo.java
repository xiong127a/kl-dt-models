package com.zb.kl.busi.model.vo.full;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 包含本体模型和属性（数据模型）的精简VO
 *
 * @author qianyue
 * @since 2025-09-15
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FullModelInformationVo extends SimpleModelInformationVo {

    private List<SimpleSchemaModelPropertyVo> properties;
}
