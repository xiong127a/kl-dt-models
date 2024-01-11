package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadDefinitionEntity;
import com.zb.kl.common.PageInfo;

/**
 * @author: guo hao
 * @date: 2024/1/10 11:26
 * @description: 数字线程定义 service
 */
public interface IDigitalThreadDefinitionService extends IService<DigitalThreadDefinitionEntity> {

    /**
     * 分页查询
     * @param currentPage
     * @param pageSize
     * @param searchContent
     * @return
     */
    PageInfo<DigitalThreadDefinitionEntity> listPage(long currentPage, long pageSize, String searchContent);

    /**
     * 新增
     * @param projectCode
     * @param name
     */
    void add(Long projectCode, String name);

}
