package com.zb.kl.busi.digital_thread.controller;

import com.zb.kl.common.ResponseEnum;
import com.zb.kl.common.StringEnum;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.util.DateTimeUtil;
import org.springframework.util.StringUtils;

/**
 * @author: guo hao
 * @date: 2024/1/25 16:08
 * @description: base controller
 */
public class BaseController {

    /**
     * 校验时间范围参数
     * @param startTime
     * @param endTime
     * @return
     */
    public boolean checkTimeFrameParams(String startTime, String endTime) {
        if (!StringUtils.hasText(startTime) || !StringUtils.hasText(endTime)) {
            return false;
        }

        try {
            DateTimeUtil.parse(startTime, DateTimeUtil.FORMATTER_0);
            DateTimeUtil.parse(endTime, DateTimeUtil.FORMATTER_0);
            return true;
        } catch (Exception e) {
            throw new GlobalException(ResponseEnum.REQUEST_PARAMETER_INVALID, e, startTime + StringEnum.SIGN_2.getCode() + endTime);
        }
    }

}
