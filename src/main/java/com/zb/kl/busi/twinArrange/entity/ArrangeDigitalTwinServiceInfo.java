package com.zb.kl.busi.twinArrange.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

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
    
    @ApiModelProperty("服务表的主键id(arrange_digital_twin_service表的id)")
    @TableField("service_id")
    private String serviceId;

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
     * 数据类型
    */
    
    @ApiModelProperty("数据类型")
    @TableField("data_type")
    private String dataType;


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

    /**
     * 额外信息
     */
    @ApiModelProperty("额外信息")
    @TableField("extra_info")
    private String extraInfo;


    /**
     * 额外信息JSON
     */
    @ApiModelProperty("额外信息JSON")
    @TableField(exist = false)
    private JSONObject extraInfos;

    /**
     * 能力中心id
     */
    @ApiModelProperty("能力中心id")
    @TableField("ability_id")
    private String abilityId;

//    /**
//     * 能力中心id
//     */
//    @ApiModelProperty("能力中心id")
//    @TableField(exist = false)
//    private String defaultValue;
//
//    /**
//     * 能力中心id
//     */
//    @ApiModelProperty("能力中心id")
//    @TableField(exist = false)
//    private Boolean request;


}