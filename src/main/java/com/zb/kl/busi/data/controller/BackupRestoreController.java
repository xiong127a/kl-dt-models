package com.zb.kl.busi.data.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RuntimeUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.spring.boot.autoconfigure.DataSourceProperty;
import com.baomidou.dynamic.datasource.spring.boot.autoconfigure.DynamicDataSourceProperties;
import com.zb.kl.busi.data.service.impl.BackupServiceImpl;
import com.zb.kl.busi.data.service.impl.RestoreServiceImpl;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.Map;

/**
 * .
 *
 * @author qianyue
 * @since 2024-12-02
 */
@Slf4j
@Api(tags = "备份恢复")
@RestController
@RequestMapping("/backupRestore")
public class BackupRestoreController {

    @Resource
    private BackupServiceImpl backupService;
    @Resource
    private RestoreServiceImpl restoreService;
    @Resource
    private DynamicDataSourceProperties properties;

    @ApiOperation(value = "备份")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "json", value = "版本号JSON", paramType = "query", dataType = "JSON")
    })
    @PostMapping("/backup")
//    public APIResponse<Object> backup(@RequestParam(value = "version", required = false) String version) {
    public APIResponse<Object> backup(@RequestBody(required = false) JSONObject json) {
        log.info("enter BackupRestoreController.backup::json::{}", json);

        return backupService.backupAll(json.getString("version"));
    }

    @ApiOperation(value = "恢复")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "json", value = "对象名JSON", paramType = "query", dataType = "JSON")
    })
    @PostMapping("/restore")
    public APIResponse<Object> restore(@RequestBody JSONObject json) {
        log.info("enter BackupRestoreController.restore::json::{}", json);
        String objectName = json.getString("objectName");
        if (StrUtil.isBlank(objectName)) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "请传入正确的参数！");
        }
        return restoreService.restoreAll(objectName);
    }

    @ApiOperation(value = "恢复（上传）", notes = "恢复（上传）")
    @PostMapping("/uploadAndRestore")
    public APIResponse<Object> uploadAndRestore(@RequestParam(value = "multipartFile") @RequestPart MultipartFile multipartFile) throws Exception {
        if (multipartFile == null || multipartFile.isEmpty()) {
            return APIResponse.failure(1, "upload 参数为null");
        }
        return restoreService.uploadAndRestore(multipartFile);
    }

//    @ApiOperation(value = "上传图片",notes = "上传图片")
//    @PostMapping("/upload/{id}")
//    public Object filesUpload(@PathVariable("id") String id,
//                              @RequestBody MultipartFile multipartFile) throws Exception {
//        if(multipartFile == null || multipartFile.isEmpty() || StringUtils.isEmpty(id)){
//            return APIResponse.failure(7, "filesUpload 参数为null");
//        }
//        String fileName = multipartFile.getOriginalFilename();
//        File file = FileUtil.multiToFile(multipartFile);
//        return entityService.filesUpload(id, fileName, file);
//    }

    @ApiOperation(value = "没课", notes = "没课", hidden = true)
    @PostMapping("/meike")
    public APIResponse<Object> meike() throws Exception {
        Map<String, DataSourceProperty> datasource = properties.getDatasource();
        DataSourceProperty master = datasource.get("master");
        log.info("Execute result is [{}]", master.getUrl());
        log.info("Execute result is [{}]", master.getUsername());
        log.info("Execute result is [{}]", master.getPassword());
        return APIResponse.success();
    }

    @ApiOperation(value = "没课2", notes = "没课2", hidden = true)
    @PostMapping("/meike2")
    public APIResponse<Object> meike2() throws Exception {
        String databaseName = "kl_dt_models";
        String rootDir = "/opt/";
        String user = "root";
        String password = "Jd2019";
        String host = "192.168.5.163";
        String result = backupService.optDatabase(databaseName, rootDir + "model_dump.kld", user, password, host);
        log.info("模型备份结果：" + result);
        return APIResponse.success(result);
    }

    @ApiOperation(value = "没课3", notes = "没课3", hidden = true)
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "command", value = "命令", paramType = "query", dataType = "String",example = "mysqldump -uroot -pJd2019 -h192.168.5.163 kl_dt_models  --ignore-table=kl_dt_models.backup_restore_record"),
            @ApiImplicitParam(name = "destFile", value = "目标文件", paramType = "query", dataType = "String",example = "/opt/test_dump.kld")
    })
    @PostMapping("/meike3")
    public APIResponse<Object> meike3(String command, String destFile) throws Exception {
        String content = RuntimeUtil.execForStr(command);
        FileUtil.appendUtf8String(content, destFile);

        return APIResponse.success(content);
    }

    @ApiOperation(value = "没课4", notes = "没课4", hidden = true)
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "command", value = "命令", paramType = "query", dataType = "String",example = "mysqldump -uroot -pJd2019 -h192.168.5.163 kl_dt_models  --ignore-table=kl_dt_models.backup_restore_record"),
            @ApiImplicitParam(name = "destFile", value = "目标文件", paramType = "query", dataType = "String",example = "/opt/test_dump.kld")
    })
    @PostMapping("/meike4")
    public APIResponse<Object> meike4(String command, String destFile) throws Exception {
//        String content = RuntimeUtil.execForStr(command);
//        FileUtil.appendUtf8String(content, destFile);

        String content = null;
        ProcessBuilder processBuilder = new ProcessBuilder();
        command = command + " > " + destFile;
        log.info("Command::" + command);
        processBuilder.command("bash", "-c", command);

        StringBuilder output = new StringBuilder();
        try {
            Process process = processBuilder.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append(File.separator);
            }

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                content = output.toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return APIResponse.success(content);
    }


}
