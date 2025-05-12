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
 * 关系（孪生体）属性对象
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:26:26
 */
@Data
@TableName("model_relation_property")
@Schema(title = "关系（孪生体）属性对象", description = "关系（孪生体）属性对象")
public class ModelRelationProperty implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 模型关系（孪生体、数字模型等）属性主键id
    */
    
    @Schema(description = "模型关系（孪生体、数字模型等）属性主键id")
    @TableId("id")
    private String id;

    /**
     * 模型关系id（关联model_relation表id）
    */
    
    @Schema(description = "模型关系id（关联model_relation表id）")
    @TableField("relation_id")
    private String relationId;

    /**
     * 属性名称
    */
    
    @Schema(description = "属性名称")
    @TableField("name")
    private String name;

    /**
     * 属性唯一编码code
    */
    
    @Schema(description = "属性唯一编码code")
    @TableField("code")
    private String code;

    /**
     * 属性描述
    */
    
    @Schema(description = "属性描述")
    @TableField("description")
    private String description;

    /**
     * 数据类型
    */
    @Schema(description = "数据类型")
    @TableField("data_type")
    private String dataType;

    @Schema(description = "默认值")
    @TableField("default_value")
    private String defaultValue;

    /**
     * 序号
    */
    @Schema(description = "序号")
    @TableField("ordinal")
    private String ordinal;

    /**
     * 是否删除（0:否、1:是）
    */
    
    @Schema(description = "是否删除（0:否、1:是）")
    @TableField("deleted")
    private Boolean deleted;

    /**
     * 扩展信息
    */
    
    @Schema(description = "扩展信息（JSON）")
    @TableField("extra_info")
    private String extraInfo;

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