package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 模型（孪生体）订阅支撑对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-26 17:27:49
 */
@Data
@TableName("model_subscription_support")
@Schema(title = "模型（孪生体）订阅支撑对象", description = "模型（孪生体）订阅支撑对象")
public class ModelSubscriptionSupport implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键唯一id
    */
    
    @Schema(description = "主键唯一id")
    @TableId("id")
    private String id;

    /**
     * 孪生体模型支撑id（关联twinning_information_support表id）
    */
    
    @Schema(description = "孪生体模型支撑id（关联twinning_information_support表id）")
    @TableField("support_id")
    private String supportId;

    /**
     * 孪生体模型定义id（关联twinning_information表id）
    */
    
    @Schema(description = "孪生体模型定义id（关联twinning_information表id）")
    @TableField("model_id")
    private String modelId;

    /**
     * 订阅id（关联twinning_subscription表id）
    */
    
    @Schema(description = "订阅id（关联twinning_subscription表id）")
    @TableField("subscription_id")
    private String subscriptionId;

    /**
     * 能力中心编码code
    */
    
    @Schema(description = "能力中心编码code")
    @TableField("ability_code")
    private String abilityCode;

    /**
     * 能力中心名称
    */
    
    @Schema(description = "能力中心名称")
    @TableField("ability_name")
    private String abilityName;

    /**
     * 归属于（1:管理中心，2:能力中心）
    */
    
    @Schema(description = "归属于（1:管理中心，2:能力中心）")
    @TableField("home")
    private String home;

    /**
     * 是否删除（0:否，1:是）
    */
    
    @Schema(description = "是否删除（0:否，1:是）")
    @TableField("deleted")
    private Boolean deleted;

    /**
     * 创建者id
    */
    
    @Schema(description = "创建者id")
    @TableField("creator_id")
    private String creatorId;

    /**
     * 更新者id
    */
    
    @Schema(description = "更新者id")
    @TableField("updater_id")
    private String updaterId;

    /**
     * 创建时间
    */
    
    @Schema(description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
    */
    
    @Schema(description = "更新时间")
    @TableField("update_time")
    private LocalDateTime updateTime;


}