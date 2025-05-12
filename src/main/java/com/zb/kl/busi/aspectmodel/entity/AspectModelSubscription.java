package com.zb.kl.busi.aspectmodel.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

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
@Schema(title = "自定义模型的事件订阅信息对象", description = "自定义模型的事件订阅信息对象")
public class AspectModelSubscription implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */

    @Schema(description = "主键id")
    @TableId("id")
    private String id;

    @Schema(description = "编码")
    private String code;

    /**
     * 自定义模型id
     */

    @Schema(description = "自定义模型id")
    @TableField("ami_id")
    private String amiId;

    /**
     * 订阅名称
     */

    @Schema(description = "订阅名称")
    @TableField("subscription_name")
    private String subscriptionName;

    /**
     * 订阅描述
     */

    @Schema(description = "订阅描述")
    @TableField("description")
    private String description;

    /**
     * 创建时间
     */

    @Schema(description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */

    @Schema(description = "修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 创建者的id
     */

    @Schema(description = "创建者的id")
    @TableField("create_user_id")
    private String createUserId;

    /**
     * 更新者的id
     */

    @Schema(description = "更新者的id")
    @TableField("update_user_id")
    private String updateUserId;

    /**
     * 是否启用: 1:是 0:否
     */

    @Schema(description = "是否启用: 1:是 0:否")
    @TableField("enabled")
    private String enabled;

    /**
     * 代码
     */

    @Schema(description = "代码")
    private String source;

    /**
     * 辅助代码类型
     */

    @Schema(description = "辅助代码类型")
    @TableField("process_type")
    private String processType;

    /**
     * 额外信息
     */

    @Schema(description = "额外信息")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 事件名称
     */

    @Schema(description = "事件名称")
    @TableField("event_name")
    private String eventName;

    /**
     * 数字系统code(事件源code)
     */
    @Schema(description = "数字系统code")
    @TableField("digital_system_code")
    private String digitalSystemCode;


    /**
     * 事件源名称
     */
    @Schema(description = "事件源名称")
    @TableField(exist = false)
    private String sourceName;

    /**
     * 事件源类型
     */
    @Schema(description = "事件源类型")
    @TableField(exist = false)
    private String sourceType;


}