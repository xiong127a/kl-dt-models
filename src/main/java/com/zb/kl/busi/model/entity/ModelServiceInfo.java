package com.zb.kl.busi.model.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.alibaba.fastjson.JSONObject;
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
 * 模型（孪生体、数字模型等）服务参数（输入）对象
 * </p>
 *
 * @author qianyue
 * @since 2024-08-29 14:27:47
 */
@Data
@TableName("model_service_info")
@ApiModel(value = "模型（孪生体、数字模型等）服务参数（输入）对象", description = "模型（孪生体、数字模型等）服务参数（输入）对象")
public class ModelServiceInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @ApiModelProperty("主键id")
    @TableId("id")
    private String id;

    /**
     * 服务表的主键id(twinning_service表的id)
    */
    
    @ApiModelProperty("服务表的主键id(twinning_service表的id)")
    @TableField("service_id")
    private String serviceId;

    /**
     * 参数名称
    */
    
    @ApiModelProperty("参数名称")
    @TableField("name")
    private String name;

    /**
     * 参数唯一编码code
    */
    
    @ApiModelProperty("参数唯一编码code")
    @TableField("code")
    private String code;

    /**
     * 参数描述说明
    */
    
    @ApiModelProperty("参数描述说明")
    @TableField("description")
    private String description;

    /**
     * 参数类型（字段类型）
    */
    
    @ApiModelProperty("参数类型（字段类型）")
    @TableField("data_type")
    private String dataType;

    /**
     * 序号（从0开始）
    */
    
    @ApiModelProperty("序号（从0开始）")
    @TableField("ordinal")
    private Integer ordinal;

    /**
     * 示例
    */
    
    @ApiModelProperty("示例")
    @TableField("example")
    private String example;

    /**
     * 请求参数类型: params:请求参数 headers:请求头 body:请求体
    */
    
    @ApiModelProperty("请求参数类型: params:请求参数 headers:请求头 body:请求体")
    @TableField("request_type")
    private String requestType;

    /**
     * 扩展信息
    */
    
    @ApiModelProperty("扩展信息（JSON）")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 是否删除（0:否  1:是）
    */
    
    @ApiModelProperty("是否删除（0:否  1:是）")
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