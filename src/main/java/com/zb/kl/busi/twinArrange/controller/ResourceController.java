package com.zb.kl.busi.twinArrange.controller;

import com.zb.kl.busi.twinArrange.vo.assistance.FunctionLibraryDocument;
import com.zb.kl.busi.twinArrange.vo.assistance.ResourceCollections;
import com.zb.kl.busi.twinArrange.vo.assistance.ResourceDocument;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.yaml.snakeyaml.TypeDescription;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

import java.io.InputStream;
import java.util.Objects;

/**
 *
 *
 * @author 辅助函数和方法
 * @since 2024-02-01
 */
@Slf4j
@Api(value = "辅助函数和方法",tags = "辅助函数和方法")
@RestController
@RequestMapping("/resource")
public class ResourceController {

    public static ResourceCollections resourceCollections = null;

    public void getResource(){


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


    @ApiOperation(value = "辅助方法", notes = "辅助方法")
    @GetMapping(path = "/functionList")
    public Object functionList() {
        if(Objects.isNull(resourceCollections)){
            getResource();
        }

        return APIResponse.success(resourceCollections.getFunctionLibs());
    }

    @ApiOperation(value = "辅助资源", notes = "辅助资源")
    @GetMapping(path = "/resourceList")
    public Object resourceList() {

        if(Objects.isNull(resourceCollections)){
            getResource();
        }
        return APIResponse.success(resourceCollections.getResources());
    }
}
