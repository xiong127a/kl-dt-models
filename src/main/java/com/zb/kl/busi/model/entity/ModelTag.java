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
 * 模型标签（别名）对象
 * </p>
 *
 * @author qianyue
 * @since 2024-11-26 17:29:33
 */
@Data
@TableName("model_tag")
@ApiModel(value = "模型标签（别名）", description = "模型标签（别名）")
public class ModelTag implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 标签id，主键
    */
    
    @ApiModelProperty("标签id，主键")
    @TableId("id")
    private String id;

    /**
     * 名字
    */
    
    @ApiModelProperty("名字")
    @TableField("name")
    private String name;

    /**
     * 编码
    */
    
    @ApiModelProperty("编码")
    @TableField("code")
    private String code;

    /**
     * 描述
    */
    
    @ApiModelProperty("描述")
    @TableField("description")
    private String description;

    /**
     * 模型id（关联model_information表id）
    */
    
    @ApiModelProperty("模型id（关联model_information表id）")
    @TableField("model_id")
    private String modelId;

    /**
     * 逻辑删除状态 1：未删除；2：已删除
    */
    
    @ApiModelProperty("逻辑删除状态 1：未删除；2：已删除")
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