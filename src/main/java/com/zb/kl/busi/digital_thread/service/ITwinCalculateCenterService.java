package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateCenterEntity;
import com.zb.kl.common.PageInfo;

import java.util.Set;

/**
 * @author: guo hao
 * @date: 2024/1/18 17:41
 * @description: 孪生计算中心 service
 */
public interface ITwinCalculateCenterService extends IService<TwinCalculateCenterEntity> {

    /**
     * 分页查询孪生计算中心
     * @param currentPage
     * @param pageSize
     * @param searchContent
     * @return
     */
    PageInfo<TwinCalculateCenterEntity> listTwinCalculateCenterPage(Long currentPage, Long pageSize, String searchContent);

    /**
     * 获取孪生计算中心详情
     * @param id
     * @return
     */
    TwinCalculateCenterEntity getTwinCalculateCenter(Long id);

    /**
     * 新增孪生计算中心
     * @param name
     * @param userId
     * @param description
     * @param twinAbilityIds
     */
    void addTwinCalculateCenter(String name, Long  userId, String description, Set<Long> twinAbilityIds);

    /**
     * 删除孪生计算中心
     * @param id
     */
    void deleteTwinCalculateCenter(Long id);

    /**
     * 更新孪生计算中心
     * @param id
     * @param name
     * @param userId
     * @param description
     * @param twinAbilityIds
     */
    void updateTwinCalculateCenter(Long id, String name, Long  userId, String description, Set<Long> twinAbilityIds);

}
