package com.zb.kl.busi.twinArrange.service;


import com.zb.kl.busi.model.entity.ModelService;
import com.zb.kl.busi.model.vo.ModelServiceVo;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinService;

public interface RuleService {

    /**
     * 生成规则DRL内容
     * @param ruleJson 服务
     * @return 规则DRL内容
     */
    String generateDrl(ArrangeDigitalTwinService ruleJson);

    /**
     * 生成规则DRL内容
     * @param modelService 模型服务
     * @return 规则DRL内容
     */
    String generateDrl(ModelServiceVo modelService);

}
