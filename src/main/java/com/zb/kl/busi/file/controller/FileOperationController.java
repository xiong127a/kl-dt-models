package com.zb.kl.busi.file.controller;


import com.zb.kl.busi.file.service.UploadService;
import com.zb.kl.kldtcommons.utils.response.Response;
import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * @date 2024/9/11 15:48
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Api(tags = "实体属性为文件时操作")
@RequestMapping("/entityPropFile")
@RequiredArgsConstructor
@Slf4j
@RestController
public class FileOperationController {
    private final UploadService uploadService;

    @ApiOperation(value = "上传")
    @ApiImplicitParam(name = "file", value = "文件", required = true, dataType = "MultipartFile", paramType = "query")
    @PostMapping("/upload")
    public Response<Map<String, Object>> upload(@RequestParam("file") MultipartFile multipartFile) {
        log.info("Upload start...");

        try {
            Map<String, Object> result = uploadService.upload(multipartFile);

            log.info("Upload completed [result={}].", result);

            return Response.success(result);
        } catch (Exception e) {
            log.error("Upload error", e);

            return Response.failure();
        }
    }

    @ApiOperation(value = "下载")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "fileName", value = "文件名称", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "minFileName", value = "minio中对象名称", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "contentType", value = "文件类型", required = true, dataType = "String", paramType = "query")
    })
    @PostMapping("/download")
    public ResponseEntity<byte[]> download(@RequestParam("fileName") String fileName,
                                           @RequestParam("minFileName") String minFileName,
                                           @RequestParam("contentType") String contentType) {
        log.info("Download [fileName={} minFileName={} contentType={}] start...", fileName, minFileName, contentType);

        try {
            byte[] bytes = uploadService.download(minFileName);

            // 设置响应头（RFC 5987编码解决中文名问题）
            String outputFilename = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");

            ResponseEntity<byte[]> result = ResponseEntity.ok()
                    .headers(httpHeaders -> {
                        httpHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + outputFilename);
                        httpHeaders.set(HttpHeaders.CONTENT_TYPE, contentType);
                        httpHeaders.set(HttpHeaders.CONTENT_LENGTH, String.valueOf(bytes.length));
                    })
                    .body(bytes);

            log.info("Download [fileName={} minFileName={} contentType={}] completed.", fileName, minFileName, contentType);

            return result;
        } catch (Exception e) {
            log.error("Download error", e);

            return null;
        }
    }

    @ApiOperation(value = "删除")
    @ApiImplicitParam(name = "minFileName", value = "minio中对象名称", required = true, dataType = "String", paramType = "query")
    @GetMapping("/delete")
    public Response<Void> delete(@RequestParam("minFileName") String minFileName) {
        log.info("Delete start[minFileName={}]...", minFileName);

        try {
            uploadService.delete(minFileName);

            log.info("Delete [minFileName={}] completed.", minFileName);

            return Response.success();
        } catch (Exception e) {
            log.error("Delete error", e);

            return Response.failure();
        }
    }

    @ApiOperation(value = "文档转化为PDF字节流")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "file", value = "文件", required = true, dataType = "MultipartFile", paramType = "query")
    })
    @PostMapping("/convertDocumentByFile")
    public ResponseEntity<byte[]> convertDocumentByFile(@RequestParam("file") MultipartFile file) {
        try {
            log.info("Word Excel类型文档[文件名={}]转换PDF二进制流服务执行开始...", file.getOriginalFilename());
            if (!uploadService.isWordOrExcel(file)) {
                log.error("Word Excel类型文档[文件名={}]转换PDF二进制流服务执行失败，文件格式不支持", file.getOriginalFilename());
                return null;
            }

            byte[] pdfBytes = uploadService.convertToPdfStream(file);

            // 设置响应头（RFC 5987编码解决中文名问题）
            String filename = URLEncoder.encode(uploadService.getOutputName(file), StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");

            ResponseEntity<byte[]> response = ResponseEntity.ok()
                    .headers(httpHeaders -> {
                        httpHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "inline; filename*=UTF-8''" + filename);
                        httpHeaders.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE);
                        httpHeaders.set(HttpHeaders.CONTENT_LENGTH, String.valueOf(pdfBytes.length));
                    })
                    .body(pdfBytes);

            log.info("Word Excel类型文档[文件名={}]转换PDF二进制流服务执行完成", file.getOriginalFilename());

            return response;
        } catch (Exception e) {
            log.error("Word Excel类型文档[文件名={}]转换PDF二进制流服务执行失败", file.getOriginalFilename(), e);
            return null;
        }
    }

    @ApiOperation(value = "根据minio中对象名称转化为PDF字节流")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "minFileName", value = "minio中对象名称", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "fileName", value = "文件名称", required = true, dataType = "String", paramType = "query")
    })
    @GetMapping("/convertDocumentByName")
    public ResponseEntity<byte[]> convertDocumentByName(@RequestParam("minFileName") String minFileName, @RequestParam("fileName") String fileName) {
        try {
            log.info("根据文件名称[fileName={}] minio中对象名称[minFileName={} ]将Word Excel类型文档转换PDF二进制流服务执行开始...", fileName, minFileName);

            if (!uploadService.isWordOrExcel(fileName)) {
                log.error("根据文件名称[fileName={}] minio中对象名称[minFileName={} ]将Word Excel类型文档转换PDF二进制流服务执行失败，文件格式不支持", fileName, minFileName);
                return null;
            }

            byte[] pdfBytes = uploadService.convertToPdfStream(fileName, minFileName);

            // 设置响应头（RFC 5987编码解决中文名问题）
            String encodeFilename = URLEncoder.encode(uploadService.getOutputName(fileName), StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");

            ResponseEntity<byte[]> response = ResponseEntity.ok()
                    .headers(httpHeaders -> {
                        httpHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "inline; filename*=UTF-8''" + encodeFilename);
                        httpHeaders.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE);
                        httpHeaders.set(HttpHeaders.CONTENT_LENGTH, String.valueOf(pdfBytes.length));
                    })
                    .body(pdfBytes);

            log.info("Word Excel类型文档[文件名={}]转换PDF二进制流服务执行完成", fileName);

            return response;
        } catch (Exception e) {
            log.error("Word Excel类型文档[文件名={}]转换PDF二进制流服务执行失败", fileName, e);
            return null;
        }
    }

}
