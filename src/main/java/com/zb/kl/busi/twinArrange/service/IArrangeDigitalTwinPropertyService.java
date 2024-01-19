package com.zb.kl.busi.twinArrange.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinProperty;
import com.zb.kl.common.APIResponse;

import java.util.List;


/**
 * <p>
 * 孪生体编排属性表 服务类
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:40:46
 */
public interface IArrangeDigitalTwinPropertyService extends IService<ArrangeDigitalTwinProperty> {

    /**
     * 查询属性列表
     * @param arrangeDigitalTwinProperty 孪生体属性
     * @return 孪生体属性列表
     */
    APIResponse<List<ArrangeDigitalTwinProperty>> getArrangeDigitalTwinPropertyList(ArrangeDigitalTwinProperty arrangeDigitalTwinProperty);
}