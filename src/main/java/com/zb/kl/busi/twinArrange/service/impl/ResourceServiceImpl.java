package com.zb.kl.busi.twinArrange.service.impl;

import com.zb.kl.busi.twinArrange.controller.AssistanceController;
import com.zb.kl.busi.twinArrange.service.IResourceService;
import com.zb.kl.busi.twinArrange.vo.assistance.FunctionLibraryDocument;
import com.zb.kl.busi.twinArrange.vo.assistance.ResourceCollections;
import com.zb.kl.kldtcommons.metadata.ResourceDefinition;
import com.zb.kl.kldtcommons.metadata.ScriptFunctionLibraryDefinition;
import com.zb.kl.kldtcommons.parser.InternalResourceParser;
import com.zb.kl.kldtcommons.parser.managers.InternalResourceManager;
import com.zb.kl.kldtcommons.parser.managers.InternalScriptFunctionLibraryManager;
import com.zb.kl.kldtcommons.skeleton.ResourceModel;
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

    public static ResourceCollections resourceCollections = null;

    public void getResource() {


        Yaml yaml = new Yaml(getBuiltInEntityCollectionContructor());

        InputStream yamlStream = null;
        try {

            yamlStream = AssistanceController.class.getClassLoader().getResourceAsStream("built_in_entity.yaml");
            if (null == yamlStream) {

                log.warn("内置方法没有找到");
            } else {

                resourceCollections = yaml.load(yamlStream);

            }
        } finally {

            if (null != yamlStream) {

                try {

                    yamlStream.close();
                } catch (Exception e) {

                    log.error("加载内置方法加载流失败", e);
                }
            }
        }
    }

    public Constructor getBuiltInEntityCollectionContructor() {

        Constructor constructor = new Constructor(ResourceCollections.class);


        TypeDescription entityCollectionDescription = new TypeDescription(ResourceCollections.class);
        entityCollectionDescription.putListPropertyType("functionLibs", FunctionLibraryDocument.class);
        entityCollectionDescription.putListPropertyType("resources", ResourceDefinition.class);
        constructor.addTypeDescription(entityCollectionDescription);

        return constructor;
    }

    @Override
    public List<ScriptFunctionLibraryDefinition> functionList() {
        return new ArrayList<>(internalScriptFunctionLibraryManager.values());
    }


    @Override
    public List<ResourceDefinition> resourceList() {

        if (Objects.isNull(resourceCollections)) {
            getResource();
        }
        return resourceCollections.getResources();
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
