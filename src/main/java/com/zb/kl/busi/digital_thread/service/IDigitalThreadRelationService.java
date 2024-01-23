package com.zb.kl.busi.digital_thread.service;

import com.zb.kl.busi.digital_thread.vo.DigitalThreadRelationVo;

import java.util.List;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/1/23 15:26
 * @description: 数字线程关系 service
 */
public interface IDigitalThreadRelationService {

    /**
     * 根据名称获取数字线程列表
     * @param projectCode
     * @param digitalThreadName
     * @return
     */
    List<DigitalThreadRelationVo> listDigitalThreadRelation(Long projectCode, String digitalThreadName);

    /**
     * 获取数字线程关系
     * @param projectCode
     * @return
     */
    Map<String, Object> getDigitalThreadRelation(Long projectCode);

}
