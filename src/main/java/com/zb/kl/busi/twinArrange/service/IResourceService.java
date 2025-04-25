package com.zb.kl.busi.twinArrange.service;

import com.alibaba.fastjson2.JSONArray;
import com.zb.kl.kldtmetadata.metadata.ResourceDefinition;
import com.zb.kl.kldtmetadata.metadata.ScriptFunctionLibraryDefinition;

import java.util.List;
import java.util.Map;

public interface IResourceService {

    /**
     * 内置方法列表
     * @return 方法列表
     */
    List<ScriptFunctionLibraryDefinition> functionList();

    JSONArray getFunctionList();
    /**
     * 内置资源列表
     * @return 资源列表
     */
    List<ResourceDefinition> resourceList();

    JSONArray  getResourceList();

    /**
     * 查询资源元数据
     * @param resourceName 资源名称
     * @return
     */
    Object resourceSelfMetadata(String resourceName);
}
