package com.zb.kl.busi.twinArrange.service.impl;

import com.zb.kl.busi.twinArrange.service.IResourceService;
import com.zb.kl.kldtmetadata.metadata.ResourceDefinition;
import com.zb.kl.kldtmetadata.metadata.ScriptFunctionLibraryDefinition;
import com.zb.kl.kldtskeleton.parser.InternalResourceParser;
import com.zb.kl.kldtskeleton.parser.managers.InternalResourceManager;
import com.zb.kl.kldtskeleton.parser.managers.InternalScriptFunctionLibraryManager;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.yaml.snakeyaml.TypeDescription;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 资源函数 服务实现类
 * </p>
 *
 * @author gxc
 * @since 2024-02-28 14:44:19
 */
@Slf4j
@Service
public class ResourceServiceImpl implements IResourceService {

    @Resource
    private InternalResourceManager internalResourceManager;
    @Resource
    private InternalResourceParser internalResourceParser;
    @Resource
    private InternalScriptFunctionLibraryManager internalScriptFunctionLibraryManager;

    
    @Override
    public List<ScriptFunctionLibraryDefinition> functionList() {
        return new ArrayList<>(internalScriptFunctionLibraryManager.values());
    }

    @Override
    public List<ResourceDefinition> resourceList() {
        return new ArrayList<>(internalResourceManager.values());
    }

    @Override
    public Object resourceSelfMetadata(String resourceName){
        ResourceDefinition resourceDefinition = null;
        for(ResourceDefinition resource : resourceList()) {
            if(Objects.equals(resourceName, resource.getName())){
                resourceDefinition = resource;
                break;
            }
        }
        if (resourceDefinition == null) {
            return null;
        }
        ResourceDefinition resource = internalResourceManager.get(resourceName);
        if (resource == null) {
            Class<ResourceModel> resourceClass = (Class<ResourceModel>) internalResourceParser.forClazz(resourceDefinition.getClassName());
            resource = internalResourceParser.createInternalShape(resourceClass);
        }
        return resource.getServices();
    }
}
