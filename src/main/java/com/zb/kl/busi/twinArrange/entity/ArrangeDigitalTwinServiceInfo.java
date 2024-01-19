package com.zb.kl.busi.twinArrange.entity;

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
 * 孪生体编排服务详情表对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:41:04
 */
@Data
@TableName("arrange_digital_twin_service_info")
@ApiModel(value = "孪生体编排服务详情表对象", description = "孪生体编排服务详情表对象")
public class ArrangeDigitalTwinServiceInfo implements Serializable {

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
    @TableField("create_user_id")
    private String createUserId;

    /**
     * 更新者的id
    */
    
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