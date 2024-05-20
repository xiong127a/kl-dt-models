package com.zb.kl.busi.twinArrange.service;


import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinService;

public interface RuleService {

    /**
     * 生成规则DRL内容
     * @param ruleJson
     * @return
     */
    String generateDrl(ArrangeDigitalTwinService ruleJson);

}
