package com.zb.kl.busi.digital_thread.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.kldtcommons.enums.ExecutionTypeEnum;
import com.zb.kl.kldtcommons.enums.LineStateEnum;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.util.Date;

/**
 * @author: guo hao
 * @date: 2024/1/12 9:22
 * @description: 数字线程日志 entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("digital_thread_definition_log")
public class DigitalThreadLogEntity extends DigitalThreadEntity {

    @Serial
    private static final long serialVersionUID = -6841576732064684948L;

    /**
     * 操作者用户 id
     */
    private Long operator;

    /**
     * 操作者用户名
     */
    private String modifyBy;

    /**
     * 操作时间
     */
    private Date operateTime;

    public DigitalThreadLogEntity(DigitalThreadEntity entity) {
        this.setProjectCode(entity.getProjectCode());
        this.setUserId(entity.getUserId());
        this.setUsername(entity.getUsername());
        this.setCode(entity.getCode());
        this.setName(entity.getName());
        this.setVersion(entity.getVersion());
        this.setFlag(entity.getFlag());
        this.setDescription(entity.getDescription());
        this.setReleaseState(entity.getReleaseState());
        this.setExecutionType(entity.getExecutionType());
        this.setWarningGroupId(entity.getWarningGroupId());
        this.setTimeout(entity.getTimeout());
        this.setLocations(entity.getLocations());
        this.setGlobalParams(entity.getGlobalParams());
    }

}
