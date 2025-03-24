package com.zb.kl.busi.model.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.*;
import java.io.Serializable;
import java.time.LocalDateTime;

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
@ApiModel(value = "模型（孪生体模型）配置对象", description = "模型（孪生体模型）配置对象")
public class ModelConfiguration extends ModelBaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 配置类型（single:单、multiple:多）
    */
    
    @ApiModelProperty("配置类型（false:单、true:多）")
    @TableField("multi_row")
    private Boolean multiRow;

    /**
     * 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
    */
    
    @ApiModelProperty("来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）")
    @TableField("source_type")
    private String sourceType;

    /**
     * 来源模型code（关联model_information表code），可能会有内置模型code
    */
    
    @ApiModelProperty("来源模型code（关联model_information表code），可能会有内置模型code")
    @TableField("source_code")
    private String sourceCode;


}