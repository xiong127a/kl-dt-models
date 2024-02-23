package com.zb.kl.busi.plugin;

import com.zb.kl.busi.digital_thread.entity.DigitalSystemEntity;
import com.zb.kl.kldtcommons.enums.DbType;

import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/23 10:06
 * @description: digital system checker
 */
public interface DigitalSystemChecker {

    /**
     * check param
     * @param entity
     * @return
     */
    boolean checkParam(DigitalSystemEntity entity);

    /**
     * test connect
     * @param entity
     * @return
     */
    boolean checkConnect(DigitalSystemEntity entity);

    /**
     * generate connect param
     * @param entity
     * @return
     */
    Map<String, Object> generateConnectParam(DigitalSystemEntity entity);

    /**
     * obtain digital system type
     * @return
     */
    DbType getDigitalSystemType();

    /**
     * create checker instance
     * @return
     */
    DigitalSystemChecker createChecker();

}
