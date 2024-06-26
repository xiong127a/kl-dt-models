package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.abilityCenter.vo.AbilityCenterVo;
import com.zb.kl.busi.digital_thread.entity.TwinCalculateCenterEntity;
import com.zb.kl.common.PageInfo;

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
     * 分页查询孪生能力中心
     * @param currentPage
     * @param pageSize
     * @param id
     * @param searchContent
     * @return
     */
    PageInfo<AbilityCenterVo> listTwinAbilityCenterPage(Long currentPage, Long pageSize, Long id, String searchContent);

    /**
     * 分页查询孪生服务
     * @param currentPage
     * @param pageSize
     * @param id
     * @param searchContent
     * @return
     */
    PageInfo<Object> listTwinServicePage(Long currentPage, Long pageSize, Long id, String searchContent);

    /**
     * 新增孪生计算中心
     * @param entity
     */
    void addTwinCalculateCenter(TwinCalculateCenterEntity entity);

    /**
     * 删除孪生计算中心
     * @param id
     */
    void deleteTwinCalculateCenter(Long id);

    /**
     * 更新孪生计算中心
     * @param entity
     */
    void updateTwinCalculateCenter(TwinCalculateCenterEntity entity);

    /**
     * 计算概览
     * @param id
     * @param start
     * @param end
     * @return
     */
    Object instanceStatistics(Long id, String start, String end);

}
