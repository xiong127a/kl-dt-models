package com.zb.kl.busi.digitaltwin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digitaltwin.dto.TwinRelation;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinRelationVo;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.entity.DigitalTwinRelation;

import java.util.List;


/**
 * <p>
 * 孪生体关系的表 服务类
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:35:15
 */
public interface IDigitalTwinRelationService extends IService<DigitalTwinRelation> {

    /**
     * 分页查询列表
     * @param digitalTwinRelation 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<DigitalTwinRelation>> getDigitalTwinRelationPageList(DigitalTwinRelationVo digitalTwinRelation);

    /**
     * 按条件查询列表
     * @param twinId 左侧孪生体树的id
     * @return
     */
    APIResponse<List<DigitalTwinRelation>> getDigitalTwinRelationList(String twinId);

    /**
     * 孪生体关系详情
     * @param id
     * @return
     */
    APIResponse<DigitalTwinRelation> getRelationDetailById(String id);

    /**
     * 新增或者更新
     * @param digitalTwinRelation 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateDigitalTwinRelation(DigitalTwinRelation digitalTwinRelation);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteDigitalTwinRelation(String ids);

    /**
     * 根据孪生体Id查询孪生体关系列表
     * @param twinId
     * @return
     */
    APIResponse<List<DigitalTwinRelation>> getDigitalTwinRelationByTwinId(String twinId);

    List<TwinRelation> getOrganizationRelation(String twinCode, String twinRelationCode);

    List<TwinRelation> getRelationTwin(String twinCode);
}