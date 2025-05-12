package com.zb.kl.busi.schema.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;
import java.util.List;


/**
 * <p>
 * 自定义模型 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 14:34:00
 */
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "模型基本信息和属性的请求对象",description = "模型基本信息和属性的请求对象")
@Data
public class SchemaModelCmd extends SchemaModelInformation implements Serializable {

    @TableField(exist = false)
    @Schema(description = "模型定义的属性列表")
    private List<SchemaModelProperty> propertyList;

    @TableField(exist = false)
    @Schema(description = "分类名称")
    private String categoryName;
}
