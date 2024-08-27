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
 * 模型（孪生体、数字模型）表对象
 * </p>
 *
 * @author qianyue
 * @since 2024-08-26 11:15:32
 */
@Data
@TableName("model_information")
@ApiModel(value = "模型（孪生体、数字模型）表对象", description = "模型（孪生体、数字模型）表对象")
public class ModelInformation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 菜单id
    */
    
    @ApiModelProperty("菜单id")
    @TableId("id")
    private String id;

    /**
     * 菜单名称
    */
    
    @ApiModelProperty("菜单名称")
    @TableField("name")
    private String name;

    /**
     * 编码
    */
    
    @ApiModelProperty("编码")
    @TableField("code")
    private String code;

    /**
     * 备注(孪生体描述)
    */
    
    @ApiModelProperty("备注(孪生体描述)")
    @TableField("description")
    private String description;

    /**
     * 孪生体的父菜单ID，一级菜单为-1
    */
    
    @ApiModelProperty("孪生体的父菜单ID，一级菜单为-1")
    @TableField("parent_id")
    private String parentId;

    /**
     * URL
    */
    
    @ApiModelProperty("URL")
    @TableField("url")
    private String url;

    /**
     * 发布撤回状态: 1:未发布 2:已撤回 3:已发布 4:待更新
    */
    
    @ApiModelProperty("发布撤回状态: 1:未发布 2:已撤回 3:已发布 4:待更新")
    @TableField("status")
    private String status;

    /**
     * 图标
    */
    
    @ApiModelProperty("图标")
    @TableField("icon")
    private String icon;

    /**
     * 顺序
    */
    
    @ApiModelProperty("顺序")
    @TableField("ordinal")
    private Integer ordinal;

    /**
     * 模型类型：AspectModel(数字模型) DigitalTwin(孪生体模型)
    */
    
    @ApiModelProperty("模型类型：AspectModel(数字模型) DigitalTwin(孪生体模型)")
    @TableField("model_type")
    private String modelType;

    /**
     * 来源类型:UserDef
    */
    
    @ApiModelProperty("来源类型:UserDef")
    @TableField("origin_type")
    private String originType;

    /**
     * 版本号，后期需要更新到该字段
    */
    
    @ApiModelProperty("版本号，后期需要更新到该字段")
    @TableField("version")
    private String version;

    /**
     * 最后修改时间
    */
    
    @ApiModelProperty("最后修改时间")
    @TableField("last_modified_timestamp")
    private Date lastModifiedTimestamp;

    /**
     * 逻辑删除状态 1：未删除；2：已删除
    */
    
    @ApiModelProperty("逻辑删除状态 0：未删除；1：已删除")
    @TableField("deleted")
    private Boolean deleted;

    /**
     * 创建者的id
    */
    
    @ApiModelProperty("创建者的id")
    @TableField("creator_id")
    private String creatorId;

    /**
     * 更新者的id
    */
    
    @ApiModelProperty("更新者的id")
    @TableField("updater_id")
    private String updaterId;

    /**
     * 创建时间
    */
    
    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
    
    @ApiModelProperty("修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;


}