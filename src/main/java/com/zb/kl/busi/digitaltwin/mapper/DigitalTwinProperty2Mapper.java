package com.zb.kl.busi.digitaltwin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinProperty2;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinPropertyVo;
import org.apache.ibatis.annotations.Param;


/**
 * <p>
 * 孪生体属性和孪生体关系的表 Mapper 接口
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:34:35
 */
public interface DigitalTwinProperty2Mapper extends BaseMapper<DigitalTwinProperty2>{

    /**
     * 获取孪生体属性列表
     * @param page
     * @param digitalTwinProperty
     * @return
     */
    IPage<DigitalTwinProperty2> getPropertyPageList(IPage<DigitalTwinProperty2> page,@Param("pro") DigitalTwinPropertyVo digitalTwinProperty);

    /**
     * 获取孪生体属性的详情
     * @param id
     * @return
     */
    DigitalTwinProperty2 getPropertyById(@Param("id") String id);

}