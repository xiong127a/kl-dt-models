package com.zb.kl.busi.schema.dto;

import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "模型基本信息和属性的请求对象",description = "模型基本信息和属性的请求对象")
@Data
public class SchemaModelCmd implements Serializable {

    @ApiModelProperty("模型的基本信息")
    private SchemaModelInformation modelInformation;


    @ApiModelProperty("模型定义的属性列表")
    private List<SchemaModelProperty> propertyList;
}
