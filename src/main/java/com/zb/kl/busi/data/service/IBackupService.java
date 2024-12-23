package com.zb.kl.busi.data.service;

import com.zb.kl.common.APIResponse;

/**
 * .
 *
 * @author qianyue
 * @since 2024-12-12
 */
public interface IBackupService {

    /**
     * 备份整体数据
     * @param version 版本号
     * @return 响应
     */
    APIResponse<Object> backupAll(String version);

    /**
     * 备份模型数据
     * @param version 版本号
     * @return 响应
     */
    APIResponse<Object> backupModel(String version);

    /**
     * 备份Builder数据
     * @param version 版本号
     * @return 响应
     */
    APIResponse<Object> backupBuilder(String version);

    /**
     * 备份实体相关数据
     * @param version 版本号
     * @return 响应
     */
    APIResponse<Object> backupEntity(String version);

    /**
     * 备份线程相关数据
     * @param version 版本号
     * @return 响应
     */
    APIResponse<Object> backupThread(String version);

    /**
     * 备份MinIO内数据
     * @return 响应
     */
    APIResponse<Object> backupMinio();
}
