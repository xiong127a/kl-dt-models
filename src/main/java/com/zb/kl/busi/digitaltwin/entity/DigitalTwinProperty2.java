package com.zb.kl.busi.digitaltwin.entity;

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
 * 孪生体属性和孪生体关系的表对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:34:35
 */
@Data
@TableName("digital_twin_property")
@ApiModel(value = "孪生体属性和孪生体关系的表对象", description = "孪生体属性和孪生体关系的表对象")
public class DigitalTwinProperty2 implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 菜单id
    */
    
    @ApiModelProperty("菜单id")
    @TableId("id")
    private String id;

    /**
     * 名称、关系名称
    */
    
    @ApiModelProperty("名称、关系名称")
    @TableField("name")
    private String name;

    /**
     * 显示名称
    */
    
    @ApiModelProperty("显示名称")
    @TableField("show_name")
    private String showName;

    @ApiModelProperty("模型名称")
    @TableField(exist = false)
    private String modelName;

    @ApiModelProperty("模型的显示名称，和模型名称拼接的时候用")
    @TableField(exist = false)
    private String modelShowName;

    /**
     * 所属孪生体(digital_twin_manage_menu表的id)
    */
    
    @ApiModelProperty("所属孪生体(digital_twin_manage_menu表的id)")
    @TableField("dtmm_id")
    private String dtmmId;

    @TableField(exist = false)
    @ApiModelProperty("所属孪生体(展示用这个)")
    private String twinName;

    /**
     * (数字模型的ID)对应模型的基本信息的id(aspect_model_information表的主键id)
    */
    
    @ApiModelProperty("(数字模型的ID)对应模型的基本信息的id(aspect_model_information表的主键id)")
    @TableField("aspect_id")
    private String aspectId;

    /**
     * 类型: 1:自定义 2:模型引用
    */
    @JsonIgnore
    @ApiModelProperty("类型: 1:自定义 2:模型引用")
    @TableField("model")
    private String model;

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
     * 其它附加信息，暂时不用
    */
    @JsonIgnore
    @ApiModelProperty("其它附加信息，暂时不用")
    @TableField("extraInfo")
    private String extraInfo;

    /**
     * 属性描述(描述信息)
    */
    
    @ApiModelProperty("属性描述(描述信息)")
    @TableField("description")
    private String description;

    /**
     * 逻辑删除状态 1：未删除；2：已删除
    */
    @JsonIgnore
    @ApiModelProperty("逻辑删除状态 1：未删除；2：已删除")
    @TableField("delete_flag")
    private String deleteFlag;


}