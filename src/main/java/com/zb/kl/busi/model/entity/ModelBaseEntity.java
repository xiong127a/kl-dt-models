package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * .
 *
 * @author qianyue
 * @since 2024-10-11
 */
@Data
public class ModelBaseEntity implements Serializable {

    /**
     * 主键唯一id
     */

    @ApiModelProperty("主键唯一id")
    @TableId("id")
    private String id;

    /**
     * 事件名称
     */

    @ApiModelProperty("名称")
    @TableField("name")
    private String name;

    /**
     * 事件唯一code
     */

    @ApiModelProperty("唯一code")
    @TableField("code")
    private String code;

    /**
     * 描述
     */

    @ApiModelProperty("描述")
    @TableField("description")
    private String description;

    /**
     * 模型id（关联model_information的id）
     */

    @ApiModelProperty("模型id（关联model_information的id）")
    @TableField("model_id")
    private String modelId;

    /**
     * 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     */

    @ApiModelProperty("来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）")
    @TableField("source_type")
    private String sourceType;

    /**
     * 来源模型id（关联model_information表id），可能会有内置模型id
     */

    @ApiModelProperty("来源模型code（关联model_information表code），可能会有内置模型code")
    @TableField("source_code")
    private String sourceCode;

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

    /**
     * 创建者id
     */

    @ApiModelProperty("创建者名称")
    @TableField(exist = false)
    private String creatorName;

    /**
     * 更新者id
     */

    @ApiModelProperty("更新者名称")
    @TableField(exist = false)
    private String updaterName;
}
