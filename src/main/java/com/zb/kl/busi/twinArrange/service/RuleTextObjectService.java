package com.zb.kl.busi.twinArrange.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.kldtcommons.rule.RuleText;
import com.zb.kl.kldtcommons.rule.RuleTextObject;

import java.util.List;

/**
* @description 针对表【rule_text_object(规则文本数据项)】的数据库操作Service
* @createDate 2022-11-07 14:26:58
*/
public interface RuleTextObjectService extends IService<RuleTextObject> {

    /**
     * 保存规则对象
     * @param ruleTextObjects
     * @param serviceId
     */
    void saveRuleObjects(List<RuleTextObject> ruleTextObjects, String serviceId);

    /**
     * 查询服务下的所有规则文本对象
     * @param serviceId 服务ID
     * @return 规则文本对象集合
     */
    List<RuleTextObject> listByServiceId(String serviceId);
}
