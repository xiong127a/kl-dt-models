package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadTaskRelationEntity;
import com.zb.kl.busi.digital_thread.entity.TaskEntity;

import java.util.List;
import java.util.Set;

/**
 * @author: guo hao
 * @date: 2024/1/15 9:55
 * @description: 数字线程任务关系 service
 */
public interface IDigitalThreadTaskRelationService extends IService<DigitalThreadTaskRelationEntity> {

    /**
     * 保存数字线程任务关系
     * @param userId
     * @param projectCodee
     * @param digitalThreadCode
     * @param digitalThreadVersion
     * @param tasks
     * @param relations
     */
    void saveDigitalThreadTaskRelation(Long userId, Long projectCodee, Long digitalThreadCode, Integer digitalThreadVersion,
                                       List<TaskEntity> tasks, List<DigitalThreadTaskRelationEntity> relations);

    /**
     * 根据数字线程 code 和版本删除数字线程任务关系
     * @param digitalThreadCode
     * @param digitalThreadVersion
     * @return
     */
    Set<Long> deleteDigitalThreadTaskRelationByCodeAndVersion(Long digitalThreadCode, Integer digitalThreadVersion);

}
