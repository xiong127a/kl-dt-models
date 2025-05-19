package com.zb.kl.busi.twinArrange.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.zb.kl.busi.twinArrange.controller.AssistanceController;
import com.zb.kl.busi.twinArrange.service.IResourceService;
import com.zb.kl.busi.twinArrange.vo.assistance.JSCodeSegment;
import com.zb.kl.busi.twinArrange.vo.assistance.JSCodeSegmentCollection;
import com.zb.kl.busi.twinArrange.vo.assistance.JSCodeSegments;
import com.zb.kl.kldtmetadata.metadata.ResourceDefinition;
import com.zb.kl.kldtmetadata.metadata.ScriptFunctionLibraryDefinition;
import com.zb.kl.kldtskeleton.parser.InternalResourceParser;
import com.zb.kl.kldtskeleton.parser.managers.InternalResourceManager;
import com.zb.kl.kldtskeleton.parser.managers.InternalScriptFunctionLibraryManager;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.yaml.snakeyaml.TypeDescription;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.annotation.Resource;
import java.io.InputStream;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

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
    public JSONArray getFunctionList() {
        JSONArray jsonArray = new JSONArray();
        List<ScriptFunctionLibraryDefinition> list = functionList();
        if (CollectionUtils.isEmpty(list)) {
            return jsonArray;
        }
        jsonArray = JSONArray.parse(JSONObject.toJSONString(list));

        Map<String, Map<String, String>> mapResult = getJSSegmentsMap("js_builtin_function.yaml");
        if (CollectionUtils.isEmpty(mapResult)) {
            return jsonArray;
        }
        for (Object function : jsonArray) {
            JSONObject json = (JSONObject) function;
            String code = json.getString("code");  //大类名称
            if (StrUtil.isBlank(code)) {
                continue;
            }

            Map<String, String> sampleMap = mapResult.get(code);  //获取注释代码
            if (CollectionUtils.isEmpty(sampleMap)) {
                continue;
            }
            json.getJSONArray("functions").forEach(v -> {
                JSONObject jb = (JSONObject) v;
                String description = sampleMap.get(jb.getString("code"));  //将最新的注释塞入函数的描述里面
                jb.put("sample", description);
            });


        }
        return jsonArray;
    }

    @Override
    public List<ResourceDefinition> resourceList() {
        return new ArrayList<>(internalResourceManager.values());
    }

    @Override
    public JSONArray getResourceList() {
        JSONArray jsonArray = new JSONArray();
        List<ResourceDefinition> list = resourceList();
        if (CollectionUtils.isEmpty(list)) {
            return jsonArray;
        }
        jsonArray = JSONArray.parse(JSONObject.toJSONString(list));
        Map<String, Map<String, String>> mapResult = getJSSegmentsMap("js_code_resources.yaml");
        if (CollectionUtils.isEmpty(mapResult)) {
            return jsonArray;
        }
        for (Object definition : jsonArray) {
            JSONObject json = (JSONObject) definition;
            String code = json.getString("code");  //大类名称
            if (StrUtil.isBlank(code)) {
                continue;
            }
            Map<String, String> sampleMap = mapResult.get(code);  //获取注释代码
            if (CollectionUtils.isEmpty(sampleMap)) {
                continue;
            }
            json.getJSONArray("services").forEach(v -> {
                JSONObject jb = (JSONObject) v;
                String description = sampleMap.get(jb.getString("code"));  //将最新的注释塞入函数的描述里面
                jb.put("sample", description);

            });


        }

        return jsonArray;
    }

    @Override
    public Object resourceSelfMetadata(String resourceName) {
        ResourceDefinition resourceDefinition = null;
        for (ResourceDefinition resource : resourceList()) {
            if (Objects.equals(resourceName, resource.getName())) {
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

    /**
     * 解析yaml文件中的内容
     *
     * @param ymlFileName yml文件的名称
     * @return
     */
    public Map<String, Map<String, String>> getJSSegmentsMap(String ymlFileName) {
        Map<String, Map<String, String>> mapResult = new LinkedHashMap<>();
        //此处解析带有注释的yml，文件名为：js_code_resources.yaml
        InputStream is = null;
        try {

            JSCodeSegmentCollection jsCodeSegmentCollection = new JSCodeSegmentCollection();
            Yaml yaml = new Yaml(getJSCodeSegmentCollectionContructor());

            is = AssistanceController.class.getClassLoader().getResourceAsStream(ymlFileName);

            if (null == is) {
                log.warn("Javascript code segment configuation file not found.");
            } else {
                jsCodeSegmentCollection = (JSCodeSegmentCollection) yaml.load(is);
                log.info("Load Javascript code segment entity successful.");
            }
            List<JSCodeSegments> segments = jsCodeSegmentCollection.getSegments();

            if (!CollectionUtils.isEmpty(segments)) {
                Map<String, JSCodeSegments> groupMap = segments.stream().collect(Collectors.toMap(JSCodeSegments::getCategory, Function.identity(), (oldValue, newValue) -> oldValue));
                if (!CollectionUtils.isEmpty(groupMap)) {
                    for (Map.Entry<String, JSCodeSegments> mp : groupMap.entrySet()) {
                        String key = mp.getKey();  //分类
                        List<JSCodeSegment> list = mp.getValue().getSegments();
                        if (!CollectionUtils.isEmpty(list)) {
                            Map<String, String> map = mp.getValue().getSegments().stream().collect(Collectors.toMap(JSCodeSegment::getName, JSCodeSegment::getSample));
                            mapResult.put(key, map);

                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("解析yml文件异常，异常信息为：.", e);
        } finally {
            if (null != is) {

                try {

                    is.close();
                } catch (Exception e) {

                    log.error("Close the Javascript code segment configuation file error.", e);
                }
            }
        }
        return mapResult;
    }

    public static Constructor getJSCodeSegmentCollectionContructor() {

        Constructor constructor = new Constructor(JSCodeSegmentCollection.class);

        TypeDescription segmentsDescroption = new TypeDescription(JSCodeSegments.class);
        segmentsDescroption.putListPropertyType("segments", JSCodeSegment.class);
        constructor.addTypeDescription(segmentsDescroption);

        TypeDescription segmentCollectionDescription = new TypeDescription(JSCodeSegmentCollection.class);
        segmentCollectionDescription.putListPropertyType("segments", JSCodeSegments.class);
        constructor.addTypeDescription(segmentCollectionDescription);

        return constructor;
    }

}
