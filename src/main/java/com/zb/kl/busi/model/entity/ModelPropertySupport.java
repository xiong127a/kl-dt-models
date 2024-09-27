package com.zb.kl.busi.model.entity;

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
 * 模型（孪生体、数字模型等）属性支撑表对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-20 15:44:16
 */
@Data
@TableName("model_property_support")
@ApiModel(value = "模型（孪生体、数字模型等）属性支撑表对象", description = "模型（孪生体、数字模型等）属性支撑表对象")
public class ModelPropertySupport implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键唯一id
    */
    
    @ApiModelProperty("主键唯一id")
    @TableId("id")
    private String id;

    /**
     * 孪生体支撑id（关联twinning_information_support表的主键id）
    */
    
    @ApiModelProperty("孪生体支撑id（关联twinning_information_support表的主键id）")
    @TableField("support_id")
    private String supportId;

    /**
     * 模型（孪生体模型、数字模型等）定义id（关联model_information表id）
    */
    
    @ApiModelProperty("模型（孪生体模型、数字模型等）定义id（关联model_information表id）")
    @TableField("model_id")
    private String modelId;

    /**
     * 属性id（关联model_property表的主键id）
    */
    
    @ApiModelProperty("属性id（关联model_property表的主键id）")
    @TableField("property_id")
    private String propertyId;

    /**
     * 能力中心code（project_code）
    */
    
    @ApiModelProperty("能力中心code（project_code）")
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