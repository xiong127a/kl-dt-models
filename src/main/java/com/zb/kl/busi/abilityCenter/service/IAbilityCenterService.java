package com.zb.kl.busi.abilityCenter.service;


import com.zb.kl.busi.abilityCenter.vo.AbilityCenterVo;
import com.zb.kl.busi.abilityCenter.vo.QueryAbilityCenterVo;
import com.zb.kl.busi.abilityCenter.vo.SaveAbilityCenterVo;
import com.zb.kl.common.PageInfo;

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

}
