package com.zb.kl.busi.twinArrange.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.twinArrange.mapper.RuleTextObjectMapper;
import com.zb.kl.busi.twinArrange.service.RuleTextObjectService;
import com.zb.kl.kldtcommons.rule.RuleText;
import com.zb.kl.kldtcommons.rule.RuleTextObject;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
* @author Lenovo
* @description 针对表【rule_text_object(规则文本数据项)】的数据库操作Service实现
* @createDate 2022-11-07 14:26:58
*/
@Service
public class RuleTextObjectServiceImpl extends ServiceImpl<RuleTextObjectMapper, RuleTextObject>
    implements RuleTextObjectService {

    @Resource
    private RuleTextObjectMapper ruleTextObjectMapper;

    /**
     * 保存规则对象
     * @param ruleTextObjects
     * @param serviceId
     */
    @Override
    public void saveRuleObjects(List<RuleTextObject> ruleTextObjects, String serviceId){
        try {
            //先通过规则id删除旧规则对象
            LambdaQueryWrapper<RuleTextObject> deleteRuleTextWrapper = Wrappers.lambdaQuery();
            deleteRuleTextWrapper.eq(RuleTextObject::getServiceId, serviceId);
            ruleTextObjectMapper.delete(deleteRuleTextWrapper);

            //批量插入
            ruleTextObjects.forEach(r -> {
                r.setId(IdUtil.getSnowflakeNextId());
                r.setServiceId(serviceId);
            });
            this.saveBatch(ruleTextObjects);
        } catch (Exception e) {
            log.error("saveRuleObjects异常,e={}", e);
        }
    }

    public List<RuleTextObject> listByServiceId(String serviceId) {
        LambdaQueryWrapper<RuleTextObject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RuleTextObject::getServiceId, serviceId);
        wrapper.orderByAsc(RuleTextObject::getCreateTime);
        return this.list(wrapper);
    }

}




