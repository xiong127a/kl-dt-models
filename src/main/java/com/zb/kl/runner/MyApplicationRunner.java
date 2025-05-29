package com.zb.kl.runner;

import cn.hutool.core.util.StrUtil;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtskeleton.parser.managers.InternalTwinningManager;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * .
 *
 * @author qianyue
 * @since 2025-05-26
 */
@Slf4j
@Component
public class MyApplicationRunner implements ApplicationRunner {

//    @Value("${twinning:builtin:default-url}")
//    private String defaultUrl;
//    @Value("${twinning:builtin:dynamic-update}")
//    private boolean dynamicUpdate = false;

    @Resource
    private InternalTwinningManager internalTwinningManager;
    @Resource
    private IModelInformationService modelInformationService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        initBuiltinTwinning();
    }

    private void initBuiltinTwinning() {
        Map<String, TwinningDefinition> cacheMap = internalTwinningManager.getCacheMap();
        log.info("======== 内置孪生体模型本地初始化 ========");
        for (TwinningDefinition definition : cacheMap.values()) {
            log.info("[ALL] >>>>>> " + definition.getCode());
            ModelInformation modelInformation = modelInformationService.getById(definition.getId());
            if (modelInformation == null) {
                log.info("[NEW] --- " + definition.getCode());
                modelInformation = new ModelInformation();
                modelInformation.setId(definition.getId());
                modelInformation.setCode(definition.getCode());
                modelInformation.setName(definition.getName());
                modelInformation.setDescription(definition.getDescription());
                modelInformation.setParentId(definition.getParentId());
                modelInformation.setUrl(definition.getIconUrl());
                modelInformation.setStatus("1");
                String iconUrl = definition.getIconUrl();
                String icon = StrUtil.isNotEmpty(iconUrl) ? iconUrl.substring(iconUrl.lastIndexOf("/") + 1) : "";
                modelInformation.setIcon(icon);
                modelInformation.setOriginType(OriginType.Builtin.name());
                modelInformation.setVersion(definition.getVersion());
                modelInformation.setOrdinal(0);
                modelInformation.setModelType(definition.getModelType().name());
                modelInformation.setDeleted(false);
                modelInformation.setCreateTime(definition.getCreateTime());
                modelInformation.setUpdateTime(definition.getUpdateTime());
                modelInformationService.save(modelInformation);
            }
        }
    }
}
