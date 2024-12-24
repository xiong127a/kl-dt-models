package com.zb.kl.busi.data.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.dynamic.datasource.spring.boot.autoconfigure.DataSourceProperty;
import com.baomidou.dynamic.datasource.spring.boot.autoconfigure.DynamicDataSourceProperties;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.norinrd.interfaces.api.CommonInterface;
import com.norinrd.interfaces.dto.UserDto;
import com.zb.kl.busi.data.entity.BackupRestoreRecord;
import com.zb.kl.busi.data.service.IBRService;
import com.zb.kl.busi.data.service.IBackupRestoreRecordService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.config.MinioComponent;
import com.zb.kl.enumerate.ExecStatus;
import com.zb.kl.enumerate.RecordType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * .
 *
 * @author qianyue
 * @since 2024-12-06
 */
public class BRServiceImpl {

    @Value("${backup.root-dir:/opt/backup/}")
    protected String backupRootDir;
    @Value("${backup.temp-package-dir:/tmp/}")
    protected String tempPackageDir;
    @Value("${minio.backupBucketName:digital-twin-backup}")
    protected String bucketName;
    @Value("${backup-restore-config.thread.host}")
    protected String threadHost;
    @Value("${backup-restore-config.thread.user}")
    protected String threadUser;
    @Value("${backup-restore-config.thread.password}")
    protected String threadPassword;
    @Value("${backup-restore-config.thread.dbName}")
    protected String threadDbName;

    protected final static String extension = ".kld";
    protected String primary = "master";
    protected String url = "url";
    protected String host = "host";
    protected String username = "username";
    protected String password = "password";

    @Resource
    protected ApplicationContext context;
    @Resource
    protected MinioComponent minioComponent;
    @Resource
    protected CommonInterface commonInterface;
    @Resource
    private DynamicDataSourceProperties dynamicDataSourceProperties;
    @Resource
    protected IBackupRestoreRecordService recordService;

    protected BackupRestoreRecord initRecord(String recordId, String version, String objectName, RecordType recordType) {
        // 备份包URL
        String objectURL = minioComponent.getObjectURL(bucketName, objectName);
        // 创建记录
        BackupRestoreRecord record = new BackupRestoreRecord();
        record.setId(recordId);
        record.setObjectName(objectName);
        record.setVersion(version);
        record.setMold(recordType);
        record.setUrl(objectURL);
        record.setProgress(0);
        record.setStatus(ExecStatus.UNDERWAY);
        record.setNote(new JSONArray().toString());
        record.setDeleted(false);
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        UserDto user = commonInterface.getUser();
        record.setCreatorId(user.getUserId() + "");
        record.setCreatorUsername(user.getUserName());
        record.setUpdaterId(user.getUserId() + "");
        record.setUpdaterUsername(user.getUserName());
        return record;
    }

    protected boolean updateProgressOrNote(String recordId, Integer progress, String note) {
        return updateProgressOrNote(recordId, progress, note, null);
    }

    protected boolean updateProgressOrNote(String recordId, Integer progress, String note, ExecStatus execStatus) {
        return updateProgressOrNote(recordId, progress, note, execStatus, null);
    }

    protected boolean updateProgressOrNote(String recordId, Integer progress, String note, ExecStatus execStatus, String objectName) {
        BackupRestoreRecord record;
        if (StrUtil.isNotEmpty(recordId)) {
            record = recordService.getById(recordId);
            JSONArray arrayList = JSON.parseArray(record.getNote());
            arrayList.add(note);
            BackupRestoreRecord build = new BackupRestoreRecord();
            build.setId(recordId);
            build.setProgress(progress);
            build.setNote(arrayList.toString());
            if (StrUtil.isNotEmpty(objectName)) {
                build.setObjectName(objectName);
            }
            if (execStatus != null) {
                build.setStatus(execStatus);
            }
            return this.saveOrUpdateRecord(build);
        }
        return false;
    }

    protected boolean saveOrUpdateRecord(BackupRestoreRecord param) {
        // 备份包URL
//        String objectURL = minioComponent.getObjectURL(bucketName, objectName);

        BackupRestoreRecord record;
        if (StrUtil.isNotEmpty(param.getId())) {
            record = recordService.getById(param.getId());
            if (record != null) {
                if (StrUtil.isNotEmpty(param.getUrl())) {
                    record.setUrl(param.getUrl());
                }
                if (param.getProgress() != null) {
                    record.setProgress(param.getProgress());
                }
                if (param.getStatus() != null) {
                    record.setStatus(param.getStatus());
                }
                if (StrUtil.isNotEmpty(param.getNote())) {
                    record.setNote(param.getNote());
                }
                if (StrUtil.isNotEmpty(param.getObjectName())) {
                    record.setObjectName(param.getObjectName());
                }
                UserDto user = commonInterface.getUser();
                record.setUpdaterId(user.getUserId() + "");
                record.setUpdaterUsername(user.getUserName());
                record.setUpdateTime(LocalDateTime.now());
            }
        } else {
            record = param;
        }
        return recordService.saveOrUpdate(record);
    }

    /**
     * 设置记录的状态为失败
     * @param recordId 记录id
     * @return 是否成功
     */
    protected boolean failedStatus(String recordId) {
        LambdaUpdateWrapper<BackupRestoreRecord> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(BackupRestoreRecord::getStatus, ExecStatus.FAILED);
        wrapper.eq(BackupRestoreRecord::getId, recordId);
        return recordService.update(wrapper);
    }

    /**
     * 判断当前有没有正在备份或恢复的记录
     * @return 响应
     */
    protected APIResponse<Object> ifPresentProgressing() {
        LambdaUpdateWrapper<BackupRestoreRecord> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(BackupRestoreRecord::getStatus, ExecStatus.UNDERWAY);
        List<BackupRestoreRecord> list = recordService.list(wrapper);
        if (!list.isEmpty()) {
            BackupRestoreRecord record = list.get(0);
            if (RecordType.BACKUP.equals(record.getMold())) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "当前正在执行备份操作,请稍候...");
            } else if (RecordType.RESTORE.equals(record.getMold())) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "当前正在执行恢复操作,请稍候...");
            } else {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "当前正在执行其它操作,请稍候...");
            }
        }
        return APIResponse.success();
    }

    private String getPrimaryDataSourcePropertyValue(String key) {
        return this.getDataSourcePropertyValue(primary, key);
    }

    protected String getDataSourcePropertyValue(String source, String key) {
        Map<String, DataSourceProperty> datasource = dynamicDataSourceProperties.getDatasource();
        DataSourceProperty property = datasource.get(source);
        if (property != null) {
            if (url.equals(key)) {
                return property.getUrl();
            } else if (username.equals(key)) {
                return property.getUsername();
            } else if (password.equals(key)) {
                return property.getPassword();
            }
        }
        return null;
    }

    public static void main(String[] args) {
//        String url = "jdbc:mysql://192.168.5.163:3306/kl_dt_models?useUnicode=true&characterEncoding=UTF-8&useSSL=true&allowMultiQueries=true&&serverTimezone=GMT%2b8";
//        String url = "jdbc:mysql://192.168.5.163:3306/kl_dt_models";
//        String database = new BRServiceImpl().getDatabaseNameByUrl(url);
//        System.out.println("database: " + database);


        System.out.println(new ArrayList<>().toString());

        List<String> s = new ArrayList<>();
        s.add("哈士奇");
        s.add("哈士奇222");
        System.out.println(s.toString());

        JSONArray s2 = new JSONArray();
        s2.add("哈士奇");
        s2.add("哈士奇222");
        System.out.println(s2.toString());
    }

    protected String getDatabaseName() {
        return getDatabaseNameByUrl(getPrimaryDataSourcePropertyValue(url));
    }

    protected String getHost() {
        return getHostByUrl(getPrimaryDataSourcePropertyValue(url));
    }

    protected String getUsername() {
        return getPrimaryDataSourcePropertyValue(username);
    }

    protected String getPassword() {
        return getPrimaryDataSourcePropertyValue(password);
    }

    protected String getDatabaseNameByUrl(String url) {
        if (StrUtil.isEmpty(url)) {
            return null;
        }
        if (url.contains("?")) {
            url = url.substring(0, url.indexOf("?"));
        }
        return url.substring(url.lastIndexOf("/") + 1);
    }
    protected String getHostByUrl(String url) {
        if (StrUtil.isEmpty(url)) {
            return null;
        }
        if (url.contains("?")) {
            url = url.substring(0, url.indexOf("?"));
        }
        return url.substring(url.indexOf("//") + 2, url.lastIndexOf(":"));
    }
}
