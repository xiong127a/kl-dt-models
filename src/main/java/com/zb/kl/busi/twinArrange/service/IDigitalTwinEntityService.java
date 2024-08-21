package com.zb.kl.busi.twinArrange.service;

import java.util.List;

/**
 * <p>
 * 构建-数字模型 服务类
 * </p>
 *
 * @author guoxinchao
 * @since 2024-01-26 16:57:49
 */
public interface IDigitalTwinEntityService {

    /**
     * 查询孪生体实体数量
     * @param arrangeTwinIdList 编排孪生体id列表
     * @return 孪生体实体数量
     */
    Long instanceTwinCount(List<String> arrangeTwinIdList);
}
