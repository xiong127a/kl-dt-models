package com.zb.kl.busi.login.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @Author: wyt
 * @CreateTime: 2025-05-21  11:18
 * @Description: TODO
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("user_license")
@Schema(title = "user_license", description = "user_license")
public class UserLicense {

    @Schema(description = "id")
    @TableField("ID")
    private String id;

    @Schema(description = "用户数量")
    @TableField("USER_COUNT")
    private Integer userCount;

    @Schema(description = "智能体数量")
    @TableField("AGENT_COUNT")
    private Integer agentCount;

    @Schema(description = "智能体分身数量")
    @TableField("AGENT_CLONE_COUNT")
    private Integer agentCloneCount;

    @Schema(description = "创建时间")
    @TableField("CREATE_TIME")
    private Date createTime;

    @Schema(description = "更新时间")
    @TableField("UPDATE_TIME")
    private Date updateTime;
}
