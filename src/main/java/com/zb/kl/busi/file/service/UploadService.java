package com.zb.kl.busi.file.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * @date 2024/9/12 14:58
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface UploadService {
    Map<String,Object> upload(MultipartFile multipartFile) throws Exception;

    Map<String, Object> upload(MultipartFile multipartFile, String bucketName, String directory) throws Exception;

    byte[] download(String minFileName) throws IOException;

    void delete(String minFileName);

    byte[] convertToPdfStream(MultipartFile file) throws Exception;

    byte[] convertToPdfStream(String fileName, String minFileName) throws Exception;

    String getOutputName(MultipartFile file);

    String getOutputName(String fileName);

    boolean isWordOrExcel(MultipartFile file);

    boolean isWordOrExcel(String fileName);
}
