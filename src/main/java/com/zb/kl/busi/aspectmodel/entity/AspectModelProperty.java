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
 * 自定义模型中的属性定义表对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 17:40:45
 */
@Data
@TableName("aspect_model_property")
@ApiModel(value = "自定义模型中的属性定义表对象", description = "自定义模型中的属性定义表对象")
public class AspectModelProperty implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @ApiModelProperty("主键id")
    @TableId("id")
    private String id;

    /**
     * 字段名
    */
    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("编码")
    private String code;

    @ApiModelProperty("实体唯一标识，1：是；0否")
    @TableField("entity_key")
    private String entityKey;

    /**
     * 字段说明
    */
    
    @ApiModelProperty("字段说明")
    @TableField("description")
    private String description;

    /**
     * 数据类型
    */
    
    @ApiModelProperty("数据类型")
    @TableField("data_type")
    private String dataType;

    /**
     * 数据长度
    */
    
    @ApiModelProperty("数据长度")
    @TableField("data_length")
    private String dataLength;

    /**
     * 扩展信息，其中包括数据长度:存取一个json
    */
    @JsonIgnore
    @ApiModelProperty("扩展信息，其中包括数据长度:存取一个json")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 数据示例
    */
    
    @ApiModelProperty("数据示例")
    @TableField("data_example")
    private String dataExample;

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
     * 显示顺序
    */
    
    @ApiModelProperty("显示顺序")
    @TableField("ordinal")
    private Integer ordinal;

    /**
     * 模型分类(来源于aspect_model_type表的id字段)
    */
    
    @ApiModelProperty("模型分类(来源于aspect_model_type表的id字段)")
    @TableField("model_type_id")
    private String modelTypeId;

    /**
     * 预留菜单字段（最外层的模块的树形菜单的id，暂时没有具体表名称）
    */
    @JsonIgnore
    @ApiModelProperty("预留菜单字段（最外层的模块的树形菜单的id，暂时没有具体表名称）")
    @TableField("digital_model")
    private String digitalModel;

    /**
     * 基本信息的id(aspect_model_information表的主键id)
    */
    
    @ApiModelProperty("基本信息的id(aspect_model_information表的主键id)")
    @TableField("ami_id")
    private String amiId;

    @ApiModelProperty("单位")
    @TableField("unit")
    private String unit;

    @ApiModelProperty("是否储存历史数据,1:是；0:否")
    @TableField("store_historical_data")
    private String storeHistoricalData;

    @ApiModelProperty("是否持久化,1:是;0:否")
    @TableField("persistence")
    private String persistence;

    @TableField(exist = false)
    @ApiModelProperty("是否需要保存: true:需要保存 false:不需要保存")
    private Boolean saveFlag;

}