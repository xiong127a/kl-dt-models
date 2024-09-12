package com.zb.kl.busi.aspectmodel.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zb.kl.util.StringSerializer;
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
 * @author hhw
 * @since 2024-01-17 17:16:28
 */
@Data
@TableName("aspect_model_information")
@ApiModel(value = "自定义模型列表对象", description = "自定义模型列表对象")
public class AspectModelInformation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @ApiModelProperty("主键id")
    @TableId("id")
    private String id;

    /**
     * 名称
    */
    
    @ApiModelProperty("名称")
    @TableField("name")
    private String name;

    /**
     * 显示名称
    */
    
    @ApiModelProperty("编码")
    @TableField("code")
    private String code;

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

//    @JsonSerialize(using = StringSerializer.PublishOrRevocationSerializer.class)
    @ApiModelProperty("发布撤回状态: 1:未发布 2:已撤回 3:已发布 4:待更新")
    @TableField("model_state")
    private String modelState;

    /**
     * 模型类型：AspectModel(数字模型) DigitalTwin(孪生体模型)
    */
    @JsonIgnore
    @ApiModelProperty("模型类型：AspectModel(数字模型) DigitalTwin(孪生体模型)")
    @TableField("model_type")
    private String modelType;


    @ApiModelProperty("数字模型类型：1(时空模型) 、2(几何模型)、3(地理模型)、4(气象模型)")
    @TableField("aspect_model_type")
    private String aspectModelType;

    /**
     * 来源类型:UserDef
    */
    @JsonIgnore
    @ApiModelProperty("来源类型:UserDef")
    @TableField("origin_type")
    private String originType;

    /**
     * 类别:几何模型、算法模型、数据模型等
    */
    @JsonIgnore
    @ApiModelProperty("类别:几何模型、算法模型、数据模型等")
    @TableField("category")
    private String category;

    /**
     * 版本号，后期需要更新到该字段
    */
    @JsonIgnore
    @ApiModelProperty("版本号，后期需要更新到该字段")
    @TableField("version")
    private String version;

    /**
     * 创建时间
    */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 最后修改时间
    */
    @JsonIgnore
    @ApiModelProperty("最后修改时间")
    @TableField("last_modified_timestamp")
    private Long lastModifiedTimestamp;

    /**
     * 创建者的id
    */
    @JsonIgnore
    @ApiModelProperty("创建者的id")
    @TableField("create_user_id")
    private String createUserId;

    /**
     * 更新者的id
    */
    @JsonIgnore
    @ApiModelProperty("更新者的id")
    @TableField("update_user_id")
    private String updateUserId;

    /**
     * 数字系统code
    */
    @ApiModelProperty("数字系统code")
    @TableField("digital_system_code")
    private String digitalSystemCode;


    @TableField(exist = false)
    @ApiModelProperty("模型分类")
    private String modelName;


    @TableField(exist = false)
    @ApiModelProperty("数字系统名称")
    private String sourceName;

    @ApiModelProperty("模型数量")
    @TableField(exist = false)
    private Long modelNumber;
}