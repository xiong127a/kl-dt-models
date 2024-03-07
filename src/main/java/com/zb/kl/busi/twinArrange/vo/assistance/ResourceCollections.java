package com.zb.kl.busi.twinArrange.vo.assistance;

import com.zb.kl.kldtcommons.metadata.ResourceDefinition;
import lombok.Data;

import java.util.List;

/**
 * 内置辅助资源和函数
 * @author gxc
 * @since 2024-02-01
 */
@Data
public class ResourceCollections {

    private String version;


    private List<FunctionLibraryDocument> functionLibs;

    private List<ResourceDefinition> resources;
}
