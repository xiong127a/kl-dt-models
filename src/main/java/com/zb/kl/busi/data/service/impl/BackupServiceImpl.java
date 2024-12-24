package com.zb.kl.busi.data.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RuntimeUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.extra.compress.CompressUtil;
import cn.hutool.extra.compress.archiver.Archiver;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.aspectmodel.entity.*;
import com.zb.kl.busi.data.entity.BackupRestoreRecord;
import com.zb.kl.busi.data.service.IBackupService;
import com.zb.kl.busi.model.entity.*;
import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.enumerate.ExecStatus;
import com.zb.kl.enumerate.RecordType;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.rule.RuleText;
import com.zb.kl.kldtcommons.rule.RuleTextObject;
import io.minio.Result;
import io.minio.errors.*;
import io.minio.messages.Item;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/**
 * .
 *
 * @author qianyue
 * @since 2024-12-02
 */
@Slf4j
@Component
public class BackupServiceImpl extends BRServiceImpl implements IBackupService {

    @Value("${app.http.builder-backup-url}")
    private String builderBackupUrl;
    @Value("${backup-restore-config.minio.bucketName:digital-twin-icon}")
    private String needBackupBucketName;

    private List<Class<?>> entityClassList = new ArrayList<>() {
        {
            /*
            孪生体模型
             */
            add(ModelInformation.class);
            add(ModelProperty.class);
            add(ModelPropertySupport.class);
            add(ModelService.class);
            add(ModelServiceInfo.class);
            add(ModelServiceSupport.class);
            add(ModelSubscription.class);
            add(ModelSubscriptionSupport.class);
            add(ModelEvent.class);
            add(ModelEventField.class);
            add(ModelEventSupport.class);
            add(ModelRelation.class);
            add(ModelRelationProperty.class);
            add(ModelTag.class);
            add(RuleText.class);
            add(RuleTextObject.class);
            /*
            数字模型
             */
            add(AspectModelInformation.class);
            add(AspectModelProperty.class);
            add(AspectModelService.class);
            add(AspectModelServiceParam.class);
            add(AspectModelType.class);
            /*
            DataSchema模型
             */
            add(SchemaModelInformation.class);
            add(SchemaModelProperty.class);
        }
    };

    @Override
    public APIResponse<Object> backupAll(String version) {

        APIResponse<Object> presentResponse = ifPresentProgressing();
        if (!ResponseCode.SUCCESS.getCode().equals(presentResponse.getCode())) {
            return presentResponse;
        }

        // 生成记录id
        String recordId = IdUtil.simpleUUID();
        String currDateStr = DateUtil.format(new Date(), "yyyyMMddHHmmss");
        String objectName = genTempObjectName(version, currDateStr);
        // 生成记录并保存
        saveRecord(recordId, version, objectName);
        // 操作日志
        updateProgressOrNote(recordId, 5, "备份操作开始...");

        try {
            updateProgressOrNote(recordId, 10, "模型备份操作开始...");
            APIResponse<Object> responseModel = backupModel(version);
            if (!ResponseCode.SUCCESS.getCode().equals(responseModel.getCode())) {
                updateProgressOrNote(recordId, 20, "模型备份操作失败！", ExecStatus.FAILED);
                throw new GlobalException(responseModel.getMsg());
            }
            updateProgressOrNote(recordId, 55, "构建数据备份操作开始...");
            APIResponse<Object> responseBuilder = backupBuilder(version);
            if (!ResponseCode.SUCCESS.getCode().equals(responseBuilder.getCode())) {
                updateProgressOrNote(recordId, 57, "构建数据备份操作失败！", ExecStatus.FAILED);
                throw new GlobalException(responseBuilder.getMsg());
            }

            backupEntity(version);
            updateProgressOrNote(recordId, 70, "线程数据备份操作开始...");
            APIResponse<Object> responseThread = backupThread(version);
            if (!ResponseCode.SUCCESS.getCode().equals(responseThread.getCode())) {
                updateProgressOrNote(recordId, 73, "线程数据备份操作失败！", ExecStatus.FAILED);
                throw new GlobalException(responseThread.getMsg());
            }

            updateProgressOrNote(recordId, 75, "MINIO数据备份操作开始...");
            APIResponse<Object> responseMinio = backupMinio();
            if (!ResponseCode.SUCCESS.getCode().equals(responseMinio.getCode())) {
                updateProgressOrNote(recordId, 83, "MINIO数据备份操作失败！", ExecStatus.FAILED);
                throw new GlobalException(responseMinio.getMsg());
            }

            updateProgressOrNote(recordId, 85, "备份数据打包开始...");
            File pkgFile = backupPackage(objectName);
            if (pkgFile == null) {
                updateProgressOrNote(recordId, 73, "备份数据打包失败！", ExecStatus.FAILED);
                throw new GlobalException("备份数据打包失败！");
            }

            // 上传MinIO
            updateProgressOrNote(recordId, 90, "备份数据包上传开始...");
            try {
                upload(pkgFile);
                String objectURL = minioComponent.getObjectURL(bucketName, pkgFile.getName());
                LambdaUpdateWrapper<BackupRestoreRecord> wrapper = new LambdaUpdateWrapper<>();
                wrapper.eq(BackupRestoreRecord::getId, recordId);
                wrapper.set(BackupRestoreRecord::getUrl, objectURL);
                wrapper.set(BackupRestoreRecord::getObjectName, pkgFile.getName());
                recordService.update(wrapper);
            } catch (Exception e) {
                log.error("备份数据包上传异常！" + e.getMessage());
                log.info("备份数据包上传异常2！" + e.getMessage());
                updateProgressOrNote(recordId, 92, "备份数据包上传失败！", ExecStatus.FAILED);
                throw new GlobalException("备份数据包上传失败！");
            }
            // 保存操作记录
//            BackupRestoreRecord build = BackupRestoreRecord.builder().id(recordId).progress(100).status(ExecStatus.SUCCESS).build();
//            saveOrUpdateRecord(build);
            updateProgressOrNote(recordId, 100, "备份操作完成！", ExecStatus.SUCCESS);
        } catch (Exception e) {
            failedStatus(recordId);
            throw new GlobalException(e.getMessage());
        }
        return APIResponse.success();
    }

    @Override
    public APIResponse<Object> backupModel(String version) {
        String rootDir = backupRootDir + "model/";
        File dir = new File(rootDir);
        if (!dir.exists()) {
            FileUtil.mkdir(dir);
        } else {
            FileUtil.clean(dir);
        }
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

        String result = optDatabase(databaseName, rootDir + "model_dump.kld", user, password, host);
        log.info("模型备份结果：" + result);
//        if (StrUtil.isEmpty(result)) {
            return APIResponse.success();
//        }
//        return APIResponse.failure(ResponseCode.FAILED.getCode(), "备份模型数据失败！");
    }

    public APIResponse<Object> backupModel2(String version) {
        String rootDir = backupRootDir + "model/";
        File dir = new File(rootDir);
        if (!dir.exists()) {
            FileUtil.mkdir(dir);
        } else {
            FileUtil.clean(dir);
        }
        try {
            for (Class<?> entityClass : entityClassList) {
                String simpleName = entityClass.getSimpleName();
                log.info("--> entityClass: " + simpleName);
                String beanName = simpleName + "ServiceImpl";
                beanName = StrUtil.lowerFirst(beanName);
                log.info("--> beanName: " + beanName);

//            IService service = (IService) context.getBean(entityClass);
                IService service = (IService) context.getBean(beanName);
                if (service != null) {
                    List<Object> list = service.list();
                    System.out.println("--------------- " + service.getClass() + " list.size:" + list.size());
                    if (!list.isEmpty()) {
                        File file = new File(rootDir + simpleName + extension);
                        List<String> dataList = new ArrayList<>();
                        for (Object data : list) {
                            System.out.println("--- " + JSON.toJSONString(data));
                            dataList.add(JSON.toJSONString(data));
                        }
                        FileUtil.appendUtf8Lines(dataList, file);
                    }
                }
            }
        } catch (NoSuchBeanDefinitionException e) {
            System.out.println("<<<<<<<<<<<<<<<<<<<<<<< NoSuchBeanDefinitionException");
        }
        return null;
    }

    @Override
    public APIResponse<Object> backupBuilder(String version) {
        String rootDir = backupRootDir + "builder/";
        File dir = new File(rootDir);
        if (!dir.exists()) {
            FileUtil.mkdir(dir);
        } else {
            FileUtil.clean(dir);
        }
        Map<String, Object> params = new HashMap<>();
        params.put("name", version);
        String result = HttpUtil.post(builderBackupUrl, params);
        if (StrUtil.isNotEmpty(result)) {
            JSONObject resultObj = JSON.parseObject(result);
            int code = resultObj.getIntValue("code");
            if (code == ResponseCode.SUCCESS.getCode()) {
                JSONObject dataObj = resultObj.getJSONObject("data");
                if (dataObj != null) {
                    String bName = dataObj.getString("bucketName");
                    String oName = dataObj.getString("objectName");
                    File downFile = download(bName, oName, rootDir + oName);
                    if (downFile != null) {
                        return APIResponse.success();
                    }
                }
            } else {
                String msg = resultObj.getString("msg");
                return APIResponse.failure(ResponseCode.FAILED.getCode(), msg);
            }
        }
        return APIResponse.failure(ResponseCode.FAILED.getCode(), "请求备份发布数据失败！");
    }

    private File download(String bucketName, String objectName, String destFile) {
        File file = new File(destFile);
        if (file.exists()) {
            FileUtil.del(file);
        }
        return minioComponent.download2(bucketName, objectName, destFile);
    }

    @Override
    public APIResponse<Object> backupEntity(String version) {
        return null;
    }

    @Override
    public APIResponse<Object> backupThread(String version) {
        String rootDir = backupRootDir + "thread/";
        File dir = new File(rootDir);
        if (!dir.exists()) {
            FileUtil.mkdir(dir);
        } else {
            FileUtil.clean(dir);
        }
        String result = optDatabase(threadDbName, rootDir + "thread_dump.kld", threadUser, threadPassword, threadHost);
        log.info("数字线程备份结果：" + result);
//        if (StrUtil.isEmpty(result)) {
            return APIResponse.success();
//        }
//        return APIResponse.failure(ResponseCode.FAILED.getCode(), "备份线程数据失败！");
    }

    @Override
    public APIResponse<Object> backupMinio() {
        String minioDir = backupRootDir + "minio";
        FileUtil.clean(minioDir);
        try {
            String[] split = needBackupBucketName.split(",");
            for (String bucket : split) {
                log.info("bucketName:{}", bucket);
//                List<String> objectNameList = minioComponent.listObjectNames(bucket);
                Iterable<Result<Item>> results = minioComponent.listObjects(bucket);
                for (Result<Item> result : results) {
                    Item item = result.get();
                    String objectName = item.objectName();
                    if (!item.isDir()) {
                        log.info("bucketName:{}, objectName:{}", bucket, objectName);
                        InputStream inputStream = minioComponent.getObject(bucket, objectName);
                        FileUtil.writeFromStream(inputStream, minioDir + "/" + bucket + "/" + objectName);
                    }
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new GlobalException("备份MINIO数据失败！");
        }
        return APIResponse.success();
    }

//    private void backupMinio(String bucket) {
//        Iterable<Result<Item>> results = minioComponent.listObjects(bucket);
//        for (Result<Item> result : results) {
//            Item item = null;
//            try {
//                item = result.get();
//            } catch (Exception e) {
//                log.error(e.getMessage());
//            }
//            assert item != null;
//            String objectName = item.objectName();
//            if (item.isDir()) {
//                log.info("bucketName:{}, objectName:{}", bucket, objectName);
//                InputStream inputStream = minioComponent.getObject(bucket, objectName);
//                FileUtil.writeFromStream(inputStream, minioDir + "/" + bucket + "/" + objectName);
//            } else {
//                log.info("bucketName:{}, objectName:{}", bucket, objectName);
//                InputStream inputStream = minioComponent.getObject(bucket, objectName);
//                FileUtil.writeFromStream(inputStream, minioDir + "/" + bucket + "/" + objectName);
//            }
//        }
//    }

    public String optDatabase(String dbName, String newName, String user, String password, String host) {
        String command;
        if (host == null) {
            command = String.format("mysqldump -u%s -p%s %s  --ignore-table=%s.backup_restore_record > \"%s\"", user, password, dbName, dbName, newName);
        } else {
            command = String.format("mysqldump -u%s -p%s -h%s %s  --ignore-table=%s.backup_restore_record  > \"%s\"", user, password, host, dbName, dbName, newName);
        }

        System.out.println("Command: " + command);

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
            log.error("执行mysqldump命令异常!" + e.getMessage());
            return null;
        }
        return "";
    }

    public String optDatabase2(String dbName, String newName, String user, String password, String host) {
        String command;
        if (host == null) {
            command = String.format("mysqldump -u%s -p%s %s --ignore-table=%s.backup_restore_record", user, password, dbName, dbName);
        } else {
            command = String.format("mysqldump -u%s -p%s -h%s %s  --ignore-table=%s.backup_restore_record", user, password, host, dbName, dbName);
        }

        System.out.println("Command: " + command);

        String content = RuntimeUtil.execForStr(command);
        FileUtil.appendUtf8String(content, newName);
        return content;
    }

    public void saveRecord(String recordId, String version, String objectName) {
        BackupRestoreRecord record = this.initRecord(recordId, version, objectName, RecordType.BACKUP);
//        this.saveOrUpdateRecord(record);
        recordService.saveOrUpdate(record);
    }

    private String genTempObjectName(String version, String currDate) {
        String nameFormat;
        if (StrUtil.isNotEmpty(version)) {
            nameFormat = "kunlun_" + version + "_%s";
        } else {
            nameFormat = "kunlun_%s";
        }

        return String.format(nameFormat + extension, currDate);
    }

    private File backupPackage(String objectName) {
        String pkgFileStr = tempPackageDir + objectName;
        File pkgFile = FileUtil.file(pkgFileStr);
        Archiver archiver = CompressUtil.createArchiver(CharsetUtil.CHARSET_UTF_8, ArchiveStreamFactory.ZIP, pkgFile);
        File rootFile = new File(backupRootDir);
        if (rootFile.exists()) {
            if (rootFile.isDirectory()) {
                File[] fileList = rootFile.listFiles();
                if (fileList == null) {
                    log.error("打包内容为空！");
                    return null;
                }
                for (File file : fileList) {
                    archiver.add(file);
                }
                archiver.finish();
            }
        }
        archiver.close();
        if (pkgFile.exists()) {
            String md5 = SecureUtil.md5(pkgFile);
            String rename = pkgFileStr.substring(0, pkgFileStr.lastIndexOf(".")) + "_%s" + extension;
            File renameFile = new File(String.format(rename, md5));
            boolean b = pkgFile.renameTo(renameFile);
            if (!b) {
                log.error("备份文件重命名失败！");
                return null;
            }
            return renameFile;
        }
        return null;
    }

    public static void main(String[] args) {
        String databaseName = "kl_dt_models";
        String rootDir = "D:\\testtest\\";
        String user = "root";
        String password = "Jd2019";
        String host = "192.168.5.163";
        String result = new BackupServiceImpl().optDatabase(databaseName, rootDir + "model_dump.kld", user, password, host);
        log.info("模型备份结果：" + result);
    }

    public boolean upload(File file) {
        try {
            minioComponent.putObject(bucketName, file.getName(), new FileInputStream(file), "application/zip");
            return true;
        } catch (Exception e) {
            log.error(e.getMessage());
            log.info(e.getMessage());
            throw new GlobalException("上传的文件不存在！");
        }
    }

    public String exec(String command) {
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
}
