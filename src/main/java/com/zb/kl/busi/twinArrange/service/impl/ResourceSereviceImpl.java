package com.zb.kl.busi.twinArrange.service.impl;

import com.zb.kl.busi.twinArrange.controller.AssistanceController;
import com.zb.kl.busi.twinArrange.service.IResourceService;
import com.zb.kl.busi.twinArrange.vo.assistance.FunctionLibraryDocument;
import com.zb.kl.busi.twinArrange.vo.assistance.ResourceCollections;
import com.zb.kl.busi.twinArrange.vo.assistance.ResourceDocument;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.yaml.snakeyaml.TypeDescription;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

import java.io.InputStream;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class ResourceSereviceImpl implements IResourceService {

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
        entityCollectionDescription.putListPropertyType("resources", ResourceDocument.class);
        constructor.addTypeDescription(entityCollectionDescription);

        return constructor;
    }

    @Override
    public List<FunctionLibraryDocument> functionList() {
        if (Objects.isNull(resourceCollections)) {
            getResource();
        }

        return resourceCollections.getFunctionLibs();
    }


    @Override
    public List<ResourceDocument> resourceList() {

        if (Objects.isNull(resourceCollections)) {
            getResource();
        }
        return resourceCollections.getResources();
    }

    @Override
    public Object resourceSelfMetadata(String resourceName){
        return null;
    }
}
