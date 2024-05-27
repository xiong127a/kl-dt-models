package com.zb.kl.busi.digitaltwin.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zb.kl.util.StringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 孪生体管理的树形菜单对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 14:44:23
 */
@Data
@TableName("digital_twin_manage_menu")
@ApiModel(value = "孪生体管理的树形菜单对象", description = "孪生体管理的树形菜单对象")
public class DigitalTwinManageMenu implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 菜单id
    */
    
    @ApiModelProperty("菜单id")
    @TableId("id")
    private String id;

    /**
     * 孪生体的父菜单ID，一级菜单为-1
    */
    
    @ApiModelProperty("上位孪生体的id，即父菜单的主键id")
    @TableField("parent_id")
    private String parentId;

    @TableField(exist = false)
    @ApiModelProperty("上位孪生体的名称")
    private String parentName;

    /**
     * 菜单名称
    */
    
    @ApiModelProperty("菜单名称")
    @TableField("name")
    private String name;

    /**
     * 显示名称
    */
    
    @ApiModelProperty("显示名称")
    @TableField("show_name")
    private String showName;

    /**
     * 菜单URL
    */
    @JsonIgnore
    @ApiModelProperty("菜单URL")
    @TableField("url")
    private String url;

    /**
     * 发布撤回状态: 1:发布 2:撤回 3:已发布 4:待更新
    */
    @JsonSerialize(using = StringSerializer.PublishOrRevocationSerializer.class)
    @ApiModelProperty("发布撤回状态: 1:未发布 2:已撤回 3:已发布 4:待更新")
    @TableField("twin_state")
    private String twinState;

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
     * 备注(孪生体描述)
    */
    
    @ApiModelProperty("备注(孪生体描述)")
    @TableField("description")
    private String description;

    /**
     * 模型类型：AspectModel(数字模型) DigitalTwin(孪生体模型)
    */
    @JsonIgnore
    @ApiModelProperty("模型类型：AspectModel(数字模型) DigitalTwin(孪生体模型)")
    @TableField("model_type")
    private String modelType;

    /**
     * 来源类型:UserDef
    */
    @JsonIgnore
    @ApiModelProperty("来源类型:UserDef")
    @TableField("origin_type")
    private String originType;

    /**
     * 版本号，后期需要更新到该字段
    */
    @JsonIgnore
    @ApiModelProperty("版本号，后期需要更新到该字段")
    @TableField("version")
    private String version;

    /**
     * 最后修改时间
    */
    @JsonIgnore
    @ApiModelProperty("最后修改时间")
    @TableField("last_modified_timestamp")
    private Long lastModifiedTimestamp;

    /**
     * 创建时间
    */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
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
     * 逻辑删除状态 1：未删除；2：已删除
    */
    @JsonIgnore
    @ApiModelProperty("逻辑删除状态 1：未删除；2：已删除")
    @TableField("delete_flag")
    private String deleteFlag;

    @JsonIgnore
    @TableField(exist = false)
    @ApiModelProperty("操作类型: 1:创建时间 2:修改时间")
    private String createOrUpdateTime;

    @JsonIgnore
    @TableField(exist = false)
    @ApiModelProperty("操作类型: desc:降序 asc:升序")
    private String orderOperate;


}