package com.zb.kl.config;

import com.zb.kl.busi.login.service.UserLicenseService;
import jakarta.annotation.Resource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;


/**
 * @Author: wyt
 * @CreateTime: 2025-05-21  14:47
 * @Description: TODO
 */
@Component
public class Initialization implements CommandLineRunner {


    @Resource
    private UserLicenseService userLicenseService;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("UserLicenseService 启动初始化");
//        userLicenseService.updateUserSize();
        userLicenseService.updateDigitalTwinSize();
    }
}
