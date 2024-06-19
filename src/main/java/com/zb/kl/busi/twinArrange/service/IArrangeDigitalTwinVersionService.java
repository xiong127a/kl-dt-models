package com.zb.kl.busi.twinArrange.service;

import com.zb.kl.busi.twinArrange.vo.ArrangeTwinVersionEnableVo;
import com.zb.kl.busi.twinArrange.vo.ArrangeTwinVersionVo;

import java.util.List;


/**
 * <p>
 * 孪生体编排发布版本 服务类
 * </p>
 *
 * @author gxc
 * @since 2024-02-28 14:44:19
 */
public interface IArrangeDigitalTwinVersionService {


    /**
     * 版本列表
     * @param twinId 孪生体id
     * @param abilityId 能力中心id
     * @return 版本列表
     */
    List<ArrangeTwinVersionVo> twinVersion(String twinId, String abilityId);

    /**
     * 孪生体历史版本启用
     * @param versionEnableVo
     */
    void twinVersionEnable(ArrangeTwinVersionEnableVo versionEnableVo);
}
