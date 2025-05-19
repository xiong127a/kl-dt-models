package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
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

    @Schema(description = "主键唯一id")
    @TableId("id")
    private String id;

    /**
     * 事件名称
     */

    @Schema(description = "名称")
    @TableField("name")
    private String name;

    /**
     * 事件唯一code
     */

    @Schema(description = "唯一code")
    @TableField("code")
    private String code;

    /**
     * 描述
     */

    @Schema(description = "描述")
    @TableField("description")
    private String description;

    /**
     * 模型id（关联model_information的id）
     */

    @Schema(description = "模型id（关联主模型表的id）")
    @TableField("model_id")
    private String modelId;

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

    /**
     * 创建者id
     */

    @Schema(description = "创建者名称")
    @TableField(exist = false)
    private String creatorName;

    /**
     * 更新者id
     */

    @Schema(description = "更新者名称")
    @TableField(exist = false)
    private String updaterName;
}
