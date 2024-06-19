package com.zb.kl.busi.twinArrange.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 孪生体编排属性表对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:40:46
 */
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("arrange_digital_twin_property")
@ApiModel(value = "孪生体编排属性表对象", description = "孪生体编排属性表对象")
public class ArrangeDigitalTwinProperty implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 菜单id
    */
    
    @ApiModelProperty("菜单id")
    @TableId("id")
    private String id;

    @ApiModelProperty("孪生体的属性的id")
    @TableField("twin_property_id")
    private String twinPropertyId;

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

    /**
     * 所属孪生体(arrange_digital_twin_manage_menu表的id)
    */
    
    @ApiModelProperty("编排后孪生体id(arrange_digital_twin_manage_menu)")
    @TableField("arrange_twin_id")
    private String arrangeTwinId;

    /**
     * 所属孪生体(digital_twin_manage_menu表的id)
    */

    @ApiModelProperty("孪生体模板的id(digital_twin_manage_menu表的id)")
    @TableField("dtmm_id")
    private String dtmmId;

    /**
     * (数字模型的ID)对应模型的基本信息的id(aspect_model_information表的主键id)
    */
    
    @ApiModelProperty("(数字模型的ID)对应模型的基本信息的id(aspect_model_information表的主键id)")
    @TableField("aspect_id")
    private String aspectId;

    /**
     * 数字系统id
    */
    @ApiModelProperty("数字系统id")
    @TableField("digital_system_id")
    private String digitalSystemId;

    /**
     * 类型: 1:自定义 2:模型引用
    */
    
    @ApiModelProperty("类型: 1:自定义 2:模型引用")
    @TableField("model")
    private String model;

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

    /**
     * 创建者的id
    */
    
    @ApiModelProperty("创建者的id")
    @TableField("create_user_id")
    private String createUserId;

    /**
     * 更新者的id
    */
    
    @ApiModelProperty("更新者的id")
    @TableField("update_user_id")
    private String updateUserId;

    /**
     * 其它附加信息，暂时不用
    */
    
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
    
    @ApiModelProperty("逻辑删除状态 1：未删除；2：已删除")
    @TableField("delete_flag")
    private String deleteFlag;

    /**
     * (数字模型的ID)对应模型的基本信息的名称(aspect_model_information表的主键名称)
     */

    @ApiModelProperty("(数字模型的ID)对应模型的基本信息的名称(aspect_model_information表的主键名称)")
    @TableField(exist = false)
    private String aspectName;

    /**
     * 能力中心id
     */
    @ApiModelProperty("能力中心id")
    @TableField("ability_id")
    private String abilityId;
}