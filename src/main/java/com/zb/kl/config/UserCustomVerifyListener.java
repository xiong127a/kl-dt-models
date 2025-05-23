package com.zb.kl.config;

import com.orcadt.iot.ex.CommonException;
import com.orcadt.iot.license.LicenseAuthModel;
import com.orcadt.iot.license.LicenseCheckModel;
import com.orcadt.iot.listener.ACustomVerifyListener;
import com.zb.kl.busi.login.entity.UserLicense;
import com.zb.kl.busi.login.service.UserLicenseService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author: wyt
 * @CreateTime: 2025-04-23  17:38
 * @Description: TODO
 */
@Slf4j
@Component
public class UserCustomVerifyListener extends ACustomVerifyListener {

    @Resource
    private UserLicenseService userLicenseService;

    @Override
    public boolean verify(LicenseCheckModel licenseCheckModel) throws CommonException {
        List<LicenseAuthModel> authModels = licenseCheckModel.getAuthModels();
        if(authModels != null && !authModels.isEmpty()){

            UserLicense userLicense = userLicenseService.getUserLicense();
            if(userLicense == null){
                return true;
            }
            for (LicenseAuthModel authModel : authModels) {
               log.info("key:{}, value:{}", authModel.getKey(), authModel.getValue());
                if("user_count".equals(authModel.getKey()) && authModel.getValue() != null){
                    int licenseUserCount = Integer.parseInt(authModel.getValue().toString());
                    if(userLicense.getUserCount() != null && userLicense.getUserCount() > 0 && licenseUserCount > 0 && userLicense.getUserCount() > licenseUserCount){
                        throw new CommonException("用户数量不能大于"+licenseUserCount);
                    }
                }else if("agent_count".equals(authModel.getKey()) && authModel.getValue() != null){
                    int licenseAgentCount = Integer.parseInt(authModel.getValue().toString());
                    if(userLicense.getAgentCount() != null && userLicense.getAgentCount() > 0 && licenseAgentCount > 0 && userLicense.getAgentCount() > licenseAgentCount){
                        throw new CommonException("智能体数量不能大于"+licenseAgentCount);
                    }
                } else if("agent_clone_count".equals(authModel.getKey()) && authModel.getValue() != null){
                    int licenseAgentCloneCount = Integer.parseInt(authModel.getValue().toString());
                    if(userLicense.getAgentCloneCount() != null && userLicense.getAgentCloneCount() > 0 && licenseAgentCloneCount > 0 && userLicense.getAgentCloneCount() > licenseAgentCloneCount){
                        throw new CommonException("智能体分身数量不能大于"+licenseAgentCloneCount);
                    }
                }
            }
        }

        return true;
    }
}
