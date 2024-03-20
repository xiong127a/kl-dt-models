package com.zb.kl.busi.twinArrange.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.twinArrange.entity.DigitalTwinEntity;
import com.zb.kl.busi.twinArrange.vo.InstanceTwinQueryVo;
import com.zb.kl.common.PageInfo;

import java.util.List;

/**
 * <p>
 * 构建-数字模型 服务类
 * </p>
 *
 * @author guoxinchao
 * @since 2024-01-26 16:57:49
 */
public interface IDigitalTwinEntityService extends IService<DigitalTwinEntity> {

    /**
     * 分页查询
     *
     * @param instanceTwinQueryVo 孪生体实体查询条件
     * @return 孪生体实例列表
     */
    PageInfo<DigitalTwinEntity> findPage(InstanceTwinQueryVo instanceTwinQueryVo);

    /**
     * 查询孪生体实体数量
     * @param arrangeTwinIdList 编排孪生体id列表
     * @return  孪生体实体数量
     */
    Long instanceTwinCount(List<String> arrangeTwinIdList);

}
