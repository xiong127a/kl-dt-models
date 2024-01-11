package com.zb.kl.busi.digital_thread.vo;

import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadTaskRelationEntity;
import com.zb.kl.busi.digital_thread.entity.TaskEntity;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/1/11 16:27
 * @description: 数字线程信息 vo
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DigitalThreadInfoVo implements Serializable {

    private static final long serialVersionUID = -2418014304503883679L;

    private DigitalThreadEntity processDefinition;

    private List<TaskEntity> taskDefinitionList;

    private List<DigitalThreadTaskRelationEntity> processTaskRelationList;

}
