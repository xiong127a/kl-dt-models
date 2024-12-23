package com.zb.kl.busi.data.service;

import com.zb.kl.common.APIResponse;

/**
 * .
 *
 * @author qianyue
 * @since 2024-12-02
 */
public interface IBRService {

    /**
     * 备份整体数据
     * @param version 版本号
     * @return 响应
     */
    APIResponse<Object> handleAll(String version);

    /**
     * 备份模型数据
     * @param version 版本号
     * @return 响应
     */
    APIResponse<Object> handleModel(String version);

    /**
     * 备份Builder数据
     * @param version 版本号
     * @return 响应
     */
    APIResponse<Object> handleBuilder(String version);

    /**
     * 备份实体相关数据
     * @param version 版本号
     * @return 响应
     */
    APIResponse<Object> handleEntity(String version);

    /**
     * 备份线程相关数据
     * @param version 版本号
     * @return 响应
     */
    APIResponse<Object> handleThread(String version);
}
