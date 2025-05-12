package com.zb.kl.busi.twinArrange.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.model.entity.ModelServiceInfo;
import com.zb.kl.busi.twinArrange.mapper.RuleTextMapper;
import com.zb.kl.busi.twinArrange.service.RuleTextService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.busi.twinArrange.dto.rule.RuleTextDto;
import com.zb.kl.kldtcommons.rule.RuleText;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

/**
* @description 针对表【rule_text(规则文本信息)】的数据库操作Service实现
* @createDate 2022-11-07 14:03:30
*/
@Slf4j
@Service
public class RuleTextServiceImpl extends ServiceImpl<RuleTextMapper, RuleText> implements RuleTextService {

    @Resource
    private RuleTextMapper ruleTextMapper;

    /**
     * 保存规则文本
     * @param ruleTextDto
     * @return
     */
    @Override
    public APIResponse<Boolean> saveRuleText(RuleTextDto ruleTextDto) {
        //规则id
        String serviceId = ruleTextDto.getServiceId();

        //先通过规则id删除旧规则文本
        LambdaQueryWrapper<RuleText> deleteRuleTextWrapper = Wrappers.lambdaQuery();
        deleteRuleTextWrapper.eq(RuleText::getServiceId, serviceId);
        ruleTextMapper.delete(deleteRuleTextWrapper);

        //when
        for (RuleText ruleTextCondition : ruleTextDto.getRuleTextConditions()) {
            ruleTextCondition.setServiceId(serviceId);
            ruleTextCondition.setItemRange("LHS");
        }
        //then
        for (RuleText ruleTextCondition : ruleTextDto.getRuleTextResults()) {
            ruleTextCondition.setServiceId(serviceId);
            ruleTextCondition.setItemRange("RHS");
        }
        //批量插入
        saveBatch(ruleTextDto.getRuleTextConditions());
        saveBatch(ruleTextDto.getRuleTextResults());

        return APIResponse.success(true);
    }

    public List<RuleText> listByServiceId(String serviceId) {
        LambdaQueryWrapper<RuleText> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RuleText::getServiceId, serviceId);
        wrapper.orderByAsc(RuleText::getCreateTime);
        return this.list(wrapper);
    }

}
