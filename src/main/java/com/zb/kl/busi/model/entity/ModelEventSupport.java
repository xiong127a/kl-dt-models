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
 * 模型（孪生体）事件支撑对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-26 16:48:13
 */
@Data
@TableName("model_event_support")
@ApiModel(value = "模型（孪生体）事件支撑对象", description = "模型（孪生体）事件支撑对象")
public class ModelEventSupport implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键唯一id
    */
    
    @ApiModelProperty("主键唯一id")
    @TableId("id")
    private String id;

    /**
     * 孪生体模型支撑id（关联model_information_support表id）
    */
    
    @ApiModelProperty("孪生体模型支撑id（关联model_information_support表id）")
    @TableField("support_id")
    private String supportId;

    /**
     * 模型（孪生体模型、数字模型等）定义id（关联model_information表id）
    */
    
    @ApiModelProperty("模型（孪生体模型、数字模型等）定义id（关联model_information表id）")
    @TableField("model_id")
    private String modelId;

    /**
     * 事件id（关联model_event表id）
    */
    
    @ApiModelProperty("事件id（关联model_event表id）")
    @TableField("event_id")
    private String eventId;

    /**
     * 能力中心code
    */
    
    @ApiModelProperty("能力中心code")
    @TableField("ability_code")
    private String abilityCode;

    /**
     * 能力中心名称
    */
    
    @ApiModelProperty("能力中心名称")
    @TableField("ability_name")
    private String abilityName;

    /**
     * 归属于哪个中心（1:管理中心，2:能力中心）
    */
    
    @ApiModelProperty("归属于哪个中心（1:管理中心，2:能力中心）")
    @TableField("home")
    private String home;

    /**
     * 是否删除（0:否，1:是）
    */
    
    @ApiModelProperty("是否删除（0:否，1:是）")
    @TableField("deleted")
    private Boolean deleted;

    /**
     * 创建者id
    */
    
    @ApiModelProperty("创建者id")
    @TableField("creator_id")
    private String creatorId;

    /**
     * 更新者id
    */
    
    @ApiModelProperty("更新者id")
    @TableField("updater_id")
    private String updaterId;

    /**
     * 创建时间
    */
    
    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
    */
    
    @ApiModelProperty("更新时间")
    @TableField("update_time")
    private LocalDateTime updateTime;


}