package com.zb.kl.util;

import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @author: guo hao
 * @date: 2024/1/22 10:17
 * @description: date time util
 */
public class DateTimeUtil {

    public static final DateTimeFormatter FORMATTER_0 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static final DateTimeFormatter FORMATTER_1 = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 自动生成时间戳
     * @param localDateTime
     * @return
     */
    public static String generateTimestamp(LocalDateTime localDateTime) {
        if (ObjectUtils.isEmpty(localDateTime)) {
            return LocalDateTime.now().format(FORMATTER_1);
        }

        return localDateTime.format(FORMATTER_1);
    }

}
