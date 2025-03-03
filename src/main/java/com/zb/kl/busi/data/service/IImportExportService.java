package com.zb.kl.busi.data.service;

import com.zb.kl.common.APIResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;

/**
 * 导入导出服务
 *
 * @author qianyue
 * @since 2024-12-26
 */
public interface IImportExportService {

    /**
     * 导入主方法
     * @param multipartFile 导入的文件
     * @return 响应
     */
    APIResponse<Object> mainImport(MultipartFile multipartFile);

    /**
     * 模型导入
     * @param multipartFile 导入的文件
     * @return 响应
     */
    APIResponse<Object> modelImport(MultipartFile multipartFile);

    /**
     * 导出主方法
     * @param codeList 模型code集合
     * @param isRelation 是否导出关联的模型
     * @return 打包后的文件
     */
    File mainExport(List<String> codeList, boolean isRelation);

    /**
     * 模型导出
     * @param codeList 模型code集合
     * @param isRelation 是否导出关联的模型
     * @return 打包后的文件
     */
    File modelExport(List<String> codeList, boolean isRelation);
}
