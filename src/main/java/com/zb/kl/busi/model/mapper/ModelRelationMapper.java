package com.zb.kl.busi.model.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zb.kl.busi.model.entity.ModelRelation;
import com.zb.kl.busi.model.vo.ModelRelationGraphRequestVo;
import com.zb.kl.busi.model.vo.ModelRelationGraphResponseVo;
import com.zb.kl.busi.model.vo.ModelRelationInsertVo;

import java.util.List;


/**
 * <p>
 * 关系（孪生体） Mapper 接口
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:25:53
 */
public interface ModelRelationMapper extends BaseMapper<ModelRelation>{

    /**
     * 查询孪生体关系图
     * @param request
     * @return
     */
    List<ModelRelationGraphResponseVo> getTwinRelationGraph(ModelRelationGraphRequestVo request);

    /**
     * 检查组织孪生体和当前孪生体是否已创建“包含”关系
     * @param modelRelationInsertVo
     */
    List<ModelRelation> checkRelation(ModelRelationInsertVo modelRelationInsertVo);

}