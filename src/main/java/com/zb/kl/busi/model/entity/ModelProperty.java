package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.kldtmetadata.types.ModelType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 模型属性（孪生体、数字模型等）对象
 * </p>
 *
 * @author qianyue
 * @since 2024-08-27 17:43:20
 */
@Data
@TableName("model_property")
@ApiModel(value = "模型属性（孪生体、数字模型等）对象", description = "模型属性（孪生体、数字模型等）对象")
public class ModelProperty extends ModelBaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * (数字模型的ID)对应模型的基本信息的id(aspect_model_information表的主键id)
    */
    
    @ApiModelProperty("(数字模型的ID)对应模型的基本信息的id(aspect_model_information表的主键id)")
    @TableField("aspect_id")
    private String aspectId;

    /**
     * (数字模型类型)对应模型类型的aspect_model_type(aspect_model_type表的aspect_model_type)
     */

    @ApiModelProperty("数字模型类型（值：时空模型、几何模型、地理模型、气象模型、AI模型、LLM模型、数据表、数据模型）；对应模型类型表aspect_model_type的aspect_model_type字段")
    @TableField("aspect_type")
    private String aspectType;

    /**
     * (数字模型类型的ID)对应模型类型的id(aspect_model_type表的主键id)
     */

    @ApiModelProperty("(数字模型分类ID)对应模型类型表aspect_model_type的主键id)")
    @TableField("category_id")
    private String categoryId;

    /**
     * 类型: 1:自定义 2:模型引用
    */
    
    @ApiModelProperty("对应绑定的模型类型: AspectModel:数字模型（默认）")
    @TableField("model_type")
    private ModelType modelType = ModelType.AspectModel;

    /**
     * 是否私有（true:是；false:否）
     */

    @ApiModelProperty("是否私有（true:是；false:否）")
    @TableField("personal")
    private boolean personal;

    /**
     * 其它附加信息，暂时不用
    */
    
    @ApiModelProperty("其它附加信息，暂时不用")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     */

    @ApiModelProperty("来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）")
    @TableField("source_type")
    private String sourceType;

    /**
     * 来源模型id（关联model_information表id），可能会有内置模型id
     */

    @ApiModelProperty("来源模型code（关联model_information表code），可能会有内置模型code")
    @TableField("source_code")
    private String sourceCode;
}