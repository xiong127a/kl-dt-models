package com.zb.kl;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zb.kl.busi.model.entity.ModelServiceBak;
import com.zb.kl.busi.model.entity.ModelServiceSource;
import com.zb.kl.busi.model.service.IModelServiceBakService;
import com.zb.kl.busi.model.service.IModelServiceService;
import com.zb.kl.busi.model.service.IModelServiceSourceService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

/**
 * 模型服务表结构变更，数据同步变更程序
 *
 * @author qianyue
 * @since 2025-08-20
 */
@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = KlDtModelsApplication.class)
public class ModelServiceTest {

    @Resource
    private IModelServiceBakService serviceService;
    @Resource
    private IModelServiceSourceService serviceSourceService;

    @Test
    public void testDataSync() {
        LambdaQueryWrapper<ModelServiceBak> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(ModelServiceBak::getCreateTime);
        List<ModelServiceBak> serviceList = serviceService.list(wrapper);
        for (ModelServiceBak service : serviceList) {
            ModelServiceSource source = new ModelServiceSource();
            source.setId(IdUtil.simpleUUID());
            source.setServiceId(service.getId());
            source.setModelId(service.getModelId());
            source.setSource(service.getSource());
            source.setRuleJson(service.getRuleJson());
            source.setProcessType(service.getProcessType());
            source.setExternal(service.getExternal());
            source.setExternalMcp(service.getExternalMcp());
            source.setExtraInfo(service.getExtraInfo());
            source.setSourceCode(service.getSourceCode());
            source.setSourceType(service.getSourceType());
            source.setDeleted(service.getDeleted());
            source.setCreatorId(service.getCreatorId());
            source.setUpdaterId(service.getUpdaterId());
            source.setCreateTime(service.getCreateTime());
            source.setUpdateTime(service.getUpdateTime());
            serviceSourceService.save(source);
        }
    }
}
