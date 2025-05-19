package com.zb.kl.busi.aspectmodel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 自定义模型的树形菜单 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 14:34:00
 */
@Schema(title = "自定义模型的树形菜单请求对象",description = "自定义模型的树形菜单请求对象")
@Data
public class AspectModelTypeVo extends BasePageInfo implements Serializable {

    @Schema(description = "菜单名称",required = false)
    private String name;

    @Schema(description = "描述")
    private String description;


    @Schema(description = "数字模型类型：时空模型 、几何模型、地理模型、气象模型、AI模型、LLM模型")
    private String aspectModelType;
}
