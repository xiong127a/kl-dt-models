package com.zb.kl.busi.file.service.impl;

import com.google.common.collect.Maps;
import com.zb.kl.busi.file.service.UploadService;
import com.zb.kl.config.MinioComponent;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.dto.MinIoUploadResDTO;
import lombok.extern.slf4j.Slf4j;
import org.jodconverter.core.DocumentConverter;
import org.jodconverter.core.document.DefaultDocumentFormatRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * @date 2024/9/12 14:58
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
@Service
public class UploadServiceImpl implements UploadService {
    @Lazy
    @Resource
    private DocumentConverter converter;
    @Resource
    private MinioComponent minioComponent;

    @Value("${minio.multimediaBucketName}")
    private String bucketName;

    @Override
    public Map<String, Object> upload(MultipartFile multipartFile) throws Exception {
        return this.upload(multipartFile, bucketName, "");
    }

    @Override
    public Map<String, Object> upload(MultipartFile multipartFile, String bucketName, String directory) throws Exception {
        if (multipartFile.isEmpty()) {
            log.error("MultipartFile cannot be blank.");

            throw CommonException.error("MultipartFile cannot be blank.");
        }

        MinIoUploadResDTO uploadResDTO = minioComponent.upload(multipartFile, bucketName, directory);

        Map<String, Object> result = Maps.newHashMap();
        result.put("fileName", multipartFile.getOriginalFilename());
        result.put("minFileName", uploadResDTO.getMinFileName());
        result.put("minFileUrl", uploadResDTO.getMinFileUrl());
        result.put("contentType", uploadResDTO.getContentType());

        return result;
    }

    @Override
    public byte[] download(String minFileName) throws IOException {
        try (InputStream inputStream = minioComponent.getObject(bucketName, minFileName)) {

            if (null == inputStream) {
                log.error("minio中文件[minFileName={}]不存在", minFileName);

                throw StatusCodeException.error(StatusCode.E_NOT_FOUND, "minio中文件[minFileName=" + minFileName + "]不存在");
            }
            return inputStreamToByteArray(inputStream);
        }
    }

    @Override
    public void delete(String minFileName) {
        minioComponent.removeObject(bucketName, minFileName);
    }

    public static byte[] inputStreamToByteArray(InputStream inputStream) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] dataChunk = new byte[4096];  // 分块大小（可调整）
        int bytesRead;
        while ((bytesRead = inputStream.read(dataChunk, 0, dataChunk.length)) != -1) {
            buffer.write(dataChunk, 0, bytesRead);  // 分块写入
        }
        buffer.flush();
        return buffer.toByteArray();
    }

    @Override
    public byte[] convertToPdfStream(MultipartFile file) throws Exception {
        try (InputStream inputStream = file.getInputStream();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream();) {
            converter.convert(inputStream).to(outputStream)
                    .as(DefaultDocumentFormatRegistry.PDF)
                    .execute();
            return outputStream.toByteArray();
        }
    }

    @Override
    public byte[] convertToPdfStream(String fileName, String minFileName) throws Exception {
        try (InputStream inputStream = minioComponent.getObject(bucketName, minFileName);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream();) {
            converter.convert(inputStream).to(outputStream)
                    .as(DefaultDocumentFormatRegistry.PDF)
                    .execute();
            return outputStream.toByteArray();
        }
    }

    @Override
    public String getOutputName(MultipartFile file) {
        if (file == null || null == file.getOriginalFilename()) {
            return null;
        }
        String originName = file.getOriginalFilename();
        return getOutputName(originName);
    }

    @Override
    public String getOutputName(String fileName) {
        return fileName.substring(0, fileName.lastIndexOf('.')) + ".pdf";
    }

    @Override
    public boolean isWordOrExcel(MultipartFile file) {
        if (null == file || null == file.getOriginalFilename()) {
            return false;
        }

        return isWordOrExcel(file.getOriginalFilename());
    }

    @Override
    public boolean isWordOrExcel(String fileName) {
        //判断file文件是否为Word或者Excel格式
        if (fileName.endsWith(".doc") || fileName.endsWith(".docx")
                || fileName.endsWith(".xls") || fileName.endsWith(".xlsx")) {
            return true;
        }

        return false;
    }
}
