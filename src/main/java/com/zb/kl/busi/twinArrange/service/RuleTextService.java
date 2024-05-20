package com.zb.kl.busi.twinArrange.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.busi.twinArrange.entity.RuleText;
import com.zb.kl.busi.twinArrange.dto.rule.RuleTextDto;

/**
* @author Lenovo
* @description 针对表【rule_text(规则文本信息)】的数据库操作Service
* @createDate 2022-11-07 14:03:30
*/
public interface RuleTextService extends IService<RuleText> {

    /**
     * 保存规则文本
     * @param ruleTextDto
     * @return
     */
    APIResponse<Boolean> saveRuleText(RuleTextDto ruleTextDto);

}
