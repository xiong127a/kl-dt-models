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
 * 模型标签（别名）对象
 * </p>
 *
 * @author qianyue
 * @since 2024-11-26 17:29:33
 */
@Data
@TableName("model_tag")
@Schema(title = "模型标签（别名）", description = "模型标签（别名）")
public class ModelTag implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 标签id，主键
    */
    
    @Schema(description = "标签id，主键")
    @TableId("id")
    private String id;

    /**
     * 名字
    */
    
    @Schema(description = "名字")
    @TableField("name")
    private String name;

    /**
     * 编码
    */
    
    @Schema(description = "编码")
    @TableField("code")
    private String code;

    /**
     * 描述
    */
    
    @Schema(description = "描述")
    @TableField("description")
    private String description;

    /**
     * 模型id（关联model_information表id）
    */
    
    @Schema(description = "模型id（关联model_information表id）")
    @TableField("model_id")
    private String modelId;

    /**
     * 逻辑删除状态 1：未删除；2：已删除
    */
    
    @Schema(description = "逻辑删除状态 0：未删除；1：已删除")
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