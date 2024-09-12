package com.zb.kl.busi.aspectmodel.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.*;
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
@ApiModel(value = "自定义模型的树形菜单对象", description = "自定义模型的树形菜单对象")
public class AspectModelType implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 菜单id
    */
    
    @ApiModelProperty("菜单id")
    @TableId("id")
    private String id;

    /**
     * 父菜单ID，一级菜单为0
    */
    @JsonIgnore
    @ApiModelProperty("父菜单ID，一级菜单为0")
    @TableField("parent_id")
    private String parentId;

    /**
     * 预留菜单字段（最外层的模块的树形菜单的id，暂时没有具体表名称）
    */
    @JsonIgnore
    @ApiModelProperty("预留菜单字段（最外层的模块的树形菜单的id，暂时没有具体表名称）")
    @TableField("digital_model")
    private String digitalModel;

    @ApiModelProperty("编码")
    private Long code;

    /**
     * 菜单名称
    */
    
    @ApiModelProperty("菜单名称")
    @TableField("name")
    private String name;

    /**
     * 菜单URL
    */
    @JsonIgnore
    @ApiModelProperty("菜单URL")
    @TableField("url")
    private String url;

    /**
     * 菜单图标
    */
    @JsonIgnore
    @ApiModelProperty("菜单图标")
    @TableField("icon")
    private String icon;

    /**
     * 顺序
    */
    @ApiModelProperty("顺序")
    @TableField("order_num")
    private Integer orderNum;

    /**
     * 创建时间
    */
    @JsonIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
    @JsonIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 创建者的id
    */
    @JsonIgnore
    @ApiModelProperty("创建者的id")
    @TableField("create_user_id")
    private String createUserId;

    /**
     * 更新者的id
    */
    @JsonIgnore
    @ApiModelProperty("更新者的id")
    @TableField("update_user_id")
    private String updateUserId;

    /**
     * 描述
    */
    @ApiModelProperty("描述")
    @TableField("description")
    private String description;

    /**
     * 模块: 1:自定义模型分类 2:其他
    */
    @JsonIgnore
    @ApiModelProperty("模块: 1:自定义模型分类 2:其他")
    @TableField("model")
    private String model;

    /**
     * 状态，预留字段
    */
    @JsonIgnore
    @ApiModelProperty("状态，预留字段")
    @TableField("tree_state")
    private String treeState;


    @ApiModelProperty("数字模型类型：1(时空模型) 、2(几何模型)、3(地理模型)、4(气象模型)")
    @TableField("aspect_model_type")
    private String aspectModelType;


}