package com.zb.kl.busi.table.entity;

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
 * table_model_service_param对象
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:10:07
 */
@Data
@TableName("table_model_service_param")
@ApiModel(value = "table_model_service_param对象", description = "table_model_service_param对象")
public class TableModelServiceParam implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @ApiModelProperty("主键id")
    @TableId("id")
    private String id;

    /**
     * 编码
    */
    
    @ApiModelProperty("编码")
    @TableField("code")
    private String code;

    /**
     * 名称
    */
    
    @ApiModelProperty("名称")
    @TableField("name")
    private String name;

    /**
     * 描述
    */
    
    @ApiModelProperty("描述")
    @TableField("description")
    private String description;

    /**
     * 服务id（对应table_model_service表id）
     */

    @ApiModelProperty("服务id（对应table_model_service表id）")
    @TableField("service_id")
    private String serviceId;

    /**
     * 数据类型
    */
    
    @ApiModelProperty("数据类型")
    @TableField("data_type")
    private String dataType;

    /**
     * 顺序
    */
    
    @ApiModelProperty("顺序")
    @TableField("ordinal")
    private Integer ordinal;

    /**
     * 扩展信息
    */
    
    @ApiModelProperty("扩展信息")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 是否删除
    */
    
    @ApiModelProperty("是否删除")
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