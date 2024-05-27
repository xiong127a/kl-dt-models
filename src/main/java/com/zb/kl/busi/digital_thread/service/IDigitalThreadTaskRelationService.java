package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadTaskRelationEntity;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadTaskRelationLogEntity;
import com.zb.kl.busi.digital_thread.entity.TaskEntity;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author: guo hao
 * @date: 2024/1/15 9:55
 * @description: 数字线程任务关系 service
 */
public interface IDigitalThreadTaskRelationService extends IService<DigitalThreadTaskRelationEntity> {

    /**
     * 根据数字线程 codes 获取 relations
     * @param digitalThreadCodes
     * @return
     */
    List<DigitalThreadTaskRelationEntity> listRelationByDigitalThreadCodes(Set<Long> digitalThreadCodes);

    /**
     * 根据任务 codes 获取 relations
     * @param taskCodes
     * @return
     */
    List<DigitalThreadTaskRelationEntity> listRelationByTaskCodes(Set<Long> taskCodes);

    /**
     * 保存数字线程任务关系
     * @param userId
     * @param username
     * @param entity
     * @param tasks
     * @param relations
     */
    void saveRelation(Long userId, String username, DigitalThreadEntity entity, List<TaskEntity> tasks,
                                       List<DigitalThreadTaskRelationEntity> relations);

    /**
     * 根据数字线程 code 和版本删除数字线程任务关系
     * @param digitalThreadCode
     * @param digitalThreadVersion
     * @return
     */
    Set<Long> deleteRelationByCodeAndVersion(Long digitalThreadCode, Integer digitalThreadVersion);

    /**
     * 根据数字线程 code 和版本批量删除数字线程任务关系
     * @param codeVersions
     * @return
     */
    Set<Long> deleteBatchRelationByDigitalThreadCodeAndVersion(Map<Long, Integer> codeVersions);

    /**
     * 批量保存
     * @param relations
     * @param relationLogs
     */
    void saveBatch(List<DigitalThreadTaskRelationEntity> relations, List<DigitalThreadTaskRelationLogEntity> relationLogs);

}
