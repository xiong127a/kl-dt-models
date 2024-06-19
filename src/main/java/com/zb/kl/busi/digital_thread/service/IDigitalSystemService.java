package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digital_thread.entity.DigitalSystemEntity;
import com.zb.kl.common.PageInfo;

/**
 * @author: guo hao
 * @date: 2024/2/22 17:10
 * @description: digital system service
 */
public interface IDigitalSystemService extends IService<DigitalSystemEntity> {

    /**
     * 分页查询数字系统
     * @param entity
     * @return
     */
    PageInfo<DigitalSystemEntity> listDigitalSystemPage(DigitalSystemEntity entity);

    /**
     * 数字系统详情
     * @param id
     * @return
     */
    DigitalSystemEntity getDigitalSystem(Long id);

    /**
     * 新增数字系统
     * @param entity
     */
    void addDigitalSystem(DigitalSystemEntity entity);

    /**
     * 删除数字系统
     * @param id
     */
    void deleteDigitalSystem(Long id);

    /**
     * 更新数字系统
     * @param entity
     */
    void updateDigitalSystem(DigitalSystemEntity entity);

    /**
     * 测试连接
     * @param entity
     * @return
     */
    Object testConnect(DigitalSystemEntity entity);

}
