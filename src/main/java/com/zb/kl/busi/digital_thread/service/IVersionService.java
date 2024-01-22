package com.zb.kl.busi.digital_thread.service;

import com.zb.kl.busi.digital_thread.vo.VersionVo;
import com.zb.kl.common.PageInfo;

/**
 * @author: guo hao
 * @date: 2024/1/22 15:13
 * @description: 版本 service
 */
public interface IVersionService {

    /**
     * 分页查询版本
     * @param projectCode
     * @param code
     * @#param currentPage
     * @param pageSize
     * @param versionType
     * @return
     */
    PageInfo<VersionVo> listVersionPage(Long projectCode, Long code, Long currentPage, Long pageSize, int versionType);

    /**
     * 删除版本
     * @param projectCode
     * @param code
     * @param version
     * @param versionType
     */
    void deleteVersion(Long projectCode, Long code, int version, int versionType);

}
