package com.zb.kl.busi.data.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.enumerate.ExecStatus;
import com.zb.kl.enumerate.RecordType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 备份恢复记录对象
 * </p>
 *
 * @author qianyue
 * @since 2024-12-06 17:30:40
 */
@Data
@TableName("backup_restore_record")
@Schema(title = "备份恢复记录对象", description = "备份恢复记录对象")
public class BackupRestoreRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @Schema(description = "主键id")
    @TableId("id")
    private String id;

    /**
     * 对象名称
     */

    @Schema(description = "对象名称")
    @TableField("object_name")
    private String objectName;

    /**
     * 版本号
    */
    
    @Schema(description = "版本号")
    @TableField("version")
    private String version;

    /**
     * 记录类型（backup:备份；recovery:恢复）
    */
    
    @Schema(description = "记录类型（BACKUP:备份；RESTORE:恢复）")
    @TableField("mold")
    private RecordType mold;

    /**
     * 备份包url
    */
    
    @Schema(description = "备份包url")
    @TableField("url")
    private String url;

    /**
     * 进度
     */

    @Schema(description = "进度")
    @TableField("progress")
    private Integer progress;

    /**
     * 操作记录
     */

    @Schema(description = "操作记录")
    @TableField("note")
    private String note;

    /**
     * 操作状态
     */

    @Schema(description = "操作状态（UNDERWAY:进行中，SUCCESS:完成，FAILED:失败）")
    @TableField("status")
    private ExecStatus status;

    /**
     * 是否删除
    */
    
    @Schema(description = "是否删除")
    @TableField("deleted")
    private Boolean deleted;

    /**
     * 创建者id
    */
    
    @Schema(description = "创建者id")
    @TableField("creator_id")
    private String creatorId;

    /**
     * 创建者用户名
    */
    
    @Schema(description = "创建者用户名")
    @TableField("creator_username")
    private String creatorUsername;

    /**
     * 更新者id
    */
    
    @Schema(description = "更新者id")
    @TableField("updater_id")
    private String updaterId;

    /**
     * 更新者用户名
    */
    
    @Schema(description = "更新者用户名")
    @TableField("updater_username")
    private String updaterUsername;

    /**
     * 创建时间
    */
    
    @Schema(description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
    */
    
    @Schema(description = "更新时间")
    @TableField("update_time")
    private LocalDateTime updateTime;


}