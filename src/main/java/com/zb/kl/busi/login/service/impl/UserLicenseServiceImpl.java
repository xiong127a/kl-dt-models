package com.zb.kl.busi.login.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.norinrd.interfaces.api.CommonInterface;
import com.norinrd.interfaces.dto.PageInfo;
import com.norinrd.interfaces.dto.TenantDto;
import com.norinrd.interfaces.dto.UserDto;
import com.zb.kl.busi.login.entity.UserLicense;
import com.zb.kl.busi.login.mapper.UserLicenseMapper;
import com.zb.kl.busi.login.service.UserLicenseService;
import com.zb.kl.busi.model.service.IModelInformationService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author: wyt
 * @CreateTime: 2025-05-21  14:15
 * @Description: TODO
 */
@Service
public class UserLicenseServiceImpl extends ServiceImpl<UserLicenseMapper, UserLicense> implements UserLicenseService {

    @Resource
    private CommonInterface commonInterface;
    @Resource
    private IModelInformationService modelInformationService;

    @Override
    public UserLicense getUserLicense() {
        List<UserLicense> userLicenses = this.list();
        if(userLicenses == null || userLicenses.isEmpty()){
            return null;
        }
        return userLicenses.get(0);
    }

    @Override
    public void updateUserSize() {
        Map<String, Object> params = new HashMap<>();
        params.put("pageNum", 1);
        params.put("pageSize", 99999);
        int allUserSize = 0;
        List<TenantDto> tenants = commonInterface.getTenantsByServiceCode();
        if(tenants != null && !tenants.isEmpty()){
            for(TenantDto tenant : tenants){
                params.put("tenantId", tenant.getTenantId());
                PageInfo<UserDto> pageInfo = commonInterface.getRealTimeUsersByTenantId(params);
                if(pageInfo != null && pageInfo.getList() != null && !pageInfo.getList().isEmpty()){
                    allUserSize += pageInfo.getList().size();
                }
            }
        }
        if(allUserSize > 0){
            Date date = new Date();
            UserLicense userLicense = getUserLicense();
            if(userLicense == null){
                userLicense = new UserLicense();
                userLicense.setId(IdUtil.getSnowflakeNextId()+"").setUserCount(allUserSize)
                        .setCreateTime(date).setUpdateTime(date);
                this.save(userLicense);
            }else if(userLicense.getUserCount() == null || userLicense.getUserCount() == 0 || userLicense.getUserCount() != allUserSize){
                userLicense.setUserCount(allUserSize).setUpdateTime(date);
                this.updateById(userLicense);
            }
        }
    }

    @Override
    public void updateDigitalTwinSize() {
        long digitalTwinSize = modelInformationService.count();
        UserLicense userLicense = getUserLicense();
        Date date = new Date();
        if(userLicense == null){
            userLicense = new UserLicense();
            userLicense.setId(IdUtil.getSnowflakeNextId()+"").setAgentCount((int)digitalTwinSize)
                    .setCreateTime(date).setUpdateTime(date);
            this.save(userLicense);
        }else if(userLicense.getAgentCount() == null || userLicense.getAgentCount() == 0 || userLicense.getAgentCount() != digitalTwinSize){
            userLicense.setAgentCount((int)digitalTwinSize).setUpdateTime(date);
            this.updateById(userLicense);
        }
    }
}
