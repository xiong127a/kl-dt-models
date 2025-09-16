package com.zb.kl.busi.model.vo.full;

import lombok.Data;

/**
 * 精简本体模型
 *
 * @author qianyue
 * @since 2025-09-15
 */
@Data
public class SimpleModelInformationVo {

    private String id;
    private String code;
    private String name;
    private String description;
    private String parentId;
}
