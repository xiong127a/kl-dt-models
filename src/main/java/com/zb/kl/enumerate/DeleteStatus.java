package com.zb.kl.enumerate;

import lombok.Getter;

/**
 * .
 *
 * @author qianyue
 * @since 2024-08-27
 */
@Getter
public enum DeleteStatus {

    NOT_DELETED(0, "未删除"),
    DELETED(1, "已删除");

    DeleteStatus(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    private final Integer code;

    private final String name;

}
