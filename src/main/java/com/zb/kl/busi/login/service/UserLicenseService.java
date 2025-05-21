package com.zb.kl.busi.login.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.login.entity.UserLicense;

/**
 * @Author: wyt
 * @CreateTime: 2025-05-21  14:12
 * @Description: TODO
 */
public interface UserLicenseService extends IService<UserLicense> {

    UserLicense getUserLicense();

    void updateUserSize();

    void updateDigitalTwinSize();
}
