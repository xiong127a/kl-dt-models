package com.zb.kl.scheduled;

import com.zb.kl.busi.data.service.IBackupRestoreRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import jakarta.annotation.Resource;

/**
 * 定时任务开关： true 开启；false 关闭（yml scheduled.enable）
 * 启用定时任务
 * 配置文件读取是否启用此配置
 * @author qianyue
 */
@Slf4j
@Configuration
@EnableScheduling
//@ConditionalOnProperty(prefix = "scheduled", name = "enable", havingValue = "true")
public class SchedulingConfig {

    @Resource
    private IBackupRestoreRecordService recordService;

//    @Scheduled(cron = "${global-param-task-cron}")
//    public void reportCurrentTime() {
//        globalParamService.executeSegmentationDataIntoHisTable();
//    }

    @Scheduled(fixedRate = 60 * 1000L)
    public void makeUnfinishedOperationToFailed() {
        int i = recordService.makeUnfinishedOperationToFailed(10);
        log.info("标识未完成的备份或恢复操作为失败状态！影响数据行数：{}", i);
    }
}
