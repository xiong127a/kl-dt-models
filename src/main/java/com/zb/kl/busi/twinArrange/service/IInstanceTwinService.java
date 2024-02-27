package com.zb.kl.busi.twinArrange.service;

import com.zb.kl.busi.twinArrange.vo.InstanceTwinQueryVo;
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
     * @param instanceTwinQueryVo 孪生体实体查询条件
     * @return 孪生体实例列表
     */
    PageInfo<InstanceTwinVo> findPage(InstanceTwinQueryVo instanceTwinQueryVo);

}
