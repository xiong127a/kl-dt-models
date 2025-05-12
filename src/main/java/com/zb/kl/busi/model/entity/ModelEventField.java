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
 * 模型（孪生体模型）事件字段对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:07:33
 */
@Data
@TableName("model_event_field")
@Schema(title = "模型（孪生体模型）事件字段对象", description = "模型（孪生体模型）事件字段对象")
public class ModelEventField implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键唯一id
    */
    
    @Schema(description = "主键唯一id")
    @TableId("id")
    private String id;

    /**
     * 事件id（关联model_event表id）
    */
    
    @Schema(description = "事件id（关联model_event表id）")
    @TableField("event_id")
    private String eventId;

    /**
     * 参数名称
    */
    
    @Schema(description = "参数名称")
    @TableField("name")
    private String name;

    /**
     * 参数编码
    */
    
    @Schema(description = "参数编码")
    @TableField("code")
    private String code;

    /**
     * 参数描述
    */
    
    @Schema(description = "参数描述")
    @TableField("description")
    private String description;

    /**
     * 数据（参数）类型
    */
    
    @Schema(description = "数据（参数）类型")
    @TableField("data_type")
    private String dataType;

    /**
     * 序数
    */
    
    @Schema(description = "序数")
    @TableField("ordinal")
    private Integer ordinal;

    /**
     * 扩展信息
     */

    @Schema(description = "扩展信息（JSON）")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 是否删除 （0:否 1:是）
     */

    @Schema(description = "是否删除 （0:否 1:是）")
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