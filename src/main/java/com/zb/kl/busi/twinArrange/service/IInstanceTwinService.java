package com.zb.kl.busi.twinArrange.service;

import com.zb.kl.busi.twinArrange.vo.InstanceTwinVo;
import com.zb.kl.common.PageInfo;

/**
 * <p>
 * 构建-数字模型 服务类
 * </p>
 *
 * @author guoxinchao
 * @since 2024-01-26 16:57:49
 */
public interface IInstanceTwinService {

    /**
     * 分页查询
     *
     * @param pageNo 当前页数
     * @param pageSize 分页大小
     * @param twinId 孪生体定义id
     * @param name 孪生体名称
     * @return 孪生体实例列表
     */
    PageInfo<InstanceTwinVo> findPage(Integer pageNo, Integer pageSize, String twinId, String name);

}
