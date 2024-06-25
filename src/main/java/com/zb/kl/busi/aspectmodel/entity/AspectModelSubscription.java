package com.zb.kl.busi.aspectmodel.entity;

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
 * 自定义模型的事件订阅信息对象
 * </p>
 *
 * @author hhw
 * @since 2024-04-22 14:14:11
 */
@Data
@TableName("aspect_model_subscription")
@ApiModel(value = "自定义模型的事件订阅信息对象", description = "自定义模型的事件订阅信息对象")
public class AspectModelSubscription implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */

    @ApiModelProperty("主键id")
    @TableId("id")
    private String id;

    @ApiModelProperty("编码")
    private String code;

    /**
     * 自定义模型id
     */

    @ApiModelProperty("自定义模型id")
    @TableField("ami_id")
    private String amiId;

    /**
     * 订阅名称
     */

    @ApiModelProperty("订阅名称")
    @TableField("subscription_name")
    private String subscriptionName;

    /**
     * 订阅描述
     */

    @ApiModelProperty("订阅描述")
    @TableField("description")
    private String description;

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
     * 是否启用: 1:是 0:否
     */

    @ApiModelProperty("是否启用: 1:是 0:否")
    @TableField("enabled")
    private String enabled;

    /**
     * 代码
     */

    @ApiModelProperty("代码")
    private String source;

    /**
     * 辅助代码类型
     */

    @ApiModelProperty("辅助代码类型")
    @TableField("process_type")
    private String processType;

    /**
     * 额外信息
     */

    @ApiModelProperty("额外信息")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 事件名称
     */

    @ApiModelProperty("事件名称")
    @TableField("event_name")
    private String eventName;

    /**
     * 数字系统code(事件源code)
     */
    @ApiModelProperty("数字系统code")
    @TableField("digital_system_code")
    private String digitalSystemCode;


    /**
     * 事件源名称
     */
    @ApiModelProperty("事件源名称")
    @TableField(exist = false)
    private String sourceName;

    /**
     * 事件源类型
     */
    @ApiModelProperty("事件源类型")
    @TableField(exist = false)
    private String sourceType;


}