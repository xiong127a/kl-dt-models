package com.zb.kl.busi.digital_thread.vo;

import com.zb.kl.busi.digital_thread.entity.*;
import lombok.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/1/23 9:41
 * @description: 数字线程数据
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DigitalThreadData implements Serializable {

    private static final long serialVersionUID = -4825020622115564252L;

    private List<DigitalThreadEntity> digitalThreads = new ArrayList<>();

    private List<DigitalThreadLogEntity> digitalThreadLogs = new ArrayList<>();

    private List<TaskEntity> tasks = new ArrayList<>();

    private List<TaskLogEntity> taskLogs = new ArrayList<>();

    private List<DigitalThreadTaskRelationEntity> relations = new ArrayList<>();

    private List<DigitalThreadTaskRelationLogEntity> relationLogs = new ArrayList<>();

}
