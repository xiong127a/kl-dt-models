package com.zb.kl.busi.digitaltwin.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 自定义模型中的模型定义表对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-23 10:58:16
 */
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("digital_twin_service_info")
@ApiModel(value = "自定义模型中的模型定义表对象", description = "自定义模型中的模型定义表对象")
public class DigitalTwinServiceInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @ApiModelProperty("主键id")
    @TableId("id")
    private String id;

    /**
     * 服务表的主键id(digital_twin_service表的id)
    */
    
    @ApiModelProperty("服务表的主键id(digital_twin_service表的id)")
    @TableField("dts_id")
    private String dtsId;

    /**
     * 参数名称
    */
    
    @ApiModelProperty("参数名称")
    @TableField("name")
    private String name;

    /**
     * 参数说明
    */
    
    @ApiModelProperty("参数说明")
    @TableField("description")
    private String description;

    /**
     * 对应模型字段
    */
    
    @ApiModelProperty("对应模型字段")
    @TableField("model_field_name")
    private String modelFieldName;

    /**
     * 对应模型字段类型
    */
    
    @ApiModelProperty("对应模型字段类型")
    @TableField("model_field_typemodel_field_type")
    private String modelFieldTypemodelFieldType;

    /**
     * 参数与字段关系
    */
    
    @ApiModelProperty("参数与字段关系")
    @TableField("param_field_relation")
    private String paramFieldRelation;

    /**
     * 创建时间
    */
    @JsonIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
    @JsonIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;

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
     * 示例
    */
    
    @ApiModelProperty("示例")
    @TableField("example_data")
    private String exampleData;

    /**
     * 请求参数类型: params:请求参数 headers:请求头 body:请求体
    */
    
    @ApiModelProperty("请求参数类型: params:请求参数 headers:请求头 body:请求体")
    @TableField("request_type")
    private String requestType;

    /**
     * 类型: 1:自定义模型 2:孪生体服务
    */
    
    @ApiModelProperty("类型: 1:自定义模型 2:孪生体服务")
    @TableField("model")
    private String model;

    /**
     * 备注
    */
    
    @ApiModelProperty("备注")
    @TableField("remark")
    private String remark;


}