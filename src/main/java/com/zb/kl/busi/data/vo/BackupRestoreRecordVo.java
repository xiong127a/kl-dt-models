package com.zb.kl.busi.data.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.data.entity.BackupRestoreRecord;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * <p>
 * 备份恢复记录 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-12-06 17:30:40
 */
@Schema(title = "备份恢复记录请求对象",description = "备份恢复记录请求对象")
@Data
public class BackupRestoreRecordVo extends BackupRestoreRecord implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

    @Schema(description = "开始时间")
    @TableField(exist = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime beginTime;

    @Schema(description = "结束时间")
    @TableField(exist = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

}
