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
public class ModelProperty implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 模型属性id
    */
    
    @ApiModelProperty("模型属性id")
    @TableId("id")
    private String id;

    /**
     * 名称、关系名称
    */
    
    @ApiModelProperty("名称、关系名称")
    @TableField("name")
    private String name;

    /**
     * 编码
    */
    
    @ApiModelProperty("编码")
    @TableField("code")
    private String code;

    /**
     * 属性描述(描述信息)
    */
    
    @ApiModelProperty("属性描述(描述信息)")
    @TableField("description")
    private String description;

    /**
     * 所属孪生体(model_information表的id)
    */
    
    @ApiModelProperty("所属孪生体(model_information表的id)")
    @TableField("model_id")
    private String modelId;

    /**
     * (数字模型的ID)对应模型的基本信息的id(aspect_model_information表的主键id)
    */
    
    @ApiModelProperty("(数字模型的ID)对应模型的基本信息的id(aspect_model_information表的主键id)")
    @TableField("aspect_id")
    private String aspectId;

    /**
     * (数据模型的ID)对应数字模型的基本信息的id(schema_model_information表的主键id)
     */
    @ApiModelProperty("(数据模型的ID)对应数字模型的基本信息的id(schema_model_information表的主键id)")
    @TableField("data_schema_id")
    private String dataSchemaId;

    @ApiModelProperty("来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）")
    @TableField("source_type")
    private String sourceType;

    @ApiModelProperty("来源模型code（关联model_information表code），可能会有内置code")
    @TableField("source_code")
    private String sourceCode;

    /**
     * 类型: 1:自定义 2:模型引用
    */
    
    @ApiModelProperty("对应绑定的模型类型: AspectModel:数字模型; DataSchema:自定义模型")
    @TableField("model_type")
    private ModelType modelType = ModelType.DataSchema;

    /**
     * 其它附加信息，暂时不用
    */
    
    @ApiModelProperty("其它附加信息，暂时不用")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 逻辑删除状态 1：未删除；2：已删除
    */
    
    @ApiModelProperty("逻辑删除状态 1：未删除；2：已删除")
    @TableField("deleted")
    private Boolean deleted;

    /**
     * 创建者的id
    */
    
    @ApiModelProperty("创建者的id")
    @TableField("creator_id")
    private String creatorId;

    /**
     * 更新者的id
    */
    
    @ApiModelProperty("更新者的id")
    @TableField("updater_id")
    private String updaterId;

    /**
     * 创建时间
    */
    
    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
    
    @ApiModelProperty("修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;


}