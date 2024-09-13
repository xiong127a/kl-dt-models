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
 * 模型（孪生体模型）事件参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:07:33
 */
@Data
@TableName("model_event_param")
@ApiModel(value = "模型（孪生体模型）事件参数对象", description = "模型（孪生体模型）事件参数对象")
public class ModelEventParam implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键唯一id
    */
    
    @ApiModelProperty("主键唯一id")
    @TableId("id")
    private String id;

    /**
     * 事件id（关联model_event表id）
    */
    
    @ApiModelProperty("事件id（关联model_event表id）")
    @TableField("event_id")
    private String eventId;

    /**
     * 参数名称
    */
    
    @ApiModelProperty("参数名称")
    @TableField("name")
    private String name;

    /**
     * 参数编码
    */
    
    @ApiModelProperty("参数编码")
    @TableField("code")
    private String code;

    /**
     * 参数描述
    */
    
    @ApiModelProperty("参数描述")
    @TableField("description")
    private String description;

    /**
     * 数据（参数）类型
    */
    
    @ApiModelProperty("数据（参数）类型")
    @TableField("data_type")
    private String dataType;

    /**
     * 序数
    */
    
    @ApiModelProperty("序数")
    @TableField("ordinal")
    private Integer ordinal;

    /**
     * 扩展信息
     */

    @ApiModelProperty("扩展信息")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 是否删除 （0:否 1:是）
     */

    @ApiModelProperty("是否删除 （0:否 1:是）")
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