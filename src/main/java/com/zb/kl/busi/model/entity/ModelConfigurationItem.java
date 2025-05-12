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
 * 模型（孪生体模型）配置项对象
 * </p>
 *
 * @author qianyue
 * @since 2025-03-23 16:53:05
 */
@Data
@TableName("model_configuration_item")
@Schema(title = "模型（孪生体模型）配置项对象", description = "模型（孪生体模型）配置项对象")
public class ModelConfigurationItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @Schema(description = "主键id")
    @TableId("id")
    private String id;

    /**
     * 编码
    */
    
    @Schema(description = "编码")
    @TableField("code")
    private String code;

    /**
     * 名称
    */
    
    @Schema(description = "名称")
    @TableField("name")
    private String name;

    /**
     * 描述
    */
    
    @Schema(description = "描述")
    @TableField("description")
    private String description;

    /**
     * 外键id（model_configuration表id）
    */
    
    @Schema(description = "外键id（model_configuration表id）")
    @TableField("fid")
    private String fid;

    /**
     * 数据类型
    */
    
    @Schema(description = "数据类型")
    @TableField("data_type")
    private String dataType;

    /**
     * 扩展信息（JSON）
    */
    
    @Schema(description = "扩展信息（JSON）")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 序号
    */
    
    @Schema(description = "序号")
    @TableField("ordinal")
    private Integer ordinal;

    /**
     * 是否删除
    */
    
    @Schema(description = "是否删除")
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