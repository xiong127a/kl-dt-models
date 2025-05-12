package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 模型（孪生体模型）配置对象
 * </p>
 *
 * @author qianyue
 * @since 2025-03-23 16:51:07
 */
@Data
@TableName("model_configuration")
@Schema(title = "模型（孪生体模型）配置对象", description = "模型（孪生体模型）配置对象")
public class ModelConfiguration extends ModelBaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 配置类型（single:单、multiple:多）
    */
    
    @Schema(description = "配置类型（false:单、true:多）")
    @TableField("multi_row")
    private Boolean multiRow;

    /**
     * 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
    */
    
    @Schema(description = "来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）")
    @TableField("source_type")
    private String sourceType;

    /**
     * 来源模型code（关联model_information表code），可能会有内置模型code
    */
    
    @Schema(description = "来源模型code（关联model_information表code），可能会有内置模型code")
    @TableField("source_code")
    private String sourceCode;


}