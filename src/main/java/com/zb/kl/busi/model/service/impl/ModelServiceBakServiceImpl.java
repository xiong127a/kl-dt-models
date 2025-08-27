package com.zb.kl.busi.model.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zb.kl.busi.model.entity.ModelServiceBak;
import com.zb.kl.busi.model.entity.ModelServiceSource;
import com.zb.kl.busi.model.mapper.ModelServiceBakMapper;
import com.zb.kl.busi.model.service.IModelServiceBakService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.busi.model.service.IModelServiceSourceService;
import com.zb.kl.common.APIResponse;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 服务（孪生体、数字模型等） 服务实现类
 * </p>
 *
 * @author qianyue
 * @since 2025-08-20
 */
@Service
public class ModelServiceBakServiceImpl extends ServiceImpl<ModelServiceBakMapper, ModelServiceBak> implements IModelServiceBakService {

    @Resource
    private IModelServiceSourceService serviceSourceService;

    @Override
    public APIResponse<Object> sync() {

        long count = serviceSourceService.count();
        if (count > 0) {
            return APIResponse.success("数据已经存在！");
        }

        LambdaQueryWrapper<ModelServiceBak> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(ModelServiceBak::getCreateTime);
        List<ModelServiceBak> serviceList = this.list(wrapper);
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
        return APIResponse.success("数据同步成功！！");
    }
}
