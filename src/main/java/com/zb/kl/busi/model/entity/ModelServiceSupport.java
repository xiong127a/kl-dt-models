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
 * 模型（孪生体、数字模型等）服务支撑表对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-20 16:11:28
 */
@Data
@TableName("model_service_support")
@ApiModel(value = "模型（孪生体、数字模型等）服务支撑表对象", description = "模型（孪生体、数字模型等）服务支撑表对象")
public class ModelServiceSupport implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键唯一id
    */
    
    @ApiModelProperty("主键唯一id")
    @TableId("id")
    private String id;

    /**
     * 孪生体支撑id（关联twinning_information_support表主键id）
    */
    
    @ApiModelProperty("孪生体支撑id（关联twinning_information_support表主键id）")
    @TableField("support_id")
    private String supportId;

    /**
     * 模型（孪生体模型、数字模型等）定义id（关联model_information表id）
    */
    
    @ApiModelProperty("模型（孪生体模型、数字模型等）定义id（关联model_information表id）")
    @TableField("twinning_id")
    private String twinningId;

    /**
     * 服务id（关联model_service表id）
    */
    
    @ApiModelProperty("服务id（关联model_service表id）")
    @TableField("service_id")
    private String serviceId;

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