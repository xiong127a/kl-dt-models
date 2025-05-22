package com.zb.kl.scheduled;

import com.zb.kl.busi.login.service.UserLicenseService;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import jakarta.annotation.Resource;

/**
 * @Author: wyt
 * @CreateTime: 2025-05-21  15:55
 * @Description: TODO
 */
@EnableScheduling
@Component
public class Scheduling {

    @Resource
    private UserLicenseService userLicenseService;

    @Scheduled(cron = "0 */1 * * * ?")
    public void ACUserSize(){
        System.out.println("ACUserSize 用户数量更新");
//        userLicenseService.updateUserSize();
    }

    @Scheduled(cron = "0 */1 * * * ?")
    public void ACDigitalTwinSize(){
        System.out.println("ACDigitalTwinSize 孪生体数量更新");
        userLicenseService.updateDigitalTwinSize();
    }

}
