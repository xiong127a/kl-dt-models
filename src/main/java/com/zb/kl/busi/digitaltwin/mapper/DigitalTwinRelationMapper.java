package com.zb.kl.busi.digitaltwin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinRelation;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinRelationVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * <p>
 * 孪生体关系的表 Mapper 接口
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:35:15
 */
public interface DigitalTwinRelationMapper extends BaseMapper<DigitalTwinRelation>{

    /**
     * 获取孪生体关系的分页列表
     * @param page
     * @param digitalTwinRelation
     * @return
     */
    IPage<DigitalTwinRelation> getRelationPageList(IPage<DigitalTwinRelation> page, @Param("relation") DigitalTwinRelationVo digitalTwinRelation);

    /**
     * 获取孪生体关系的图形列表
     * @param twinId  左侧孪生体树的id
     * @return
     */
    List<DigitalTwinRelation> getRelationalGraphList(@Param("twinId") String twinId);


    /**
     * 获取孪生体关系详情
     * @param id  主键id
     * @return
     */
    DigitalTwinRelation getRelationDetailById(@Param("id") String id);

}