package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadEntity;
import com.zb.kl.busi.digital_thread.enums.ExecutionTypeEnum;
import com.zb.kl.busi.digital_thread.vo.DigitalThreadInfoVo;
import com.zb.kl.common.PageInfo;

/**
 * @author: guo hao
 * @date: 2024/1/10 11:26
 * @description: 数字线程 service
 */
public interface IDigitalThreadService extends IService<DigitalThreadEntity> {

    /**
     * 分页查询数字线程
     * @param currentPage
     * @param pageSize
     * @param searchContent
     * @return
     */
    PageInfo<DigitalThreadEntity> listDigitalThreadPage(Long projectCode, Long currentPage, Long pageSize, String searchContent);

    /**
     * 根据数字线程 id 获取详情
     * @param projectCode
     * @param digitalThreadId
     * @return
     */
    DigitalThreadInfoVo getDigitalThread(Long projectCode, Long digitalThreadId);

    /**
     * 新增数字线程
     * @param projectCode
     * @param name
     * @param taskDefinitionJson
     * @param taskRelationJson
     * @param locations
     * @param executionType
     * @param timeout
     * @param globalParams
     * @param otherParamsJson
     * @param description
     */
    void addDigitalThread(Long projectCode, String name, String taskDefinitionJson, String taskRelationJson, String locations,
                          ExecutionTypeEnum executionType, Integer timeout, String globalParams, String otherParamsJson, String description);

}
