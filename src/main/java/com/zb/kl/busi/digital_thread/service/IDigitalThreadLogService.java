package com.zb.kl.busi.digital_thread.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digital_thread.entity.DigitalThreadLogEntity;

/**
 * @author: guo hao
 * @date: 2024/1/12 9:31
 * @description: 数字线程日志 service
 */
public interface IDigitalThreadLogService extends IService<DigitalThreadLogEntity> {

    /**
     * 根据 code 获取数字线程定义最终日志
     * @param code
     * @return
     */
    DigitalThreadLogEntity getDigitalThreadLastLogByCode(Long code);

}
