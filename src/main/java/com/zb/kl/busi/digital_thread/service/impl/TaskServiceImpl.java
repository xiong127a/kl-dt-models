package com.zb.kl.busi.digital_thread.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.digital_thread.entity.TaskEntity;
import com.zb.kl.busi.digital_thread.mapper.TaskMapper;
import com.zb.kl.busi.digital_thread.service.ITaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author: guo hao
 * @date: 2024/1/11 15:48
 * @description: 任务 service impl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl extends ServiceImpl<TaskMapper, TaskEntity> implements ITaskService {

    private final TaskMapper taskMapper;

}
