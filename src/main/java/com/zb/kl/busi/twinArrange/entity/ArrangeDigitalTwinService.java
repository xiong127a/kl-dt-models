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
 * 孪生体编排服务表对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:39:59
 */
@Data
@TableName("arrange_digital_twin_service")
@ApiModel(value = "孪生体编排服务表对象", description = "孪生体编排服务表对象")
public class ArrangeDigitalTwinService implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @ApiModelProperty("主键id")
    @TableId("id")
    private String id;

    /**
     * 基本信息的id(aspect_model_information表的主键id)
    */
    
    @ApiModelProperty("基本信息的id(aspect_model_information表的主键id)")
    @TableField("ami_id")
    private String amiId;

    /**
     * 孪生体的id(digital_twin_manage_menu的id)
    */
    
    @ApiModelProperty("孪生体的id(digital_twin_manage_menu的id)")
    @TableField("twin_id")
    private String twinId;

    /**
     * 名称
    */
    
    @ApiModelProperty("名称")
    @TableField("name")
    private String name;

    /**
     * 请求地址的前缀(例如:http://10.11.3.14/kl-special/specialDisposition/)
    */
    
    @ApiModelProperty("请求地址的前缀(例如:http://10.11.3.14/kl-special/specialDisposition/)")
    @TableField("url_prefix")
    private String urlPrefix;

    /**
     * 显示名称
    */
    
    @ApiModelProperty("显示名称")
    @TableField("show_name")
    private String showName;

    /**
     * 服务描述
    */
    
    @ApiModelProperty("服务描述")
    @TableField("description")
    private String description;

    /**
     * 响应类型
    */
    
    @ApiModelProperty("响应类型")
    @TableField("response_type")
    private String responseType;

    /**
     * 响应描述
    */
    
    @ApiModelProperty("响应描述")
    @TableField("response_describe")
    private String responseDescribe;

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
     * 接口的请求方法，例如: GET,HEAD,POST,PUT,PATCH,DELETE,OPTIONS,TRACE
    */
    
    @ApiModelProperty("接口的请求方法，例如: GET,HEAD,POST,PUT,PATCH,DELETE,OPTIONS,TRACE")
    @TableField("request_method")
    private String requestMethod;

    /**
     * 类型: 1:自定义模型 2:孪生体服务 3:其他
    */
    
    @ApiModelProperty("类型: 1:自定义模型 2:孪生体服务 3:其他")
    @TableField("model")
    private String model;


}