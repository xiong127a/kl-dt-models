package com.zb.kl.util;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Objects;

/**
 * @author: guo hao
 * @date: 2024/1/11 10:09
 * @description: code generate util
 */
public class CodeGenerateUtil {

    private static final long START_TIMESTAMP = 1704940304000L;

    private static final long LOW_DIGIT_BIT = 5L;

    private static final long MIDDLE_BIT = 2L;

    private static final long MAX_LOW_DIGIT = ~(-1L << LOW_DIGIT_BIT);

    // The displacement to the left
    private static final long MIDDLE_LEFT = LOW_DIGIT_BIT;

    private static final long HIGH_DIGIT_LEFT = LOW_DIGIT_BIT + MIDDLE_BIT;

    private static final long SYSTEM_TIMESTAMP = System.currentTimeMillis();

    private static final long SYSTEM_NANO_SECOND_TIME = System.nanoTime();

    private static CodeGenerateUtil instance = null;

    private final long machineHash;

    private long lowDigit = 0L;

    private long recordMillisecond = -1L;

    private CodeGenerateUtil() throws CodeGenerateException {
        try {
            this.machineHash =
                    Math.abs(Objects.hash(InetAddress.getLocalHost().getHostName())) % (2 << (MIDDLE_BIT - 1));
        } catch (UnknownHostException e) {
            throw new CodeGenerateException(e.getMessage());
        }
    }

    public static synchronized CodeGenerateUtil getInstance() throws CodeGenerateException {
        if (instance == null) {
            instance = new CodeGenerateUtil();
        }
        return instance;
    }

    public synchronized long genCode() throws CodeGenerateException {
        long nowtMillisecond = systemMillisecond();
        if (nowtMillisecond < recordMillisecond) {
            throw new CodeGenerateException("New code exception because time is set back.");
        }
        if (nowtMillisecond == recordMillisecond) {
            lowDigit = (lowDigit + 1) & MAX_LOW_DIGIT;
            if (lowDigit == 0L) {
                while (nowtMillisecond <= recordMillisecond) {
                    nowtMillisecond = systemMillisecond();
                }
            }
        } else {
            lowDigit = 0L;
        }
        recordMillisecond = nowtMillisecond;
        return (nowtMillisecond - START_TIMESTAMP) << HIGH_DIGIT_LEFT | machineHash << MIDDLE_LEFT | lowDigit;
    }

    private long systemMillisecond() {
        return SYSTEM_TIMESTAMP + (System.nanoTime() - SYSTEM_NANO_SECOND_TIME) / 1000000;
    }

    public static class CodeGenerateException extends RuntimeException {

        private static final long serialVersionUID = 3040344458840862652L;

        public CodeGenerateException(String message) {
            super(message);
        }
    }

}
