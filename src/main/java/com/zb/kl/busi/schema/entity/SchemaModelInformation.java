package com.zb.kl.busi.schema.entity;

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
     * 模型分类(来源于aspect_model_type表的id字段)
    */
    
    @ApiModelProperty("模型分类(来源于aspect_model_type表的id字段)")
    @TableField("model_type_id")
    private String modelTypeId;

    /**
     * 模型描述
    */
    
    @ApiModelProperty("模型描述")
    @TableField("description")
    private String description;

    /**
     * 模型类型：AspectModel(数字模型) DigitalTwin(孪生体模型)
    */
    
    @ApiModelProperty("模型类型：AspectModel(数字模型) DigitalTwin(孪生体模型)")
    @TableField("model_type")
    private String modelType;

    /**
     * 类别:几何模型、算法模型、数据模型等
    */
    
    @ApiModelProperty("类别:几何模型、算法模型、数据模型等")
    @TableField("category")
    private String category;

    /**
     * 版本号，后期需要更新到该字段
    */
    
    @ApiModelProperty("版本号，后期需要更新到该字段")
    @TableField("version")
    private String version;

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
     * 最后修改时间
    */
    
    @ApiModelProperty("最后修改时间")
    @TableField("last_modified_timestamp")
    private Long lastModifiedTimestamp;

    /**
     * 创建者的id
    */
    
    @ApiModelProperty("创建者的id")
    @TableField("create_user_id")
    private String createUserId;

    /**
     * 更新者的id
    */
    
    @ApiModelProperty("更新者的id")
    @TableField("update_user_id")
    private String updateUserId;

    /**
     * 数字系统code(事件源code)
    */
    
    @ApiModelProperty("数字系统code(事件源code)")
    @TableField("digital_system_code")
    private String digitalSystemCode;

    /**
     * 数字系统类型
    */
    
    @ApiModelProperty("数字系统类型")
    @TableField("aspect_model_type")
    private String aspectModelType;

    /**
     * 显示名称
    */
    
    @ApiModelProperty("显示名称")
    @TableField("show_name")
    private String showName;


}