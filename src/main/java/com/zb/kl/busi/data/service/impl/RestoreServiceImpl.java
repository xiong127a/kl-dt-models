package com.zb.kl.busi.data.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.extra.compress.CompressUtil;
import cn.hutool.extra.compress.extractor.Extractor;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zb.kl.busi.data.entity.BackupRestoreRecord;
import com.zb.kl.busi.data.service.IRestoreService;
import com.zb.kl.busi.digital_thread.service.IExecutorService;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.enumerate.ExecStatus;
import com.zb.kl.enumerate.RecordType;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtmetadata.types.ModelType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * .
 *
 * @author qianyue
 * @since 2024-12-09
 */
@Slf4j
@Component
public class RestoreServiceImpl extends BRServiceImpl implements IRestoreService {


    @Value("${app.http.builder-restore-url}")
    private String restoreUrl;

    @Resource
    private IModelInformationService modelInformationService;
    @Resource
    private IExecutorService executorService;

    public APIResponse<Object> handle(String version, String url) {

        return restoreAll(version);
    }

    public APIResponse<Object> uploadAndRestore(MultipartFile multipartFile) {
        //获取文件名称
        String filename =  multipartFile.getOriginalFilename();
        String newFilename = "UPLOAD" + System.currentTimeMillis() + "__" + filename;
        String tmpNewFilename = "TEMP" + System.currentTimeMillis() + "__" + newFilename;
        String tmpNewFile = tempPackageDir +tmpNewFilename;
//        minioComponent.removeObject(bucketName, newFilename);

        InputStream inputStream = null;
        try {
            inputStream = multipartFile.getInputStream();
            FileUtil.writeFromStream(inputStream, tmpNewFile);
            String md5 = getMD5(filename);
            String tempMD5 = SecureUtil.md5(new FileInputStream(tmpNewFile));
            if (!tempMD5.equals(md5)) {
                return APIResponse.failure(1, "文件异常，请检查文件来源！");
            }
            boolean upload = upload(newFilename, new FileInputStream(tmpNewFile));
            if (upload) {
                FileUtil.del(tmpNewFile);
                return this.restoreAll(newFilename, true);
            }
            return APIResponse.failure();
        } catch (IOException e) {
            throw new GlobalException(e.getMessage());
        }
    }

    public boolean upload(File file) {
        try {
            return upload(file.getName(), new FileInputStream(file));
        } catch (FileNotFoundException e) {
            throw new  GlobalException("上传的文件不存在！");
        }
    }

    public boolean upload(String filename, InputStream inputStream) {
        try {
            minioComponent.putObject(bucketName, filename, inputStream, "application/zip");
            return true;
        } catch (Exception e) {
            throw new GlobalException("上传的文件不存在！！");
        }
    }

    private String getMD5(String filename) {
        if (StrUtil.isNotEmpty(filename)) {
            String mainName = FileUtil.mainName(filename);
            String[] s = mainName.split("_");
            return s[s.length - 1];
        }
        return null;
    }

    @Override
    public APIResponse<Object> restoreAll(String objectName) {
        return restoreAll(objectName, false);
    }

    public APIResponse<Object> restoreAll(String objectName, boolean isUpload) {

        APIResponse<Object> presentResponse = ifPresentProgressing();
        if (!ResponseCode.SUCCESS.getCode().equals(presentResponse.getCode())) {
            return presentResponse;
        }

        // 生成记录id
        String recordId = IdUtil.simpleUUID();
        // 生成记录并保存
        saveRecord(recordId, null, objectName);
        // 操作日志
        updateProgressOrNote(recordId, 5, "还原操作开始...");

        try {
            String currDateFormat = DateUtil.format(new Date(), "yyyyMMddHHmmss");
            // 下载
            updateProgressOrNote(recordId, 25, "备份包下载操作开始...");
            File downloadFile = download(objectName, currDateFormat);
            if (downloadFile == null) {
                updateProgressOrNote(recordId, 27, "备份包下载操作失败！", ExecStatus.FAILED);
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "备份管理中心没有此备份文件！");
            }
            // 解压数据包
            updateProgressOrNote(recordId, 45, "解压备份包开始...");
            File targetDir = handlePackage(downloadFile, currDateFormat);
            if (targetDir == null) {
                updateProgressOrNote(recordId, 47, "解压备份包失败", ExecStatus.FAILED);
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "备份文件解压失败！");
            }
            // 模型定义恢复
            updateProgressOrNote(recordId, 65, "模型还原开始...");
            APIResponse<Object> responseModel = restoreModel(targetDir.getPath());
            if (!responseModel.getCode().equals(ResponseCode.SUCCESS.getCode())) {
                updateProgressOrNote(recordId, 67, "模型数据还原失败！", ExecStatus.FAILED);
                throw new GlobalException(responseModel.getMsg());
            }
            // Builder数据恢复
            updateProgressOrNote(recordId, 75, "构建数据还原开始...");
            APIResponse<Object> responseBuilder = restoreBuilder(targetDir.getPath());
            if (!responseBuilder.getCode().equals(ResponseCode.SUCCESS.getCode())) {
                updateProgressOrNote(recordId, 77, "构建数据还原失败！", ExecStatus.FAILED);
                throw new GlobalException(responseBuilder.getMsg());
            }
            // 实体及实体缓存恢复
            restoreEntity(null);
            // 线程恢复（多芬数据）
            updateProgressOrNote(recordId, 80, "线程数据还原开始...");
            APIResponse<Object> responseThread = restoreThread(targetDir.getPath());
            if (!responseThread.getCode().equals(ResponseCode.SUCCESS.getCode())) {
                updateProgressOrNote(recordId, 82, "线程数据还原失败！", ExecStatus.FAILED);
                throw new GlobalException(responseThread.getMsg());
            }

            updateProgressOrNote(recordId, 85, "MINIO数据还原开始...");
            APIResponse<Object> responseMinio = restoreMinio(targetDir.getPath());
            if (!responseMinio.getCode().equals(ResponseCode.SUCCESS.getCode())) {
                updateProgressOrNote(recordId, 87, "MINIO数据还原失败！", ExecStatus.FAILED);
                throw new GlobalException(responseMinio.getMsg());
            }

            // 恢复孪生体可执行对象（实例）
            updateProgressOrNote(recordId, 95, "可执行实例数据还原开始...");
            APIResponse<Object> responseExecObj = this.restoreExecObj();
            if (!responseExecObj.getCode().equals(ResponseCode.SUCCESS.getCode())) {
                updateProgressOrNote(recordId, 97, "可执行实例数据还原失败！", ExecStatus.FAILED);
                throw new GlobalException(responseExecObj.getMsg());
            }
            updateProgressOrNote(recordId, 100, "还原操作完成！", ExecStatus.SUCCESS);
        } catch (Exception e) {
            failedStatus(recordId);
            throw new GlobalException(e.getMessage());
        }
        // 保存操作记录
//        saveRecord("", objectName);
        return APIResponse.success();
    }

    private File download(String objectName, String dateFormat) {
        String downloadFile = tempPackageDir + "DOWNLOAD" + dateFormat + "__" + objectName;
        File file = new File(downloadFile);
        if (file.exists()) {
            FileUtil.del(file);
        }
        return minioComponent.download2(bucketName, objectName, downloadFile);
    }

    public String optDatabase(String dbName, String user, String password, String host, File dataFile) {
        String command;
        if (host == null) {
//            command = String.format("mysqldump -u%s -p%s %s  >\"%s\"", user, password, dbName, newName);
            command = String.format("mysql -u%s -p%s %s < %s", user, password, dbName, dataFile);
        } else {
//            command = String.format("mysqldump -u%s -p%s -h%s %s  >\"%s\"", user, password, host, dbName, newName);
            command = String.format("mysql -u%s -p%s -h%s %s < %s", user, password, host, dbName, dataFile);
        }

        System.out.println("Command: " + command);

//        String content = RuntimeUtil.execForStr(command);
////        FileUtil.appendUtf8String(content, newName);
//        return content;

        ProcessBuilder processBuilder = new ProcessBuilder();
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
                return output.toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return "";
    }

    private File handlePackage(File file, String dateFormat) {

        try (Extractor extractor = CompressUtil.createExtractor(CharsetUtil.CHARSET_UTF_8, ArchiveStreamFactory.ZIP, file)) {
            File targetDir = new File(tempPackageDir + "DOWNLOAD" + dateFormat + "_restore");
            extractor.extract(targetDir);
            return targetDir;
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return null;
    }

    @Override
    public APIResponse<Object> restoreModel(String dataDir) {
        String databaseName = getDatabaseName();
        String host = getHost();
        String user = getUsername();
        String password = getPassword();

        if (StrUtil.isEmpty(databaseName) ||
                StrUtil.isEmpty(host) ||
                StrUtil.isEmpty(user) ||
                StrUtil.isEmpty(password)) {
            return APIResponse.failure();
        }
        String result = optDatabase(databaseName, user, password, host, new File(dataDir + "/model/model_dump.kld"));
        log.info("Restore [models] mysql result ====> " + result);
        return APIResponse.success();
    }

    @Override
    public APIResponse<Object> restoreBuilder(String dataDir) {
        String builderDir = dataDir + "/builder";
        File[] filenameList = FileUtil.ls(builderDir);
        if (filenameList.length == 0) {
            log.warn("备份数据包解压后builder目录内无数据文件！");
            return APIResponse.failure();
        }
        File bakBuilderFile = filenameList[0];

        upload(bakBuilderFile);

        Map<String, Object> params = new HashMap<>();
        params.put("bucketName", bucketName);
        params.put("objectName", bakBuilderFile.getName());
        String result = HttpUtil.post(restoreUrl, params);
        if (StrUtil.isNotEmpty(result)) {
            JSONObject resultObj = null;
            try {
                resultObj = JSON.parseObject(result);
            } catch (Exception e) {
                log.error("调用构建服务恢复构建数据时结果异常！{}", result);
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "调用构建服务恢复构建数据时结果异常！");
            }
            int code = resultObj.getIntValue("code");
            if (code == ResponseCode.SUCCESS.getCode()) {
                String data = resultObj.getString("data");
                return APIResponse.success(data);
            } else {
                String msg = resultObj.getString("msg");
                return APIResponse.failure(ResponseCode.FAILED.getCode(), msg);
            }
        }
        return APIResponse.failure();
    }

    @Override
    public APIResponse<Object> restoreEntity(String version) {
        return null;
    }

    @Override
    public APIResponse<Object> restoreThread(String dataDir) {
        String result = optDatabase("dolphinscheduler_yjh", "root", "Jd2019", "192.168.5.163", new File(dataDir + "/thread/thread_dump.kld"));
        log.info("Restore [thread] mysql result ====> " + result);
        return APIResponse.success();
    }

    public APIResponse<Object> restoreExecObj() {
        LambdaQueryWrapper<ModelInformation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelInformation::getCode, ModelType.DigitalTwin.name());
        List<ModelInformation> list = modelInformationService.list(wrapper);
        if (list.size() != 1) {
            return APIResponse.failure(ResponseCode.FAILED.getCode(), "DigitalTwin模型不能存在多个！");
        }
        ModelInformation modelInformation = list.get(0);
        try {
            restoreExecObj(modelInformation.getId());
            return APIResponse.success();
        } catch (Exception e) {
            throw new GlobalException(e.getMessage());
        }
    }

    @Override
    public APIResponse<Object> restoreMinio(String dataDir) {
        String minioRoot = dataDir + "/minio/";
        File[] fileArr = FileUtil.ls(minioRoot); // TODO  重新打包测试
        if (fileArr.length == 0) {
            log.info("MinIO目录下没有桶！");
        }
        for (File bucket : fileArr) {
            minioComponent.delBucket(bucket.getName());
            minioComponent.makeBucket(bucket.getName());
            List<String> objectNameList = FileUtil.listFileNames(bucket.getPath());
            for (String objectName : objectNameList) {
                InputStream inputStream = null;
                File file = null;
                try {
                    file = FileUtil.file(bucket.getPath() + "/" + objectName);
                    inputStream = new FileInputStream(file);
                } catch (FileNotFoundException e) {
                    throw new RuntimeException(e);
                }
                minioComponent.putObject(bucket.getName(), objectName, inputStream, this.getContentType(file.getPath()));
            }
        }

        return APIResponse.success();
    }

    /**
     * 获取目标文件的ContentType类型，自定义类型的统一返回"application/zip"
     * @param file 文件地址
     * @return 目标文件的ContentType类型
     */
    private String getContentType(String file) {
        Path path = Paths.get(file);
        try {
            String contentType = Files.probeContentType(path);
            if (contentType == null) {
                contentType = "application/zip";
            }
            return contentType;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) {
//        String file0 = "D:\\testtest\\kunlun_origin_20241209195654__UPLOAD__kunlun_帝_20241209165518_87608719e7889d8cee0c79aca3b50534 (2).kld";
//        String file = "D:\\testtest\\in.zip";
//        String file2 = "D:\\testtest\\10E56F28A6244676BE6FBD092E1C3C3D.txt";
//        String file3 = "D:\\testtest\\1065C764CBCA4E78B8C58FF498A1B750.mp4";
//        String file4 = "D:\\testtest\\10956E886E82454EA18C5F1A0ED64EB6.png";
//        String file5 = "D:\\testtest\\256052DC740B4B25A6B5870E0997D176.docx";
//        Path path0 = Paths.get(file0);
//        Path path = Paths.get(file);
//        Path path2 = Paths.get(file2);
//        Path path3 = Paths.get(file3);
//        Path path4 = Paths.get(file4);
//        Path path5 = Paths.get(file5);
//        try {
//            String s0 = Files.probeContentType(path0);
//            System.out.println("kld:" + s0);
//            String s = Files.probeContentType(path);
//            System.out.println("zip:" + s);
//            String s2 = Files.probeContentType(path2);
//            System.out.println("txt:" + s2);
//            String s3 = Files.probeContentType(path3);
//            System.out.println("mp4:" + s3);
//            String s4 = Files.probeContentType(path4);
//            System.out.println("png:" + s4);
//            String s5 = Files.probeContentType(path5);
//            System.out.println("docx:" + s5);
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }

        String dir = "D:\\testtest";
        List<String> list = FileUtil.listFileNames(dir);
        System.out.println(list);
        System.out.println("----------------------");
        File[] ls = FileUtil.ls(dir);
        for (File file : ls) {
            System.out.println("-" + file.getName());
            System.out.println("1=" + file.getPath());
            System.out.println("2=" + file.getAbsolutePath());
            try {
                System.out.println("3=" + file.getCanonicalPath());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void restoreExecObj(String parentId) {
        if (StrUtil.isNotEmpty(parentId)) {
            return;
        }
        LambdaQueryWrapper<ModelInformation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelInformation::getParentId, parentId);
        List<ModelInformation> list = modelInformationService.list(wrapper);
        if (list.isEmpty()) {
            return;
        }
        for (ModelInformation info : list) {
            Response<Object> objectResponse = executorService.initTwinServiceByTwinCode(info.getCode());
            if (StatusCode.SUCCESS.getCode() != objectResponse.getCode()) {
                throw new GlobalException(objectResponse.getMessage());
            }
            restoreExecObj(info.getId());
        }
    }

    public void saveRecord(String recordId, String version, String objectName) {
        BackupRestoreRecord record = this.initRecord(recordId, version, objectName, RecordType.RESTORE);
        recordService.saveOrUpdate(record);
    }
}
