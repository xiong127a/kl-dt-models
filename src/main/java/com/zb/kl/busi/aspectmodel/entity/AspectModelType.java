package com.zb.kl.busi.aspectmodel.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 自定义模型的树形菜单对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 14:34:00
 */
@Data
@TableName("aspect_model_type")
@Schema(title = "自定义模型的树形菜单对象", description = "自定义模型的树形菜单对象")
public class AspectModelType implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 菜单id
    */
    
    @Schema(description = "菜单id")
    @TableId("id")
    private String id;

    /**
     * 父菜单ID，一级菜单为0
    */
    @JsonIgnore
    @Schema(description = "父菜单ID，一级菜单为0")
    @TableField("parent_id")
    private String parentId;

    /**
     * 预留菜单字段（最外层的模块的树形菜单的id，暂时没有具体表名称）
    */
    @JsonIgnore
    @Schema(description = "预留菜单字段（最外层的模块的树形菜单的id，暂时没有具体表名称）")
    @TableField("digital_model")
    private String digitalModel;

    @Schema(description = "编码")
    private Long code;

    /**
     * 菜单名称
    */
    
    @Schema(description = "菜单名称")
    @TableField("name")
    private String name;

    /**
     * 菜单URL
    */
    @JsonIgnore
    @Schema(description = "菜单URL")
    @TableField("url")
    private String url;

    /**
     * 菜单图标
    */
    @JsonIgnore
    @Schema(description = "菜单图标")
    @TableField("icon")
    private String icon;

    /**
     * 顺序
    */
    @Schema(description = "顺序")
    @TableField("order_num")
    private Integer orderNum;

    /**
     * 创建时间
    */
    @JsonIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
    @JsonIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 创建者的id
    */
    @JsonIgnore
    @Schema(description = "创建者的id")
    @TableField("create_user_id")
    private String createUserId;

    /**
     * 更新者的id
    */
    @JsonIgnore
    @Schema(description = "更新者的id")
    @TableField("update_user_id")
    private String updateUserId;

    /**
     * 描述
    */
    @Schema(description = "描述")
    @TableField("description")
    private String description;

    /**
     * 模块: 1:自定义模型分类 2:其他
    */
    @JsonIgnore
    @Schema(description = "模块: 1:自定义模型分类 2:其他")
    @TableField("model")
    private String model;

    /**
     * 状态，预留字段
    */
    @JsonIgnore
    @Schema(description = "状态，预留字段")
    @TableField("tree_state")
    private String treeState;


    @Schema(description = "数字模型类型：时空模型 、几何模型、地理模型、气象模型、AI模型、LLM模型")
    @TableField("aspect_model_type")
    private String aspectModelType;

}