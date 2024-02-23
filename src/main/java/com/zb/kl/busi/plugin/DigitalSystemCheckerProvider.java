package com.zb.kl.busi.plugin;

import com.zb.kl.kldtcommons.enums.DbType;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/23 11:43
 * @description: digital system checker provider
 */
public class DigitalSystemCheckerProvider {

    private static final DigitalSystemCheckerManager DIGITAL_SYSTEM_CHECKER_MANAGER = new DigitalSystemCheckerManager();

    static {
        DIGITAL_SYSTEM_CHECKER_MANAGER.init();
    }

    /**
     * obtain digital-system-checker
     * @return
     */
    public static Map<String, DigitalSystemChecker> getDigitalSystemCheckerMap() {
        return DIGITAL_SYSTEM_CHECKER_MANAGER.getDigitalSystemCheckerMap();
    }

    /**
     * obtain digital-system-checker by type
     * @param dbType
     * @return
     */
    public static DigitalSystemChecker getDigitalSystemChecker(@NotNull DbType dbType) {
        return getDigitalSystemCheckerMap().get(dbType.getName());
    }

}
