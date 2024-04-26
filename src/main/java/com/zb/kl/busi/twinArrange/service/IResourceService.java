package com.zb.kl.busi.twinArrange.service;

import com.zb.kl.busi.twinArrange.vo.assistance.FunctionLibraryDocument;
import com.zb.kl.kldtcommons.metadata.ResourceDefinition;
import com.zb.kl.kldtcommons.metadata.ScriptFunctionLibraryDefinition;

import java.util.List;

public interface IResourceService {

    /**
     * 内置方法列表
     * @return 方法列表
     */
    List<ScriptFunctionLibraryDefinition> functionList();

    /**
     * 内置资源列表
     * @return 资源列表
     */
    List<ResourceDefinition> resourceList();

    /**
     * 查询资源元数据
     * @param resourceName 资源名称
     * @return
     */
    Object resourceSelfMetadata(String resourceName);
}
