package com.zb.kl.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.norinrd.gttoken.session.SaSession;
import com.norinrd.gttoken.stp.StpUtil;
import com.norinrd.interfaces.dto.UserDto;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.util.ObjectUtils;

/**
 * @author: guo hao
 * @date: 2024/7/4 15:16
 * @description: user util
 */
public class UserUtil {

    private static final Log LOGGER = LogFactory.getLog(UserUtil.class);

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * sa-token key of user-info
     */
    private static final String SA_TOKEN_USER_INFO = "USER_BASE_";

    /**
     * get username
     * @return
     */
    public static UserDto getUser() {

        if (!StpUtil.isLogin()) {
            LOGGER.error("The current user is not logged in!");
            return new UserDto();
        }

        SaSession session;
        try {
            session = StpUtil.getSession();
        } catch (Exception e) {
            LOGGER.error("Exception in obtaining session information!", e);
            return new UserDto();
        }

        Object value;
        if (ObjectUtils.isEmpty(value = session.get(SA_TOKEN_USER_INFO))) {
            LOGGER.error("No user information obtained!");
            return new UserDto();
        }

        return OBJECT_MAPPER.convertValue(value, new TypeReference<>() {});
    }

    /**
     * get user id
     * @return
     */
    public static Long getUserId() {
        return Long.valueOf(getUser().getUserId());
    }

    /**
     * get username
     * @return
     */
    public static String getUsername() {
        return getUser().getUserName();
    }

    /**
     * get nickname
     * @return
     */
    public static String getNickname() {
        return getUser().getNickName();
    }

}
