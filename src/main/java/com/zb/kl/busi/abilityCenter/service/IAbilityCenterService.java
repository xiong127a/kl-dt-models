package com.zb.kl.busi.abilityCenter.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zb.kl.busi.abilityCenter.vo.*;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.ability_center.AbilityCenterStatisticsRequestParam;
import com.zb.kl.kldtmetadata.types.ModelType;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 能力中心 服务类
 * </p>
 *
 * @author gxc
 * @since 2024-01-31 11:24:08
 */
public interface IAbilityCenterService {


    /**
     * 能力中心分页查询包含定义和实例的统计
     * @param queryAbilityCenterVo 查询条件
     * @return 能力中心列表
     */
    PageInfo<AbilityCenterVo> findAbilityCenterPageCount(QueryAbilityCenterVo queryAbilityCenterVo);
    /**
     * 能力中心分页查询
     * @param queryAbilityCenterVo 查询条件
     * @return 能力中心列表
     */
    PageInfo<AbilityCenterVo> findAbilityCenterPage(QueryAbilityCenterVo queryAbilityCenterVo);

    /**
     * 能力中心保存
     * @param abilityCenterVo 保存能力中心对象
     */
    void saveAbilityCenter(SaveAbilityCenterVo abilityCenterVo);

    /**
     * 根据 ids 获取能力中心简介列表
     * @param ids
     * @return
     */
    List<Map<String, String>> listAbilityCenterByIds(Set<String> ids);

    /**
     * 孪生体库的统计信息
     * @param request 请求参数
     * @return
     */
    APIResponse<AbilityCenterDigitalTwinDbVo> digitalTwinStatistics(AbilityCenterStatisticsRequestParam request);

    /**
     * 删除项目
     * @param id 项目id
     */
    void deleteProject(String id);

    /**
     * 图片下载
     * @param imageName 应用id
     * @param response
     * @return
     */
    void fileDownload(String imageName, HttpServletResponse response);

    /**
     * 能力中心服务列表
     * @param code 能力中心code
     * @param modelType 服务类型  数字线程、孪生体
     * @param serviceName 服务名字
     * @param current 当前页数
     * @param size 当前页大小
     * @return 服务列表page
     */
    IPage<AbilityCenterServiceVo> services(String code, ModelType modelType, String serviceName, int current, int size);
}
