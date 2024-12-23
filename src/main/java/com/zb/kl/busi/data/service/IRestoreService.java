package com.zb.kl.busi.data.service;

import cn.hutool.core.io.FileUtil;
import com.zb.kl.common.APIResponse;

/**
 * 恢复接口
 *
 * @author qianyue
 * @since 2024-12-12
 */
public interface IRestoreService {

    /**
     * 恢复整体数据
     * @param objectName 版本号
     * @return 响应
     */
    APIResponse<Object> restoreAll(String objectName);

    /**
     * 恢复模型数据
     * @param dataDir 恢复数据包解压后的目录
     * @return 响应
     */
    APIResponse<Object> restoreModel(String dataDir);

    /**
     * 恢复Builder数据
     * @param dataDir 版本号
     * @return 响应
     */
    APIResponse<Object> restoreBuilder(String dataDir);

    /**
     * 恢复实体相关数据
     * @param dataDir 版本号
     * @return 响应
     */
    APIResponse<Object> restoreEntity(String dataDir);

    /**
     * 恢复线程相关数据
     * @param dataDir 版本号
     * @return 响应
     */
    APIResponse<Object> restoreThread(String dataDir);

    /**
     * 恢复可执行对象（必须在restoreBuilder方法之后调用）
     * @see IRestoreService#restoreBuilder(String)
     * @return 响应
     */
    APIResponse<Object> restoreExecObj();

    /**
     * 恢复MinIO数据
     * @return 响应
     */
    APIResponse<Object> restoreMinio(String dataDir);
}
