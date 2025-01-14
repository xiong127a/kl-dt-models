package com.zb.kl.busi.schema.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zb.kl.kldtmetadata.types.ModelType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 自定义模型列表对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:22:05
 */
@Data
@TableName("schema_model_information")
@ApiModel(value = "自定义模型列表对象", description = "自定义模型列表对象")
public class SchemaModelInformation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @ApiModelProperty("主键id")
    @TableId("id")
    private String id;

    /**
     * 编码
    */
    
    @ApiModelProperty("编码")
    @TableField("code")
    private String code;

    /**
     * 名称
    */
    
    @ApiModelProperty("名称")
    @TableField("name")
    private String name;

    /**
     * 模型描述
    */
    
    @ApiModelProperty("模型描述")
    @TableField("description")
    private String description;

    /**
     * 模型类型：AspectModel(数字模型); DigitalTwin(孪生体模型); DataSchema(数据模型)
    */
    
    @ApiModelProperty("模型类型：AspectModel(数字模型); DigitalTwin(孪生体模型); DataSchema(数据模型)")
    @TableField("model_type")
    private ModelType modelType = ModelType.AspectModel;

    /**
     * 分类id（对应aspect_model_type表id）
     */

    @ApiModelProperty("分类id（对应aspect_model_type表id）")
    @TableField("category_id")
    private String categoryId;

    /**
     * 是否私有
     */

    @ApiModelProperty("是否私有, true:私有；false:公共")
    @TableField("personal")
    private Boolean personal;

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

}