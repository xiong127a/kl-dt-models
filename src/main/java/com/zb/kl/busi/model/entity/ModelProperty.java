package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.kldtmetadata.types.ModelType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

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
     * (数字模型父分类的ID)对应模型类型的aspect_model_type(aspect_model_type表的aspect_model_type)或‘自定义模型’
     */

    @ApiModelProperty("(数字模型父分类的ID)对应模型类型的aspect_model_type(aspect_model_type表的aspect_model_type)或‘自定义模型’")
    @TableField("aspect_parent_category_id")
    private String aspectParentCategoryId;

    /**
     * (数字模型类型的ID)对应模型类型的id(aspect_model_type表的主键id)
     */

    @ApiModelProperty("(数字模型类型的ID)对应模型类型的id(aspect_model_type表的主键id)")
    @TableField("aspect_category_id")
    private String aspectCategoryId;

    /**
     * (数据模型的ID)对应数字模型的基本信息的id(schema_model_information表的主键id)
     */
    @ApiModelProperty("(数据模型的ID)对应数字模型的基本信息的id(schema_model_information表的主键id)")
    @TableField("data_schema_id")
    private String dataSchemaId;

    /**
     * 类型: 1:自定义 2:模型引用
    */
    
    @ApiModelProperty("对应绑定的模型类型: AspectModel:数字模型; DataSchema:自定义模型")
    @TableField("model_type")
    private ModelType modelType;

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